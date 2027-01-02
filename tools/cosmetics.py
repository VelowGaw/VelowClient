"""Bake the cape-only wardrobe atlas. Original cape artwork is owned by capes.py."""
from pathlib import Path

from capes import ART, png

ROOT = Path(__file__).resolve().parents[1]
PREVIEW_WIDTH, PREVIEW_HEIGHT, PREVIEW_CELL = 512, 16, 16


def assets():
    """Keep the ten saved cape indices and leave retired accessory cells transparent."""
    if len(ART) != 10:
        raise ValueError('Expected exactly ten bundled capes')
    atlas = {}
    for index, (name, (colors, rows)) in enumerate(ART.items()):
        palette = [bytes.fromhex(color + 'ff') for color in colors.split()]
        if len(rows) != 16 or any(len(row) != 10 for row in rows):
            raise ValueError(f'{name}: a cape face must be 10x16')
        for y, row in enumerate(rows):
            for x, color in enumerate(row):
                atlas[index * PREVIEW_CELL + 3 + x, y] = palette[int(color)]
    return {'preview.png': png(PREVIEW_WIDTH, PREVIEW_HEIGHT, atlas)}


def bake(output):
    """Remove retired generated wearable textures when reusing a resource directory."""
    output.mkdir(parents=True, exist_ok=True)
    generated = assets()
    for previous in output.glob('*.png'):
        if previous.name not in generated:
            previous.unlink()
            previous.with_name(previous.name + '.mcmeta').unlink(missing_ok=True)
    for name, content in generated.items():
        (output / name).write_bytes(content)


if __name__ == '__main__':
    bake(ROOT / 'src/main/resources/assets/velowclient/textures/cosmetics')
