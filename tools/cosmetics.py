"""Bake original local model textures and geometry-derived wardrobe icons. Run by GitHub Actions."""
from pathlib import Path
import re
import math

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
    """Read bounds of the same solids consumed by the cached runtime mesh. Icons are small silhouettes."""
    source = GEOMETRY.read_text() if source is None else source
    result = {}
    for kind, name, body in re.findall(r'(define|wings)\(models,"([a-z_]+)",\s*(.*?)\);', source, re.S):
        boxes = []
        for numbers in re.findall(r'(?:b|e|cy|cx|cz|ry|rz|g|ear|hl|hr|f|bl|br|root|wf|wd|wb|wm|wc|wp|vane|shard|az|cloth|hem|sct)\(([-0-9, ]+)\)', body):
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


TEXTURE_SIZE = 256


def material(name):
    """Opaque, continuous gradients: no random pixels, checkerboard noise or one-pixel highlights."""
    base, light, shadow, detail = [tuple(bytes.fromhex(color)) for color in MATERIALS[name]]
    metal = name in {'crown', 'halo', 'crossed_blades', 'jetpack', 'clockwork', 'mechanical'}
    crystal = name in {'crystal', 'crystal_wings', 'dragon', 'phoenix'}
    pixels = {}
    horizontal = [math.exp(-((x/(TEXTURE_SIZE-1)-.30)/.32)**2) for x in range(TEXTURE_SIZE)]
    for y in range(TEXTURE_SIZE):
        v = y/(TEXTURE_SIZE-1)
        fold = math.sin(v*math.pi*3)*(.025 if metal or crystal else .045)
        stripe = .52+.12*math.sin(v*math.pi)
        for x in range(TEXTURE_SIZE):
            u = x/(TEXTURE_SIZE-1)
            brightness = min(1, max(0, .17+.40*(1-v)+.25*horizontal[x]+fold))
            if brightness < .5:
                color = [shadow[c]+(base[c]-shadow[c])*brightness*2 for c in range(3)]
            else:
                color = [base[c]+(light[c]-base[c])*(brightness-.5)*2 for c in range(3)]
            # A broad material accent remains smooth across adjacent texels at native resolution.
            accent = math.exp(-((u-stripe)/(.09 if metal else .16))**2)*(.28 if crystal else .13)
            pixels[x, y] = bytes(round(color[c]*(1-accent)+detail[c]*accent) for c in range(3))+b'\xff'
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
    # The tiny atlas cell uses the bounded front/back footprint; the wardrobe mannequin renders the full mesh.
    for x, y, z, width, height, depth in sorted(boxes, key=lambda b: b[2]):
        for py in range(16):
            my = min_y + (py+.5-top) / scale
            if not y <= my < y+height:
                continue
            for px in range(16):
                mx = min_x + (px+.5-left) / scale
                if x <= mx < x+width:
                    u = min(TEXTURE_SIZE-1, int((mx-x)/width*(TEXTURE_SIZE-1)))
                    v = min(TEXTURE_SIZE-1, int((my-y)/height*(TEXTURE_SIZE-1)))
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
        output[name + '.png'] = png(TEXTURE_SIZE, TEXTURE_SIZE, pixels)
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
