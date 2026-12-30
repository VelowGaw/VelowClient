import json
from pathlib import Path
import sys
import tempfile
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from release_readiness import require_release_ready
from universal import RELEASE_TARGETS


class ReleaseReadinessTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.write('docs/2.0/feature-parity.json', {'release_ready': True, 'modules': [{'source': 'fixture', 'status': 'implemented'}]})
        self.write('docs/2.0/fastclient-inventory.json', {'modules': [{'name': 'fixture'}]})
        self.candidate = {'sha256': 'fixture', 'engines': [
            {'minecraft': mc, 'peer_clients': 2, 'terrain_verified': True,
             'scenes': {f'{name}={n}': {} for name in ('STACKS', 'CHUNKS') for n in (0, 1)}} for mc in RELEASE_TARGETS]}
        self.write('dist/release-evidence.json', self.candidate)
        (self.root / 'evidence/raw').mkdir(parents=True)
        self.hardware = []
        for platform in ('android', 'desktop'):
            for mc in RELEASE_TARGETS:
                name = f'raw/{platform}-{mc}.json'
                self.write('evidence/' + name, {'fixture': True})
                self.hardware.append({'platform': platform, 'minecraft': mc, 'sha256': 'fixture', 'physical_device': True,
                                      'device': 'test fixture', 'os': 'fixture', 'runtime': 'fixture', 'renderer': 'fixture',
                                      'settings': {'fixture': True}, 'raw_intervals_file': name, 'manual_checks_passed': True,
                                      'off_p95_ms': 20, 'on_p95_ms': 15, 'off_median_fps': 60, 'on_median_fps': 70})
        self.write('evidence/hardware.json', self.hardware)

    def write(self, name, value):
        path = self.root / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(json.dumps(value))

    def test_complete_fixture_is_accepted(self):
        self.assertEqual(self.candidate, require_release_ready(self.root))

    def test_parity_cannot_be_bypassed_with_a_ready_flag(self):
        self.write('docs/2.0/feature-parity.json', {'release_ready': True, 'modules': [{'source': 'fixture', 'status': 'pending'}]})
        with self.assertRaisesRegex(ValueError, 'parity'):
            require_release_ready(self.root)

    def test_deleting_the_unfinished_modules_cannot_bypass_parity(self):
        self.write('docs/2.0/feature-parity.json', {'release_ready': True, 'modules': []})
        with self.assertRaisesRegex(ValueError, 'inventory'):
            require_release_ready(self.root)

    def test_ci_cannot_replace_physical_device_results(self):
        self.hardware[0]['physical_device'] = False
        self.write('evidence/hardware.json', self.hardware)
        with self.assertRaisesRegex(ValueError, 'physical devices'):
            require_release_ready(self.root)

    def test_missing_version_raw_data_or_mismatched_artifact_is_rejected(self):
        original = json.loads(json.dumps(self.hardware))
        for change in ('version', 'raw', 'sha256', 'manual', 'regression', 'nan'):
            self.hardware = json.loads(json.dumps(original))
            if change == 'version': self.hardware.pop()
            if change == 'raw': self.hardware[0]['raw_intervals_file'] = 'not-provided.json'
            if change == 'sha256': self.hardware[0]['sha256'] = 'wrong'
            if change == 'manual': self.hardware[0]['manual_checks_passed'] = False
            if change == 'regression': self.hardware[0]['on_p95_ms'] = 100
            if change == 'nan': self.hardware[0]['on_median_fps'] = float('nan')
            self.write('evidence/hardware.json', self.hardware)
            with self.subTest(change=change), self.assertRaises(ValueError):
                require_release_ready(self.root)

    def test_new_engines_cannot_skip_independent_peer_or_scene_coverage(self):
        self.candidate['engines'][-1]['peer_clients'] = 0
        self.write('dist/release-evidence.json', self.candidate)
        with self.assertRaisesRegex(ValueError, 'independent peers'):
            require_release_ready(self.root)

    def test_stack_scene_alone_cannot_satisfy_terrain_requirement(self):
        engine = self.candidate['engines'][-1]
        engine['terrain_verified'] = False
        self.write('dist/release-evidence.json', self.candidate)
        with self.assertRaisesRegex(ValueError, 'terrain'):
            require_release_ready(self.root)
        engine['terrain_verified'] = True
        del engine['scenes']['CHUNKS=1']
        self.write('dist/release-evidence.json', self.candidate)
        with self.assertRaisesRegex(ValueError, 'terrain'):
            require_release_ready(self.root)


if __name__ == '__main__':
    unittest.main()
