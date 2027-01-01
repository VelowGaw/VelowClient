"""Contracts for the local collection, bounded model assets and exact wardrobe previews."""
import hashlib
from pathlib import Path
import re
import struct
import sys
import tempfile
import unittest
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
    def test_asset_order_matches_exactly_the_thirty_two_runtime_definitions(self):
        source = (ROOT / 'src/shared/java/io/github/velowgaw/velow/modules/CosmeticCatalog.java').read_text()
        definitions = re.findall(r'item\("([a-z_]+)",Slot\.([A-Z]+),[^\n]+?,([0-9]+)\)', source)
        self.assertEqual(32, len(definitions))
        self.assertEqual(list(range(32)), [int(index) for _, _, index in definitions])
        self.assertEqual([*capes.ART, *cosmetics.MATERIALS], [name for name, _, _ in definitions])
        self.assertEqual([10, 8, 8, 6], [sum(slot == wanted for _, slot, _ in definitions)
                                       for wanted in ('CAPE', 'HEAD', 'BACK', 'WINGS')])
        self.assertEqual(('velocity', 'aurora', 'ember', 'lunar'), tuple(capes.ART)[:4])

    def test_all_twenty_two_model_textures_are_distinct_opaque_and_mesh_sized(self):
        generated = cosmetics.assets()
        self.assertEqual({name+'.png' for name in cosmetics.MATERIALS} | {'preview.png'}, set(generated))
        hashes = set()
        for name in cosmetics.MATERIALS:
            width, height, pixels = rgba(generated[name+'.png'])
            self.assertEqual((256, 256), (width, height), name)
            self.assertEqual({255}, set(pixels[3::4]), name)
            self.assertNotIn(hashlib.sha256(pixels).digest(), hashes, name)
            hashes.add(hashlib.sha256(pixels).digest())

    def test_material_gradients_have_many_colors_without_single_pixel_noise(self):
        for name, data in cosmetics.assets().items():
            if name == 'preview.png':
                continue
            width, height, pixels = rgba(data)
            colors = {pixels[i:i+3] for i in range(0, len(pixels), 4)}
            self.assertGreater(len(colors), 256, name)
            for y in range(height):
                for x in range(width):
                    current = (y*width+x)*4
                    for other in ((current+4,) if x+1 < width else ()) + ((current+width*4,) if y+1 < height else ()):
                        self.assertLessEqual(max(abs(pixels[current+c]-pixels[other+c]) for c in range(3)), 5, name)

    def test_all_thirty_two_atlas_cells_are_nonempty_distinct_and_inside_the_atlas(self):
        width, height, pixels = rgba(cosmetics.assets()['preview.png'])
        self.assertEqual((512, 16), (width, height))
        icons = set()
        for index, name in enumerate((*capes.ART, *cosmetics.MATERIALS)):
            cell = b''.join(pixels[(y*width+index*16)*4:(y*width+index*16+16)*4] for y in range(16))
            self.assertGreater(sum(alpha != 0 for alpha in cell[3::4]), 15, name)
            self.assertNotIn(cell, icons, name)
            icons.add(cell)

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

    def test_icons_use_the_same_bounded_runtime_geometry_and_mirrored_wings(self):
        models = cosmetics.models()
        self.assertEqual(22, len(models))
        shapes = set()
        for name, boxes in models.items():
            self.assertGreater(len(boxes), 0, name)
            self.assertLessEqual(len(boxes), 32, name)
            self.assertNotIn(boxes, shapes, name)
            shapes.add(boxes)
            for x, y, z, width, height, depth in boxes:
                self.assertTrue(0 < width <= 16 and 0 < height <= 16 and 0 < depth <= 16, name)
                self.assertTrue(-24 <= x < x+width <= 24 and -24 <= y < y+height <= 24, name)
                self.assertTrue(-24 <= z < z+depth <= 24, name)
                self.assertLessEqual(2*(width+depth), 64, name)
                self.assertLessEqual(height+depth, 64, name)
            if name in tuple(cosmetics.MATERIALS)[16:]:
                self.assertEqual(0, len(boxes) % 2)
                for left, right in zip(boxes[::2], boxes[1::2]):
                    self.assertEqual(-left[0]-left[3], right[0], name)
                    self.assertEqual(left[1:], right[1:], name)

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

    def test_geometry_and_asset_drift_is_rejected_even_under_python_optimizations(self):
        source = cosmetics.GEOMETRY.read_text()
        with self.assertRaisesRegex(ValueError, 'disagree'):
            cosmetics.models(source.replace('models,"crown"', 'models,"unlisted"'))


if __name__ == '__main__':
    unittest.main()
