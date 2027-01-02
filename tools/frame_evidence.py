"""Recompute Monitor summaries from gameplay intervals. A CI capture only verifies the recorder."""
import json
import math
import re
import statistics


def verify(sample, minecraft, java):
    if not isinstance(sample, dict) or type(sample.get('schema')) is not int or sample['schema'] not in (1, 2) or sample.get('minecraft') != minecraft or sample.get('java') != java:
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
    if sample['schema'] == 2:
        k = (len(raw) + 99) // 100
        expected.update(average_fps=len(raw) * 1e9 / total,
                        minimum_instantaneous_fps=1e9 / ordered[-1], peak_instantaneous_fps=1e9 / ordered[0],
                        low_1_percent_fps=k * 1e9 / sum(ordered[-k:]))
        if type(sample.get('low_1_percent_frames')) is not int or sample['low_1_percent_frames'] != k \
                or sample.get('measurement') != 'active_gameplay_callback_intervals':
            raise ValueError('Incorrect Monitor FPS definition')
        environment = sample.get('environment')
        text = ('os_name', 'os_version', 'architecture', 'java_runtime', 'java_vendor',
                'cpu_description', 'cpu_description_source', 'os_reported_memory_source',
                'gl_vendor', 'gl_renderer', 'gl_version', 'velow_sha256')
        if not isinstance(environment, dict) or any(key not in environment or environment[key] is not None and type(environment[key]) is not str for key in text) \
                or any(type(environment.get(key)) is not int or environment[key] < 1 for key in ('available_processors', 'jvm_max_heap_bytes')):
            raise ValueError('Missing Monitor runtime metadata')
        memory = environment.get('os_reported_memory_bytes')
        if 'os_reported_memory_bytes' not in environment or memory is not None and (type(memory) is not int or memory < 1) \
                or (memory is None) != (environment['os_reported_memory_source'] is None):
            raise ValueError('Incorrect Monitor OS memory metadata')
        if (environment['cpu_description'] is None) != (environment['cpu_description_source'] is None):
            raise ValueError('Incorrect Monitor CPU metadata')
        digest = environment['velow_sha256']
        if digest is not None and not re.fullmatch('[0-9a-f]{64}', digest):
            raise ValueError('Incorrect Monitor JAR hash')
        mods = environment.get('loaded_mods')
        if not isinstance(mods, dict) or any(type(key) is not str or not key or type(value) is not str or not value for key, value in mods.items()):
            raise ValueError('Incorrect Monitor loaded mods')
    for key, value in expected.items():
        if type(sample.get(key)) not in (float, int) or not math.isclose(sample[key], value, abs_tol=.000501, rel_tol=0):
            raise ValueError('Incorrect Monitor statistic: ' + key)
    return sample


def monitor_sample(game, minecraft, java, sha256=None):
    files = list((game / 'velow-frames').glob('frames-*.json'))
    if len(files) != 1:
        raise ValueError(f'{minecraft}: need exactly one in-game Monitor export')
    sample = verify(json.loads(files[0].read_text()), minecraft, java)
    if sample['schema'] != 2:
        raise ValueError(f'{minecraft}: current Monitor export needs schema 2')
    if sha256 is not None and sample['environment']['velow_sha256'] != sha256:
        raise ValueError(f'{minecraft}: Monitor recorded a different or unknown JAR')
    if sample['environment']['loaded_mods'].get('minecraft') != minecraft:
        raise ValueError(f'{minecraft}: Monitor loaded-mod identity mismatch')
    if sample['hud_hidden'] or sample['hud'] != ['FPS', 'COORDINATES', 'KEYSTROKES']:
        raise ValueError(f'{minecraft}: Monitor HUD mismatch')
    options = sample['options']
    expected = dict(TARGET=240, GAME=0, PARTICLES=1, STACKS=1, DEBRIS=1, BLOCKS=1,
                    GEAR=0, PROJECTILES=0, BURSTS=0, CARTS=0, CHUNKS=0)
    if any(type(options.get(k)) is not int or options[k] != v for k, v in expected.items()):
        raise ValueError(f'{minecraft}: Monitor did not capture FPS Boost')
    return sample
