"""Read existing stack-profile JFR exports; never launches Minecraft or changes production code."""
import argparse
from collections import Counter
from datetime import datetime
import hashlib
import json
from pathlib import Path
import re
import urllib.request

import stack_diagnostics

EVENTS = ('jdk.ExecutionSample', 'jdk.NativeMethodSample', 'jdk.ObjectAllocationSample')
ALLOCATION = EVENTS[2]
PRODUCTION = re.compile(r'^(src/(?:main|shared)/java/|src/platform/|late/src/main/java/|next/src/main/java/)')
CLASS_PATH = re.compile(r'(io/github/velowgaw/velow/[^\s]+)\.java$')
REPOSITORY = 'VelowGaw/VelowClient'


def require(condition, message):
    if not condition:
        raise ValueError('JFR attribution: ' + message)


def sha256(path):
    digest = hashlib.sha256()
    with Path(path).open('rb') as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b''):
            digest.update(block)
    return digest.hexdigest()


def load(path):
    with Path(path).open() as stream:
        return json.load(stream)



def iter_jfr_stream(stream, chunk_size=65536):
    """Read the JFR JSON envelope with only one event decoded at a time."""
    require(type(chunk_size) is int and chunk_size > 0, 'positive JSON chunk size required')
    decoder = json.JSONDecoder()
    buffer, ended = '', False

    def fill():
        nonlocal buffer, ended
        block = stream.read(chunk_size)
        require(isinstance(block, str), 'text JSON stream required')
        buffer += block
        ended = not block

    def space():
        nonlocal buffer
        while True:
            buffer = buffer.lstrip()
            if buffer or ended:
                return
            fill()

    def expect(token):
        nonlocal buffer
        space()
        while len(buffer) < len(token) and not ended:
            fill()
        require(buffer.startswith(token), 'unexpected JFR JSON envelope token')
        buffer = buffer[len(token):]

    def value():
        nonlocal buffer
        space()
        while True:
            try:
                result, end = decoder.raw_decode(buffer)
            except json.JSONDecodeError as error:
                require(not ended, 'incomplete or invalid JFR JSON value')
                require(len(buffer) <= 64 * 1024 * 1024, 'single JFR event exceeds 64 MiB')
                fill()
            else:
                buffer = buffer[end:]
                return result

    expect('{')
    require(value() == 'recording', 'JFR recording object required')
    expect(':')
    expect('{')
    require(value() == 'events', 'JFR events list required')
    expect(':')
    expect('[')
    space()
    if not buffer.startswith(']'):
        while True:
            yield value()
            space()
            if buffer.startswith(']'):
                break
            expect(',')
    expect(']')
    expect('}')
    expect('}')
    space()
    require(ended and not buffer, 'trailing JFR JSON data')


def iter_jfr_events(path):
    with Path(path).open(encoding='utf-8') as stream:
        yield from iter_jfr_stream(stream)


def retained_classes(tree):
    require(isinstance(tree, dict) and tree.get('truncated') is False, 'complete retained source tree required')
    result = set()
    for entry in tree.get('tree', []):
        path = entry.get('path', '')
        match = CLASS_PATH.search(path)
        if entry.get('type') == 'blob' and PRODUCTION.match(path) and match:
            result.add(match[1].replace('/', '.'))
    require(bool(result), 'retained production class set is empty')
    return result


def epoch_ms(text):
    require(isinstance(text, str), 'event timestamp required')
    try:
        stamp = datetime.fromisoformat(text.replace('Z', '+00:00'))
        require(stamp.tzinfo is not None, 'timestamp timezone required')
        return stamp.timestamp() * 1000
    except (ValueError, OverflowError) as error:
        raise ValueError('JFR attribution: invalid timestamp') from error


def thread_name(values):
    for field in ('sampledThread', 'eventThread'):
        thread = values.get(field)
        if isinstance(thread, dict):
            for key in ('javaName', 'osName'):
                if isinstance(thread.get(key), str) and thread[key]:
                    return thread[key]
    return None


def method_name(frame):
    if not isinstance(frame, dict) or not isinstance(frame.get('method'), dict):
        return None
    method = frame['method']
    owner = method.get('type')
    if not isinstance(owner, dict) or not isinstance(owner.get('name'), str) or not isinstance(method.get('name'), str):
        return None
    class_name = owner['name'].replace('/', '.')
    descriptor = method.get('descriptor', '')
    if not isinstance(descriptor, str):
        descriptor = ''
    return class_name, class_name + '.' + method['name'] + descriptor



def event_thread(values):
    for field in ('sampledThread', 'eventThread'):
        thread = values.get(field)
        if isinstance(thread, dict):
            return thread
    return {}


def java_thread_id(values):
    identity = event_thread(values).get('javaThreadId')
    return str(identity) if type(identity) is int and identity > 0 else None


def identify_render_thread(events):
    """Require a unique stable Java ID proven by Minecraft client loop frames."""
    roots = {'net.minecraft.client.Minecraft.run', 'net.minecraft.client.Minecraft.runTick',
             'net.minecraft.client.MinecraftClient.run', 'net.minecraft.client.MinecraftClient.render',
             'net.minecraft.class_310.method_1514', 'net.minecraft.class_310.method_1523'}
    candidates, counts, identities, examples = Counter(), Counter(), {}, {}
    events_input = 0
    for event in events:
        events_input += 1
        kind, values = event.get('type'), event.get('values')
        if kind not in EVENTS or not isinstance(values, dict):
            continue
        identity = java_thread_id(values) or '<missing-java-thread-id>'
        counts[(kind, identity)] += 1
        thread = event_thread(values)
        identities[identity] = {key: thread.get(key) for key in ('javaThreadId', 'javaName', 'osName', 'osThreadId')}
        frames = (values.get('stackTrace') or {}).get('frames') or []
        methods = [method_name(frame) for frame in frames]
        methods = [method[1] for method in methods if method is not None]
        examples.setdefault(kind, {'value_keys': sorted(values), 'thread': identities[identity],
                                   'first_method': methods[0] if methods else None,
                                   'startTime': values.get('startTime')})
        if any(method.split('(', 1)[0] in roots for method in methods):
            candidates[identity] += 1
    valid = len(candidates) == 1 and '<missing-java-thread-id>' not in candidates
    return {'events_input': events_input, 'identities': identities, 'event_shape_examples': examples,
            'client_loop_sample_counts': dict(candidates),
            'event_counts': [{'kind': kind, 'java_thread_id': identity, 'count': count}
                             for (kind, identity), count in counts.most_common()],
            'render_thread_id': next(iter(candidates)) if valid else None,
            'rule': 'unique stable Java thread ID sampled in explicit Minecraft client run/render loop frames'}


def bucket():
    return {'events': 0, 'missing_thread': 0, 'non_render_thread': 0, 'render_events': 0,
            'missing_stack': 0, 'truncated_stack': 0, 'malformed_frames': 0,
            'with_retained_method': 0, 'allocation_weight_bytes_known': 0,
            'allocation_weight_known_events': 0, 'allocation_weight_missing_events': 0,
            'retained_inclusive': {}, 'first_retained': {}, 'all_inclusive': {},
            'sampled_top_frame': {}, 'allocated_classes': {}, 'missing_allocated_class': 0}


def account_method(table, name, weight, allocation):
    row = table.setdefault(name, {'samples': 0, 'allocation_weight_bytes_known': 0,
                                  'allocation_weight_known_events': 0, 'allocation_weight_missing_events': 0})
    row['samples'] += 1
    if allocation:
        if weight is None:
            row['allocation_weight_missing_events'] += 1
        else:
            row['allocation_weight_bytes_known'] += weight
            row['allocation_weight_known_events'] += 1


def finalize_bucket(row, event_type):
    # A missing allocation weight is never represented as a measured zero-byte allocation.
    for table in ('retained_inclusive', 'first_retained', 'all_inclusive', 'sampled_top_frame', 'allocated_classes'):
        row[table] = [{('class' if table == 'allocated_classes' else 'method'): method, **values} for method, values in sorted(
            row[table].items(), key=lambda pair: (-pair[1]['samples'], pair[0]))]
        for item in row[table]:
            if event_type != ALLOCATION or item['allocation_weight_known_events'] == 0:
                item['allocation_weight_bytes_known'] = None
    if event_type != ALLOCATION or row['allocation_weight_known_events'] == 0:
        row['allocation_weight_bytes_known'] = None
    return row


def aggregate(events, phases, retained, render_thread_id=None):
    require(hasattr(events, '__iter__') and not isinstance(events, (str, bytes, dict)), 'JFR events iterable required')
    require(isinstance(phases, list) and bool(phases), 'phase windows required')
    windows = []
    previous_end = -1
    for phase in phases:
        start, end = phase.get('start_epoch_ms'), phase.get('end_epoch_ms')
        require(type(start) is int and type(end) is int and start >= previous_end and end > start,
                'phase windows overlap or have invalid bounds')
        windows.append((start, end, phase))
        previous_end = end
    totals = {event: bucket() for event in EVENTS}
    rows = [dict(case=p['case'], repetition=p['repetition'], phase=p['phase'], enabled=p['enabled'],
                 start_epoch_ms=start, end_epoch_ms=end, event_types={event: bucket() for event in EVENTS})
            for start, end, p in windows]
    exclusions = Counter()
    threads = Counter()
    unmapped_velow_classes = Counter()
    mixin_candidates = Counter()
    events_input = 0
    for event in events:
        events_input += 1
        require(isinstance(event, dict), 'JFR event object required')
        event_type, values = event.get('type'), event.get('values')
        if event_type not in EVENTS:
            exclusions['other_event_type'] += 1
            continue
        require(isinstance(values, dict), 'JFR event values required')
        when = epoch_ms(values.get('startTime'))
        selected = next((index for index, (start, end, _) in enumerate(windows) if start <= when < end), None)
        if selected is None:
            exclusions['outside_measured_phase_windows'] += 1
            continue
        records = (totals[event_type], rows[selected]['event_types'][event_type])
        for record in records:
            record['events'] += 1
        thread = thread_name(values)
        identity = java_thread_id(values)
        if thread is None and (render_thread_id is None or identity is None):
            for record in records:
                record['missing_thread'] += 1
            continue
        threads[thread or '<missing-name>'] += 1
        if (identity != render_thread_id) if render_thread_id is not None else (thread != 'Render thread'):
            for record in records:
                record['non_render_thread'] += 1
            continue
        allocation = event_type == ALLOCATION
        weight = values.get('weight') if allocation else None
        # JFR signed weights are retained verbatim, including negative values; never clipped.
        if type(weight) is not int:
            weight = None
        for record in records:
            record['render_events'] += 1
            if allocation:
                if weight is None:
                    record['allocation_weight_missing_events'] += 1
                else:
                    record['allocation_weight_known_events'] += 1
                    record['allocation_weight_bytes_known'] += weight
        if allocation:
            allocated = values.get('objectClass')
            allocated = allocated.get('name') if isinstance(allocated, dict) else None
            for record in records:
                if isinstance(allocated, str) and allocated:
                    account_method(record['allocated_classes'], allocated.replace('/', '.'), weight, True)
                else:
                    record['missing_allocated_class'] += 1
        trace = values.get('stackTrace')
        if not isinstance(trace, dict) or not isinstance(trace.get('frames'), list) or not trace['frames']:
            for record in records:
                record['missing_stack'] += 1
            continue
        if trace.get('truncated') is True:
            for record in records:
                record['truncated_stack'] += 1
        found = []
        seen = set()
        all_methods = []
        all_seen = set()
        malformed = 0
        for frame in trace['frames']:
            method = method_name(frame)
            if method is None:
                malformed += 1
                continue
            owner, name = method
            if name not in all_seen:
                all_methods.append(name)
                all_seen.add(name)
            outer = owner.split('$', 1)[0]
            if outer in retained:
                if name not in seen:
                    found.append(name)
                    seen.add(name)
            elif owner.startswith('io.github.velowgaw.velow.'):
                unmapped_velow_classes[owner] += 1
            elif 'velow' in name.lower():
                # Mixin methods merged into Minecraft classes cannot be source-proven by class-name matching.
                mixin_candidates[name] += 1
        for record in records:
            record['malformed_frames'] += malformed
            if all_methods:
                account_method(record['sampled_top_frame'], all_methods[0], weight, allocation)
                for name in all_methods:
                    account_method(record['all_inclusive'], name, weight, allocation)
            if found:
                record['with_retained_method'] += 1
                for name in found:
                    account_method(record['retained_inclusive'], name, weight, allocation)
                account_method(record['first_retained'], found[0], weight, allocation)
    for event in EVENTS:
        finalize_bucket(totals[event], event)
        for row in rows:
            finalize_bucket(row['event_types'][event], event)
    return {'events_input': events_input, 'phase_window_rule': '[start_epoch_ms,end_epoch_ms), recorded millisecond bounds',
            'render_thread_rule': ('stable Java ID ' + render_thread_id if render_thread_id is not None
                                   else 'test-only exact Render thread display name'),
            'retained_class_count': len(retained), 'exclusions': dict(exclusions), 'thread_names_in_phase': dict(threads),
            'unmapped_velow_class_frame_occurrences': dict(unmapped_velow_classes),
            'unmapped_mixin_candidate_frame_occurrences': dict(mixin_candidates),
            'totals': totals, 'phases': rows,
            'limits': ['Execution/native counts are sampled stack observations, not CPU milliseconds or frame counts.',
                       'Allocation weights are recorded JFR sample weights in bytes, not exact per-method allocated totals.',
                       'Inclusive methods overlap: do not add rows together. Recursive repeats count once per event.',
                       'First-retained means nearest retained source method in the sampled stack, not an exclusive profiler.',
                       'Missing thread/stack/weight and truncated stacks remain explicit. All zero-count phases remain.',
                       'Retained class matching excludes retired accessories and smoke drivers; merged mixins remain unmapped.',
                       'Profile samples are instrumented and are never pooled with timing-mode frame measurements.',
                       'Software-CI data proves no physical-device FPS; the input source determines its cosmetic scope.']}


def markdown(data, label, source, jar):
    lines = ['# Existing stack JFR attribution', '', label, '', 'Source: ' + source, 'JAR SHA-256: ' + jar, '',
             'The input label identifies its revision and cosmetic scope. This job processes existing evidence only.', '',
             '| Event | In phase | Render thread | With retained method | Missing stack | Truncated stack | Known weight bytes | Missing weights |',
             '| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |']
    for event, row in data['totals'].items():
        lines.append(f"| {event} | {row['events']} | {row['render_events']} | {row['with_retained_method']} | {row['missing_stack']} | {row['truncated_stack']} | {row['allocation_weight_bytes_known']} | {row['allocation_weight_missing_events']} |")
    for event, row in data['totals'].items():
        lines += ['', '## ' + event + ' — retained inclusive observations', '',
                  '| Method | Samples | Known allocation weight bytes | Missing weights |', '| --- | ---: | ---: | ---: |']
        for item in row['retained_inclusive'][:25]:
            name = item['method'].replace('|', '&#124;')
            lines.append(f"| {name} | {item['samples']} | {item['allocation_weight_bytes_known']} | {item['allocation_weight_missing_events']} |")
        if not row['retained_inclusive']:
            lines += ['| No retained method observed | 0 | unknown | 0 |']
    for event, row in data['totals'].items():
        for table in ('sampled_top_frame', 'all_inclusive', 'allocated_classes'):
            if table == 'allocated_classes' and event != ALLOCATION:
                continue
            lines += ['', '## ' + event + ' — ' + table, '',
                      '| Method/class | Samples | Known allocation weight bytes | Missing weights |',
                      '| --- | ---: | ---: | ---: |']
            for item in row[table][:20]:
                name = item.get('method', item.get('class')).replace('|', '&#124;')
                lines.append(f"| {name} | {item['samples']} | {item['allocation_weight_bytes_known']} | {item['allocation_weight_missing_events']} |")
    lines += ['', '## All phase denominators', '', '| Case | Repetition | Phase | Enabled | Execution | Native | Allocation |',
              '| --- | ---: | ---: | ---: | ---: | ---: | ---: |']
    for row in data['phases']:
        values = [row['event_types'][event]['render_events'] for event in EVENTS]
        lines.append(f"| {row['case']} | {row['repetition']+1} | {row['phase']} | {row['enabled']} | {values[0]} | {values[1]} | {values[2]} |")
    lines += ['', '## Measurement limits', ''] + ['- ' + item for item in data['limits']]
    return '\n'.join(lines) + '\n'


def metadata(args):
    import os
    require(re.fullmatch(r'[0-9]+', args.source_run) is not None, 'numeric run ID required')
    require(re.fullmatch(r'[0-9]+', args.artifact_id) is not None, 'numeric artifact ID required')
    for value in (args.source_sha, args.retained_source):
        require(re.fullmatch(r'[0-9a-f]{40}', value) is not None, 'full source SHA required')
    require(re.fullmatch(r'[0-9a-f]{64}', args.jar_sha256) is not None, 'full JAR checksum required')
    require(args.minecraft in ('1.21.4', '26.3'), 'known engine required')
    token = os.environ['GH_TOKEN']
    def api(path):
        request = urllib.request.Request('https://api.github.com/repos/' + REPOSITORY + path,
                                         headers={'Authorization': 'Bearer ' + token, 'Accept': 'application/vnd.github+json'})
        with urllib.request.urlopen(request, timeout=45) as response:
            return json.load(response)
    run = api('/actions/runs/' + args.source_run)
    artifact = api('/actions/artifacts/' + args.artifact_id)
    commit = api('/git/commits/' + args.retained_source)
    tree = api('/git/trees/' + commit['tree']['sha'] + '?recursive=1')
    require(run['id'] == int(args.source_run) and run['head_sha'] == args.source_sha
            and run['repository']['full_name'] == REPOSITORY and run['status'] == 'completed', 'source run mismatch')
    require(artifact['id'] == int(args.artifact_id) and artifact['expired'] is False
            and artifact['name'] == 'stack-diagnostics-' + args.minecraft
            and artifact['workflow_run']['id'] == run['id']
            and artifact['workflow_run']['head_sha'] == args.source_sha, 'artifact provenance mismatch')
    require(commit['sha'] == args.retained_source and tree['sha'] == commit['tree']['sha'], 'retained tree mismatch')
    retained_classes(tree)
    output = Path(args.output)
    output.mkdir(parents=True, exist_ok=True)
    for name, value in (('source-run.json', run), ('source-artifact.json', artifact),
                        ('retained-commit.json', commit), ('retained-tree.json', tree)):
        (output / name).write_text(json.dumps(value, indent=2) + '\n')


def analyze(args):
    output = Path(args.output)
    profile = Path(args.profile)
    report = load(profile)
    stack_diagnostics.validate(report, args.minecraft, args.jar_sha256, args.source_sha, mode='profile', label='current')
    tree, commit = load(output/'retained-tree.json'), load(output/'retained-commit.json')
    require(commit['sha'] == args.retained_source and tree['sha'] == commit['tree']['sha'], 'retained tree changed')
    identification = identify_render_thread(iter_jfr_events(args.events))
    (output/'thread-identification.json').write_text(json.dumps(identification, indent=2) + '\n')
    print('Client loop Java thread candidates:', identification['client_loop_sample_counts'], flush=True)
    require(identification['render_thread_id'] is not None, 'unique client-loop Java thread ID required')
    result = aggregate(iter_jfr_events(args.events), report['phases'], retained_classes(tree),
                       render_thread_id=identification['render_thread_id'])
    result['thread_identification'] = identification
    result['diagnostic_complete'] = all(row['event_types'][event]['render_events'] > 0
                                        for row in result['phases'] for event in (EVENTS[0], ALLOCATION))
    input_paths = {'profile': profile, 'jfr': profile.parent/'stack-profile.jfr', 'events': Path(args.events),
                   'source_run': output/'source-run.json', 'source_artifact': output/'source-artifact.json',
                   'retained_commit': output/'retained-commit.json', 'retained_tree': output/'retained-tree.json'}
    result['provenance'] = dict(label=args.label, source_run=int(args.source_run), artifact_id=int(args.artifact_id),
                                source_sha=args.source_sha, jar_sha256=args.jar_sha256,
                                retained_source_sha=args.retained_source, minecraft=args.minecraft,
                                analyzer_source_sha=__import__('os').environ.get('GITHUB_SHA', 'not-provided'),
                                hashes={name: sha256(path) for name, path in input_paths.items()})
    # Timing remains a distinct paired analysis; preserve every unfavorable row and repetition.
    root = profile.parent.parent
    baseline = stack_diagnostics.load(root/'baseline-timing'/'diagnostic.json')
    timing = stack_diagnostics.load(root/'current-timing'/'diagnostic.json')
    stack_diagnostics.validate(baseline, args.minecraft, stack_diagnostics.BASELINE_SHA256,
                               stack_diagnostics.BASELINE_SOURCE, label='baseline')
    stack_diagnostics.validate(timing, args.minecraft, args.jar_sha256, args.source_sha, label='current')
    result['separate_timing_comparison'] = [{'baseline': old, 'current': new} for old, new in stack_diagnostics.pair_reports(baseline, timing)]
    result['provenance']['hashes']['baseline_timing'] = sha256(root/'baseline-timing'/'diagnostic.json')
    result['provenance']['hashes']['current_timing'] = sha256(root/'current-timing'/'diagnostic.json')
    (output/'attribution.json').write_text(json.dumps(result, indent=2) + '\n')
    (output/'report.md').write_text(markdown(result, args.label, args.source_sha, args.jar_sha256))
    (output/'separate-timing-comparison.md').write_text(stack_diagnostics.markdown(timing, baseline))
    require(result['diagnostic_complete'], 'missing client execution/allocation observations in measured phase; counts preserved')
    print('Retained source JFR attribution complete; raw counts/weights and all phase rows preserved.')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('command', choices=('metadata', 'analyze'))
    parser.add_argument('--source-run', required=True)
    parser.add_argument('--artifact-id', required=True)
    parser.add_argument('--source-sha', required=True)
    parser.add_argument('--jar-sha256', required=True)
    parser.add_argument('--retained-source', required=True)
    parser.add_argument('--minecraft', required=True)
    parser.add_argument('--output', default='attribution')
    parser.add_argument('--label', default='historical-52bb-before-cape-only')
    parser.add_argument('--profile')
    parser.add_argument('--events')
    args = parser.parse_args()
    if args.command == 'metadata':
        metadata(args)
    else:
        require(args.profile is not None and args.events is not None, 'profile and exported events required')
        analyze(args)


if __name__ == '__main__':
    main()
