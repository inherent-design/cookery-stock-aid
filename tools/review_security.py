#!/usr/bin/env python3
"""Retain exact provided-runtime findings; fail unknown findings or incomplete inventories."""
import argparse
from datetime import date
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def review(report, policy, pins, today=None):
    today = today or date.today()
    results = report.get('Results', [])
    packages = {(p['Name'], p['Version']) for r in results for p in r.get('Packages', [])}
    required = {(p.get('group', 'maven.modrinth') + ':' + p['project'], p['versionId']) for p in pins.values()}
    if not packages or not required <= packages:
        raise ValueError('Resolved inventory is empty or omits a pinned integration')
    accepted = {(p['id'], p['package'], p['version']): p for p in policy['providedRuntime']}
    provided, blocking = [], []
    for result in results:
        for finding in result.get('Vulnerabilities', []):
            key = (finding['VulnerabilityID'], finding['PkgName'], finding['InstalledVersion'])
            known = accepted.get(key)
            row = dict(id=key[0], package=key[1], version=key[2], severity=finding['Severity'])
            if known and date.fromisoformat(known['expires']) >= today:
                provided.append({**row, 'owner': known['owner'], 'expires': known['expires'],
                                 'status': 'unresolved provided runtime'})
            else:
                blocking.append(row)
    return {'packages': len(packages), 'providedRuntime': provided, 'blocking': blocking}


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('report', type=Path)
    args = parser.parse_args()
    try:
        result = review(json.loads(args.report.read_text(encoding="utf-8")), json.loads((ROOT / 'security-policy.json').read_text(encoding="utf-8")),
                        json.loads((ROOT / 'gradle/integrations.json').read_text(encoding="utf-8")))
        output = args.report.with_name('security-review.json')
        output.write_text(json.dumps(result, indent=2) + '\n', encoding='utf-8', newline='\n')
        print(f"Reviewed {result['packages']} packages: {len(result['providedRuntime'])} unresolved provided-runtime "
              f"findings, {len(result['blocking'])} blocking findings. Details: {output}")
        raise SystemExit(1 if result['blocking'] else 0)
    except (ValueError, OSError, KeyError) as error:
        parser.exit(1, f'Security review failed: {error}\n')
