"""Contracts for the ten retained capes and the cape-only wardrobe atlas."""
from pathlib import Path
import re
import struct
import sys
import tempfile
import unittest
from unittest.mock import patch
import zlib

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'tools'))
import capes
import cosmetics


def rgba(data):
    if data[:8] != b'\x89PNG\r\n\x1a\n':
        raise ValueError('Not PNG')
    width, height, depth, kind, _, _, _ = struct.unpack('>IIBBBBB', data[16:29])
    if (depth, kind) != (8, 6):
        raise ValueError('Expected RGBA8')
    compressed, offset = bytearray(), 8
    while offset < len(data):
        size = struct.unpack_from('>I', data, offset)[0]
        if data[offset+4:offset+8] == b'IDAT':
            compressed.extend(data[offset+8:offset+8+size])
        offset += size + 12
    rows = zlib.decompress(compressed)
    if len(rows) != height*(width*4+1):
        raise ValueError('Invalid row dimensions')
    pixels = []
    for y in range(height):
        start = y*(width*4+1)
        if rows[start] != 0:
            raise ValueError('Unexpected PNG filter')
        pixels.extend(rows[start+1:start+1+width*4])
    return width, height, bytes(pixels)


class CosmeticsTest(unittest.TestCase):
    def test_asset_order_matches_exactly_the_ten_cape_runtime_definitions(self):
        source = (ROOT / 'src/shared/java/io/github/velowgaw/velow/modules/CosmeticCatalog.java').read_text()
        definitions = re.findall(r'item\(\s*"([a-z_]+)"\s*,\s*Slot\.([A-Z]+)\s*,[^\n]+?,\s*([0-9]+)\s*\)', source)
        self.assertEqual(10, len(definitions))
        self.assertEqual(list(range(10)), [int(index) for _, _, index in definitions])
        self.assertEqual(list(capes.ART), [name for name, _, _ in definitions])
        self.assertEqual({'CAPE'}, {slot for _, slot, _ in definitions})
        self.assertEqual(('velocity', 'aurora', 'ember', 'lunar'), tuple(capes.ART)[:4])

    def test_only_the_cape_preview_atlas_is_generated(self):
        self.assertEqual({'preview.png'}, set(cosmetics.assets()))
        self.assertEqual((512, 16), rgba(cosmetics.assets()['preview.png'])[:2])

    def test_all_ten_cape_cells_are_nonempty_and_distinct(self):
        width, height, pixels = rgba(cosmetics.assets()['preview.png'])
        self.assertEqual((512, 16), (width, height))
        icons = set()
        for index, name in enumerate(capes.ART):
            cell = b''.join(pixels[(y*width+index*16)*4:(y*width+index*16+16)*4] for y in range(16))
            self.assertEqual(160, sum(alpha != 0 for alpha in cell[3::4]), name)
            self.assertNotIn(cell, icons, name)
            icons.add(cell)

    def test_retired_accessory_cells_are_fully_transparent(self):
        width, height, pixels = rgba(cosmetics.assets()['preview.png'])
        for y in range(height):
            self.assertEqual(bytes((width-160)*4), pixels[(y*width+160)*4:(y*width+width)*4])

    def test_cape_atlas_cells_contain_the_exact_in_game_face_pixels(self):
        width, _, atlas = rgba(cosmetics.assets()['preview.png'])
        for index, (name, (colors, rows)) in enumerate(capes.ART.items()):
            self.assertEqual(16, len(rows), name)
            palette = [bytes.fromhex(color+'ff') for color in colors.split()]
            for y, row in enumerate(rows):
                self.assertEqual(10, len(row), name)
                for x, color in enumerate(row):
                    start = (y*width+index*16+3+x)*4
                    self.assertEqual(palette[int(color)], atlas[start:start+4], name)

    def test_bake_outputs_exactly_the_bundled_resources_and_is_reproducible(self):
        expected = cosmetics.assets()
        self.assertEqual(expected, cosmetics.assets())
        with tempfile.TemporaryDirectory() as directory:
            output = Path(directory)
            capes.bake(output/'capes')
            cosmetics.bake(output/'cosmetics')
            self.assertEqual({name+'.png' for name in capes.ART} | {'preview.png'},
                             {file.name for file in (output/'capes').iterdir()})
            self.assertEqual(set(expected), {file.name for file in (output/'cosmetics').iterdir()})
            for name, content in expected.items():
                self.assertEqual(content, (output/'cosmetics'/name).read_bytes())
            for name in capes.ART:
                self.assertEqual((64, 32), rgba((output/'capes'/f'{name}.png').read_bytes())[:2])

    def test_reusing_generated_directory_removes_retired_textures_and_metadata(self):
        with tempfile.TemporaryDirectory() as directory:
            output = Path(directory)
            for name in ('crown.png', 'dragon.png', 'headphones.png', 'unknown_retired.png'):
                (output/name).write_bytes(b'retired')
                (output/(name+'.mcmeta')).write_text('{}')
            (output/'preview.png').write_bytes(b'stale atlas')
            cosmetics.bake(output)
            self.assertEqual({'preview.png'}, {file.name for file in output.iterdir()})
            self.assertEqual(cosmetics.assets()['preview.png'], (output/'preview.png').read_bytes())
            cosmetics.bake(output)
            self.assertEqual({'preview.png'}, {file.name for file in output.iterdir()})

    def test_unexpected_cape_count_and_malformed_face_are_rejected_without_assert(self):
        with patch.dict(capes.ART, {'retired': next(iter(capes.ART.values()))}):
            with self.assertRaisesRegex(ValueError, 'ten bundled capes'):
                cosmetics.assets()
        palette, _ = capes.ART['velocity']
        with patch.dict(capes.ART, {'velocity': (palette, ('0',))}):
            with self.assertRaisesRegex(ValueError, '10x16'):
                cosmetics.assets()


if __name__ == '__main__':
    unittest.main()
