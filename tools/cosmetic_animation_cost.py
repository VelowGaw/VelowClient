"""Validate exact-JAR cosmetic pose-policy microbenchmarks; this is never FPS evidence."""
import json
import math
import re
from pathlib import Path

SCOPE = 'Cached cosmetic pose-policy batches on the render thread; excludes geometry transforms, draw submission, GPU time, FPS and physical-device performance'
EXCLUDES = ['geometry transforms', 'draw submission', 'GPU time', 'FPS', 'physical-device performance']
PROFILES = ['STATIC', 'HALO', 'ANTENNAE', 'CRYSTAL', 'JETPACK', 'CLOCKWORK', 'BANNER',
            'FEATHER', 'DRAGON', 'BUTTERFLY', 'MECHANICAL', 'CRYSTAL_WINGS', 'PHOENIX']
LOCOMOTION = [{'movement': 0, 'flying': False}, {'movement': .65, 'flying': False},
              {'movement': 1, 'flying': True}]
MODES = ('disabled', 'full', 'reduced')
ROUNDS, SAMPLES, WARMUP, FRAMES, VISITS = 4, 8, 4, 128, 128 * 13 * 3
TOP_KEYS = {'schema', 'engine', 'sourceJarSha256', 'java', 'javaRuntimeVersion', 'vmName', 'scope',
            'excludes', 'thread', 'rounds', 'samplesPerPhase', 'warmupPerPhase',
            'logicalFramesPerSample', 'policyVisitsPerSample', 'profiles', 'locomotionCases',
            'capabilities', 'samples'}
ROW_KEYS = {'round', 'comparison', 'phase', 'mode', 'sample', 'elapsed_ns', 'cpu_ns', 'allocated_bytes', 'checksum'}


def _fail(message):
    raise ValueError('cosmetic animation cost: ' + message)


def _integer(value, minimum=0):
    return type(value) is int and value >= minimum


def _pairs(pairs):
    result = {}
    for key, value in pairs:
        if key in result:
            _fail('duplicate JSON key')
        result[key] = value
    return result


def _stats(values):
    ordered = sorted(values)
    return {key: ordered[math.ceil(len(ordered) * p) - 1]
            for key, p in (('p50', .5), ('p95', .95), ('p99', .99))}


def measurement(game, minecraft, sha256):
    if minecraft not in ('1.20.1', '1.21.1', '1.21.4', '1.21.11', '26.3') or not isinstance(sha256, str) or not re.fullmatch(r'[0-9a-f]{64}', sha256):
        _fail('invalid expected provenance')
    path = Path(game) / 'cosmetics-animation-cost.json'
    if not path.is_file():
        _fail('missing raw pose-policy benchmark')
    if path.stat().st_size > 2_000_000:
        _fail('oversized raw benchmark')
    try:
        raw = json.loads(path.read_text(), object_pairs_hook=_pairs,
                         parse_constant=lambda value: _fail('nonfinite JSON number'))
    except (OSError, UnicodeError, json.JSONDecodeError) as error:
        raise ValueError('cosmetic animation cost: invalid JSON') from error
    if not isinstance(raw, dict) or set(raw) != TOP_KEYS:
        _fail('invalid report fields')
    java = 25 if minecraft == '26.3' else 17 if minecraft == '1.20.1' else 21
    expected = {'schema': 1, 'engine': minecraft, 'sourceJarSha256': sha256, 'java': java,
                'scope': SCOPE, 'excludes': EXCLUDES, 'rounds': ROUNDS,
                'samplesPerPhase': SAMPLES, 'warmupPerPhase': WARMUP,
                'logicalFramesPerSample': FRAMES, 'policyVisitsPerSample': VISITS,
                'profiles': PROFILES, 'locomotionCases': LOCOMOTION}
    for key, value in expected.items():
        if raw[key] != value or type(raw[key]) is not type(value):
            _fail('wrong provenance, workload or scope: ' + key)
    # Equality alone accepts booleans in numeric nested fields.
    cases = raw['locomotionCases']
    if any(not isinstance(case, dict) or set(case) != {'movement', 'flying'}
           or type(case['flying']) is not bool or type(case['movement']) not in (int, float)
           for case in cases):
        _fail('invalid locomotion workload')
    for field in ('javaRuntimeVersion', 'vmName'):
        if not isinstance(raw[field], str) or not raw[field].strip() or len(raw[field]) > 512:
            _fail('missing runtime provenance')
    thread = raw['thread']
    if not isinstance(thread, dict) or set(thread) != {'id', 'name', 'renderThread'} \
            or not _integer(thread['id'], 1) or not isinstance(thread['name'], str) \
            or not thread['name'].strip() or len(thread['name']) > 256 or thread['renderThread'] is not True:
        _fail('missing render-thread provenance')
    capabilities = raw['capabilities']
    if not isinstance(capabilities, dict) or set(capabilities) != {'threadCpuTime', 'threadAllocatedBytes'} \
            or any(type(value) is not bool for value in capabilities.values()):
        _fail('invalid counter support')
    rows = raw['samples']
    if not isinstance(rows, list) or len(rows) != ROUNDS * 3 * 4 * SAMPLES:
        _fail('incomplete raw samples')
    grouped = {mode: [] for mode in ('baseline',) + MODES}
    index = 0
    for round_index in range(ROUNDS):
        for comparison in range(3):
            compared = MODES[(comparison + round_index) % 3]
            order = ('baseline', compared, compared, 'baseline') if round_index % 2 == 0 else \
                    (compared, 'baseline', 'baseline', compared)
            for phase, mode in enumerate(order):
                for sample in range(SAMPLES):
                    row = rows[index]
                    index += 1
                    if not isinstance(row, dict) or set(row) != ROW_KEYS:
                        _fail('invalid raw sample fields')
                    for key, expected_value in (('round', round_index), ('comparison', compared),
                                                ('phase', phase), ('mode', mode), ('sample', sample)):
                        if row[key] != expected_value or type(row[key]) is not type(expected_value):
                            _fail('ABBA/BAAB order or sample identity differs')
                    if not _integer(row['elapsed_ns'], 1):
                        _fail('invalid elapsed counter')
                    for metric, capability in (('cpu_ns', 'threadCpuTime'),
                                               ('allocated_bytes', 'threadAllocatedBytes')):
                        if capabilities[capability]:
                            if not _integer(row[metric]):
                                _fail('invalid supported counter: ' + metric)
                        elif row[metric] is not None:
                            _fail('unsupported counter must be null: ' + metric)
                    checksum = row['checksum']
                    if type(checksum) not in (int, float) or not math.isfinite(checksum):
                        _fail('invalid escaped workload checksum')
                    grouped[mode].append(row)
    checksums = {}
    for mode, values in grouped.items():
        checksums[mode] = values[0]['checksum']
        if any(value['checksum'] != checksums[mode] for value in values):
            _fail('nonrepeatable deterministic policy workload')
    if checksums['baseline'] != checksums['disabled'] or len(set(checksums.values())) != 3:
        _fail('policy modes did not exercise distinct expected paths')
    summary = {}
    for mode, values in grouped.items():
        metrics = {'samples': len(values)}
        for metric in ('elapsed_ns', 'cpu_ns', 'allocated_bytes'):
            metrics[metric] = None if values[0][metric] is None else _stats([value[metric] for value in values])
        summary[mode] = metrics
    return {'raw': raw, 'summary': summary, 'scope': SCOPE,
            'limits': 'Policy batches only. Baseline and disabled preserve loop/checksum work. Raw overhead includes timer/counter reads; no favorable timing or allocation result is required.'}
