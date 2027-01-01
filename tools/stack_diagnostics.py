"""Validate CI-only stack diagnostics and retain every ABBA repetition in the report."""
import argparse
import json
import math
from pathlib import Path
import re
import statistics

BASELINE_SOURCE = 'd31baaff20530f9cb7671a3ae82572e4bbd3fcba'
BASELINE_SHA256 = 'c8f209a4e335b494f9499aa3dd068498821730e6f0d330c27009cfbc1c44c178'
ENGINES = {'1.21.4': 21, '26.3': 25}
TIMING_SCOPE = {
    '1.21.4': 'WorldRenderEvents.END wall intervals; render-thread CPU and allocation deltas',
    '26.3': 'HUD callback wall intervals after entity extraction; render-thread CPU and allocation deltas',
}
CASES = ('STACKS', 'BOOST')
ORDER = (0, 1, 1, 0)
SAMPLES = 600


def require(condition, message):
    if not condition:
        raise ValueError('Stack diagnostics: ' + message)


def integer(value, minimum=0):
    return type(value) is int and value >= minimum


def samples(row, key, enabled=True, minimum=0):
    values = row.get(key)
    if not enabled:
        require(values is None, 'unsupported ' + key + ' must be null')
        return
    require(isinstance(values, list) and len(values) == SAMPLES
            and all(integer(value, minimum) for value in values), 'invalid ' + key)


def validate(data, minecraft, sha256, source_sha, mode='timing', label=None):
    require(isinstance(data, dict), 'report must be an object')
    require(minecraft in ENGINES and mode in ('timing', 'profile'), 'unknown engine or mode')
    require(data.get('schema') == 1 and type(data.get('schema')) is int, 'invalid schema')
    require(data.get('minecraft') == minecraft and data.get('java') == ENGINES[minecraft]
            and type(data.get('java')) is int, 'wrong engine or runtime')
    require(bool(re.fullmatch(r'[0-9a-f]{64}', sha256)) and data.get('jar_sha256') == sha256,
            'wrong tested JAR checksum')
    require(bool(re.fullmatch(r'[0-9a-f]{40}', source_sha)) and data.get('source_sha') == source_sha,
            'wrong source commit')
    require(data.get('mode') == mode, 'wrong measurement mode')
    require(data.get('label') in ('baseline', 'current')
            and (label is None or data.get('label') == label), 'wrong comparison label')
    require(data.get('timing_scope') == TIMING_SCOPE[minecraft], 'wrong timing scope')
    for name, expected in (('items', 256), ('item_stack_count', 64), ('warmup_per_phase', 100),
                           ('samples_per_phase', SAMPLES), ('repetitions', 3)):
        require(type(data.get(name)) is int and data[name] == expected, 'wrong ' + name)
    order = data.get('order')
    require(isinstance(order, list) and all(type(n) is int for n in order)
            and tuple(order) == ORDER, 'wrong ABBA order')
    settings = data.get('settings')
    require(isinstance(settings, dict), 'missing settings')
    for name, expected in (('width', 1920), ('height', 1080), ('fps_limit', 260),
                           ('gui_scale', 2), ('render_distance', 3), ('simulation_distance', 5)):
        require(type(settings.get(name)) is int and settings[name] == expected, 'wrong ' + name)
    require(settings.get('vsync') is False, 'VSync must be disabled')
    require(settings.get('pause_on_lost_focus') is False, 'focus pause must be disabled')
    for flag in ('cpu_supported', 'allocated_bytes_supported'):
        require(type(data.get(flag)) is bool, 'invalid support flag ' + flag)
    phases = data.get('phases')
    require(isinstance(phases, list) and len(phases) == 24, 'incomplete phase list')
    previous_end = 0
    for index, row in enumerate(phases):
        require(isinstance(row, dict), 'phase must be an object')
        case, repetition, phase = CASES[index // 12], index % 12 // 4, index % 4
        enabled = ORDER[phase]
        require(row.get('case') == case, 'wrong case order')
        for name, expected in (('repetition', repetition), ('phase', phase), ('enabled', enabled)):
            require(type(row.get(name)) is int and row[name] == expected, 'wrong phase marker ' + name)
        for flag in ('active_verified', 'items_verified_start', 'items_verified_end'):
            require(row.get(flag) is True, 'missing active/entity verification ' + flag)
        require(row.get('limiter_reason') == ('NONE' if minecraft == '26.3' else 'LEGACY_ACTIVE')
                and type(row.get('limiter_limit')) is int and row['limiter_limit'] == 260,
                'inactive or changed limiter')
        samples(row, 'raw_ns', minimum=1)
        samples(row, 'raw_cpu_ns', data['cpu_supported'])
        samples(row, 'raw_bytes', data['allocated_bytes_supported'])
        for marker in ('start_ns', 'end_ns', 'start_epoch_ms', 'end_epoch_ms'):
            require(integer(row.get(marker), 1), 'invalid clock marker ' + marker)
        require(row['start_ns'] >= previous_end and row['end_ns'] > row['start_ns']
                and sum(row['raw_ns']) == row['end_ns'] - row['start_ns'],
                'noncontiguous samples or out-of-order monotonic markers')
        previous_end = row['end_ns']
        copies = enabled * (768 if case == 'STACKS' else 3)
        duplicates = enabled * (255 if case == 'BOOST' else 0)
        for key, expected in (('raw_copies', copies), ('raw_duplicates', duplicates)):
            samples(row, key)
            require(all(value == expected for value in row[key]), 'wrong per-frame ' + key)
    return data


def unique_object(pairs):
    result = {}
    for key, value in pairs:
        require(key not in result, 'duplicate JSON key ' + key)
        result[key] = value
    return result


def reject_constant(value):
    raise ValueError('Stack diagnostics: nonfinite JSON value ' + value)


def load(path):
    try:
        return json.loads(Path(path).read_text(), object_pairs_hook=unique_object,
                          parse_constant=reject_constant)
    except (OSError, UnicodeError, json.JSONDecodeError) as error:
        raise ValueError('Stack diagnostics: unreadable report ' + str(path)) from error


def distribution(values, divisor=1):
    if values is None:
        return None
    ordered = sorted(values)
    return {'p50': statistics.median(ordered) / divisor,
            'p95': ordered[math.ceil(len(ordered) * .95) - 1] / divisor,
            'p99': ordered[math.ceil(len(ordered) * .99) - 1] / divisor,
            'max': ordered[-1] / divisor}


def summaries(data):
    result = []
    for case in CASES:
        for repetition in range(3):
            for enabled in (0, 1):
                rows = [p for p in data['phases'] if p['case'] == case
                        and p['repetition'] == repetition and p['enabled'] == enabled]
                entry = {'case': case, 'repetition': repetition, 'enabled': enabled, 'frames': SAMPLES * 2}
                for source, target, supported, divisor in (
                        ('raw_ns', 'frame_ms', True, 1e6),
                        ('raw_cpu_ns', 'cpu_ms', data['cpu_supported'], 1e6),
                        ('raw_bytes', 'allocated_bytes', data['allocated_bytes_supported'], 1)):
                    values = [n for row in rows for n in row[source]] if supported else None
                    entry[target] = distribution(values, divisor)
                result.append(entry)
    return result


def pair_reports(baseline, current):
    require(baseline['mode'] == current['mode'] == 'timing', 'profile samples cannot be compared as timing')
    for key in ('minecraft', 'java', 'settings', 'timing_scope', 'cpu_supported', 'allocated_bytes_supported'):
        require(baseline[key] == current[key], 'unmatched comparison ' + key)
    return list(zip(summaries(baseline), summaries(current)))


def number(value):
    return 'unsupported' if value is None else f'{value:.3f}'


def metric(row, field, percentile):
    values = row[field]
    return None if values is None else values[percentile]


def change(old, new):
    if old is None or new is None:
        return 'unsupported'
    ratio = 'N/A' if old == 0 else f'{new / old:.3f}x'
    return f'{old:.3f} → {new:.3f} ({ratio})'


def markdown(data, baseline=None):
    rows = summaries(data)
    lines = ['# Stack frame diagnostics', '',
             f"Engine {data['minecraft']} · {data['label']} · mode {data['mode']}", '',
             f"Source: {data['source_sha']}", f"JAR SHA-256: {data['jar_sha256']}", '',
             'Each row retains one repetition; OFF and ON each contain two 600-frame phases.', '',
             '| Case | Repeat | Enabled | Frames | Frame p50 / p95 / p99 / max ms | CPU p95 ms | Allocation p95 bytes |',
             '| --- | ---: | ---: | ---: | --- | ---: | ---: |']
    for row in rows:
        frame = ' / '.join(number(row['frame_ms'][p]) for p in ('p50', 'p95', 'p99', 'max'))
        lines.append(f"| {row['case']} | {row['repetition'] + 1} | {row['enabled']} | {row['frames']} | {frame}"
                     f" | {number(metric(row, 'cpu_ms', 'p95'))} | {number(metric(row, 'allocated_bytes', 'p95'))} |")
    if baseline is not None:
        lines.extend(['', '## Pinned baseline → current', '',
                      '| Case | Repeat | Enabled | Frame p95 ms | Frame p99 ms | CPU p95 ms | Allocation p95 bytes |',
                      '| --- | ---: | ---: | --- | --- | --- | --- |'])
        for old, new in pair_reports(baseline, data):
            fields = [('frame_ms', 'p95'), ('frame_ms', 'p99'), ('cpu_ms', 'p95'), ('allocated_bytes', 'p95')]
            values = ' | '.join(change(metric(old, name, p), metric(new, name, p)) for name, p in fields)
            lines.append(f"| {new['case']} | {new['repetition'] + 1} | {new['enabled']} | {values} |")
    lines.extend(['', 'Raw samples and every phase marker remain in the JSON artifact. Regressions are retained.',
                  'Linux software rendering measures this fixture only; it does not establish physical Android/PC GPU gains.',
                  'Profile-mode samples are instrumented and must not be pooled with timing-mode measurements.', ''])
    return '\n'.join(lines)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('report', type=Path)
    parser.add_argument('--minecraft', required=True, choices=ENGINES)
    parser.add_argument('--sha256', required=True)
    parser.add_argument('--source-sha', required=True)
    parser.add_argument('--mode', choices=('timing', 'profile'), default='timing')
    parser.add_argument('--label', choices=('baseline', 'current'))
    parser.add_argument('--compare', type=Path)
    parser.add_argument('--output', type=Path)
    args = parser.parse_args()
    data = validate(load(args.report), args.minecraft, args.sha256, args.source_sha, args.mode, args.label)
    baseline = None
    if args.compare is not None:
        baseline = validate(load(args.compare), args.minecraft, BASELINE_SHA256, BASELINE_SOURCE, 'timing', 'baseline')
        require(data['label'] == 'current', 'comparison target must be current')
        pair_reports(baseline, data)
    report = markdown(data, baseline)
    if args.output:
        args.output.write_text(report)
    print(report, end='')


if __name__ == '__main__':
    main()
