import hashlib
import json
import os
from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from release_evidence import collect
from universal import RELEASE_TARGETS


class ReleaseEvidenceTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        env = patch.dict(os.environ, GITHUB_SHA='fixture-commit', GITHUB_SERVER_URL='https://github.com',
                         GITHUB_REPOSITORY='owner/repo', GITHUB_RUN_ID='123')
        env.start()
        self.addCleanup(env.stop)
        (self.root / 'gradle.properties').write_text('mod_version=1.5\n')
        dist = self.root / 'dist'
        dist.mkdir()
        (dist / 'VelowClient-1.5.jar').write_bytes(b'fixture-jar')
        checksum = hashlib.sha256(b'fixture-jar').hexdigest() + '  VelowClient-1.5.jar\n'
        (dist / 'jar.sha256').write_text(checksum)
        for mc in RELEASE_TARGETS:
            game = self.game(mc)
            (game / 'pair/guest').mkdir(parents=True)
            (game / 'jar.sha256').write_text(checksum)
            java = 25 if mc == '26.3' else 17 if mc == '1.20.1' else 21
            (game / 'world-check.txt').write_text(f'Java {java}\nEngine {mc}\nUI search, reset and tap access passed\nNative world, item coalescing and particles passed\n')
            (game / 'pair/host.txt').write_text('host saw VelowGuest in TAB and nametag without relay\n')
            (game / 'pair/guest/guest.txt').write_text('guest saw Player123 in TAB and nametag without relay\n')
            for picture in ('velow-ui', 'optimizer', 'players', 'players-compact', 'badges', 'both-left', 'tab-left', 'nametag-left', 'search', 'reset',
                            *(f'theme-{theme}' for theme in ('slate', 'ocean', 'sage', 'iris', 'clay', 'mist', 'rose', 'graphite'))):
                (game / f'{picture}.png').write_bytes(b'\x89PNG\r\n\x1a\nfixture')
            scenes = [f'{option}={enabled}; frames=120; events={enabled * 100}; p50=10.000 ms; p95=20.000 ms'
                      for option in ('DROPS', 'CROWD', 'GEAR', 'MARKS', 'CHUNKS') for enabled in (0, 1)]
            scenes.extend(['32 FIFO probes drained in 8 frames', 'Terrain ready at eight successive chunk crossings'])
            (game / 'scene.txt').write_text('\n'.join(scenes))
            tests = self.root / f'evidence/tests-{mc}/test-results/test'
            tests.mkdir(parents=True)
            (tests / 'TEST-fixture.xml').write_text('<testsuite tests="31" failures="0" errors="0" skipped="0"/>')

    def game(self, mc='1.21.4'):
        return self.root / f'evidence/game-{mc}'

    def test_collects_only_complete_verified_evidence(self):
        report = collect(self.root)
        self.assertEqual(list(RELEASE_TARGETS), [e['minecraft'] for e in report['engines']])
        self.assertEqual(124, sum(e['unit_tests'] for e in report['engines']))
        self.assertEqual('fixture-commit', report['commit'])
        self.assertEqual(report, json.loads(json.dumps(report)))

    def test_tampered_jar_is_rejected(self):
        (self.root / 'dist/VelowClient-1.5.jar').write_bytes(b'changed-after-testing')
        with self.assertRaisesRegex(ValueError, 'checksum'):
            collect(self.root)

    def test_different_tested_jar_is_rejected(self):
        (self.game() / 'jar.sha256').write_text('different\n')
        with self.assertRaisesRegex(ValueError, 'different JAR'):
            collect(self.root)

    def test_wrong_runtime_is_rejected(self):
        (self.game() / 'world-check.txt').write_text('Java 25\nEngine 1.21.4\n')
        with self.assertRaisesRegex(ValueError, 'runtime'):
            collect(self.root)

    def test_missing_peer_confirmation_is_rejected(self):
        (self.game() / 'pair/guest/guest.txt').write_text('connected but not detected\n')
        with self.assertRaisesRegex(ValueError, 'peer check'):
            collect(self.root)

    def test_failed_or_skipped_unit_tests_are_rejected(self):
        file = self.root / 'evidence/tests-1.21.4/test-results/test/TEST-fixture.xml'
        for attribute in ('failures', 'errors', 'skipped'):
            with self.subTest(attribute=attribute):
                file.write_text(f'<testsuite tests="31" {attribute}="1"/>')
                with self.assertRaisesRegex(ValueError, 'tests'):
                    collect(self.root)

    def test_missing_scene_or_terrain_validation_is_rejected(self):
        file = self.game() / 'scene.txt'
        original = file.read_text()
        for line in original.splitlines():
            with self.subTest(line=line):
                file.write_text(original.replace(line, ''))
                with self.assertRaisesRegex(ValueError, 'incomplete'):
                    collect(self.root)

    def test_missing_screenshot_is_rejected(self):
        (self.game() / 'theme-slate.png').write_bytes(b'not-a-png')
        with self.assertRaisesRegex(ValueError, 'screenshot'):
            collect(self.root)

    def test_native_runtime_world_and_ui_evidence_are_required(self):
        file = self.game('26.3') / 'world-check.txt'
        original = file.read_text()
        for marker in ('UI search, reset and tap access passed', 'Native world, item coalescing and particles passed'):
            with self.subTest(marker=marker):
                file.write_text(original.replace(marker, ''))
                with self.assertRaises(ValueError):
                    collect(self.root)

    def test_native_coverage_never_claims_legacy_peers_or_scenes(self):
        for path in (self.game('26.3') / 'pair').rglob('*.txt'):
            path.unlink()
        (self.game('26.3') / 'scene.txt').unlink()
        native = collect(self.root)['engines'][-1]
        self.assertEqual(25, native['java'])
        self.assertEqual(0, native['peer_clients'])
        self.assertEqual({}, native['scenes'])
        self.assertEqual(13, native['screenshots'])


if __name__ == '__main__':
    unittest.main()
