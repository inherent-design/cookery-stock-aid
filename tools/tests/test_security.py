from datetime import date
import importlib.util
from pathlib import Path
import unittest

spec = importlib.util.spec_from_file_location('review_security', Path(__file__).parents[1] / 'review_security.py')
security = importlib.util.module_from_spec(spec)
spec.loader.exec_module(security)


class SecurityGates(unittest.TestCase):
    def setUp(self):
        self.pins = {'integration': {'project': 'test', 'versionId': 'pin'}}
        self.finding = dict(VulnerabilityID='CVE-EXAMPLE', PkgName='native:library', InstalledVersion='1', Severity='HIGH')
        self.report = {'Results': [{'Packages': [{'Name': 'maven.modrinth:test', 'Version': 'pin'}],
                                    'Vulnerabilities': [self.finding]}]}
        self.policy = {'providedRuntime': [dict(id='CVE-EXAMPLE', package='native:library', version='1',
                                               owner='native runtime', expires='2027-01-01')]}

    def test_exact_provided_finding_remains_visible(self):
        result = security.review(self.report, self.policy, self.pins, date(2026, 12, 3))
        self.assertEqual(result['blocking'], [])
        self.assertEqual(result['providedRuntime'][0]['status'], 'unresolved provided runtime')

    def test_changed_id_version_or_expiry_blocks(self):
        for update in [{'VulnerabilityID': 'NEW'}, {'InstalledVersion': '2'}]:
            self.report['Results'][0]['Vulnerabilities'] = [{**self.finding, **update}]
            self.assertEqual(len(security.review(self.report, self.policy, self.pins)['blocking']), 1)
        self.report['Results'][0]['Vulnerabilities'] = [self.finding]
        self.assertEqual(len(security.review(self.report, self.policy, self.pins, date(2027, 1, 2))['blocking']), 1)

    def test_empty_or_incomplete_inventory_refuses(self):
        with self.assertRaises(ValueError):
            security.review({'Results': []}, self.policy, self.pins)
        self.report['Results'][0]['Packages'] = [{'Name': 'unrelated', 'Version': '1'}]
        with self.assertRaises(ValueError):
            security.review(self.report, self.policy, self.pins)
