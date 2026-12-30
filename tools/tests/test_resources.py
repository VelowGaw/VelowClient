import hashlib
import json
from pathlib import Path
import struct
import unittest

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / 'src/main/resources/assets'


class ResourcesTest(unittest.TestCase):
    def test_english_and_indonesian_have_the_same_nonempty_labels(self):
        translations = [json.loads((ASSETS / f'velowclient/lang/{language}.json').read_text())
                        for language in ('en_us', 'id_id')]
        self.assertEqual(set(translations[0]), set(translations[1]))
        for language in translations:
            for key, value in language.items():
                self.assertIsInstance(value, str, key)
                self.assertTrue(value.strip(), key)

    def test_literal_percent_signs_are_escaped_for_minecraft_i18n(self):
        # Labels are passed to I18n.translate/get with no formatting arguments.
        for language in ('en_us', 'id_id'):
            labels = json.loads((ASSETS / f'velowclient/lang/{language}.json').read_text())
            for key, value in labels.items():
                self.assertNotIn('%', value.replace('%%', ''), f'{language}: {key}')

    def test_ui_fonts_and_their_licenses_are_present(self):
        # Unmodified Poppins binaries in google/fonts, ofl/poppins at fed5da597e27.
        for name, filename, weight, digest in (
                ('ui', 'poppins-regular.ttf', 400, '7e65201e9b79159e2300267cc885e16c8dcef2424cdfa09a29bfb0980a94a7ba'),
                ('heading', 'poppins-semibold.ttf', 600, 'd3bf1bdaf0550e83da9ac0b1d1d9fe6db086835a83aa28578e609a394b9a0286'),
                ('mono', 'poppins-medium.ttf', 500, '90373e7d838d32468438fc3e152dca0bdb12edcab99ea639f158790b1ba1fd05')):
            data = json.loads((ASSETS / f'velowclient/font/{name}.json').read_text())
            provider = data['providers'][0]
            self.assertEqual('ttf', provider['type'])
            namespace, path = provider['file'].split(':')
            self.assertEqual('velowclient', namespace)
            # Minecraft's TTF loader prepends font/, unlike bitmap texture providers.
            font = ASSETS / namespace / 'font' / path
            self.assertEqual(filename, path)
            data_bytes = font.read_bytes()
            self.assertEqual(digest, hashlib.sha256(data_bytes).hexdigest(), filename)
            self.assertTrue(data_bytes.startswith(b'\x00\x01\x00\x00'), str(font))
            tables = struct.unpack_from('>H', data_bytes, 4)[0]
            for index in range(tables):
                tag, _, offset, _ = struct.unpack_from('>4sIII', data_bytes, 12 + index * 16)
                if tag == b'OS/2':
                    self.assertEqual(weight, struct.unpack_from('>H', data_bytes, offset + 4)[0])
                    break
            else:
                self.fail(f'{font}: missing OS/2 weight metadata')
            self.assertIn({'type': 'reference', 'id': 'minecraft:default'}, data['providers'])
        for license in ('ofl.txt', 'plex-ofl.txt', 'jakarta-ofl.txt', 'geist-ofl.txt', 'poppins-ofl.txt'):
            self.assertIn('SIL OPEN FONT LICENSE', (ASSETS / 'velowclient/font' / license).read_text())
        self.assertIn('The Poppins Project Authors', (ASSETS / 'velowclient/font/poppins-ofl.txt').read_text())

    def test_badge_bitmap_uses_the_packaged_logo_alias(self):
        data = json.loads((ASSETS / 'velowclient/font/badge.json').read_text())
        self.assertEqual([{'type': 'bitmap', 'file': 'velowclient:font/icon.png',
                           'ascent': 7, 'height': 8, 'chars': ['\ue001']}], data['providers'])
        png = (ASSETS / 'velowclient/icon.png').read_bytes()
        self.assertEqual(b'\x89PNG\r\n\x1a\n', png[:8])
        self.assertEqual((128, 128), struct.unpack('>II', png[16:24]))

    def test_navigation_atlas_has_all_sixteen_icons(self):
        png = (ASSETS / 'velowclient/icons.png').read_bytes()
        self.assertEqual(b'\x89PNG\r\n\x1a\n', png[:8])
        self.assertEqual((16 * 32, 32), struct.unpack('>II', png[16:24]))

    def test_only_legacy_engines_use_the_runnable_batching_scope(self):
        legacy = ROOT / 'src/platform/legacy/io/github/velowgaw/velow/ui/Textures.java'
        modern = ROOT / 'src/platform/modern/io/github/velowgaw/velow/ui/Textures.java'
        native = ROOT / 'next/src/main/java/io/github/velowgaw/velow/ui/Textures.java'
        self.assertIn('g.draw(paint)', legacy.read_text())
        for source in (modern, native):
            self.assertIn('paint.run()', source.read_text())
            self.assertNotIn('g.draw(paint)', source.read_text())

    def test_separate_benchmark_driver_accepts_the_pinned_baseline_and_candidate(self):
        driver = json.loads((ROOT / 'src/smoke/resources/fabric.mod.json').read_text())
        self.assertEqual(['1.6', '${release}'], driver['depends']['velowclient'])
        self.assertEqual('${mc}', driver['depends']['minecraft'])
        self.assertEqual('velowclient_test', driver['id'])


if __name__ == '__main__':
    unittest.main()
