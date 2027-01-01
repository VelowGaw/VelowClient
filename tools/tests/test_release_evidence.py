import hashlib
import json
import os
from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from release_evidence import collect, CROSSHAIR_PICTURES, READABILITY_PICTURES, WARDROBE_PICTURES, WARDROBE_EVIDENCE, COSMETIC_EVIDENCE, COSMETIC_PICTURES, COSMETIC_ANIMATION_PICTURES
from universal import RELEASE_TARGETS
from menu_evidence import BASELINE_SHA256, BASELINE_VERSION, SETTINGS
import cosmetic_evidence
import cosmetic_volume_evidence
from test_cosmetic_volume_evidence import write_fixture as write_cosmetic_volume_fixture
from test_cosmetic_animation_cost import write_fixture as write_cosmetic_cost_fixture
from test_cosmetic_evidence import write_fixture as write_cosmetic_fixture, fixture_png


class ReleaseEvidenceTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        env = patch.dict(os.environ, GITHUB_SHA='fixture-commit', GITHUB_SERVER_URL='https://github.com',
                         GITHUB_REPOSITORY='owner/repo', GITHUB_RUN_ID='123')
        env.start()
        self.addCleanup(env.stop)
        (self.root / 'gradle.properties').write_text('mod_version=1.6\n')
        dist = self.root / 'dist'
        dist.mkdir()
        (dist / 'VelowClient-1.6.jar').write_bytes(b'fixture-jar')
        digest = hashlib.sha256(b'fixture-jar').hexdigest()
        checksum = digest + '  VelowClient-1.6.jar\n'
        self.cosmetic_result = {'raw': {'fixture': 'isolated validator boundary'},
                                'summary': {'catalog_items': 32, 'frames': 55, 'local_player_only': True}}
        validator = patch('release_evidence.cosmetic_measurement', return_value=self.cosmetic_result)
        self.cosmetic_validator = validator.start()
        self.addCleanup(validator.stop)
        self.volume_result = {'raw': {'fixture': 'isolated volume validator boundary'},
                              'summary': {'accessories': 22, 'frames': 75, 'side_items_visible': 22}}
        volume_validator = patch('release_evidence.cosmetic_volume_measurement', return_value=self.volume_result)
        self.volume_validator = volume_validator.start()
        self.addCleanup(volume_validator.stop)
        (dist / 'jar.sha256').write_text(checksum)
        for mc in RELEASE_TARGETS:
            game = self.game(mc)
            (game / 'pair/guest').mkdir(parents=True)
            (game / 'jar.sha256').write_text(checksum)
            write_cosmetic_cost_fixture(game, mc, digest)
            java = 25 if mc == '26.3' else 17 if mc == '1.20.1' else 21
            (game / 'velow-frames').mkdir()
            frame_export = dict(schema=1, minecraft=mc, java=java, width=720, height=480, fps_limit=260, vsync=False,
                                hud_hidden=False, hud=['FPS', 'COORDINATES', 'KEYSTROKES'],
                                options=dict(TARGET=240, GAME=0, PARTICLES=1, STACKS=1, DEBRIS=1, BLOCKS=1,
                                             GEAR=0, PROJECTILES=0, BURSTS=0, CARTS=0, CHUNKS=0),
                                elapsed_ns=60_000_000_000, frames=600, raw_ns=[100_000_000] * 600,
                                median_fps=10, p50_ms=100, p95_ms=100, p99_ms=100)
            (game / 'velow-frames/frames-test.json').write_text(json.dumps(frame_export))
            (game / 'world-check.txt').write_text(f'Java {java}\nEngine {mc}\nUI search, reset and tap access passed\nNative world, item coalescing and particles passed\n1.21.11 world, item coalescing, particles and relay badge opt-out passed\n2.0 home, module defaults, profile isolation, HUD editor and gameplay HUD passed\nAll opt-in HUD samplers and client daylight passed\nAmbient particle density and close/combat safeguards passed\nConfigurable zoom UI, raw keyboard, render FOV and smooth release passed\n')
            with (game / 'world-check.txt').open('a') as file:
                file.write(WARDROBE_EVIDENCE + '\n')
                file.write(COSMETIC_EVIDENCE + '\n')
                file.write('HUD settings, independent resize, Overworld conversion and graphical keys passed\n')
                file.write('Module, HUD, Preset, adaptive 240 FPS Boost, PvP exclusions and local cape restoration passed\n')
                file.write('Configurable crosshair UI, four rendered shapes, RGB and Vanilla restoration passed\n')
                if mc == '26.3':
                    file.write('Native debris UI, queue counts, close range and tick reset passed\n')
            (game / 'pair/host.txt').write_text('host saw VelowGuest in TAB and nametag without relay\n')
            (game / 'pair/guest/guest.txt').write_text('guest saw Player123 in TAB and nametag without relay\n')
            for role in ('pair/host', 'pair/guest/guest'):
                with (game / (role + '.txt')).open('a') as file:
                    file.write('Rendered two TAB badges and one remote nametag: 142 / 71 pixels\n')
                (game / (role + '.png')).write_bytes(b'\x89PNG\r\n\x1a\nfixture')
            for picture in ('velow-ui', 'optimizer', 'players', 'players-compact', 'badges', 'both-left', 'tab-left', 'nametag-left', 'search', 'reset', 'home', 'modules', 'hud-editor', 'hud', 'zoom-settings', *CROSSHAIR_PICTURES, *WARDROBE_PICTURES,
                            'hud-layout', 'hud-50', 'hud-75', 'hud-100', 'coordinates-settings', 'keys-settings', 'cosmetics', 'mods',
                            'fps-boost', 'adaptive-fps', 'boost-optimizer', 'monitor-ready', 'modules-720', 'boost-optimizer-720',
                            *(f'theme-{theme}' for theme in ('slate', 'ocean', 'sage', 'iris', 'clay', 'mist', 'rose', 'graphite'))):
                image = b'\x89PNG\r\n\x1a\nfixture'
                if picture in READABILITY_PICTURES:
                    width, height = READABILITY_PICTURES[picture]
                    image = b'\x89PNG\r\n\x1a\n' + (13).to_bytes(4, 'big') + b'IHDR' + width.to_bytes(4, 'big') + height.to_bytes(4, 'big')
                (game / f'{picture}.png').write_bytes(image)
            scenes = []
            legacy = mc not in ('1.21.11', '26.3')
            options = (('DROPS', 'CROWD', 'GEAR', 'MARKS', 'CHUNKS') if legacy else ()) + ('STACKS', 'STACKS_REPEAT', 'BOOST')
            for option in options:
                for enabled in (0, 1):
                    events = enabled * (92160 if option.startswith('STACKS') else 30600 if option == 'BOOST' else 100)
                    samples = [10_000_000] * 110 + [20_000_000] * 8 + [95_000_000] * 2
                    scenes.append(f'raw_ns {option}={enabled} {json.dumps(samples)}')
                    if not legacy or option in ('STACKS_REPEAT', 'BOOST'):
                        scenes.append(f'raw_bytes {option}={enabled} {json.dumps([1024] * 120)}')
                    scenes.append(f'{option}={enabled}; frames=120; events={events}; p50=10.000 ms; p95=20.000 ms')
            if legacy:
                scenes.extend(['32 FIFO probes drained in 8 frames', 'Terrain ready at eight successive chunk crossings'])
            (game / 'scene.txt').write_text('\n'.join(scenes))
            particles = {'schema': 1, 'release': '1.6', 'minecraft': mc, 'sha256': digest,
                         'warmup_per_phase': 16, 'samples_per_phase': 48, 'phases': ['off', 'on', 'on', 'off'],
                         'settings': {'particles_per_burst': 64, 'distance': 6, 'velocity': 0, 'detail': 1},
                         'allocated_bytes_supported': True}
            for group, accepted in (('off', 64), ('on', 1)):
                particles[group] = {'bursts': 96, 'accepted_per_burst': accepted,
                                    'elapsed_ns': [100_000] * 96, 'allocated_bytes': [1024] * 96}
            (game / 'particle-benchmark.json').write_text(json.dumps(particles))
            for label, version, sha256 in (('baseline', BASELINE_VERSION, BASELINE_SHA256), ('current', '1.6', digest)):
                stats = {'frames': 480, 'cpu_ms': {'p50': 1.0, 'p95': 2.0},
                         'frame_ms': {'p50': 10.0, 'p95': 20.0}, 'allocated_bytes': {'p50': 1024, 'p95': 2048}}
                menu = {'schema': 1, 'release': version, 'minecraft': mc, 'sha256': sha256, 'settings': SETTINGS,
                        'warmup_per_phase': 80, 'samples_per_phase': 240, 'cold_menu_cpu_ms': 10,
                        'allocated_bytes_supported': True, 'blank': stats, 'menu': stats}
                (game / f'menu-{label}.json').write_text(json.dumps(menu))
            tests = self.root / f'evidence/tests-{mc}/test-results/test'
            tests.mkdir(parents=True)
            (tests / 'TEST-fixture.xml').write_text('<testsuite tests="31" failures="0" errors="0" skipped="0"/>')

    def game(self, mc='1.21.4'):
        return self.root / f'evidence/game-{mc}'

    def test_collects_only_complete_verified_evidence(self):
        report = collect(self.root)
        self.assertEqual(list(RELEASE_TARGETS), [e['minecraft'] for e in report['engines']])
        self.assertEqual(155, sum(e['unit_tests'] for e in report['engines']))
        self.assertEqual('fixture-commit', report['commit'])
        self.assertEqual(report, json.loads(json.dumps(report)))
        for engine in report['engines']:
            self.assertEqual(95, engine['scenes']['STACKS=1']['p99_ms'])
            self.assertEqual(engine['minecraft'] not in ('1.21.11', '26.3'), engine['terrain_verified'])

    def test_cosmetic_render_marker_and_verified_exact_jar_measurement_are_required(self):
        digest = hashlib.sha256(b'fixture-jar').hexdigest()
        report = collect(self.root)
        self.assertEqual(55, len(COSMETIC_PICTURES))
        for engine in report['engines']:
            self.assertEqual(self.cosmetic_result, engine['cosmetic_render'])
            self.cosmetic_validator.assert_any_call(self.game(engine['minecraft']), engine['minecraft'], digest)
        world = self.game()/ 'world-check.txt'
        original = world.read_text()
        world.write_text(original.replace(COSMETIC_EVIDENCE+'\n', ''))
        with self.assertRaisesRegex(ValueError, 'actual player cosmetic render'):
            collect(self.root)
        world.write_text(original)
        with patch('release_evidence.cosmetic_measurement', side_effect=ValueError('missing actual cosmetic PNG')):
            with self.assertRaisesRegex(ValueError, 'actual cosmetic PNG'):
                collect(self.root)

    def test_real_cosmetic_validator_is_used_at_the_production_gate(self):
        digest = hashlib.sha256(b'fixture-jar').hexdigest()
        first = RELEASE_TARGETS[0]
        write_cosmetic_fixture(self.game(first), first, digest)
        mocked = self.cosmetic_result
        def validate(game, minecraft, sha256):
            if minecraft == first:
                return cosmetic_evidence.measurement(game, minecraft, sha256)
            return mocked
        with patch('release_evidence.cosmetic_measurement', side_effect=validate):
            result = collect(self.root)['engines'][0]['cosmetic_render']
            self.assertEqual(32, result['summary']['catalog_items'])
            path = self.game(first)/'cosmetic-render-item-crown.png'
            path.write_bytes(fixture_png())
            with self.assertRaisesRegex(ValueError, 'screenshot hash differs'):
                collect(self.root)

    def test_original_55_frames_cannot_replace_required_temporal_animation_evidence(self):
        self.assertEqual(55, len(COSMETIC_PICTURES))
        self.assertEqual(76, len(COSMETIC_ANIMATION_PICTURES))
        digest = hashlib.sha256(b'fixture-jar').hexdigest()
        first = RELEASE_TARGETS[0]
        write_cosmetic_fixture(self.game(first), first, digest)
        def validate(game, minecraft, sha256):
            return cosmetic_evidence.measurement(game, minecraft, sha256) if minecraft == first else self.cosmetic_result
        with patch('release_evidence.cosmetic_measurement', side_effect=validate):
            result = collect(self.root)['engines'][0]['cosmetic_render']['summary']
            self.assertEqual(12, result['animation_items'])
            self.assertEqual(76, result['animation_frames'])
            self.assertTrue(result['reduced_motion_stable'])
            (self.game(first)/(COSMETIC_ANIMATION_PICTURES[-1]+'.png')).unlink()
            with self.assertRaisesRegex(ValueError, 'missing original temporal screenshot'):
                collect(self.root)

    def test_raw_scene_evidence_must_match_timings_and_stack_model_counts(self):
        path = self.game() / 'scene.txt'
        original = path.read_text()
        for before, after in (('92160;', '92159;'), ('10.000 ms', '12.000 ms'), ('20000000', '0'),
                              ('10000000, ', ''), ('20000000', 'true'), ('raw_ns STACKS=1', 'raw_ns STACKS=0')):
            with self.subTest(after=after), self.assertRaises(ValueError):
                path.write_text(original.replace(before, after, 1))
                collect(self.root)

    def test_wardrobe_interactions_and_each_original_resolution_are_required(self):
        world = self.game() / 'world-check.txt'
        original = world.read_text()
        world.write_text(original.replace(WARDROBE_EVIDENCE + '\n', ''))
        with self.assertRaisesRegex(ValueError, 'wardrobe interaction'):
            collect(self.root)
        world.write_text(original)
        for picture in WARDROBE_PICTURES:
            path = self.game() / f'{picture}.png'
            original_image = path.read_bytes()
            path.write_bytes(original_image[:16] + (1).to_bytes(4, 'big') + original_image[20:])
            with self.subTest(picture=picture), self.assertRaisesRegex(ValueError, 'screenshot dimensions'):
                collect(self.root)
            path.write_bytes(original_image)

    def test_tampered_jar_is_rejected(self):
        (self.root / 'dist/VelowClient-1.6.jar').write_bytes(b'changed-after-testing')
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

    def test_two_peer_screenshots_and_rendered_badges_are_required(self):
        for role in ('pair/host', 'pair/guest/guest'):
            report = self.game() / (role + '.txt')
            clean = report.read_text()
            report.write_text(clean.replace('142 / 71', '142 / 0'))
            with self.assertRaisesRegex(ValueError, 'peer pixels'):
                collect(self.root)
            report.write_text(clean)
            path = report.with_suffix('.png')
            image = path.read_bytes()
            path.write_bytes(b'unavailable')
            with self.assertRaisesRegex(ValueError, 'screenshot'):
                collect(self.root)
            path.write_bytes(image)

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
        for marker in ('UI search, reset and tap access passed', 'Native world, item coalescing and particles passed',
                       'Native debris UI, queue counts, close range and tick reset passed'):
            with self.subTest(marker=marker):
                file.write_text(original.replace(marker, ''))
                with self.assertRaises(ValueError):
                    collect(self.root)

    def test_new_engines_require_stack_measurements_and_exact_count(self):
        for mc in ('1.21.11', '26.3'):
            file = self.game(mc) / 'scene.txt'
            original = file.read_text()
            file.unlink()
            with self.assertRaisesRegex(ValueError, 'missing production scene'):
                collect(self.root)
            file.write_text(original.replace('92160;', '92159;'))
            with self.assertRaisesRegex(ValueError, 'event count'):
                collect(self.root)
            file.write_text(original)

    def test_new_engines_require_both_peers_and_do_not_claim_terrain(self):
        native = collect(self.root)['engines'][-1]
        self.assertEqual(25, native['java'])
        self.assertEqual(2, native['peer_clients'])
        self.assertEqual({f'{k}={n}' for k in ('STACKS', 'STACKS_REPEAT', 'BOOST') for n in (0, 1)}, set(native['scenes']))
        self.assertFalse(native['terrain_verified'])
        self.assertEqual(46 + len(WARDROBE_PICTURES) + len(COSMETIC_PICTURES) + len(COSMETIC_ANIMATION_PICTURES) + 75, native['screenshots'])
        for mc in ('1.21.11','26.3'):
            for name in ('pair/host.txt','pair/guest/guest.txt'):
                path = self.game(mc) / name
                saved = path.read_text()
                path.unlink()
                with self.assertRaises(FileNotFoundError):
                    collect(self.root)
                path.write_text(saved)

    def test_both_menu_reports_are_required_for_every_engine(self):
        for mc in RELEASE_TARGETS:
            if mc == '1.21.11':
                continue
            for label in ('baseline', 'current'):
                with self.subTest(mc=mc, label=label):
                    file = self.game(mc) / f'menu-{label}.json'
                    original = file.read_text()
                    file.unlink()
                    with self.assertRaisesRegex(ValueError, 'menu benchmark'):
                        collect(self.root)
                    file.write_text(original)

    def test_late_engine_has_peers_without_an_invented_baseline(self):
        game = self.game('1.21.11')
        for label in ('baseline', 'current'):
            (game / f'menu-{label}.json').unlink()
        late = collect(self.root)['engines'][3]
        self.assertEqual(2, late['peer_clients'])
        self.assertIsNone(late['menu_benchmark'])
        self.assertEqual({f'{k}={n}' for k in ('STACKS', 'STACKS_REPEAT', 'BOOST') for n in (0, 1)}, set(late['scenes']))
        self.assertFalse(late['terrain_verified'])
        file = game / 'world-check.txt'
        file.write_text(file.read_text().replace('1.21.11 world, item coalescing, particles and relay badge opt-out passed', ''))
        with self.assertRaisesRegex(ValueError, '1.21.11 world'):
            collect(self.root)

    def test_readability_captures_require_both_original_resolutions(self):
        for mc in RELEASE_TARGETS:
            for picture in READABILITY_PICTURES:
                with self.subTest(mc=mc, picture=picture):
                    file = self.game(mc) / f'{picture}.png'
                    original = file.read_bytes()
                    file.write_bytes(original[:16] + (1).to_bytes(4, 'big') + original[20:])
                    with self.assertRaisesRegex(ValueError, 'screenshot dimensions'):
                        collect(self.root)
                    file.write_bytes(original)

    def test_new_ui_and_module_evidence_are_required_on_every_engine(self):
        for mc in RELEASE_TARGETS:
            for picture in ('home', 'modules', 'hud-editor', 'hud', 'hud-layout', 'coordinates-settings', 'keys-settings', 'cosmetics', 'mods',
                            'fps-boost', 'adaptive-fps', 'boost-optimizer', 'monitor-ready', 'modules-720', 'boost-optimizer-720', 'hud-50', 'hud-75', 'hud-100'):
                file = self.game(mc) / f'{picture}.png'
                original = file.read_bytes()
                file.write_bytes(b'not captured')
                with self.assertRaisesRegex(ValueError, 'screenshot'):
                    collect(self.root)
                file.write_bytes(original)
            file = self.game(mc) / 'world-check.txt'
            original = file.read_text()
            file.write_text(original.replace('2.0 home, module defaults, profile isolation, HUD editor and gameplay HUD passed', ''))
            with self.assertRaisesRegex(ValueError, '2.0 module'):
                collect(self.root)
            file.write_text(original)

    def test_boost_needs_exact_drop_counts_and_positive_raw_allocation_evidence(self):
        for mc in RELEASE_TARGETS:
            path = self.game(mc) / 'scene.txt'
            text = path.read_text()
            for before, after in [('30600;', '30599;'), ('raw_bytes BOOST=1', 'raw_bytes BOOST=0'),
                                  ('raw_bytes STACKS_REPEAT=0 [1024', 'raw_bytes STACKS_REPEAT=0 [-1')]:
                path.write_text(text.replace(before, after))
                with self.assertRaises(ValueError):
                    collect(self.root)
            path.write_text(text)

    def test_monitor_requires_a_real_duration_matched_profile_and_recomputed_metrics(self):
        path = self.game() / 'velow-frames/frames-test.json'
        clean = json.loads(path.read_text())
        path.unlink()
        with self.assertRaisesRegex(ValueError, 'Monitor export'):
            collect(self.root)
        for patch_data in (dict(hud_hidden=True), dict(hud=[]), dict(options={**clean['options'], 'TARGET': 90}),
                           dict(raw_ns=[True] * 600), dict(frames=123), dict(p99_ms=99), dict(p50_ms=0),
                           dict(median_fps=11), dict(p95_ms=float('nan')), dict(minecraft='other'),
                           dict(elapsed_ns=59_900_000_000, frames=599, raw_ns=clean['raw_ns'][:-1]),
                           dict(elapsed_ns=60_100_000_000, frames=601, raw_ns=clean['raw_ns']+[100_000_000])):
            path.write_text(json.dumps({**clean, **patch_data}))
            with self.assertRaisesRegex(ValueError, 'Monitor'):
                collect(self.root)

    def test_sidebar_and_hud_production_markers_are_required(self):
        for mc in RELEASE_TARGETS:
            path = self.game(mc) / 'world-check.txt'
            original = path.read_text()
            for marker, error in [('independent resize', 'HUD settings'), ('adaptive 240 FPS Boost', 'Boost, sidebar')]:
                path.write_text(original.replace(marker, ''))
                with self.assertRaisesRegex(ValueError, error):
                    collect(self.root)
                path.write_text(original)

    def test_hud_sampler_and_daylight_evidence_are_required_on_every_engine(self):
        for mc in RELEASE_TARGETS:
            with self.subTest(mc=mc):
                file = self.game(mc) / 'world-check.txt'
                original = file.read_text()
                file.write_text(original.replace('All opt-in HUD samplers and client daylight passed', ''))
                try:
                    with self.assertRaisesRegex(ValueError, 'HUD sampler/daylight'):
                        collect(self.root)
                finally:
                    file.write_text(original)

    def test_zoom_renderer_evidence_and_settings_capture_are_required_on_every_engine(self):
        for mc in RELEASE_TARGETS:
            with self.subTest(mc=mc):
                file = self.game(mc) / 'world-check.txt'
                original = file.read_text()
                file.write_text(original.replace('Configurable zoom UI, raw keyboard, render FOV and smooth release passed', ''))
                with self.assertRaisesRegex(ValueError, 'zoom UI/input/renderer'):
                    collect(self.root)
                file.write_text(original)
                picture = self.game(mc) / 'zoom-settings.png'
                original = picture.read_bytes()
                picture.write_bytes(b'not captured')
                with self.assertRaisesRegex(ValueError, 'screenshot'):
                    collect(self.root)
                picture.write_bytes(original)

    def test_crosshair_pixel_restoration_marker_and_all_captures_are_required(self):
        self.assertEqual(12, len(CROSSHAIR_PICTURES))
        for mc in RELEASE_TARGETS:
            with self.subTest(mc=mc):
                world = self.game(mc) / 'world-check.txt'
                original = world.read_text()
                world.write_text(original.replace('Configurable crosshair UI, four rendered shapes, RGB and Vanilla restoration passed', ''))
                with self.assertRaisesRegex(ValueError, 'crosshair UI/pixel/restoration'):
                    collect(self.root)
                world.write_text(original)
                for name in CROSSHAIR_PICTURES:
                    picture = self.game(mc) / f'{name}.png'
                    original = picture.read_bytes()
                    picture.write_bytes(b'not captured')
                    with self.assertRaisesRegex(ValueError, 'screenshot'):
                        collect(self.root)
                    picture.write_bytes(original)

    def test_particle_evidence_and_safeguards_are_required_on_every_engine(self):
        for mc in RELEASE_TARGETS:
            with self.subTest(mc=mc):
                file = self.game(mc) / 'particle-benchmark.json'
                original = file.read_text()
                file.unlink()
                with self.assertRaisesRegex(ValueError, 'particle benchmark'):
                    collect(self.root)
                file.write_text(original)
                world = self.game(mc) / 'world-check.txt'
                original = world.read_text()
                world.write_text(original.replace('Ambient particle density and close/combat safeguards passed', ''))
                with self.assertRaisesRegex(ValueError, 'particle safeguards'):
                    collect(self.root)
                world.write_text(original)

    def test_particle_reports_pin_jar_settings_counts_and_all_raw_samples(self):
        file = self.game() / 'particle-benchmark.json'
        original = json.loads(file.read_text())
        for key, value in (('sha256', 'wrong'), ('minecraft', '26.3'), ('release', 'wrong'),
                           ('phases', ['on', 'off']), ('samples_per_phase', 1),
                           ('settings', {**original['settings'], 'distance': 2})):
            with self.subTest(key=key):
                file.write_text(json.dumps({**original, key: value}))
                with self.assertRaisesRegex(ValueError, 'particle benchmark'):
                    collect(self.root)
        for metric, value in (('bursts', 95), ('accepted_per_burst', 0), ('elapsed_ns', [1] * 95),
                              ('elapsed_ns', [0] * 96), ('allocated_bytes', [-1] * 96),
                              ('allocated_bytes', [float('nan')] * 96)):
            with self.subTest(metric=metric, value=str(value)[:30]):
                data = json.loads(json.dumps(original))
                data['on'][metric] = value
                file.write_text(json.dumps(data))
                with self.assertRaisesRegex(ValueError, 'particle'):
                    collect(self.root)

    def test_particle_allocation_support_and_regressions_remain_explicit(self):
        file = self.game() / 'particle-benchmark.json'
        data = json.loads(file.read_text())
        data['allocated_bytes_supported'] = False
        file.write_text(json.dumps(data))
        with self.assertRaisesRegex(ValueError, 'unsupported particle allocations'):
            collect(self.root)
        data['off']['allocated_bytes'] = data['on']['allocated_bytes'] = None
        data['on']['elapsed_ns'] = [200_000] * 96
        file.write_text(json.dumps(data))
        report = collect(self.root)['engines'][2]['particle_benchmark']
        self.assertIsNone(report['summary']['on']['allocated_bytes'])
        self.assertEqual(.2, report['summary']['on']['elapsed_ms']['p95'])
        self.assertEqual(data['on']['elapsed_ns'], report['raw']['on']['elapsed_ns'])

    def test_menu_benchmarks_pin_both_jars_engine_and_settings(self):
        for label in ('baseline', 'current'):
            file = self.game() / f'menu-{label}.json'
            original = json.loads(file.read_text())
            for key, value in (('sha256', 'wrong'), ('release', '0.1'), ('minecraft', '26.3'),
                               ('settings', {**SETTINGS, 'fps_limit': 30}), ('warmup_per_phase', 0), ('samples_per_phase', 1)):
                with self.subTest(label=label, key=key):
                    file.write_text(json.dumps({**original, key: value}))
                    with self.assertRaisesRegex(ValueError, 'menu benchmark'):
                        collect(self.root)
                    file.write_text(json.dumps(original))

    def test_incomplete_nonfinite_and_inverted_menu_measurements_are_rejected(self):
        file = self.game() / 'menu-current.json'
        original = file.read_text()
        for metric in ('cpu_ms', 'frame_ms', 'allocated_bytes'):
            for value in (float('nan'), float('inf'), -1, -0.5, 0.5, None):
                with self.subTest(metric=metric, value=value):
                    data = json.loads(original)
                    data['menu'][metric]['p95'] = value
                    file.write_text(json.dumps(data))
                    with self.assertRaisesRegex(ValueError, 'percentiles'):
                        collect(self.root)
        for group in ('menu', 'blank'):
            data = json.loads(original)
            data[group]['frames'] = 479
            file.write_text(json.dumps(data))
            with self.assertRaisesRegex(ValueError, 'incomplete menu'):
                collect(self.root)

    def test_menu_regression_is_reported_instead_of_being_presented_as_a_boost(self):
        file = self.game() / 'menu-current.json'
        data = json.loads(file.read_text())
        data['menu']['frame_ms']['p95'] = 40
        file.write_text(json.dumps(data))
        menu = collect(self.root)['engines'][2]['menu_benchmark']
        self.assertEqual(2.0, menu['current_over_baseline']['frame_ms']['p95'])

    def test_unsupported_allocation_measurements_are_explicit_not_fake_zeroes(self):
        file = self.game() / 'menu-current.json'
        data = json.loads(file.read_text())
        data['allocated_bytes_supported'] = False
        file.write_text(json.dumps(data))
        with self.assertRaisesRegex(ValueError, 'unsupported allocations'):
            collect(self.root)
        data['menu']['allocated_bytes'] = data['blank']['allocated_bytes'] = None
        file.write_text(json.dumps(data))
        collect(self.root)


    def test_cosmetic_policy_cost_gate_requires_real_raw_data_and_exact_jar(self):
        report = collect(self.root)
        for engine in report['engines']:
            cost = engine['cosmetic_animation_policy_cost']
            self.assertEqual(384, len(cost['raw']['samples']))
            self.assertIn('excludes geometry transforms', cost['scope'])
            self.assertEqual(400, cost['summary']['full']['elapsed_ns']['p95'])
        path = self.game() / 'cosmetics-animation-cost.json'
        clean = path.read_text()
        path.unlink()
        with self.assertRaisesRegex(ValueError, 'missing raw pose-policy'):
            collect(self.root)
        data = json.loads(clean)
        data['sourceJarSha256'] = 'a' * 64
        path.write_text(json.dumps(data))
        with self.assertRaisesRegex(ValueError, 'cosmetic animation cost'):
            collect(self.root)
        path.write_text(clean)
        data = json.loads(clean)
        data['samples'][-1]['elapsed_ns'] = 0
        path.write_text(json.dumps(data))
        with self.assertRaisesRegex(ValueError, 'cosmetic animation cost'):
            collect(self.root)


    def test_volume_validator_and_all_three_angles_are_required_at_the_gate(self):
        digest = hashlib.sha256(b'fixture-jar').hexdigest()
        report = collect(self.root)
        for engine in report['engines']:
            self.assertEqual(self.volume_result, engine['cosmetic_volume'])
            self.volume_validator.assert_any_call(self.game(engine['minecraft']), engine['minecraft'], digest)
        first = RELEASE_TARGETS[0]
        write_cosmetic_volume_fixture(self.game(first), first, digest)
        def validate(game, minecraft, sha256):
            return cosmetic_volume_evidence.measurement(game, minecraft, sha256) if minecraft == first else self.volume_result
        with patch('release_evidence.cosmetic_volume_measurement', side_effect=validate):
            result = collect(self.root)['engines'][0]['cosmetic_volume']
            self.assertEqual(75, result['summary']['frames'])
            self.assertEqual(22, result['summary']['side_items_visible'])
            side = self.game(first) / 'cosmetic-volume-side-item-crown.png'
            original = side.read_bytes()
            side.unlink()
            with self.assertRaisesRegex(ValueError, 'missing original volume screenshot'):
                collect(self.root)
            side.write_bytes(original)
            path = self.game(first) / 'cosmetics-volume-check.json'
            data = json.loads(path.read_text())
            data['sourceJarSha256'] = '0' * 64
            path.write_text(json.dumps(data))
            with self.assertRaisesRegex(ValueError, 'exact production JAR'):
                collect(self.root)


if __name__ == '__main__':
    unittest.main()

