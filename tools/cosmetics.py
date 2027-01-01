"""Bake original local model textures and geometry-derived wardrobe icons. Run by GitHub Actions."""
from pathlib import Path
import re

from capes import ART, png

ROOT = Path(__file__).resolve().parents[1]
GEOMETRY = ROOT / 'src/shared/java/io/github/velowgaw/velow/modules/CosmeticGeometry.java'

# Base, light, shadow and detail inks. Each local model has its own material treatment.
MATERIALS = {
    'crown': ('dcae3e', 'fff2a0', '8a502b', 'df536e'),
    'cat_ears': ('564764', 'eee0ec', '302837', 'f494b0'),
    'halo': ('f6d76c', 'ffffcf', 'bc873c', 'fff6a6'),
    'top_hat': ('2f354f', '62647b', '171d30', 'e7768d'),
    'antennae': ('5f9e91', 'a7edd3', '305e64', 'f4d577'),
    'crystal': ('7da5e8', 'd5faff', '465897', 'ce93ed'),
    'horns': ('b8a293', 'eee3d2', '654f60', 'd2b6a0'),
    'headphones': ('394b6e', '88ace1', '1f2948', '66dec9'),
    'explorer_pack': ('9d6c46', 'dbad6b', '624235', '98bd79'),
    'quiver': ('756447', 'bdab72', '423d37', 'd8d5b7'),
    'crossed_blades': ('8196b3', 'e2eefa', '3d4e73', 'cc9c61'),
    'satchel': ('a96c6c', 'e0ad99', '694152', 'ecc879'),
    'jetpack': ('637c98', 'c0d8e3', '32465c', '70e8dc'),
    'clockwork': ('b38b4c', 'f8d593', '70533e', '78c7b3'),
    'banner': ('7c4f9a', 'c78fd9', '402b67', 'f4d477'),
    'turtle_shell': ('568d65', 'acd58c', '30554a', 'e0cf8d'),
    'feather': ('dce4ed', 'ffffff', '90a5c4', 'c2def3'),
    'dragon': ('7a486a', 'c77e9a', '3d2a4b', 'eab37d'),
    'butterfly': ('6171cb', 'c4b0ef', '323f87', 'f8cf84'),
    'mechanical': ('758998', 'c3e2e5', '3b4a63', 'e8b16b'),
    'crystal_wings': ('78caca', 'd8fff2', '488292', 'a4a1ec'),
    'phoenix': ('e99353', 'fff1af', 'a3434f', 'f7c872'),
}


def models(source=None):
    """Read the same bounded box definitions consumed by the five in-game renderers."""
    source = GEOMETRY.read_text() if source is None else source
    result = {}
    for kind, name, body in re.findall(r'(define|wings)\(models,"([a-z_]+)",\s*(.*?)\);', source, re.S):
        boxes = []
        for numbers in re.findall(r'b\(([-0-9, ]+)\)', body):
            x, y, z, width, height, depth = map(int, numbers.split(','))
            if kind == 'wings':
                boxes.append((x+2, y+2, z+3, width, height, depth))
                boxes.append((-x-width-2, y+2, z+3, width, height, depth))
            else:
                boxes.append((x, y, z, width, height, depth))
        if not boxes or name in result:
            raise ValueError(f'Invalid model definition: {name}')
        result[name] = tuple(boxes)
    if set(result) != set(MATERIALS):
        raise ValueError('The baked assets and model catalog disagree')
    return result


def material(name):
    palette = [bytes.fromhex(color + 'ff') for color in MATERIALS[name]]
    index = tuple(MATERIALS).index(name)
    pixels = {}
    for y in range(64):
        for x in range(64):
            # Thin highlights follow cube edges; alternating motifs remain visible on narrow parts.
            ink = 2 if x % 8 == 0 or y % 8 == 0 else 0
            if (x + y + index) % 11 == 0:
                ink = 1
            if (x * (index % 3 + 1) - y + index) % 17 < 2:
                ink = 3
            pixels[x, y] = palette[ink]
    return pixels


def model_icon(boxes, pixels):
    min_x = min(b[0] for b in boxes)
    min_y = min(b[1] for b in boxes)
    max_x = max(b[0] + b[3] for b in boxes)
    max_y = max(b[1] + b[4] for b in boxes)
    scale = min(14 / (max_x-min_x), 14 / (max_y-min_y))
    left = (16 - (max_x-min_x)*scale) / 2
    top = (16 - (max_y-min_y)*scale) / 2
    icon = {}
    # The back/front orthographic footprint comes directly from actual cuboids, without a stock icon.
    for x, y, z, width, height, depth in sorted(boxes, key=lambda b: b[2]):
        for py in range(16):
            my = min_y + (py+.5-top) / scale
            if not y <= my < y+height:
                continue
            for px in range(16):
                mx = min_x + (px+.5-left) / scale
                if x <= mx < x+width:
                    u, v = int(mx-x+depth) % 64, int(my-y+depth) % 64
                    icon[px, py] = pixels[u, v]
    return icon


def assets():
    if len(ART) != 10 or len(MATERIALS) != 22:
        raise ValueError('Expected exactly ten capes and twenty-two wearable models')
    output, atlas = {}, {}
    for index, (_, (colors, rows)) in enumerate(ART.items()):
        palette = [bytes.fromhex(color + 'ff') for color in colors.split()]
        for y, row in enumerate(rows):
            for x, color in enumerate(row):
                atlas[index*16+3+x, y] = palette[int(color)]
    baked_models = models()
    for index, name in enumerate(MATERIALS, start=len(ART)):
        pixels = material(name)
        output[name + '.png'] = png(64, 64, pixels)
        for (x, y), pixel in model_icon(baked_models[name], pixels).items():
            atlas[index*16+x, y] = pixel
    output['preview.png'] = png(512, 16, atlas)
    return output


def bake(output):
    output.mkdir(parents=True, exist_ok=True)
    for name, content in assets().items():
        (output / name).write_bytes(content)


if __name__ == '__main__':
    bake(ROOT / 'src/main/resources/assets/velowclient/textures/cosmetics')
