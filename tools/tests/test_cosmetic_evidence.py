"""Synthetic fixtures test the validator; only Actions game captures establish render evidence."""
import copy
from functools import lru_cache
import hashlib
from io import BytesIO
import json
from pathlib import Path
import re
import sys
import tempfile
import unittest

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import cosmetic_evidence as evidence
from universal import RELEASE_TARGETS, java_level

DIGEST = hashlib.sha256(b'exact-jar-fixture').hexdigest()


@lru_cache(maxsize=40)
def fixture_png(variant=0):
    image = Image.new('RGB', evidence.DIMENSIONS, (10, 20, 30))
    if variant:
        color = (240, 240, 240) if variant == -1 else (80+variant, 120+variant, 160+variant)
        size = 5 if variant == -1 else 10
        ImageDraw.Draw(image).rectangle((800, 400, 800+size-1, 400+size-1), fill=color)
    output = BytesIO()
    image.save(output, format='PNG')
    return output.getvalue()



@lru_cache(maxsize=128)
def animation_png(item_index, phase=0):
    image = Image.new('RGB', evidence.DIMENSIONS, (10, 20, 30))
    x = 800+(item_index % 6)*45+phase*15
    y = 450+(item_index // 6)*40
    ImageDraw.Draw(image).rectangle((x, y, x+9, y+9), fill=(230, 120, 60))
    output = BytesIO()
    image.save(output, format='PNG')
    return output.getvalue()


def write_animation_fixture(game, digest):
    rows = []
    for expected, picture in zip(evidence.ANIMATION_SCENARIOS, evidence.ANIMATION_PICTURES):
        row = copy.deepcopy(expected)
        item = row['itemId']
        if item is None:
            data, changed, visible = fixture_png(), 0, 0
        else:
            index = evidence.ANIMATION_IDS.index(item)
            phase = int(row['name'].rsplit('-', 1)[1]) if not row['reducedMotion'] else 0
            data = animation_png(index, phase)
            changed, visible = (200 if phase else 0), 100
        row.update(file=picture+'.png', sha256=hashlib.sha256(data).hexdigest(), width=1920, height=1080,
                   changedPixels=changed, visiblePixels=visible,
                   noiseThreshold=12 if row['reference'] is not None else 0, passed=True)
        for key in ('itemId', 'reference'):
            if row[key] is None:
                del row[key]
        (Path(game)/row['file']).write_bytes(data)
        rows.append(row)
    return dict(schema=1, sourceJarSha256=digest, phaseSeconds=list(evidence.PHASE_SECONDS),
                reducedPhaseSeconds=list(evidence.REDUCED_PHASE_SECONDS), itemIds=list(evidence.ANIMATION_IDS),
                measurement=evidence.ANIMATION_MEASUREMENT, frames=rows, passed=True)


def write_fixture(game, minecraft, digest=DIGEST):
    game = Path(game)
    game.mkdir(parents=True, exist_ok=True)
    frames, variant = [], 0
    for expected, picture in zip(evidence.SCENARIOS, evidence.PICTURES):
        row = copy.deepcopy(expected)
        if row['expect'] == 'VISIBLE':
            variant += 1
            data, changed = fixture_png(variant), 100
        else:
            data, changed = fixture_png(), 0
        row.update(file=picture+'.png', sha256=hashlib.sha256(data).hexdigest(),
                   width=1920, height=1080, changedPixels=changed,
                   noiseThreshold=12 if row['reference'] is not None else 0, passed=True)
        if row['reference'] is None:
            del row['reference']  # Gson omits null values in the real driver.
        (game/row['file']).write_bytes(data)
        frames.append(row)
    report = dict(schema=1, engine=minecraft, sourceJarSha256=digest, java=java_level(minecraft),
                  catalogCount=32, renderedItemCount=32, independentSlots=True, restoredVanilla=True,
                  passed=True, measurement=evidence.MEASUREMENT, peerCosmetics=evidence.PEER_SCOPE, frames=frames,
                  animations=write_animation_fixture(game, digest))
    (game/'cosmetics-render-check.json').write_text(json.dumps(report))
    return report


class CosmeticEvidenceTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.game = Path(self.temp.name)
        self.report = write_fixture(self.game, '1.21.4')

    def save(self, report):
        (self.game/'cosmetics-render-check.json').write_text(json.dumps(report))

    def row(self, report, name):
        return next(row for row in report['frames'] if row['name'] == name)

    def replace_image(self, row, content):
        (self.game/row['file']).write_bytes(content)
        row['sha256'] = hashlib.sha256(content).hexdigest()

    def test_exact_catalog_guards_poses_and_all_five_jar_provenances_are_accepted(self):
        self.assertEqual(55, len(evidence.FRAME_NAMES))
        self.assertEqual(32, len(evidence.CATALOG))
        catalog = (Path(__file__).resolve().parents[2]/'src/shared/java/io/github/velowgaw/velow/modules/CosmeticCatalog.java').read_text()
        self.assertEqual(evidence.CATALOG, tuple(re.findall(r'item\("([a-z_]+)",Slot\.([A-Z]+),', catalog)))
        self.assertEqual([10, 8, 8, 6], [sum(slot == wanted for _, slot in evidence.CATALOG)
                                       for wanted in ('CAPE', 'HEAD', 'BACK', 'WINGS')])
        for minecraft in RELEASE_TARGETS:
            report = write_fixture(self.game, minecraft)
            measured = evidence.measurement(self.game, minecraft, DIGEST)
            self.assertEqual(report, measured['raw'])
            self.assertEqual(55, measured['summary']['frames'])
            self.assertTrue(measured['summary']['local_player_only'])
            self.assertEqual(76, measured['summary']['animation_frames'])
            self.assertEqual(12, measured['summary']['animation_items'])
            self.assertTrue(measured['summary']['reduced_motion_stable'])
            self.assertTrue(measured['summary']['temporal_snapshots_only'])

    def test_wrong_jar_engine_runtime_scope_counts_and_nonboolean_passes_are_rejected(self):
        for key, value in (('engine', '26.3'), ('sourceJarSha256', '0'*64), ('java', 25),
                           ('schema', True), ('catalogCount', 31), ('renderedItemCount', 31),
                           ('passed', 1), ('independentSlots', False), ('restoredVanilla', False),
                           ('measurement', 'hardware FPS claim'), ('peerCosmetics', 'peer verified')):
            report = copy.deepcopy(self.report)
            report[key] = value
            self.save(report)
            with self.subTest(key=key), self.assertRaisesRegex(ValueError, 'cosmetic render evidence'):
                evidence.measurement(self.game, '1.21.4', DIGEST)

    def test_exact_order_item_ids_slots_references_and_scenarios_are_required(self):
        for change in ('missing', 'extra', 'duplicate', 'wrong-id', 'wrong-slot', 'wrong-reference', 'wrong-guard', 'wrong-view'):
            report = copy.deepcopy(self.report)
            row = self.row(report, 'item-crown')
            if change == 'missing': report['frames'].pop()
            if change == 'extra': report['frames'].append(copy.deepcopy(row))
            if change == 'duplicate': report['frames'][5] = copy.deepcopy(report['frames'][4])
            if change == 'wrong-id': row['itemIds'] = ['horns']
            if change == 'wrong-slot': row['slot'] = 'BACK'
            if change == 'wrong-reference': row['reference'] = 'vanilla-BACK'
            if change == 'wrong-guard': self.row(report, 'guard-CHEST')['guard'] = 'NORMAL'
            if change == 'wrong-view': row['view'] = 'BACK'
            self.save(report)
            with self.subTest(change=change), self.assertRaises(ValueError):
                evidence.measurement(self.game, '1.21.4', DIGEST)

    def test_each_original_png_hash_crc_dimensions_path_and_presence_are_checked(self):
        for change in ('missing', 'hash', 'crc', 'dimensions', 'path', 'bool-dimensions'):
            report = copy.deepcopy(self.report)
            row = self.row(report, 'item-crown')
            original = fixture_png(11)
            if change == 'missing': (self.game/row['file']).unlink()
            if change == 'hash': (self.game/row['file']).write_bytes(original+b'changed')
            if change == 'crc': self.replace_image(row, original[:-1]+bytes([original[-1]^1]))
            if change == 'dimensions':
                image = Image.new('RGB', (1280, 720)); output = BytesIO(); image.save(output, format='PNG')
                self.replace_image(row, output.getvalue())
            if change == 'path': row['file'] = '../outside.png'
            if change == 'bool-dimensions': row['width'] = True
            self.save(report)
            with self.subTest(change=change), self.assertRaises(ValueError):
                evidence.measurement(self.game, '1.21.4', DIGEST)
            write_fixture(self.game, '1.21.4')

    def test_pixel_statistics_are_recomputed_and_visible_items_cannot_use_the_baseline(self):
        for change in ('count', 'threshold', 'invisible', 'hidden', 'restored', 'duplicate-image'):
            report = copy.deepcopy(self.report)
            row = self.row(report, 'item-velocity')
            if change == 'count': row['changedPixels'] = 101
            if change == 'threshold': row['noiseThreshold'] = 13
            if change == 'invisible':
                self.replace_image(row, fixture_png()); row['changedPixels'] = 0
            if change in ('hidden', 'restored'):
                row = self.row(report, 'guard-CHEST' if change == 'hidden' else 'restored-BACK')
                self.replace_image(row, fixture_png(1)); row['changedPixels'] = 100
            if change == 'duplicate-image':
                row = self.row(report, 'item-aurora'); self.replace_image(row, fixture_png(1))
            self.save(report)
            with self.subTest(change=change), self.assertRaises(ValueError):
                evidence.measurement(self.game, '1.21.4', DIGEST)
            write_fixture(self.game, '1.21.4')

    def test_real_baseline_noise_sets_the_exact_three_times_threshold_and_moving_scenes_fail(self):
        report = copy.deepcopy(self.report)
        baseline = self.row(report, 'vanilla-BACK')
        self.replace_image(baseline, fixture_png(-1)); baseline['changedPixels'] = 25
        for row in report['frames']:
            if row.get('reference') == 'vanilla-BACK':
                row['noiseThreshold'] = 75
                if row['expect'] == 'HIDDEN': row['changedPixels'] = 25
        self.save(report)
        self.assertEqual(55, evidence.measurement(self.game, '1.21.4', DIGEST)['summary']['frames'])
        self.replace_image(baseline, fixture_png(1)); baseline['changedPixels'] = 100
        self.save(report)
        with self.assertRaisesRegex(ValueError, 'baseline scene is moving'):
            evidence.measurement(self.game, '1.21.4', DIGEST)

    def test_duplicate_json_keys_nonfinite_values_and_missing_reports_are_rejected(self):
        path = self.game/'cosmetics-render-check.json'
        original = path.read_text()
        for text in (original.replace('"schema": 1', '"schema": 1, "schema": 1'),
                     original.replace('"schema": 1', '"schema": NaN')):
            path.write_text(text)
            with self.assertRaisesRegex(ValueError, 'evidence JSON'):
                evidence.measurement(self.game, '1.21.4', DIGEST)
        path.unlink()
        with self.assertRaisesRegex(ValueError, 'missing cosmetic render evidence'):
            evidence.measurement(self.game, '1.21.4', DIGEST)


    def animation_row(self, report, name):
        return next(row for row in report['animations']['frames'] if row['name'] == name)

    def test_animation_schema_provenance_phases_modes_counts_and_paths_are_strict(self):
        self.assertEqual(76, len(evidence.ANIMATION_PICTURES))
        for change in ('missing-object', 'jar', 'scope', 'phase', 'bool-phase', 'catalog', 'missing-frame',
                       'duplicate-frame', 'extra-field', 'path', 'mode', 'seconds', 'bool-seconds', 'passed'):
            report = copy.deepcopy(self.report)
            obj = report['animations']
            row = self.animation_row(report, 'item-halo-full-1')
            if change == 'missing-object': del report['animations']
            if change == 'jar': obj['sourceJarSha256'] = '0'*64
            if change == 'scope': obj['measurement'] = '60 FPS on all phones'
            if change == 'phase': obj['phaseSeconds'][1] = .56
            if change == 'bool-phase': obj['phaseSeconds'][0] = False
            if change == 'catalog': obj['itemIds'][0] = 'horns'
            if change == 'missing-frame': obj['frames'].pop()
            if change == 'duplicate-frame': obj['frames'][-1] = copy.deepcopy(obj['frames'][-2])
            if change == 'extra-field': row['unchecked'] = True
            if change == 'path': row['file'] = '../frame.png'
            if change == 'mode': row['reducedMotion'] = True
            if change == 'seconds': row['seconds'] = .56
            if change == 'bool-seconds': self.animation_row(report, 'item-halo-full-0')['seconds'] = False
            if change == 'passed': obj['passed'] = 1
            self.save(report)
            with self.subTest(change=change), self.assertRaises(ValueError):
                evidence.measurement(self.game, '1.21.4', DIGEST)

    def test_temporal_pixels_require_model_motion_and_visible_stable_reduced_motion(self):
        for change, message in (('frozen', 'no visible temporal model motion'),
                                ('reduced-moving', 'reduced-motion pose moved'),
                                ('reduced-hidden', 'model disappeared'),
                                ('control-moving', 'temporal control scene is moving'),
                                ('changed-count', 'recomputed temporal pixels'),
                                ('visible-count', 'recomputed temporal pixels'),
                                ('threshold', 'recomputed temporal pixels')):
            report = copy.deepcopy(self.report)
            if change == 'frozen':
                for phase in (1, 2, 3):
                    row = self.animation_row(report, 'item-halo-full-'+str(phase))
                    self.replace_image(row, animation_png(0)); row['changedPixels'] = 0
            if change == 'reduced-moving':
                row = self.animation_row(report, 'item-halo-reduced-1')
                self.replace_image(row, animation_png(0, 1)); row['changedPixels'] = 200
            if change == 'reduced-hidden':
                for phase in (0, 1):
                    row = self.animation_row(report, 'item-halo-reduced-'+str(phase))
                    self.replace_image(row, fixture_png()); row['visiblePixels'] = 0
            if change == 'control-moving':
                row = self.animation_row(report, 'control-front-b')
                self.replace_image(row, fixture_png(1)); row['changedPixels'] = 100
            row = self.animation_row(report, 'item-halo-full-1')
            if change == 'changed-count': row['changedPixels'] = 201
            if change == 'visible-count': row['visiblePixels'] = 101
            if change == 'threshold': row['noiseThreshold'] = 13
            self.save(report)
            with self.subTest(change=change), self.assertRaisesRegex(ValueError, message):
                evidence.measurement(self.game, '1.21.4', DIGEST)
            write_fixture(self.game, '1.21.4')

    def test_each_temporal_png_hash_crc_dimensions_and_presence_are_checked(self):
        for change in ('missing', 'hash', 'crc', 'dimensions'):
            report = copy.deepcopy(self.report)
            row = self.animation_row(report, 'item-halo-full-1')
            original = animation_png(0, 1)
            if change == 'missing': (self.game/row['file']).unlink()
            if change == 'hash': (self.game/row['file']).write_bytes(original+b'changed')
            if change == 'crc': self.replace_image(row, original[:-1]+bytes([original[-1]^1]))
            if change == 'dimensions':
                image = Image.new('RGB', (1280, 720)); output = BytesIO(); image.save(output, format='PNG')
                self.replace_image(row, output.getvalue())
            self.save(report)
            with self.subTest(change=change), self.assertRaises(ValueError):
                evidence.measurement(self.game, '1.21.4', DIGEST)
            write_fixture(self.game, '1.21.4')


if __name__ == '__main__':
    unittest.main()

