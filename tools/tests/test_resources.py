import hashlib
import json
from pathlib import Path
import re
import struct
import sys
import unittest

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / 'src/main/resources/assets'
sys.path.insert(0, str(ROOT / 'tools'))
import ui_art


class ResourcesTest(unittest.TestCase):
    def test_english_and_indonesian_have_the_same_nonempty_labels(self):
        translations = [json.loads((ASSETS / f'velowclient/lang/{language}.json').read_text())
                        for language in ('en_us', 'id_id')]
        self.assertEqual(set(translations[0]), set(translations[1]))
        for language in translations:
            for key, value in language.items():
                self.assertIsInstance(value, str, key)
                self.assertTrue(value.strip(), key)

    def test_every_catalog_item_has_its_own_complete_bilingual_ui_label(self):
        source = (ROOT / 'src/shared/java/io/github/velowgaw/velow/modules/CosmeticCatalog.java').read_text()
        items = re.findall(r'item\("([a-z_]+)",Slot\.[A-Z]+,"([^"]+)","([^"]+)"', source)
        self.assertEqual(10, len(items))
        translations = [json.loads((ASSETS / f'velowclient/lang/{language}.json').read_text())
                        for language in ('en_us', 'id_id')]
        for name, english, indonesian in items:
            key = 'velow.cosmetic.' + name
            self.assertEqual(english, translations[0][key], key)
            self.assertEqual(indonesian, translations[1][key], key)

    def test_wardrobe_and_engine_texture_paths_share_the_generated_asset_contract(self):
        from universal import cosmetic_assets
        generated = cosmetic_assets()
        self.assertEqual(12, len(generated))
        expected = {'assets/velowclient/textures/capes/preview.png': (160, 16),
                    'assets/velowclient/textures/cosmetics/preview.png': (512, 16)}
        for name, content in generated.items():
            dimensions = expected.get(name, (64, 32) if '/capes/' in name else (256, 256))
            self.assertEqual(b'\x89PNG\r\n\x1a\n', content[:8], name)
            self.assertEqual(dimensions, struct.unpack('>II', content[16:24]), name)

    def test_literal_percent_signs_are_escaped_for_minecraft_i18n(self):
        # Labels are passed to I18n.translate/get with no formatting arguments.
        for language in ('en_us', 'id_id'):
            labels = json.loads((ASSETS / f'velowclient/lang/{language}.json').read_text())
            for key, value in labels.items():
                self.assertNotIn('%', value.replace('%%', ''), f'{language}: {key}')

    def test_ui_fonts_and_their_licenses_are_present(self):
        # Unmodified static fonts pinned to the upstream revisions documented in tools/UI-ASSETS.md.
        for name, filename, weight, size, digest in (
                ('ui', 'jakarta-regular.ttf', 400, 11.5, 'bd6276d4060e3b1ebc45047469e0bb86b08f301ba681cdf1ceb6245ea10478d2'),
                ('heading', 'jakarta-semibold.ttf', 600, 13, '65dbcedb6596a41c30869729eb31cb57d1f5edfe365684314bba8a1994eaa4cb'),
                ('page', 'jakarta-bold.ttf', 700, 20, '5f5342ef76862b5b5365d1dff1a667629dfa484e388dd602552f647219c3870f'),
                ('mono', 'jetbrains-mono-medium.ttf', 500, 12, '31c92d01a8a08528b718a43addf0ad3df0af2ca4b7b3290a452f70f358e14d3d')):
            data = json.loads((ASSETS / f'velowclient/font/{name}.json').read_text())
            provider = data['providers'][0]
            self.assertEqual('ttf', provider['type'])
            self.assertEqual(4, provider['oversample'])
            self.assertEqual(size, provider['size'])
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
        for license in ('ofl.txt', 'plex-ofl.txt', 'jakarta-ofl.txt', 'geist-ofl.txt', 'poppins-ofl.txt', 'inter-ofl.txt', 'jetbrains-ofl.txt'):
            self.assertIn('SIL OPEN FONT LICENSE', (ASSETS / 'velowclient/font' / license).read_text())
        self.assertIn('The Poppins Project Authors', (ASSETS / 'velowclient/font/poppins-ofl.txt').read_text())
        self.assertIn('The Plus Jakarta Sans Project Authors', (ASSETS / 'velowclient/font/jakarta-ofl.txt').read_text())
        self.assertIn('The JetBrains Mono Project Authors', (ASSETS / 'velowclient/font/jetbrains-ofl.txt').read_text())

    def test_badge_bitmap_uses_the_packaged_logo_alias(self):
        data = json.loads((ASSETS / 'velowclient/font/badge.json').read_text())
        self.assertEqual([{'type': 'bitmap', 'file': 'velowclient:font/icon.png',
                           'ascent': 7, 'height': 8, 'chars': ['\ue001']}], data['providers'])
        png = (ASSETS / 'velowclient/icon.png').read_bytes()
        self.assertEqual(b'\x89PNG\r\n\x1a\n', png[:8])
        self.assertEqual((128, 128), struct.unpack('>II', png[16:24]))

    def test_baked_atlas_dimensions_match_the_shared_panel(self):
        expected = {'icons.png': (24*32, 32), 'modules.png': (64*32, 32), 'switches.png': (16*34, 34)}
        generated = ui_art.atlases()
        self.assertEqual(set(expected), set(generated))
        for name, dimensions in expected.items():
            self.assertEqual(b'\x89PNG\r\n\x1a\n', generated[name][:8], name)
            self.assertEqual(dimensions, struct.unpack('>II', generated[name][16:24]), name)

    def test_every_module_has_its_own_nonempty_monochrome_lucide_symbol(self):
        pixels = ui_art.symbols()
        shapes = set()
        for index, name in enumerate(ui_art.features()):
            mask = bytes(pixels.get((32*index+x,y),bytes(4))[3] for y in range(32) for x in range(32))
            self.assertGreater(sum(mask), 255*45, name)
            self.assertNotIn(mask, shapes, name)
            shapes.add(mask)
        self.assertEqual({ui_art.INK}, {tuple(pixel[:3]) for pixel in pixels.values()})

    def test_switch_track_and_knob_change_together_on_all_themes(self):
        pixels = ui_art.switches()
        self.assertEqual(bytes.fromhex('64748bff'), pixels[9,17])
        self.assertEqual(bytes.fromhex('262d3aff'), pixels[25,17])
        self.assertEqual(bytes.fromhex('38bdf8ff'), pixels[34+9,17])
        self.assertEqual(bytes.fromhex('ffffffff'), pixels[34+25,17])
        for start in range(0,16*34,2*34):
            self.assertNotEqual(pixels[start+9,17],pixels[start+25,17])
            self.assertNotEqual(pixels[start+34+9,17],pixels[start+34+25,17])
            self.assertNotIn((start,8),pixels)
        self.assertTrue(all(8 <= y < 26 for _,y in pixels), 'Switch alpha must stay within its 18px track')

    def test_lucide_sources_are_offline_and_licensed(self):
        self.assertEqual(24, len(ui_art.ICONS))
        self.assertEqual(len(ui_art.ICONS), len(set(ui_art.ICONS)))
        for name in set(ui_art.ART.values()) | set(ui_art.ICONS):
            source = ui_art.source(name)
            self.assertIn('stroke-width="2.25"', source, name)
            self.assertNotIn('currentColor', source, name)
            self.assertNotIn('href=', source, name)
        license = (ASSETS / 'velowclient/lucide-license.txt').read_text()
        self.assertIn('ISC License', license)
        self.assertIn('Lucide Contributors', license)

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
