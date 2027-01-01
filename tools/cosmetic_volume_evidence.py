"""Validate original three-angle accessory PNGs; visual quality and hardware gains remain separate."""
import hashlib
import json
from pathlib import Path
import re

from cosmetic_evidence import CATALOG, DIMENSIONS, _frame, _different, _unique, _nonfinite
from universal import RELEASE_TARGETS, java_level

VIEWS = ('FRONT', 'SIDE', 'BACK')
ACCESSORIES = tuple((item, slot) for item, slot in CATALOG if slot != 'CAPE')
MEASUREMENT = 'Fixed-time front, side and back production-JAR PNGs show accessory silhouettes and depth; occluded views retain raw differences. CI software rendering does not establish FPS, GPU cost or physical-device performance'


def _scenarios():
    rows = []
    for view in VIEWS:
        prefix = view.lower()
        a, b = prefix + '-vanilla-a', prefix + '-vanilla-b'
        rows.append(dict(name=a, view=view, itemId=None, slot=None, reference=None, expect='BASELINE'))
        rows.append(dict(name=b, view=view, itemId=None, slot=None, reference=a, expect='BASELINE'))
        for item, slot in ACCESSORIES:
            visible = view == 'SIDE' or view == 'FRONT' and slot == 'HEAD' or view == 'BACK' and slot in ('BACK', 'WINGS')
            rows.append(dict(name=prefix + '-item-' + item, view=view, itemId=item, slot=slot,
                             reference=b, expect='VISIBLE' if visible else 'SAMPLE'))
        rows.append(dict(name=prefix + '-restored', view=view, itemId=None, slot=None, reference=b, expect='HIDDEN'))
    return tuple(rows)


SCENARIOS = _scenarios()
PICTURES = tuple('cosmetic-volume-' + row['name'] for row in SCENARIOS)
TOP_KEYS = {'schema', 'engine', 'java', 'sourceJarSha256', 'accessoryCount', 'views', 'seconds',
            'reducedMotion', 'measurement', 'frames', 'passed'}
FRAME_KEYS = {'name', 'view', 'itemId', 'slot', 'reference', 'file', 'sha256', 'width', 'height',
              'changedPixels', 'noiseThreshold', 'expect', 'passed'}


def verify(report, game, minecraft, sha256):
    prefix = minecraft + ': cosmetic volume evidence: '
    def fail(message):
        raise ValueError(prefix + message)
    if minecraft not in RELEASE_TARGETS or not isinstance(sha256, str) or not re.fullmatch(r'[0-9a-f]{64}', sha256):
        fail('invalid expected engine or JAR')
    if type(report) is not dict or set(report) != TOP_KEYS:
        fail('invalid report schema')
    for key, expected in (('schema', 1), ('java', java_level(minecraft)), ('accessoryCount', 22)):
        if type(report[key]) is not int or report[key] != expected:
            fail('wrong ' + key)
    if report['engine'] != minecraft or report['sourceJarSha256'] != sha256:
        fail('wrong engine or exact production JAR')
    if report['views'] != list(VIEWS) or type(report['views']) is not list:
        fail('wrong three-angle sequence')
    if type(report['seconds']) not in (float, int) or report['seconds'] != 0 or report['reducedMotion'] is not False:
        fail('wrong fixed animation pose')
    if report['measurement'] != MEASUREMENT or report['passed'] is not True:
        fail('wrong scope or failed evidence')
    frames = report['frames']
    if type(frames) is not list or len(frames) != 75:
        fail('need all 75 original three-angle frames')
    references, noise, side_hashes = {}, {}, set()
    for row, expected, picture in zip(frames, SCENARIOS, PICTURES):
        if type(row) is not dict or set(row) != FRAME_KEYS:
            fail('wrong frame fields')
        if any(row[key] != value or type(row[key]) is not type(value) for key, value in expected.items()):
            fail('wrong angle, item, slot, reference or visibility requirement: ' + expected['name'])
        if row['file'] != picture + '.png' or row['passed'] is not True:
            fail('wrong original PNG path or failed frame')
        if any(type(row[key]) is not int for key in ('width', 'height', 'changedPixels', 'noiseThreshold')) \
                or (row['width'], row['height']) != DIMENSIONS:
            fail('wrong framebuffer dimensions or pixel types')
        try:
            data = (Path(game) / row['file']).read_bytes()
        except OSError as error:
            raise ValueError(prefix + 'missing original volume screenshot: ' + row['file']) from error
        if row['sha256'] != hashlib.sha256(data).hexdigest():
            fail('volume screenshot hash differs: ' + row['file'])
        image, region_hash = _frame(data)
        reference, view = expected['reference'], expected['view']
        changed = 0 if reference is None else _different(image, references[reference])
        threshold = 0 if reference is None else 96 if expected['expect'] == 'BASELINE' else max(12, 3 * noise[view])
        if (row['changedPixels'], row['noiseThreshold']) != (changed, threshold):
            fail('recomputed volume pixels or noise threshold differ: ' + expected['name'])
        if expected['expect'] == 'BASELINE':
            if changed > 96:
                fail('volume control scene is moving')
            references[expected['name']] = image
            if reference is not None:
                noise[view] = changed
        elif expected['expect'] == 'VISIBLE' and changed <= threshold:
            fail('required side or primary-view accessory is not visible: ' + expected['name'])
        elif expected['expect'] == 'HIDDEN' and changed > max(64, threshold):
            fail('Vanilla restoration changed: ' + expected['name'])
        if view == 'SIDE' and expected['itemId'] is not None:
            if region_hash in side_hashes:
                fail('duplicate side-view image for distinct accessories')
            side_hashes.add(region_hash)
    return {'raw': report, 'summary': {'accessories': 22, 'views': list(VIEWS), 'frames': 75,
                                      'required_visible_frames': 44, 'occlusion_record_only_frames': 22,
                                      'side_items_visible': 22, 'restored_vanilla': True,
                                      'local_player_only': True, 'manual_visual_review_pending': True}}


def measurement(game, minecraft, sha256):
    path = Path(game) / 'cosmetics-volume-check.json'
    try:
        if path.stat().st_size > 1_000_000:
            raise ValueError('oversized volume report')
        report = json.loads(path.read_text(), object_pairs_hook=_unique, parse_constant=_nonfinite)
    except (OSError, ValueError, TypeError) as error:
        raise ValueError(minecraft + ': invalid or missing cosmetic volume evidence JSON') from error
    return verify(report, game, minecraft, sha256)
