"""Bake vendored Lucide glyphs and 34x18 switches once in GitHub Actions, never during gameplay."""
import io
import re
from pathlib import Path
from capes import png

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'src/shared/java/io/github/velowgaw/velow'
INK = (226, 232, 240)
# Fixed ordering is the shared Panel.icon ABI; each 32px cell renders at 16 logical pixels.
ICONS = ("sliders-horizontal","gauge","users","activity","palette","box","cloud","layers","target","monitor","layout-grid","moon","x","check","zap","battery","search","settings","chevron-down","chevron-up","gamepad-2","shirt","globe","package",)
ART = {
    "ACTIVE_MODULES": "list-ordered",
    "ARMOR": "shield",
    "AUTO_GG": "trophy",
    "BIOME": "tree-pine",
    "BLOCK_OVERLAY": "box",
    "CHAT_TIMESTAMPS": "messages-square",
    "CLOCK": "clock",
    "COMBO": "swords",
    "COORDINATES": "map-pin",
    "CPS": "mouse",
    "CROSSHAIR": "crosshair",
    "DAY": "calendar",
    "DAYLIGHT": "sun",
    "DIRECTION": "compass",
    "EFFECTS": "flask-conical",
    "FPS": "gauge",
    "KEYSTROKES": "keyboard",
    "MEMORY": "cpu",
    "NO_BOSS_BAR": "crown",
    "NO_HURT_CAM": "video-off",
    "NO_SCOREBOARD": "panel-right-close",
    "PACKS": "layers",
    "PING": "signal",
    "QUICK_TEXT": "message-square",
    "REACH": "ruler",
    "SATURATION": "apple",
    "SERVER": "server",
    "SPEED": "chevrons-right",
    "SPRINT": "footprints",
    "TOGGLE_SNEAK": "arrow-down-to-line",
    "TOOL_WARNING": "wrench",
    "ZOOM": "zoom-in"
}
SAMPLES = tuple((x / 4 + .125, y / 4 + .125) for y in range(4) for x in range(4))


def features():
    source = (JAVA / 'modules/Modules.java').read_text().split('enum Feature {')[1].split(';')[0]
    names = re.findall(r'(?:^|,)\s*([A-Z_]+)', source)
    if len(names) > 64 or set(names) != set(ART) or len(names) != len(ART):
        raise ValueError(f'Missing or stale module icons: {set(names) ^ set(ART)}')
    return names


def source(name):
    svg = (ROOT / 'tools/lucide' / (name + '.svg')).read_text()
    if 'viewBox="0 0 24 24"' not in svg or 'stroke-width="2"' not in svg:
        raise ValueError(f'Unexpected SVG geometry: {name}')
    # 2.25 / 24 * 16 gives a 1.5px logical stroke; SVG parsing stays in the packaging job.
    return svg.replace('stroke-width="2"', 'stroke-width="2.25"').replace('currentColor', '#e2e8f0')


def symbols(names=None):
    import cairosvg
    from PIL import Image
    if names is None:
        names = [ART[name] for name in features()]
    result = {}
    shapes = set()
    for i, name in enumerate(names):
        rendered = cairosvg.svg2png(bytestring=source(name).encode(), output_width=64, output_height=64)
        with Image.open(io.BytesIO(rendered)) as image:
            mask = image.getchannel('A').resize((32, 32), Image.Resampling.BOX).tobytes()
        if mask in shapes or sum(mask) < 255 * 45:
            raise ValueError(f'Empty or duplicate icon: {name}')
        shapes.add(mask)
        for j, opacity in enumerate(mask):
            if opacity:
                result[i * 32 + j % 32, j // 32] = bytes((*INK, opacity))
    return result


def switches():
    themes = re.findall(r'^\s*([A-Z]+)\((0x[\da-fA-F]+, 0x[^)]+)\)',
                        (JAVA / 'Appearance.java').read_text(), re.M)
    if len(themes) != 8:
        raise ValueError('Update the switch atlas dimensions for new themes')
    pixels = {}
    for i, (name, values) in enumerate(themes):
        colors = [bytes.fromhex(value.strip()[2:]) for value in values.split(',')]
        for active in range(2):
            track = colors[7] if active else bytes.fromhex('262d3a') if name == 'SLATE' else colors[3]
            knob = bytes.fromhex('ffffff') if active else bytes.fromhex('64748b') if name == 'SLATE' else colors[6]
            # A 34-square texture cell contains the 34x18 track centered at y=17; no runtime halo.
            for y in range(8, 26):
                for x in range(34):
                    weight = dot = 0
                    for dx, dy in SAMPLES:
                        px, py = x + dx, y + dy - 17
                        weight += (max(0, 9-px, px-25)**2 + py**2 <= 81)
                        dot += ((px-(25 if active else 9))**2 + py**2 <= 36)
                    if weight:
                        rgb = [round((a*(weight-dot)+b*dot)/weight) for a,b in zip(track,knob)]
                        pixels[(2*i+active)*34+x,y] = bytes((*rgb,round(weight*255/16)))
    return pixels


def atlases():
    return {'modules.png': png(64*32, 32, symbols()),
            'icons.png': png(len(ICONS)*32, 32, symbols(ICONS)),
            'switches.png': png(16*34, 34, switches())}


if __name__ == '__main__':
    output = ROOT / 'src/main/resources/assets/velowclient'
    for name, data in atlases().items():
        (output / name).write_bytes(data)
