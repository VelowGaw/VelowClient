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
from test_cosmetic_evidence import write_fixture as write_cosmetic_fixture
from test_cosmetic_animation_cost import write_fixture as write_cosmetic_cost_fixture
from test_cosmetic_volume_evidence import write_fixture as write_cosmetic_volume_fixture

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
            write_cosmetic_cost_fixture(game, mc, digest)
            engine = next(row for row in self.report['engines'] if row['minecraft'] == mc)
            engine['cosmetic_animation_policy_cost'] = archive.cosmetic_cost_measurement(game, mc, digest)
            selected = archive.PICTURES | (archive.EXTRA_PICTURES if mc == archive.REPRESENTATIVE else {})
            for name, dimensions in selected.items():
                image = game / f'{name}.png'
                image.parent.mkdir(parents=True, exist_ok=True)
                image.write_bytes(self.images[dimensions])
        self.report_bytes = (json.dumps(self.report, indent=3) + '\n\n').encode()
        (dist / 'release-evidence.json').write_bytes(self.report_bytes)
        self.render_game = self.root / 'evidence' / f'game-{archive.REPRESENTATIVE}'
        self.render_report = write_cosmetic_fixture(self.render_game, archive.REPRESENTATIVE, digest)
        self.render_bytes = (json.dumps(self.render_report, indent=3) + '\n\n').encode()
        (self.render_game / 'cosmetics-render-check.json').write_bytes(self.render_bytes)
        self.volume_report = write_cosmetic_volume_fixture(self.render_game, archive.REPRESENTATIVE, digest)
        self.volume_bytes = (json.dumps(self.volume_report, indent=3) + '\n\n').encode()
        (self.render_game / 'cosmetics-volume-check.json').write_bytes(self.volume_bytes)
        engine = next(row for row in self.report['engines'] if row['minecraft'] == archive.REPRESENTATIVE)
        engine['cosmetic_volume'] = archive.cosmetic_volume_measurement(self.render_game, archive.REPRESENTATIVE, digest)
        self.report_bytes = (json.dumps(self.report, indent=3) + '\n\n').encode()
        (dist / 'release-evidence.json').write_bytes(self.report_bytes)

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
        self.assertEqual(141 + len(archive.ANIMATION_PICTURES) + 7 + len(archive.VERSIONS) + 76, len(files))
        for mc in archive.VERSIONS:
            for name, dimensions in archive.PICTURES.items():
                original = self.fullhd if dimensions == (1920, 1080) else self.hd
                self.assertEqual(original, files[f'{archive.ARCHIVE}/{mc}-{name}.png'])
        self.assertEqual(self.report_bytes, files[f'{archive.ARCHIVE}/release-evidence.json'])
        self.assertEqual(self.checksum, files[f'{archive.ARCHIVE}/jar.sha256'])
        target = f'{archive.ARCHIVE}/{archive.REPRESENTATIVE}-cosmetics-render-check.json'
        self.assertEqual(self.render_bytes, files[target])
        render = verified['cosmetic_render']
        self.assertEqual(target, render['archive_path'])
        self.assertEqual('game-1.21.4', render['source_artifact'])
        self.assertEqual('cosmetics-render-check.json', render['source_path'])
        self.assertEqual(hashlib.sha256(self.render_bytes).hexdigest(), render['sha256'])
        self.assertEqual(len(self.render_bytes), render['bytes'])
        self.assertEqual(verified['jar_sha256'], render['source_jar_sha256'])
        self.assertEqual(21, render['java'])
        self.assertEqual(32, render['summary']['catalog_items'])
        self.assertEqual(55, render['summary']['frames'])
        self.assertEqual(12, render['summary']['animation_items'])
        self.assertEqual(76, render['summary']['animation_frames'])
        self.assertTrue(render['summary']['temporal_snapshots_only'])
        self.assertTrue(render['summary']['reduced_motion_stable'])
        self.assertTrue(render['summary']['local_player_only'])
        self.assertEqual(SOURCE, verified['source_head'])
        self.assertEqual(MERGE, verified['tested_merge'])
        self.assertEqual(456, verified['candidate_artifact_id'])
        self.assertFalse(verified['visual_reviewed'])
        self.assertFalse(verified['release_ready'])
        self.assertTrue(verified['code_gate_passed'])
        self.assertEqual(141 + len(archive.ANIMATION_PICTURES) + len(archive.VOLUME_PICTURES), len(verified['images']))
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
        self.assertIn('Wardrobe captures show a detached 3D mannequin, not an in-world player or peer visibility.', readme)
        self.assertIn('Wardrobe captures are detached 3D menu previews', verified['scope'])
        self.assertFalse(verified['visual_reviewed'])
        self.assertFalse(verified['release_ready'])
        self.assertEqual(18 + 32 + 66, readme.count('<img src="'))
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

    def test_real_cosmetic_validator_receives_the_exact_engine_and_candidate_jar(self):
        with patch.object(archive, 'cosmetic_measurement', wraps=archive.cosmetic_measurement) as measure:
            files, verified = archive.prepare_archive(self.root, self.info())
        measure.assert_called_once_with(self.render_game, archive.REPRESENTATIVE, self.report['sha256'])
        self.assertEqual(55, len(archive.RENDER_PICTURES))
        self.assertTrue(set(archive.RENDER_PICTURES).isdisjoint(archive.EXTRA_PICTURES))
        self.assertEqual(55, sum(row['source_path'].startswith('cosmetic-render-')
                                 for row in verified['images']))
        self.assertEqual(148 + len(archive.ANIMATION_PICTURES) + len(archive.VERSIONS) + 76, len(files))

    def test_complete_named_gallery_uses_each_real_player_png_at_its_captured_angle(self):
        files, verified = archive.prepare_archive(self.root, self.info())
        readme = files[f'{archive.ARCHIVE}/README.md'].decode()
        section = '\n'.join(archive.render_gallery(verified))
        self.assertIn(section, readme)
        self.assertEqual(32, section.count('<img src="'))
        self.assertEqual(23, section.count('[1920×1080 PNG]('))
        for item, slot in archive.RENDER_CATALOG:
            with self.subTest(item=item):
                label = archive.RENDER_LABELS.get(item, item.replace('_', ' ').title())
                view = 'FRONT' if slot == 'HEAD' else 'BACK'
                target = f'{archive.REPRESENTATIVE}-cosmetic-render-item-{item}.png'
                self.assertIn(f'| {label} | {slot} | {view} |', section)
                self.assertIn(f'href="{target}"', section)
                self.assertEqual(1, section.count(f'src="{target}"'))
                self.assertIn(f'{label}: actual local player, {view}, 1920×1080', section)
                original = (self.render_game / f'cosmetic-render-item-{item}.png').read_bytes()
                self.assertEqual(original, files[f'{archive.ARCHIVE}/{target}'])
        for scenario, picture in zip(archive.RENDER_SCENARIOS, archive.RENDER_FRAMES):
            if not scenario['name'].startswith('item-'):
                self.assertIn(f']({archive.REPRESENTATIVE}-{picture}.png)', section)
        self.assertIn('Crystal Crest', section)
        self.assertIn('Crystal Wings', section)
        for limit in ('local-player CI software rendering only', 'Single-timestamp PNGs do not', 'establish animation quality',
                      'cross-version cosmetic synchronization', 'device FPS gain', 'manual visual review remains pending'):
            self.assertIn(limit, section)
        self.assertIn('cosmetics-render-check.json)', section)
        self.assertIn(hashlib.sha256(self.render_bytes).hexdigest(), section)
        self.assertFalse(verified['release_ready'])
        self.assertFalse(verified['visual_reviewed'])

    def test_every_render_png_is_required_before_any_github_mutation(self):
        for name in archive.RENDER_PICTURES:
            with self.subTest(name=name):
                path = self.render_game / f'{name}.png'
                original = path.read_bytes()
                path.unlink()
                api = FakeGitHub()
                try:
                    with self.assertRaisesRegex(ValueError, 'missing original screenshot'):
                        archive.publish(self.root, self.event, self.env, api)
                    self.assertEqual([], api.writes())
                finally:
                    path.write_bytes(original)

    def test_invalid_render_json_engine_java_jar_and_pixels_prevent_all_github_writes(self):
        path = self.render_game / 'cosmetics-render-check.json'
        for field, value in (('engine', '26.3'), ('java', 25), ('sourceJarSha256', '0'*64),
                             ('catalogCount', 31), ('passed', 1), ('measurement', 'hardware FPS'),
                             ('peerCosmetics', 'peer visibility confirmed')):
            with self.subTest(field=field):
                report = copy.deepcopy(self.render_report)
                report[field] = value
                path.write_text(json.dumps(report))
                api = FakeGitHub()
                with self.assertRaisesRegex(ValueError, 'cosmetic render evidence'):
                    archive.publish(self.root, self.event, self.env, api)
                self.assertEqual([], api.writes())
        for change in ('missing', 'duplicate-json-key', 'nonfinite-json', 'hash', 'dimensions', 'pixel-count', 'hidden-item'):
            with self.subTest(change=change):
                report = copy.deepcopy(self.render_report)
                row = next(row for row in report['frames'] if row['name'] == 'item-crown')
                image = self.render_game / row['file']
                original = image.read_bytes()
                text = self.render_bytes.decode()
                if change == 'missing':
                    path.unlink()
                elif change == 'duplicate-json-key':
                    path.write_text(text.replace('"schema": 1', '"schema": 1, "schema": 1'))
                elif change == 'nonfinite-json':
                    path.write_text(text.replace('"schema": 1', '"schema": NaN'))
                else:
                    if change == 'hash':
                        image.write_bytes(original+b'changed')
                    elif change == 'dimensions':
                        image.write_bytes(self.hd)
                        row['sha256'] = hashlib.sha256(self.hd).hexdigest()
                    elif change == 'pixel-count':
                        row['changedPixels'] += 1
                    else:
                        baseline = self.render_game / 'cosmetic-render-vanilla-front.png'
                        image.write_bytes(baseline.read_bytes())
                        row['sha256'] = hashlib.sha256(image.read_bytes()).hexdigest()
                        row['changedPixels'] = 0
                    path.write_text(json.dumps(report))
                api = FakeGitHub()
                try:
                    with self.assertRaises(ValueError):
                        archive.publish(self.root, self.event, self.env, api)
                    self.assertEqual([], api.writes())
                finally:
                    image.write_bytes(original)
                    path.write_bytes(self.render_bytes)

    def test_report_or_frame_changing_after_measurement_cannot_be_archived(self):
        actual_measurement = archive.cosmetic_measurement
        report_path = self.render_game / 'cosmetics-render-check.json'
        image_path = self.render_game / 'cosmetic-render-item-crown.png'
        original_image = image_path.read_bytes()
        animation_path = self.render_game / 'cosmetic-animation-item-halo-full-1.png'
        original_animation = animation_path.read_bytes()
        for change in ('report', 'frame', 'animation'):
            def mutate_after_validation(*args):
                result = actual_measurement(*args)
                if change == 'report':
                    report_path.write_bytes(self.render_bytes+b' ')
                elif change == 'frame':
                    image_path.write_bytes(original_image+b'changed')
                else:
                    animation_path.write_bytes(original_animation+b'changed')
                return result
            api = FakeGitHub()
            try:
                with self.subTest(change=change), patch.object(archive, 'cosmetic_measurement', side_effect=mutate_after_validation):
                    with self.assertRaisesRegex(ValueError, 'changed'):
                        archive.publish(self.root, self.event, self.env, api)
                    self.assertEqual([], api.writes())
            finally:
                report_path.write_bytes(self.render_bytes)
                image_path.write_bytes(original_image)
                animation_path.write_bytes(original_animation)

    def test_all_original_temporal_frames_are_archived_linked_and_limited_to_their_measurement_scope(self):
        files, verified = archive.prepare_archive(self.root, self.info())
        self.assertEqual(76, len(archive.ANIMATION_PICTURES))
        self.assertTrue(set(archive.ANIMATION_PICTURES).isdisjoint(archive.RENDER_PICTURES))
        self.assertTrue(set(archive.ANIMATION_PICTURES).isdisjoint(archive.EXTRA_PICTURES))
        section = '\n'.join(archive.animation_gallery(verified))
        readme = files[f'{archive.ARCHIVE}/README.md'].decode()
        self.assertIn(section, readme)
        self.assertEqual(24, section.count('| [0s]('))
        for name in archive.ANIMATION_PICTURES:
            with self.subTest(name=name):
                target = f'{archive.REPRESENTATIVE}-{name}.png'
                self.assertIn(f']({target})', section)
                original = (self.render_game / f'{name}.png').read_bytes()
                self.assertEqual(original, files[f'{archive.ARCHIVE}/{target}'])
                image = next(row for row in verified['images'] if row['source_path'] == name+'.png')
                self.assertEqual(hashlib.sha256(original).hexdigest(), image['sha256'])
                self.assertEqual((1920, 1080), (image['width'], image['height']))
        for limit in ('Discrete phase snapshots do not establish continuous smoothness',
                      'animation overhead', 'physical-device performance', 'Manual visual review remains pending'):
            self.assertIn(limit, section)
        self.assertNotIn('wing animation remains unfinished', readme)
        self.assertNotIn('Wings have a static pose', verified['scope'])
        self.assertFalse(verified['release_ready'])

    def test_every_temporal_png_is_required_before_any_github_mutation(self):
        for name in archive.ANIMATION_PICTURES:
            with self.subTest(name=name):
                path = self.render_game / f'{name}.png'
                original = path.read_bytes()
                path.unlink()
                api = FakeGitHub()
                try:
                    with self.assertRaisesRegex(ValueError, 'missing original temporal screenshot'):
                        archive.publish(self.root, self.event, self.env, api)
                    self.assertEqual([], api.writes())
                finally:
                    path.write_bytes(original)

    def test_wrong_temporal_provenance_or_scope_prevents_all_github_writes(self):
        path = self.render_game / 'cosmetics-render-check.json'
        for field, value in (('sourceJarSha256', '0'*64), ('measurement', '60 FPS everywhere'),
                             ('phaseSeconds', [0, .6, 1.65, 2.5]), ('passed', 1)):
            with self.subTest(field=field):
                report = copy.deepcopy(self.render_report)
                report['animations'][field] = value
                path.write_text(json.dumps(report))
                api = FakeGitHub()
                try:
                    with self.assertRaisesRegex(ValueError, 'cosmetic render evidence'):
                        archive.publish(self.root, self.event, self.env, api)
                    self.assertEqual([], api.writes())
                finally:
                    path.write_bytes(self.render_bytes)

    def test_publication_uses_tested_parent_only_and_nonforced_development_ref(self):
        api = FakeGitHub()
        result = archive.publish(self.root, self.event, self.env, api)
        self.assertIsInstance(result, str)
        blobs = [data for method, path, data in api.writes() if path == 'git/blobs']
        self.assertEqual(141 + len(archive.ANIMATION_PICTURES) + 7 + len(archive.VERSIONS) + 76, len(blobs))
        raw = [base64.b64decode(blob['content']) for blob in blobs]
        self.assertIn(self.fullhd, raw)
        self.assertIn(self.report_bytes, raw)
        self.assertIn(self.render_bytes, raw)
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


    def test_all_five_policy_cost_reports_are_preserved_with_hashes_and_candidate_provenance(self):
        files, verified = archive.prepare_archive(self.root, self.info())
        costs = verified['cosmetic_animation_policy_cost']
        self.assertEqual(list(archive.VERSIONS), [entry['minecraft'] for entry in costs])
        for entry in costs:
            mc = entry['minecraft']
            original = (self.root / 'evidence' / f'game-{mc}' / 'cosmetics-animation-cost.json').read_bytes()
            self.assertEqual(original, files[entry['archive_path']])
            self.assertEqual(hashlib.sha256(original).hexdigest(), entry['sha256'])
            self.assertEqual(len(original), entry['bytes'])
            self.assertEqual(self.report['sha256'], entry['source_jar_sha256'])
            self.assertEqual(f'game-{mc}', entry['source_artifact'])
            self.assertEqual('cosmetics-animation-cost.json', entry['source_path'])
            self.assertEqual(400, entry['summary']['full']['elapsed_ns']['p95'])
        section = '\n'.join(archive.policy_cost_gallery(verified))
        readme = files[f'{archive.ARCHIVE}/README.md'].decode()
        self.assertIn(section, readme)
        for entry in costs:
            self.assertIn(f']({Path(entry["archive_path"]).name})', section)
        self.assertIn('Baseline and disabled intentionally use identical loop/checksum paths', section)
        self.assertIn('not per rendered frame, paired overhead or FPS', section)
        self.assertIn('Excludes geometry transforms, draw submission, GPU time, FPS and physical-device performance', section)
        self.assertIn('raw ABBA/BAAB', verified['scope'])
        self.assertFalse(verified['release_ready'])

    def test_every_raw_policy_cost_file_is_required_and_revalidated_before_github_writes(self):
        for mc in archive.VERSIONS:
            path = self.root / 'evidence' / f'game-{mc}' / 'cosmetics-animation-cost.json'
            original = path.read_bytes()
            for invalid in (None, b'not-json'):
                api = FakeGitHub()
                try:
                    if invalid is None:
                        path.unlink()
                    else:
                        path.write_bytes(invalid)
                    with self.subTest(mc=mc, invalid=invalid), self.assertRaises(ValueError):
                        archive.publish(self.root, self.event, self.env, api)
                    self.assertEqual([], api.writes())
                finally:
                    path.write_bytes(original)
            data = json.loads(original)
            data['sourceJarSha256'] = '0' * 64
            path.write_text(json.dumps(data))
            api = FakeGitHub()
            try:
                with self.assertRaisesRegex(ValueError, 'cosmetic animation cost'):
                    archive.publish(self.root, self.event, self.env, api)
                self.assertEqual([], api.writes())
            finally:
                path.write_bytes(original)

    def test_policy_cost_mutation_after_validation_and_candidate_disagreement_prevent_writes(self):
        actual = archive.cosmetic_cost_measurement
        game = self.root / 'evidence' / 'game-1.21.4'
        path = game / 'cosmetics-animation-cost.json'
        original = path.read_bytes()
        def mutate(*args):
            value = actual(*args)
            if args[1] == '1.21.4':
                path.write_bytes(original+b' ')
            return value
        api = FakeGitHub()
        try:
            with patch.object(archive, 'cosmetic_cost_measurement', side_effect=mutate):
                with self.assertRaisesRegex(ValueError, 'changed during validation'):
                    archive.publish(self.root, self.event, self.env, api)
            self.assertEqual([], api.writes())
        finally:
            path.write_bytes(original)
        data = json.loads(original)
        data['samples'][0]['elapsed_ns'] += 1
        path.write_text(json.dumps(data))
        api = FakeGitHub()
        with self.assertRaisesRegex(ValueError, 'differs from candidate evidence'):
            archive.publish(self.root, self.event, self.env, api)
        self.assertEqual([], api.writes())

    def test_policy_cost_gallery_reports_unavailable_counters_without_false_zeroes(self):
        for mc in archive.VERSIONS:
            game = self.root / 'evidence' / f'game-{mc}'
            path = game / 'cosmetics-animation-cost.json'
            raw = json.loads(path.read_text())
            raw['capabilities'] = dict(threadCpuTime=False, threadAllocatedBytes=False)
            for row in raw['samples']:
                row['cpu_ns'] = row['allocated_bytes'] = None
            path.write_text(json.dumps(raw))
            engine = next(row for row in self.report['engines'] if row['minecraft'] == mc)
            engine['cosmetic_animation_policy_cost'] = archive.cosmetic_cost_measurement(game, mc, self.report['sha256'])
        (self.root / 'dist/release-evidence.json').write_text(json.dumps(self.report))
        files, verified = archive.prepare_archive(self.root, self.info())
        section = '\n'.join(archive.policy_cost_gallery(verified))
        self.assertEqual(40, section.count('| unavailable'))
        self.assertIn(section, files[f'{archive.ARCHIVE}/README.md'].decode())


    def test_all_three_angles_are_archived_unchanged_with_volume_json_and_honest_gallery(self):
        files, verified = archive.prepare_archive(self.root, self.info())
        self.assertEqual(75, len(archive.VOLUME_PICTURES))
        self.assertTrue(set(archive.VOLUME_PICTURES).isdisjoint(archive.RENDER_PICTURES))
        volume = verified['cosmetic_volume']
        self.assertEqual(75, volume['summary']['frames'])
        self.assertEqual(22, volume['summary']['side_items_visible'])
        self.assertEqual(self.volume_bytes, files[volume['archive_path']])
        self.assertEqual(hashlib.sha256(self.volume_bytes).hexdigest(), volume['sha256'])
        self.assertEqual(verified['jar_sha256'], volume['source_jar_sha256'])
        section = '\n'.join(archive.volume_gallery(verified))
        readme = files[f'{archive.ARCHIVE}/README.md'].decode()
        self.assertIn(section, readme)
        self.assertEqual(66, section.count('<img src="'))
        for name in archive.VOLUME_PICTURES:
            original = (self.render_game / (name+'.png')).read_bytes()
            target = f'{archive.REPRESENTATIVE}-{name}.png'
            self.assertIn(target, section)
            self.assertEqual(original, files[f'{archive.ARCHIVE}/{target}'])
            image = next(row for row in verified['images'] if row['source_path'] == name+'.png')
            self.assertEqual(hashlib.sha256(original).hexdigest(), image['sha256'])
            self.assertEqual((1920, 1080), (image['width'], image['height']))
        for limit in ('Manual review of volume, shape quality, proportions and texture detail remains pending',
                      'Visible side pixels alone do not prove mesh topology or visual quality',
                      'occluded', 'physical-device performance', 'blackscreen fix'):
            self.assertIn(limit, section)
        self.assertFalse(verified['visual_reviewed'])
        self.assertFalse(verified['release_ready'])

    def test_every_volume_original_png_and_report_is_required_before_any_github_mutation(self):
        for name in archive.VOLUME_PICTURES:
            path = self.render_game / (name+'.png')
            original = path.read_bytes()
            path.unlink()
            api = FakeGitHub()
            try:
                with self.subTest(name=name), self.assertRaisesRegex(ValueError, 'missing original volume screenshot'):
                    archive.publish(self.root, self.event, self.env, api)
                self.assertEqual([], api.writes())
            finally:
                path.write_bytes(original)
        path = self.render_game / 'cosmetics-volume-check.json'
        path.unlink()
        api = FakeGitHub()
        try:
            with self.assertRaisesRegex(ValueError, 'missing cosmetic volume report'):
                archive.publish(self.root, self.event, self.env, api)
            self.assertEqual([], api.writes())
        finally:
            path.write_bytes(self.volume_bytes)

    def test_volume_png_report_mutation_and_candidate_disagreement_prevent_publication(self):
        actual = archive.cosmetic_volume_measurement
        report_path = self.render_game / 'cosmetics-volume-check.json'
        image_path = self.render_game / 'cosmetic-volume-side-item-crown.png'
        original = image_path.read_bytes()
        for change in ('report', 'image'):
            def mutate(*args):
                result = actual(*args)
                if change == 'report':
                    report_path.write_bytes(self.volume_bytes+b' ')
                else:
                    image_path.write_bytes(original+b'changed')
                return result
            api = FakeGitHub()
            try:
                with self.subTest(change=change), patch.object(archive, 'cosmetic_volume_measurement', side_effect=mutate):
                    with self.assertRaisesRegex(ValueError, 'changed'):
                        archive.publish(self.root, self.event, self.env, api)
                self.assertEqual([], api.writes())
            finally:
                report_path.write_bytes(self.volume_bytes)
                image_path.write_bytes(original)
        report = copy.deepcopy(self.report)
        representative = next(row for row in report['engines'] if row['minecraft'] == archive.REPRESENTATIVE)
        representative['cosmetic_volume']['summary']['frames'] = 74
        (self.root / 'dist/release-evidence.json').write_text(json.dumps(report))
        api = FakeGitHub()
        with self.assertRaisesRegex(ValueError, 'volume differs from candidate'):
            archive.publish(self.root, self.event, self.env, api)
        self.assertEqual([], api.writes())


if __name__ == '__main__':
    unittest.main()


