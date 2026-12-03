import importlib.util
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('release', Path(__file__).parents[1] / 'release.py')
release = importlib.util.module_from_spec(spec)
spec.loader.exec_module(release)


class ReleaseGates(unittest.TestCase):
    def test_only_exact_successful_main_push_is_eligible(self):
        good = dict(id=1, head_sha='abc', head_branch='main', event='push', status='completed', conclusion='success')
        for field, value in [('head_sha', 'def'), ('head_branch', 'feature'), ('event', 'pull_request'),
                             ('status', 'in_progress'), ('conclusion', 'failure')]:
            with self.subTest(field=field), self.assertRaises(ValueError):
                release.select_run([{**good, field: value}], 'abc')
        self.assertEqual(release.select_run([good, {**good, 'id': 2}], 'abc')['id'], 2)

    def test_missing_expired_or_duplicate_runner_artifact_refuses(self):
        good = [dict(name=f'build-{r}', expired=False) for r in release.RUNNERS]
        self.assertEqual(len(release.select_artifacts(good)), 3)
        for bad in [good[:-1], [*good, good[0]], [{**a, 'expired': True} for a in good]]:
            with self.assertRaises(ValueError):
                release.select_artifacts(bad)

    def test_bytes_and_membership_must_match_all_runners(self):
        with tempfile.TemporaryDirectory() as directory:
            base = Path(directory)
            for runner in release.RUNNERS:
                (base / runner).mkdir()
                (base / runner / 'mod.jar').write_bytes(b'checked')
            self.assertEqual(len(release.compare_bundles(base, ['mod.jar'])), 1)
            (base / release.RUNNERS[-1] / 'mod.jar').write_bytes(b'changed')
            with self.assertRaises(ValueError):
                release.compare_bundles(base, ['mod.jar'])
            (base / release.RUNNERS[-1] / 'mod.jar').write_bytes(b'checked')
            (base / release.RUNNERS[0] / 'foreign.jar').write_bytes(b'extra')
            with self.assertRaises(ValueError):
                release.compare_bundles(base, ['mod.jar'])
