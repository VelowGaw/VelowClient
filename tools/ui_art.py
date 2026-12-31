"""Draw the Velow workspace's 16px monochrome module symbols and switch states once at packaging."""
from pathlib import Path
import math
import re
from capes import png

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'src/shared/java/io/github/velowgaw/velow'
INK = (211, 220, 232)
SAMPLES = tuple((x / 4 + .125, y / 4 + .125) for y in range(4) for x in range(4))


def path(*points, width=1.45):
    segments = []
    for (x, y), (u, v) in zip(points, points[1:]):
        dx, dy = u - x, v - y
        segments.append((x, y, dx, dy, dx * dx + dy * dy))

    def contains(a, b):
        for x, y, dx, dy, d in segments:
            t = max(0, min(1, ((a - x) * dx + (b - y) * dy) / d))
            if (a - x - dx * t) ** 2 + (b - y - dy * t) ** 2 <= width ** 2 / 4:
                return True
        return False
    return contains


def ring(x, y, r, width=1.45):
    return lambda a, b: abs(math.hypot(a - x, b - y) - r) <= width / 2


def dot(x, y, r=1):
    return lambda a, b: (a - x) ** 2 + (b - y) ** 2 <= r * r


def rect(x, y, w, h):
    return path((x, y), (x+w, y), (x+w, y+h), (x, y+h), (x, y))


def line(x, y, u, v, width=1.45):
    return path((x, y), (u, v), width=width)


def rays(r, outer):
    for i in range(8):
        x, y = math.cos(i * math.pi / 4), math.sin(i * math.pi / 4)
        yield line(8+x*r, 8+y*r, 8+x*outer, 8+y*outer)


def chip():
    for offset in (5, 8, 11):
        for a, b in ((1.5, 3), (13, 14.5)):
            yield line(offset, a, offset, b)
            yield line(a, offset, b, offset)


# Coordinates are in the final 16 by 16 cell. Each symbol is drawn for the corresponding control.
ART = {
    'FPS': (path((2,12),(1.5,9),(2,6),(4,4),(6,3),(10,3),(12,4),(14,6),(14.5,9),(14,12),(2,12)),
            line(8,10,11,6),dot(8,10,1.2),dot(4.5,8,.8),dot(7,5.5,.8)),
    'COORDINATES': (path((8,14.5),(4,10),(3,7),(3,5),(5,2.5),(8,1.5),(11,2.5),(13,5),(13,7),(12,10),(8,14.5)),ring(8,6.4,1.9)),
    'DIRECTION': (ring(8,8,6.45),path((11,4.8),(9.1,9.1),(5,11.2),(6.9,6.9),(11,4.8))),
    'SPEED': (line(1.5,5,5,5),line(3,8,7,8),line(1.5,11,4,11),path((7,2),(10.5,8),(7,14)),path((11,2),(14.5,8),(11,14))),
    'PING': tuple(line(2+4*i,13,2+4*i,11-3*i,2.15) for i in range(4)),
    'MEMORY': (rect(3,3,10,10),rect(6,6,4,4),*chip()),
    'CLOCK': (ring(8,8,6.45),path((8,4),(8,8),(11,10))),
    'DAY': (rect(2,3.5,12,10.5),line(5,1.5,5,5),line(11,1.5,11,5),line(2,7,14,7),dot(5,10.5),dot(8,10.5)),
    'BIOME': (path((8,1.5),(3.5,7),(5.5,7),(2,12),(14,12),(10.5,7),(12.5,7),(8,1.5)),line(8,12,8,14.5)),
    'SERVER': (rect(2,2,12,5),rect(2,9,12,5),dot(4.5,4.5,.85),dot(4.5,11.5,.85),line(10,4.5,11.5,4.5),line(10,11.5,11.5,11.5)),
    'ARMOR': (path((2,4),(5,2),(6,5),(10,5),(11,2),(14,4),(14,8),(12,8),(12,14),(4,14),(4,8),(2,8),(2,4)),),
    'EFFECTS': (line(5,1.5,11,1.5),path((6,2),(6,6),(2,12),(3,14),(13,14),(14,12),(10,6),(10,2)),line(4,10,12,10),dot(9,12,.8)),
    'SATURATION': (path((8,5),(5,4),(2,6),(2,9),(4,13),(6,14),(8,13),(10,14),(12,13),(14,9),(14,6),(11,4),(8,5)),path((8,5),(9,2),(12,1.5)),line(5,7,4.5,9)),
    'KEYSTROKES': (rect(1.5,4,13,8.5),line(5,10,11,10),*(dot(x,7,.85) for x in (3.7,6.6,9.4,12.3))),
    'CPS': (path((7,1.5),(9,1.5),(12,3),(13,6),(13,10),(12,13),(9,14.5),(7,14.5),(4,13),(3,10),(3,6),(4,3),(7,1.5)),line(8,2,8,6.5),line(3,7,13,7)),
    'REACH': (path((2,10),(10,2),(14,6),(6,14),(2,10)),line(5,7,7,9),line(8,4,9,5)),
    'COMBO': (path((3,14),(13,4),(14,1.5),(11,2),(2,11)),line(2,8,8,14),line(2,2,6,6),line(10,10,14,14),line(9,14,14,9)),
    'PACKS': (path((1.5,5),(8,1.5),(14.5,5),(8,8.5),(1.5,5)),path((1.5,8),(8,11.5),(14.5,8)),path((1.5,11),(8,14.5),(14.5,11))),
    'ACTIVE_MODULES': tuple(s for i,n in enumerate((14,12,10)) for s in (dot(2,3+5*i),line(5,3+5*i,n,3+5*i))),
    'SPRINT': (dot(10.5,2.5,1.6),path((3,7),(5,4),(9,5),(11,8),(14,8)),path((8.5,5),(6,9),(10,11),(11,14)),path((6,9),(4,12),(1.5,12))),
    'TOGGLE_SNEAK': (dot(11,3,1.6),path((3,9),(5,5),(9,6),(11,9),(14,9)),path((5,6),(4,10),(9,10),(7,13.5),(2,13.5))),
    'ZOOM': (ring(6.5,6.5,5),line(10,10,14,14,2),line(4.5,6.5,8.5,6.5),line(6.5,4.5,6.5,8.5)),
    'NO_HURT_CAM': (rect(1.5,4,9,8),path((10.5,7),(14,5),(14,11),(10.5,9)),line(2,14,13,2)),
    'NO_BOSS_BAR': (rect(1.5,6,13,4),path((4,3),(5,4),(8,2),(11,4),(12,3)),line(4,14,12,2)),
    'CROSSHAIR': (ring(8,8,4.5),line(8,1,8,5.5),line(8,10.5,8,15),line(1,8,5.5,8),line(10.5,8,15,8),dot(8,8,.8)),
    'NO_SCOREBOARD': (rect(2,2,12,12),line(5,5,11,5),line(5,8,9,8),line(5,11,7,11),line(1,15,15,1)),
    'DAYLIGHT': (ring(8,8,3.3),*rays(5.4,6.7)),
    'AUTO_GG': (path((4,2),(12,2),(11,8),(8,10),(5,8),(4,2)),line(8,10,8,13),line(5,14,11,14),path((4,4),(1,4),(2,7),(5,8)),path((12,4),(15,4),(14,7),(11,8))),
    'QUICK_TEXT': (path((2,2.5),(14,2.5),(14,11),(8,11),(4,14),(4,11),(2,11),(2,2.5)),line(5,5.5,11,5.5),line(5,8,9,8)),
    'TOOL_WARNING': (path((8,1.5),(1.5,13.5),(14.5,13.5),(8,1.5)),line(8,6,8,9),dot(8,11.5,.9)),
    'CHAT_TIMESTAMPS': (path((5,11),(4,11),(2,14),(2,2),(12,2),(12,4)),ring(10.5,10,4.35),path((10.5,7.5),(10.5,10),(12.5,11))),
}


def features():
    source = (JAVA / 'modules/Modules.java').read_text().split('enum Feature {')[1].split(';')[0]
    return re.findall(r'(?:^|,)\s*([A-Z_]+)', source)


def symbols():
    names = features()
    if len(names) > 64 or set(names) != set(ART) or len(names) != len(ART):
        raise ValueError(f'Missing or stale module icons: {set(names) ^ set(ART)}')
    pixels = {}
    for i, name in enumerate(names):
        for y in range(16):
            for x in range(16):
                coverage = sum(any(shape(x+dx,y+dy) for shape in ART[name]) for dx,dy in SAMPLES)
                if coverage:
                    pixels[i*16+x,y] = bytes((*INK,round(coverage*255/16)))
    return pixels


def switches():
    source = (JAVA / 'Appearance.java').read_text()
    themes = re.findall(r'^\s*([A-Z]+)\((0x[\da-fA-F]+, 0x[^)]+)\)',source,re.M)
    if len(themes) != 8:
        raise ValueError('Update the switch atlas dimensions for new themes')
    pixels = {}
    for i, (name,values) in enumerate(themes):
        colors = [bytes.fromhex(value.strip()[2:]) for value in values.split(',')]
        for active in range(2):
            track = colors[7] if active else bytes.fromhex('64748b') if name == 'SLATE' else colors[6]
            ink = colors[0] if active else colors[5]
            for y in range(7,21):
                for x in range(28):
                    weight = knob = 0
                    for dx,dy in SAMPLES:
                        px,py=x+dx,y+dy-14
                        weight += (max(0,7-px,px-21)**2 + py**2 <= 49)
                        knob += ((px-(21 if active else 7))**2 + py**2 <= 25)
                    if weight:
                        rgb = [round((a*(weight-knob)+b*knob)/weight) for a,b in zip(track,ink)]
                        pixels[(2*i+active)*28+x,y]=bytes((*rgb,round(weight*255/16)))
    return pixels


if __name__ == '__main__':
    output = ROOT / 'src/main/resources/assets/velowclient'
    (output / 'modules.png').write_bytes(png(64*16,16,symbols()))
    (output / 'switches.png').write_bytes(png(16*28,28,switches()))
