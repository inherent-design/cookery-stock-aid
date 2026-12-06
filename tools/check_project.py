#!/usr/bin/env python3
"""Check portable docs, integration metadata, and optionally the built artifacts."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import tomllib
from urllib.parse import unquote
import zipfile

ROOT = Path(__file__).resolve().parents[1]


def require(condition, message):
    if not condition:
        raise ValueError(message)


def check(root, artifacts=False):
    properties = dict(
        line.split('=', 1) for line in (root / 'gradle.properties').read_text(encoding="utf-8").splitlines()
        if line and not line.startswith('#')
    )
    raw = (root / 'src/main/resources/META-INF/neoforge.mods.toml').read_text(encoding="utf-8")
    for key in ('mod_version', 'neo_minimum', 'fml_minimum'):
        raw = raw.replace('${' + ('version' if key == 'mod_version' else key) + '}', properties[key])
    pins = json.loads((root / 'gradle/integrations.json').read_text(encoding="utf-8"))
    for pin in pins.values():
        raw = raw.replace('${' + pin['runtime']['modId'] + '_range}', pin['runtime']['range'])
    metadata = tomllib.loads(raw)
    require(metadata['loaderVersion'] == f"[{properties['fml_minimum']},5)", 'FML minimum mismatch')
    require(metadata['mods'][0]['modId'] == 'cookery_stock_aid', 'Unexpected mod ID')
    dependencies = {d['modId']: d for d in metadata['dependencies']['cookery_stock_aid']}
    require(set(dependencies) == {'minecraft', 'neoforge', 'kaleidoscope_cookery', 'diegesis', 'reform'},
            'Required integration set changed; review target policy')
    require(all(d['type'] == 'required' and d['side'] == 'BOTH' for d in dependencies.values()),
            'Integrations must be required on both sides')
    require(dependencies['minecraft']['versionRange'] == '[1.21.1]', 'Unexpected game target')
    require(dependencies['neoforge']['versionRange'] == f"[{properties['neo_minimum']},21.2)",
            'NeoForge range must remain in the selected game family')
    require(dependencies['diegesis']['versionRange'] == '[1.0.0-beta.21,1.0.0)' and pins['diegesis-api']['runtime']['kind'] == 'diegesis-beta',
            'Diegesis beta attempts must match the selected stream and early qualifier guard')
    require(pins['kaleidoscope-cookery']['versionId'] == properties['cookery_version'], 'Cookery pin mismatch')
    require(pins['diegesis-api']['versionId'] == properties['diegesis_version'], 'Diegesis pin mismatch')
    require(pins['reform']['versionId'] == properties['reform_version'], 're:form pin mismatch')
    for pin in pins.values():
        require(re.fullmatch('[0-9a-f]{64}', pin['sha256']), 'Invalid integration SHA-256')
        require((pin['url'].startswith('staged-maven:') and pin.get('candidateProvenance', {}).get('repositoryProperty') == 'stockAidReformRepository') or pin['url'].startswith(('https://cdn.modrinth.com/',
                                      'https://github.com/mannie-exe/reform/releases/download/')),
                'Unexpected binary provenance')
    for doc in [*root.glob('*.md'), *root.glob('docs/**/*.md')]:
        text = doc.read_text(encoding="utf-8")
        for link in re.findall(r'\]\(([^)]+)\)', text):
            target = link.split('#')[0]
            if not target or '://' in target or target.startswith('mailto:'):
                continue
            require(not Path(target).is_absolute(), f'{doc.name}: machine-local link')
            require((doc.parent / unquote(target)).exists(), f'{doc.name}: missing link {link}')
    icon_root = root / 'src/main/resources/assets/cookery_stock_aid/textures/gui/icons'
    if icon_root.exists():
        icon_manifest = json.loads((icon_root / 'provenance.json').read_text(encoding='utf-8'))
        own_manifest = json.loads((icon_root / 'stock-aid-provenance.json').read_text(encoding='utf-8'))
        require(own_manifest['license'] == 'Apache-2.0', 'Stock-Aid icon license changed')
        require(icon_manifest['license'] == 'Apache-2.0', 'Reviewed icon license changed')
        require((icon_root / 'LICENSE').read_bytes() == (root / 'LICENSE').read_bytes(), 'Icon license missing or changed')
        require((icon_root / 'NOTICE').is_file(), 'Original icon notice missing')
        for icon in icon_manifest['icons'] + own_manifest['icons']:
            require(hashlib.sha256((icon_root / icon['file']).read_bytes()).hexdigest() == icon['sha256'],
                    f'Reviewed icon bytes changed: {icon["id"]}')
    if artifacts:
        stem = f"cookery-stock-aid-{properties['mod_version']}"
        product = root / f'build/libs/{stem}.jar'
        source = root / f'build/libs/{stem}-sources.jar'
        for path in (product, source):
            require(path.is_file(), f'Missing artifact: {path}')
            with zipfile.ZipFile(path) as jar:
                require(jar.testzip() is None, f'Corrupt archive: {path}')
                names = jar.namelist()
                require(not any('ApiContract' in n or 'DependencyAdmission' in n or 'RuntimeAdmissionChecks' in n or 'IngredientAllocationChecks' in n or 'BookGeometryChecks' in n or '/nativetest/' in n for n in names),
                        'Integration probe leaked into product')
                require(not any(n.startswith(('com/', 'net/')) or n.endswith('.jar') for n in names),
                        'Foreign classes or nested dependency JAR in product')
                if path == product:
                    if icon_root.exists():
                        for asset in icon_root.iterdir():
                            require(jar.read('assets/cookery_stock_aid/textures/gui/icons/' + asset.name) == asset.read_bytes(),
                                    f'Packaged icon/provenance differs: {asset.name}')
                    require('design/inherent/cookery_stock_aid/StockAid.class' in names, 'Entrypoint missing')
                    require(jar.read('META-INF/neoforge.mods.toml').decode() == raw, 'Packaged metadata mismatch')
                    require(jar.read('LICENSE') == (root / 'LICENSE').read_bytes(), 'License missing or changed')
                    require('META-INF/stock-aid-dependencies.properties' in names, 'Runtime contracts missing')
            print(f'{path.name}: SHA-256 {hashlib.sha256(path.read_bytes()).hexdigest()}')
    print('Project checks passed.')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--artifacts', action='store_true', help='Inspect built product and source JARs')
    arguments = parser.parse_args()
    try:
        check(ROOT, arguments.artifacts)
    except (ValueError, OSError, KeyError, zipfile.BadZipFile) as error:
        parser.exit(1, f'Project check failed: {error}\n')
