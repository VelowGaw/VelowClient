import base64
import copy
import hashlib
import importlib.util
import json
import os
from pathlib import Path
import struct
import sys
import tempfile
import unittest
from unittest.mock import Mock, patch
import zlib

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import archive_ui_evidence as archive

SOURCE = '1' * 40
MERGE = '2' * 40


class FakeGitHub:
    def __init__(self, heads=None):
        self.heads = list(heads or [SOURCE])
        self.calls = []

    def __call__(self, method, path, data=None):
        self.calls.append((method, path, copy.deepcopy(data)))
        if method == 'GET' and path.startswith('git/ref/'):
            sha = self.heads.pop(0) if len(self.heads) > 1 else self.heads[0]
            return {'object': {'sha': sha}}
        if method == 'GET' and path == 'git/commits/' + SOURCE:
            return {'tree': {'sha': '3' * 40}}
        if method == 'POST':
            return {'sha': f'{len(self.calls):040x}'}
        if method == 'PATCH':
            return {'object': {'sha': data['sha']}}
        raise AssertionError((method, path))

    def writes(self):
        return [call for call in self.calls if call[0] != 'GET']


class ArchiveUiEvidenceTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        def chunk(kind, data):
            return struct.pack('>I', len(data)) + kind + data + struct.pack('>I', zlib.crc32(kind + data))
        def png(width, height):
            header = struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0)
            pixels = zlib.compress((b'\0' + bytes(width * 4)) * height)
            return (b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', header)
                    + chunk(b'tEXt', b'Velow\0original metadata')
                    + chunk(b'IDAT', pixels) + chunk(b'IEND', b''))
        cls.fullhd = png(1920, 1080)
        cls.hd = png(1280, 720)
        cls.small = png(960, 540)
        cls.images = {(1920, 1080): cls.fullhd, (1280, 720): cls.hd}
        for dimensions in set(archive.EXTRA_PICTURES.values()):
            cls.images.setdefault(dimensions, png(*dimensions))

    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.env = {'GITHUB_ACTIONS': 'true', 'GITHUB_EVENT_NAME': 'pull_request',
                    'GITHUB_REPOSITORY': archive.REPOSITORY, 'GITHUB_SERVER_URL': 'https://github.com',
                    'GITHUB_SHA': MERGE, 'GITHUB_RUN_ID': '123', 'VELOW_CANDIDATE_ARTIFACT_ID': '456'}
        self.event = {'pull_request': {
            'head': {'sha': SOURCE, 'ref': archive.BRANCH, 'repo': {'full_name': archive.REPOSITORY}},
            'base': {'repo': {'full_name': archive.REPOSITORY}}}}
        dist = self.root / 'dist'
        dist.mkdir()
        (dist / 'VelowClient-2.0.jar').write_bytes(b'tested-jar-fixture')
        digest = hashlib.sha256(b'tested-jar-fixture').hexdigest()
        self.checksum = (digest + '  VelowClient-2.0.jar\n').encode()
        (dist / 'jar.sha256').write_bytes(self.checksum)
        self.report = {'file': 'VelowClient-2.0.jar', 'sha256': digest, 'commit': MERGE,
                       'run': 'https://github.com/VelowGaw/VelowClient/actions/runs/123',
                       'engines': [{'minecraft': mc, 'java': 25 if mc == '26.3' else 17 if mc == '1.20.1' else 21,
                                    'unit_tests': 140, 'screenshots': 48, 'peer_clients': 2,
                                    'terrain_verified': mc not in ('1.21.11', '26.3')}
                                   for mc in archive.VERSIONS]}
        self.report_bytes = (json.dumps(self.report, indent=3) + '\n\n').encode()
        (dist / 'release-evidence.json').write_bytes(self.report_bytes)
        docs = self.root / archive.ARCHIVE
        docs.mkdir(parents=True)
        (docs / 'README.md').write_text('# Historical baseline\n\nKeep the previous evidence.\n')
        (self.root / 'PROGRESS.md').write_text('Historical progress.\n')
        (self.root / 'docs/2.0/SESSION-HANDOFF.md').write_text('Historical handoff.\n')
        for mc in archive.VERSIONS:
            game = self.root / 'evidence' / f'game-{mc}'
            game.mkdir(parents=True)
            (game / 'jar.sha256').write_bytes(self.checksum)
            selected = archive.PICTURES | (archive.EXTRA_PICTURES if mc == archive.REPRESENTATIVE else {})
            for name, dimensions in selected.items():
                image = game / f'{name}.png'
                image.parent.mkdir(parents=True, exist_ok=True)
                image.write_bytes(self.images[dimensions])

    def info(self):
        return archive.context(self.event, self.env)

    def test_import_and_local_execution_never_make_network_requests(self):
        spec = importlib.util.spec_from_file_location('isolated_archive', archive.__file__)
        module = importlib.util.module_from_spec(spec)
        with patch('urllib.request.urlopen', side_effect=AssertionError('unexpected network')) as network:
            spec.loader.exec_module(module)
            with patch.dict(os.environ, {}, clear=True), self.assertRaisesRegex(ValueError, 'only in GitHub Actions'):
                module.main()
        network.assert_not_called()

    def test_forks_other_branches_and_non_pr_events_have_no_api_calls(self):
        for change in ('fork', 'branch', 'event', 'repository'):
            with self.subTest(change=change):
                event, env = copy.deepcopy(self.event), dict(self.env)
                if change == 'fork':
                    event['pull_request']['head']['repo']['full_name'] = 'someone/fork'
                elif change == 'branch':
                    event['pull_request']['head']['ref'] = 'main'
                elif change == 'event':
                    env['GITHUB_EVENT_NAME'] = 'workflow_dispatch'
                else:
                    env['GITHUB_REPOSITORY'] = 'someone/repo'
                api = Mock(side_effect=AssertionError('unexpected network'))
                self.assertIsNone(archive.publish(self.root, event, env, api))
                api.assert_not_called()

    def test_stale_source_skips_before_reading_artifacts_or_writing(self):
        api = FakeGitHub(['9' * 40])
        with patch.object(archive, 'prepare_archive', side_effect=AssertionError('must not read')) as prepare:
            self.assertIsNone(archive.publish(self.root, self.event, self.env, api))
        prepare.assert_not_called()
        self.assertEqual([], api.writes())

    def test_wrong_merge_run_jar_and_checksum_are_rejected_before_writes(self):
        path = self.root / 'dist/release-evidence.json'
        for key, bad in (('commit', SOURCE), ('run', 'https://github.com/other/run/9'),
                         ('sha256', '0' * 64), ('file', '../outside.jar')):
            with self.subTest(key=key):
                report = dict(self.report, **{key: bad})
                path.write_text(json.dumps(report))
                api = FakeGitHub()
                with self.assertRaises(ValueError):
                    archive.publish(self.root, self.event, self.env, api)
                self.assertEqual([], api.writes())
        path.write_bytes(self.report_bytes)
        (self.root / 'dist/VelowClient-2.0.jar').write_bytes(b'changed-jar')
        with self.assertRaisesRegex(ValueError, 'disagree'):
            archive.prepare_archive(self.root, self.info())

    def test_missing_wrong_size_or_corrupt_png_prevents_all_mutations(self):
        path = self.root / 'evidence/game-26.3/modules.png'
        for data, error in ((None, FileNotFoundError), (self.small, ValueError), (b'not-a-png', ValueError)):
            with self.subTest(kind=str(error)):
                if data is None:
                    path.unlink()
                else:
                    path.write_bytes(data)
                api = FakeGitHub()
                with self.assertRaises(error):
                    archive.publish(self.root, self.event, self.env, api)
                self.assertEqual([], api.writes())
                path.write_bytes(self.fullhd)

    def test_game_checksum_and_complete_engine_matrix_must_match(self):
        path = self.root / 'evidence/game-1.21.11/jar.sha256'
        path.write_bytes(b'different jar\n')
        with self.assertRaisesRegex(ValueError, 'different JAR'):
            archive.prepare_archive(self.root, self.info())
        path.write_bytes(self.checksum)
        self.report['engines'].pop()
        (self.root / 'dist/release-evidence.json').write_text(json.dumps(self.report))
        with self.assertRaisesRegex(ValueError, 'five-engine'):
            archive.prepare_archive(self.root, self.info())

    def test_original_bytes_and_code_provenance_are_preserved(self):
        files, verified = archive.prepare_archive(self.root, self.info())
        self.assertEqual(86 + 6, len(files))
        for mc in archive.VERSIONS:
            for name, dimensions in archive.PICTURES.items():
                original = self.fullhd if dimensions == (1920, 1080) else self.hd
                self.assertEqual(original, files[f'{archive.ARCHIVE}/{mc}-{name}.png'])
        self.assertEqual(self.report_bytes, files[f'{archive.ARCHIVE}/release-evidence.json'])
        self.assertEqual(self.checksum, files[f'{archive.ARCHIVE}/jar.sha256'])
        self.assertEqual(SOURCE, verified['source_head'])
        self.assertEqual(MERGE, verified['tested_merge'])
        self.assertEqual(456, verified['candidate_artifact_id'])
        self.assertFalse(verified['visual_reviewed'])
        self.assertFalse(verified['release_ready'])
        self.assertTrue(verified['code_gate_passed'])
        self.assertEqual(86, len(verified['images']))
        for image in verified['images']:
            original = (self.root / 'evidence' / image['source_artifact'] / image['source_path']).read_bytes()
            self.assertEqual(original, files[image['archive_path']])
            self.assertEqual(hashlib.sha256(original).hexdigest(), image['sha256'])
            self.assertEqual((image['width'], image['height']), archive.png_size(original))
        text = files[f'{archive.ARCHIVE}/README.md'].decode()
        self.assertIn('Keep the previous evidence.', text)
        self.assertIn('Belum dinilai secara visual', text)
        self.assertEqual(text, archive.gallery(text, verified))

    def test_complete_representative_interface_uses_real_capture_names(self):
        expected = {
            'home',
            'cosmetics',
            'mods',
            'fps-boost',
            'adaptive-fps',
            'velow-ui',
            'hud-editor',
            'hud-100',
            'hud-75',
            'hud-50',
            'coordinates-settings',
            'keys-settings',
            'zoom-settings',
            'crosshair-settings',
            'search',
            'reset',
            'ui-gui-1',
            'ui-gui-3',
            'players',
            'theme-slate',
            'theme-mist',
            'theme-ocean',
            'theme-iris',
            'theme-rose',
            'theme-sage',
            'theme-clay',
            'theme-graphite',
            'hud-layout',
            'hud',
            'monitor-ready',
            'players-compact',
            'badges',
            'both-left',
            'nametag-left',
            'tab-left',
            'crosshair-background',
            'crosshair-vanilla',
            'crosshair-cross',
            'crosshair-dot',
            'crosshair-circle',
            'crosshair-square',
            'crosshair-color',
            'crosshair-restored',
            'crosshair-third',
            'crosshair-hidden',
            'crosshair-menu',
            'pair/host',
            'pair/guest/guest',
        }
        wardrobe = {
            f'cosmetics-{category}-{resolution}-gui{scale}'
            for category in ('capes', 'heads', 'backs', 'wings')
            for resolution in (720, 1080) for scale in (1, 3)
        } | {'cosmetics-equipped-1080-gui3', 'cosmetics-save-failed'}
        self.assertEqual(18, len(wardrobe))
        self.assertEqual(wardrobe, set(archive.WARDROBE_PICTURES))
        expected |= wardrobe
        self.assertEqual('1.21.4', archive.REPRESENTATIVE)
        self.assertEqual(expected, set(archive.EXTRA_PICTURES))
        files, verified = archive.prepare_archive(self.root, self.info())
        readme = files[f'{archive.ARCHIVE}/README.md'].decode()
        for name in expected:
            target = f'{archive.REPRESENTATIVE}-{name.replace("/", "-")}.png'
            self.assertIn(f'({target})', readme)
            image = next(row for row in verified['images']
                         if row['minecraft'] == archive.REPRESENTATIVE
                         and row['source_path'] == name + '.png')
            self.assertEqual(f'{archive.ARCHIVE}/{target}', image['archive_path'])
        checkpoint = files['PROGRESS.md'].decode()
        self.assertIn(f'{len(verified["images"])} PNG asli', checkpoint)
        self.assertNotIn('20 PNG asli', checkpoint)

    def test_every_representative_capture_is_required_before_any_mutation(self):
        game = self.root / 'evidence' / f'game-{archive.REPRESENTATIVE}'
        for name in archive.EXTRA_PICTURES:
            with self.subTest(name=name):
                path = game / f'{name}.png'
                original = path.read_bytes()
                path.unlink()
                api = FakeGitHub()
                with self.assertRaises(FileNotFoundError):
                    archive.publish(self.root, self.event, self.env, api)
                self.assertEqual([], api.writes())
                path.write_bytes(original)
        path = game / 'home.png'
        for invalid in (self.small, b'not-a-png'):
            with self.subTest(invalid_size_or_header=len(invalid)):
                path.write_bytes(invalid)
                api = FakeGitHub()
                with self.assertRaises(ValueError):
                    archive.publish(self.root, self.event, self.env, api)
                self.assertEqual([], api.writes())

    def test_wardrobe_thumbnails_link_originals_and_state_menu_evidence_limits(self):
        files, verified = archive.prepare_archive(self.root, self.info())
        readme = files[f'{archive.ARCHIVE}/README.md'].decode()
        self.assertIn('Lemari kosmetik lokal / Local wardrobe', readme)
        self.assertIn('Wardrobe menu previews do not establish actual player-model rendering or peer visibility.', readme)
        self.assertIn('Wardrobe captures are menu previews', verified['scope'])
        self.assertFalse(verified['visual_reviewed'])
        self.assertFalse(verified['release_ready'])
        self.assertEqual(18, readme.count('<img src="'))
        for name, dimensions in archive.WARDROBE_PICTURES.items():
            target = f'{archive.REPRESENTATIVE}-{name}.png'
            self.assertIn(f'href="{target}"', readme)
            self.assertIn(f'src="{target}"', readme)
            self.assertEqual(self.images[dimensions], files[f'{archive.ARCHIVE}/{target}'])
            image = next(row for row in verified['images']
                         if row['minecraft'] == archive.REPRESENTATIVE and row['source_path'] == name + '.png')
            self.assertEqual('game-1.21.4', image['source_artifact'])
            self.assertEqual(dimensions, (image['width'], image['height']))
        for previous in ('home', 'cosmetics', 'hud-editor', 'hud-layout', 'boost-optimizer', 'modules'):
            self.assertIn(f'](1.21.4-{previous}.png)', readme)

    def test_every_wardrobe_png_must_have_its_original_framebuffer_size_before_writes(self):
        game = self.root / 'evidence' / f'game-{archive.REPRESENTATIVE}'
        for name, dimensions in archive.WARDROBE_PICTURES.items():
            with self.subTest(name=name):
                path = game / f'{name}.png'
                original = path.read_bytes()
                path.write_bytes(self.hd if dimensions == (1920, 1080) else self.fullhd)
                api = FakeGitHub()
                try:
                    with self.assertRaisesRegex(ValueError, 'expected original'):
                        archive.publish(self.root, self.event, self.env, api)
                    self.assertEqual([], api.writes())
                finally:
                    path.write_bytes(original)

    def test_publication_uses_tested_parent_only_and_nonforced_development_ref(self):
        api = FakeGitHub()
        result = archive.publish(self.root, self.event, self.env, api)
        self.assertIsInstance(result, str)
        blobs = [data for method, path, data in api.writes() if path == 'git/blobs']
        self.assertEqual(86 + 6, len(blobs))
        raw = [base64.b64decode(blob['content']) for blob in blobs]
        self.assertIn(self.fullhd, raw)
        self.assertIn(self.report_bytes, raw)
        commit = next(data for method, path, data in api.writes() if path == 'git/commits')
        self.assertEqual([SOURCE], commit['parents'])
        tree = next(data for method, path, data in api.writes() if path == 'git/trees')
        self.assertEqual('3' * 40, tree['base_tree'])
        self.assertTrue(all(entry['path'].startswith(archive.ARCHIVE + '/')
                            or entry['path'] in ('PROGRESS.md', 'docs/2.0/SESSION-HANDOFF.md')
                            for entry in tree['tree']))
        refs = [(path, data) for method, path, data in api.writes() if method == 'PATCH']
        self.assertEqual([('git/refs/heads/' + archive.BRANCH, {'sha': result, 'force': False})], refs)

    def test_branch_moving_during_upload_prevents_ref_update(self):
        api = FakeGitHub([SOURCE, SOURCE, '9' * 40])
        self.assertIsNone(archive.publish(self.root, self.event, self.env, api))
        self.assertEqual([], [call for call in api.calls if call[0] == 'PATCH'])

    def test_gallery_marker_damage_cannot_overwrite_historical_text(self):
        _, verified = archive.prepare_archive(self.root, self.info())
        with self.assertRaisesRegex(ValueError, 'markers'):
            archive.gallery('keep\n' + archive.START, verified)


if __name__ == '__main__':
    unittest.main()

