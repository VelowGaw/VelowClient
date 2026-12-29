"""Validate matched menu measurements, not a universal FPS-gain claim or a noisy timing gate."""
import json
import math

BASELINE_SHA256 = '92647b52b5bdb677931a79781e9a29bf48f2c36e2ddd8365bac3123527e1eecc'
SETTINGS = {'width': 720, 'height': 480, 'fps_limit': 260, 'vsync': False, 'profile': 'VANILLA'}


def positive(value, minimum=0):
    return type(value) in (int, float) and math.isfinite(value) and value > minimum


def measurement(path, minecraft, release, sha256):
    try:
        data = json.loads(path.read_text())
    except (OSError, ValueError) as error:
        raise ValueError(f'{minecraft}: missing or invalid menu benchmark: {path.name}') from error
    if not isinstance(data, dict) or data.get('schema') != 1:
        raise ValueError(f'{minecraft}: invalid menu benchmark schema')
    if data.get('release') != release or data.get('minecraft') != minecraft or data.get('sha256') != sha256:
        raise ValueError(f'{minecraft}: menu benchmark used a different JAR or engine')
    if data.get('settings') != SETTINGS or data.get('warmup_per_phase') != 80 or data.get('samples_per_phase') != 240:
        raise ValueError(f'{minecraft}: menu benchmark settings or sampling changed')
    if not positive(data.get('cold_menu_cpu_ms')) or type(data.get('allocated_bytes_supported')) is not bool:
        raise ValueError(f'{minecraft}: invalid menu cold-frame or allocation measurement')
    for group in ('blank', 'menu'):
        stats = data.get(group)
        if not isinstance(stats, dict) or stats.get('frames') != 480:
            raise ValueError(f'{minecraft}: incomplete menu ABBA measurement: {group}')
        for metric in ('cpu_ms', 'frame_ms', 'allocated_bytes'):
            values = stats.get(metric)
            if metric == 'allocated_bytes' and not data['allocated_bytes_supported']:
                if values is not None:
                    raise ValueError(f'{minecraft}: unsupported allocations must not be reported as measured')
                continue
            minimum = -1 if metric == 'allocated_bytes' else 0
            if not isinstance(values, dict) or not all(positive(values.get(p), minimum) for p in ('p50', 'p95')) \
                    or values['p95'] < values['p50']:
                raise ValueError(f'{minecraft}: invalid menu percentiles: {group}/{metric}')
    return data


def compare(game, minecraft, version, sha256):
    baseline = measurement(game / 'menu-baseline.json', minecraft, '1.5', BASELINE_SHA256)
    current = measurement(game / 'menu-current.json', minecraft, version, sha256)
    ratios = {metric: {p: current['menu'][metric][p] / baseline['menu'][metric][p] for p in ('p50', 'p95')}
              for metric in ('cpu_ms', 'frame_ms')}
    return {'baseline': baseline, 'current': current, 'current_over_baseline': ratios,
            'limits': 'Same-runner Linux software rendering; CPU timing is not GPU time. No Android or universal FPS-gain claim.'}
