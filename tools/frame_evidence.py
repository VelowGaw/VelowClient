"""Recompute Monitor summaries from gameplay intervals. A CI capture only verifies the recorder."""
import json
import math
import statistics


def verify(sample, minecraft, java):
    if not isinstance(sample, dict) or sample.get('schema') != 1 or sample.get('minecraft') != minecraft or sample.get('java') != java:
        raise ValueError('Incorrect Monitor export version or Java runtime')
    if any(type(sample.get(k)) is not int or sample[k] < 1 for k in ('width', 'height', 'frames', 'elapsed_ns', 'fps_limit')) \
            or any(type(sample.get(k)) is not bool for k in ('vsync', 'hud_hidden')) \
            or not isinstance(sample.get('hud'), list) or not isinstance(sample.get('options'), dict):
        raise ValueError('Missing Monitor settings')
    raw = sample.get('raw_ns')
    if not isinstance(raw, list) or not 1 <= len(raw) <= 65536 or len(raw) != sample['frames'] \
            or any(type(n) is not int or not 0 < n < 2**63 for n in raw):
        raise ValueError('Malformed Monitor intervals')
    total = sum(raw)
    if sample['elapsed_ns'] != total or not total - raw[-1] < 60_000_000_000 <= total:
        raise ValueError('Monitor capture did not end on the first frame at 60 seconds')
    ordered = sorted(raw)
    median = statistics.median(ordered)
    expected = {'median_fps': 1e9 / median, 'p50_ms': median / 1e6,
                **{f'p{q}_ms': ordered[(q * len(raw) + 99) // 100 - 1] / 1e6 for q in (95, 99)}}
    for key, value in expected.items():
        if type(sample.get(key)) not in (float, int) or not math.isclose(sample[key], value, abs_tol=.000501, rel_tol=0):
            raise ValueError('Incorrect Monitor statistic: ' + key)
    return sample


def monitor_sample(game, minecraft, java):
    files = list((game / 'velow-frames').glob('frames-*.json'))
    if len(files) != 1:
        raise ValueError(f'{minecraft}: need exactly one in-game Monitor export')
    sample = verify(json.loads(files[0].read_text()), minecraft, java)
    if sample['hud_hidden'] or sample['hud'] != ['FPS', 'COORDINATES', 'KEYSTROKES']:
        raise ValueError(f'{minecraft}: Monitor HUD mismatch')
    options = sample['options']
    expected = dict(TARGET=240, GAME=0, PARTICLES=1, STACKS=1, DEBRIS=1, BLOCKS=1,
                    GEAR=0, PROJECTILES=0, BURSTS=0, CARTS=0, CHUNKS=0)
    if any(type(options.get(k)) is not int or options[k] != v for k, v in expected.items()):
        raise ValueError(f'{minecraft}: Monitor did not capture FPS Boost')
    return sample
