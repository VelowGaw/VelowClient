"""Verify exact-JAR local player cosmetic frames; this does not establish peer or hardware support."""
from functools import lru_cache
import hashlib
from io import BytesIO
import json
from pathlib import Path
import struct
import zlib

from PIL import Image, ImageChops
from universal import RELEASE_TARGETS, java_level

EVIDENCE = 'All 32 local cosmetics rendered in third person; independent slots, poses, equipment/visibility guards and Vanilla restoration passed'
MEASUREMENT = 'Real production-JAR third-person PNGs and player-region pixel differences; CI software rendering, not physical-device or GPU performance evidence'
PEER_SCOPE = 'Local-player render only; peer synchronization is not implemented or claimed'
DIMENSIONS = (1920, 1080)
CATALOG = (
    ('velocity', 'CAPE'),
    ('aurora', 'CAPE'),
    ('ember', 'CAPE'),
    ('lunar', 'CAPE'),
    ('tidal', 'CAPE'),
    ('verdant', 'CAPE'),
    ('solar', 'CAPE'),
    ('prism', 'CAPE'),
    ('glacier', 'CAPE'),
    ('circuit', 'CAPE'),
    ('crown', 'HEAD'),
    ('cat_ears', 'HEAD'),
    ('halo', 'HEAD'),
    ('top_hat', 'HEAD'),
    ('antennae', 'HEAD'),
    ('crystal', 'HEAD'),
    ('horns', 'HEAD'),
    ('headphones', 'HEAD'),
    ('explorer_pack', 'BACK'),
    ('quiver', 'BACK'),
    ('crossed_blades', 'BACK'),
    ('satchel', 'BACK'),
    ('jetpack', 'BACK'),
    ('clockwork', 'BACK'),
    ('banner', 'BACK'),
    ('turtle_shell', 'BACK'),
    ('feather', 'WINGS'),
    ('dragon', 'WINGS'),
    ('butterfly', 'WINGS'),
    ('mechanical', 'WINGS'),
    ('crystal_wings', 'WINGS'),
    ('phoenix', 'WINGS'),
)


def _scenarios():
    scenarios = []
    def add(name, view, guard='NORMAL', items=(), reference=None, expect='BASELINE', slot=None):
        row = dict(name=name, view=view, guard=guard, itemIds=list(items), reference=reference, expect=expect)
        if slot is not None:
            row['slot'] = slot
        scenarios.append(row)
    for view in ('FRONT', 'BACK'):
        add('vanilla-'+view+'-a', view)
        add('vanilla-'+view, view, reference='vanilla-'+view+'-a')
    for name, slot in CATALOG:
        view = 'FRONT' if slot == 'HEAD' else 'BACK'
        add('item-'+name, view, items=(name,), reference='vanilla-'+view, expect='VISIBLE', slot=slot)
    all_slots = ('velocity', 'crown', 'explorer_pack', 'feather')
    add('independent-all-slots', 'BACK', items=all_slots, reference='vanilla-BACK', expect='VISIBLE')
    for guard in ('CROUCH', 'LOOK'):
        view = 'FRONT' if guard == 'LOOK' else 'BACK'
        baseline = 'pose-'+guard+'-baseline'
        add(baseline, view, guard)
        add('pose-'+guard, view, guard, all_slots, baseline, 'VISIBLE')
    for guard in ('HELMET', 'CHEST', 'ELYTRA', 'INVISIBLE', 'SPECTATOR', 'FIRST_PERSON'):
        view = 'FRONT' if guard == 'HELMET' else 'BACK'
        items = {'HELMET': ('crown',), 'CHEST': ('explorer_pack', 'feather'),
                 'ELYTRA': ('velocity', 'explorer_pack', 'feather')}.get(guard, ('crown', 'explorer_pack', 'feather'))
        baseline = 'guard-'+guard+'-baseline'
        add(baseline, view, guard)
        add('guard-'+guard, view, guard, items, baseline, 'HIDDEN')
    for view in ('FRONT', 'BACK'):
        add('restored-'+view, view, reference='vanilla-'+view, expect='HIDDEN')
    return tuple(scenarios)


SCENARIOS = _scenarios()
FRAME_NAMES = tuple(row['name'] for row in SCENARIOS)
PICTURES = tuple('cosmetic-render-'+name.lower() for name in FRAME_NAMES)


def _unique(pairs):
    result = {}
    for key, value in pairs:
        if key in result:
            raise ValueError('Duplicate cosmetic evidence JSON key: '+key)
        result[key] = value
    return result


def _nonfinite(value):
    raise ValueError('Nonfinite cosmetic evidence JSON value: '+value)


@lru_cache(maxsize=128)
def _frame(data):
    if len(data) > 32*1024*1024 or data[:8] != b'\x89PNG\r\n\x1a\n':
        raise ValueError('Invalid cosmetic screenshot PNG')
    offset, header, idat, ended = 8, None, False, False
    while offset < len(data):
        if offset+12 > len(data):
            raise ValueError('Truncated cosmetic screenshot PNG')
        size, kind = struct.unpack_from('>I4s', data, offset)
        end = offset+12+size
        if end > len(data):
            raise ValueError('Truncated cosmetic screenshot PNG chunk')
        payload = data[offset+8:end-4]
        crc = struct.unpack_from('>I', data, end-4)[0]
        if zlib.crc32(kind+payload) != crc:
            raise ValueError('Invalid cosmetic screenshot PNG CRC')
        if header is None and kind != b'IHDR':
            raise ValueError('Missing cosmetic screenshot PNG header')
        if kind == b'IHDR':
            if header is not None or size != 13:
                raise ValueError('Invalid cosmetic screenshot PNG header')
            header = struct.unpack('>IIBBBBB', payload)
            if header[:2] != DIMENSIONS or header[2] != 8 or header[3] not in (2, 6) or header[4:] != (0, 0, 0):
                raise ValueError('Cosmetic screenshot dimensions or RGB encoding differ from the original framebuffer')
        elif kind == b'IDAT':
            idat = True
        elif kind == b'IEND':
            if size or not idat or end != len(data):
                raise ValueError('Invalid cosmetic screenshot PNG end')
            ended = True
        offset = end
    if not ended:
        raise ValueError('Incomplete cosmetic screenshot PNG')
    try:
        with Image.open(BytesIO(data)) as image:
            image.load()
            if image.size != DIMENSIONS or image.mode not in ('RGB', 'RGBA'):
                raise ValueError('Invalid decoded cosmetic screenshot')
            width, height = image.size
            roi = image.convert('RGB').crop((width*3//10, height//5, width*7//10, height*9//10))
    except (OSError, SyntaxError) as failure:
        raise ValueError('Undecodable cosmetic screenshot PNG') from failure
    return roi, hashlib.sha256(roi.tobytes()).hexdigest()


def _different(image, baseline):
    red, green, blue = ImageChops.difference(image, baseline).split()
    maximum = ImageChops.lighter(ImageChops.lighter(red, green), blue)
    return sum(maximum.histogram()[21:])


def verify(report, game, minecraft, sha256):
    prefix = minecraft+': cosmetic render evidence: '
    expected_top = {'schema', 'engine', 'sourceJarSha256', 'java', 'catalogCount', 'renderedItemCount',
                    'independentSlots', 'restoredVanilla', 'passed', 'measurement', 'peerCosmetics', 'frames'}
    if type(report) is not dict or set(report) != expected_top or minecraft not in RELEASE_TARGETS:
        raise ValueError(prefix+'invalid report schema')
    for key, expected in (('schema', 1), ('java', java_level(minecraft)), ('catalogCount', 32), ('renderedItemCount', 32)):
        if type(report.get(key)) is not int or report[key] != expected:
            raise ValueError(prefix+'incorrect '+key)
    if report['engine'] != minecraft or report['sourceJarSha256'] != sha256:
        raise ValueError(prefix+'wrong engine or production JAR provenance')
    if any(report[key] is not True for key in ('independentSlots', 'restoredVanilla', 'passed')):
        raise ValueError(prefix+'independent slots or Vanilla restoration did not pass')
    if report['measurement'] != MEASUREMENT or report['peerCosmetics'] != PEER_SCOPE:
        raise ValueError(prefix+'local rendering measurement scope changed')
    frames = report['frames']
    if type(frames) is not list or len(frames) != 55:
        raise ValueError(prefix+'need all 55 original player frames')
    baselines, noise, item_images = {}, {}, set()
    for record, expected, picture in zip(frames, SCENARIOS, PICTURES):
        if type(record) is not dict:
            raise ValueError(prefix+'invalid frame record')
        required = set(expected)-{'reference'} | {'file', 'sha256', 'width', 'height', 'changedPixels', 'noiseThreshold', 'passed'}
        if not required.issubset(record) or set(record)-required-{'reference'}:
            raise ValueError(prefix+'incorrect frame fields')
        for key, value in expected.items():
            if record.get(key) != value:
                raise ValueError(prefix+'wrong catalog item, slot, guard, pose or reference: '+expected['name'])
        if record['file'] != picture+'.png' or record['passed'] is not True:
            raise ValueError(prefix+'wrong original screenshot path or failed frame')
        if any(type(record[key]) is not int for key in ('width', 'height', 'changedPixels', 'noiseThreshold')) \
                or (record['width'], record['height']) != DIMENSIONS:
            raise ValueError(prefix+'wrong screenshot dimensions or pixel count types')
        try:
            data = (Path(game)/record['file']).read_bytes()
        except OSError as failure:
            raise ValueError(prefix+'missing original screenshot: '+record['file']) from failure
        if record['sha256'] != hashlib.sha256(data).hexdigest():
            raise ValueError(prefix+'screenshot hash differs: '+record['file'])
        image, region_hash = _frame(data)
        reference = expected['reference']
        difference = _different(image, baselines[reference]) if reference is not None else 0
        threshold = max(12, noise[reference]*3) if reference is not None else 0
        if record['changedPixels'] != difference or record['noiseThreshold'] != threshold:
            raise ValueError(prefix+'recomputed player pixels or noise threshold differ: '+expected['name'])
        expect = expected['expect']
        if expect == 'VISIBLE' and difference <= threshold:
            raise ValueError(prefix+'item or pose did not visibly render: '+expected['name'])
        if expect == 'HIDDEN' and difference > max(64, threshold):
            raise ValueError(prefix+'equipment/visibility guard or Vanilla restoration failed: '+expected['name'])
        if expect == 'BASELINE':
            if difference > 96:
                raise ValueError(prefix+'baseline scene is moving')
            baselines[expected['name']] = image
            noise[expected['name']] = difference
        if expected['name'].startswith('item-'):
            if region_hash in item_images:
                raise ValueError(prefix+'duplicate player image for distinct catalog items')
            item_images.add(region_hash)
    return {'raw': report, 'summary': {'catalog_items': 32, 'frames': 55, 'guards': 6, 'poses': 2,
                                     'independent_slots': True, 'restored_vanilla': True, 'local_player_only': True}}


def measurement(game, minecraft, sha256):
    try:
        text = (Path(game)/'cosmetics-render-check.json').read_text()
    except OSError as failure:
        raise ValueError(minecraft+': missing cosmetic render evidence report') from failure
    try:
        report = json.loads(text, object_pairs_hook=_unique, parse_constant=_nonfinite)
    except (ValueError, TypeError) as failure:
        raise ValueError(minecraft+': invalid cosmetic render evidence JSON') from failure
    return verify(report, game, minecraft, sha256)
