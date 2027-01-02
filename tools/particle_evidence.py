"""Exact-JAR ambient factory evidence. This benchmark does not measure FPS or GPU time."""
import json
import math


def percentiles(values, divisor=1):
    ordered = sorted(values)
    count = len(ordered)
    return {'p50': (ordered[count // 2 - 1] + ordered[count // 2]) / (2 * divisor),
            'p95': ordered[math.ceil(count * .95) - 1] / divisor}


def measurement(game, minecraft, release, sha256):
    try:
        data = json.loads((game / 'particle-benchmark.json').read_text())
    except (OSError, ValueError) as error:
        raise ValueError(f'{minecraft}: missing or invalid particle benchmark') from error
    if not isinstance(data, dict) or data.get('schema') != 1:
        raise ValueError(f'{minecraft}: invalid particle benchmark schema')
    if data.get('release') != release or data.get('minecraft') != minecraft or data.get('sha256') != sha256:
        raise ValueError(f'{minecraft}: particle benchmark used a different JAR or engine')
    settings = data.get('settings')
    if not isinstance(settings, dict) or settings.get('particles_per_burst') != 64 or settings.get('distance') != 6 \
            or settings.get('velocity') != 0 or type(settings.get('detail')) is not int or settings['detail'] not in (0, 1, 2) \
            or data.get('phases') != ['off', 'on', 'on', 'off'] or data.get('warmup_per_phase') != 16 \
            or data.get('samples_per_phase') != 48 or type(data.get('allocated_bytes_supported')) is not bool:
        raise ValueError(f'{minecraft}: particle benchmark settings or sampling changed')
    summary = {}
    for group, accepted in (('off', 64), ('on', 1)):
        stats = data.get(group)
        if not isinstance(stats, dict) or stats.get('bursts') != 96 or stats.get('accepted_per_burst') != accepted:
            raise ValueError(f'{minecraft}: incorrect particle acceptance counts')
        result = {'bursts': 96, 'accepted_per_burst': accepted}
        for metric in ('elapsed_ns', 'allocated_bytes'):
            values = stats.get(metric)
            if metric == 'allocated_bytes' and not data['allocated_bytes_supported']:
                if values is not None:
                    raise ValueError(f'{minecraft}: unsupported particle allocations must be null')
                result[metric] = None
                continue
            if not isinstance(values, list) or len(values) != 96 or any(type(n) is not int or n < 0 for n in values) \
                    or (metric == 'elapsed_ns' and any(n == 0 for n in values)):
                raise ValueError(f'{minecraft}: incomplete or invalid raw particle measurements')
            result['elapsed_ms' if metric == 'elapsed_ns' else metric] = percentiles(values, 1e6 if metric == 'elapsed_ns' else 1)
        summary[group] = result
    return {'raw': data, 'summary': summary,
            'limits': 'Render-thread factory-call elapsed time and allocations only; not gameplay frame time, GPU time, or physical-device validation.'}
