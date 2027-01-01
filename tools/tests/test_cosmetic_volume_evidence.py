"""Synthetic pixels test the validator; only production Actions PNGs establish actual model evidence."""
import copy
import hashlib
from io import BytesIO
import json
from pathlib import Path
import sys
import tempfile
import unittest

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import cosmetic_volume_evidence as evidence
from test_cosmetic_evidence import fixture_png
from universal import RELEASE_TARGETS, java_level

DIGEST = hashlib.sha256(b'volume-fixture-jar').hexdigest()


def write_fixture(game, minecraft='1.21.4', digest=DIGEST, noisy=False):
    game = Path(game)
    game.mkdir(parents=True, exist_ok=True)
    frames = []
    baseline = fixture_png(-1) if noisy else fixture_png()
    for expected, picture in zip(evidence.SCENARIOS, evidence.PICTURES):
        row = copy.deepcopy(expected)
        if row['expect'] == 'VISIBLE':
            data = fixture_png(1 + [item for item, _ in evidence.ACCESSORIES].index(row['itemId']))
            changed = 100
        elif row['reference'] is None:
            data, changed = fixture_png(), 0
        else:
            data = baseline
            changed = 25 if row['expect'] == 'BASELINE' and noisy else 0
        threshold = 0 if row['reference'] is None else 96 if row['expect'] == 'BASELINE' else 75 if noisy else 12
        row.update(file=picture+'.png', sha256=hashlib.sha256(data).hexdigest(),
                   width=1920, height=1080, changedPixels=changed, noiseThreshold=threshold, passed=True)
        (game / row['file']).write_bytes(data)
        frames.append(row)
    report = dict(schema=1, engine=minecraft, java=java_level(minecraft), sourceJarSha256=digest,
                  accessoryCount=22, views=list(evidence.VIEWS), seconds=0, reducedMotion=False,
                  measurement=evidence.MEASUREMENT, frames=frames, passed=True)
    (game / 'cosmetics-volume-check.json').write_text(json.dumps(report))
    return report


class CosmeticVolumeEvidenceTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.game = Path(self.temp.name)
        self.report = write_fixture(self.game)

    def save(self, report):
        (self.game / 'cosmetics-volume-check.json').write_text(json.dumps(report))

    def read(self):
        return evidence.measurement(self.game, '1.21.4', DIGEST)

    def replace_image(self, row, data):
        (self.game / row['file']).write_bytes(data)
        row['sha256'] = hashlib.sha256(data).hexdigest()

    def row(self, report, name):
        return next(row for row in report['frames'] if row['name'] == name)

    def test_all_22_accessories_three_angles_controls_and_restoration_are_required(self):
        self.assertEqual(75, len(evidence.PICTURES))
        self.assertEqual(22, len(evidence.ACCESSORIES))
        self.assertEqual(['FRONT', 'SIDE', 'BACK'], list(evidence.VIEWS))
        self.assertEqual(44, sum(row['expect'] == 'VISIBLE' for row in evidence.SCENARIOS))
        self.assertEqual(22, sum(row['expect'] == 'SAMPLE' for row in evidence.SCENARIOS))
        for minecraft in RELEASE_TARGETS:
            report = write_fixture(self.game, minecraft)
            result = evidence.measurement(self.game, minecraft, DIGEST)
            self.assertEqual(report, result['raw'])
            self.assertEqual(22, result['summary']['side_items_visible'])
            self.assertTrue(result['summary']['manual_visual_review_pending'])
            self.assertTrue(result['summary']['local_player_only'])

    def test_occluded_front_and_back_samples_may_have_zero_pixels_but_primary_views_must_render(self):
        result = self.read()
        self.assertEqual(22, sum(row['expect'] == 'SAMPLE' and row['changedPixels'] == 0
                                 for row in result['raw']['frames']))
        for name in ('front-item-crown', 'side-item-crown', 'side-item-turtle_shell', 'back-item-feather'):
            write_fixture(self.game)
            report = copy.deepcopy(self.report)
            row = self.row(report, name)
            self.replace_image(row, fixture_png())
            row['changedPixels'] = 0
            self.save(report)
            with self.subTest(name=name), self.assertRaisesRegex(ValueError, 'not visible'):
                self.read()

    def test_wrong_scope_jar_engine_java_pose_counts_and_boolean_numbers_are_rejected(self):
        for key, value in (('schema', True), ('engine', '26.3'), ('sourceJarSha256', '0'*64), ('java', 25),
                           ('accessoryCount', 21), ('views', ['SIDE', 'FRONT', 'BACK']), ('seconds', True),
                           ('seconds', .1), ('seconds', float('nan')), ('reducedMotion', True),
                           ('measurement', 'Hardware FPS or continuous smoothness proved'), ('passed', 1)):
            report = copy.deepcopy(self.report)
            report[key] = value
            self.save(report)
            with self.subTest(key=key), self.assertRaises(ValueError):
                self.read()

    def test_exact_frame_order_ids_slots_angles_expectations_and_references_cannot_change(self):
        for change in ('missing', 'extra', 'duplicate', 'id', 'slot', 'view', 'expect', 'reference', 'null-field'):
            report = copy.deepcopy(self.report)
            row = self.row(report, 'side-item-crown')
            if change == 'missing': report['frames'].pop()
            if change == 'extra': report['frames'].append(copy.deepcopy(row))
            if change == 'duplicate': report['frames'][3] = report['frames'][2]
            if change == 'id': row['itemId'] = 'horns'
            if change == 'slot': row['slot'] = 'BACK'
            if change == 'view': row['view'] = 'FRONT'
            if change == 'expect': row['expect'] = 'SAMPLE'
            if change == 'reference': row['reference'] = 'front-vanilla-b'
            if change == 'null-field': report['frames'][0].pop('itemId')
            self.save(report)
            with self.subTest(change=change), self.assertRaises(ValueError):
                self.read()

    def test_each_original_png_is_required_before_pixels_can_be_accepted(self):
        for picture in evidence.PICTURES:
            path = self.game / (picture+'.png')
            original = path.read_bytes()
            path.unlink()
            try:
                with self.subTest(picture=picture), self.assertRaisesRegex(ValueError, 'missing original volume screenshot'):
                    self.read()
            finally:
                path.write_bytes(original)

    def test_original_hash_crc_dimensions_path_and_pixel_types_are_checked(self):
        for change in ('hash', 'crc', 'size', 'path', 'boolean-width', 'boolean-pixels'):
            report = copy.deepcopy(self.report)
            row = self.row(report, 'side-item-crown')
            original = fixture_png(1)
            if change == 'hash': (self.game / row['file']).write_bytes(original+b'tamper')
            if change == 'crc': self.replace_image(row, original[:-1]+bytes([original[-1]^1]))
            if change == 'size':
                output = BytesIO()
                Image.new('RGB', (1280, 720)).save(output, format='PNG')
                self.replace_image(row, output.getvalue())
            if change == 'path': row['file'] = '../outside.png'
            if change == 'boolean-width': row['width'] = True
            if change == 'boolean-pixels': row['changedPixels'] = True
            self.save(report)
            try:
                with self.subTest(change=change), self.assertRaises(ValueError):
                    self.read()
            finally:
                (self.game / 'cosmetic-volume-side-item-crown.png').write_bytes(original)

    def test_pixels_and_baseline_noise_are_recomputed_instead_of_trusting_reported_counts(self):
        for name, field, value in (('front-vanilla-b', 'noiseThreshold', 12),
                                   ('side-item-crown', 'changedPixels', 101),
                                   ('side-item-crown', 'noiseThreshold', 1),
                                   ('front-item-feather', 'changedPixels', 100)):
            report = copy.deepcopy(self.report)
            self.row(report, name)[field] = value
            self.save(report)
            with self.subTest(name=name, field=field), self.assertRaisesRegex(ValueError, 'recomputed'):
                self.read()
        report = write_fixture(self.game, noisy=True)
        result = self.read()
        self.assertEqual(75, self.row(result['raw'], 'side-item-crown')['noiseThreshold'])
        report = copy.deepcopy(report)
        row = self.row(report, 'side-restored')
        self.replace_image(row, fixture_png(1))
        row['changedPixels'] = 100
        self.save(report)
        with self.assertRaisesRegex(ValueError, 'restoration changed'):
            self.read()

    def test_noise_visibility_and_restoration_thresholds_remain_fixed(self):
        def pixels(count):
            image = Image.new('RGB', evidence.DIMENSIONS, (10, 20, 30))
            ImageDraw.Draw(image).rectangle((800, 400, 800+count-1, 400), fill=(240, 240, 240))
            output = BytesIO()
            image.save(output, format='PNG')
            return output.getvalue()
        for name, count, error in (('front-vanilla-b', 97, 'control scene is moving'),
                                   ('side-item-crown', 12, 'not visible'),
                                   ('side-restored', 65, 'restoration changed')):
            report = copy.deepcopy(self.report)
            row = self.row(report, name)
            self.replace_image(row, pixels(count))
            row['changedPixels'] = count
            self.save(report)
            try:
                with self.subTest(name=name), self.assertRaisesRegex(ValueError, error):
                    self.read()
            finally:
                write_fixture(self.game)

    def test_side_images_for_distinct_accessories_cannot_be_identical(self):
        report = copy.deepcopy(self.report)
        a = self.row(report, 'side-item-crown')
        b = self.row(report, 'side-item-cat_ears')
        self.replace_image(b, (self.game / a['file']).read_bytes())
        self.save(report)
        with self.assertRaisesRegex(ValueError, 'duplicate side-view'):
            self.read()

    def test_missing_duplicate_nonfinite_and_unknown_json_fields_are_rejected(self):
        path = self.game / 'cosmetics-volume-check.json'
        for text in ('{', '{"schema":1,"schema":1}', '{"schema":NaN}'):
            path.write_text(text)
            with self.assertRaises(ValueError):
                self.read()
        report = copy.deepcopy(self.report)
        report['FPS'] = 60
        self.save(report)
        with self.assertRaises(ValueError):
            self.read()
        report = copy.deepcopy(self.report)
        report['frames'][0]['FPS'] = 60
        self.save(report)
        with self.assertRaises(ValueError):
            self.read()
        path.unlink()
        with self.assertRaises(ValueError):
            self.read()


if __name__ == '__main__':
    unittest.main()
