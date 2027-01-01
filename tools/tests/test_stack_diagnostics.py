import contextlib
import copy
import io
import json
from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from stack_diagnostics import (BASELINE_SHA256, BASELINE_SOURCE, ENGINES, TIMING_SCOPE,
                               load, main, markdown, pair_reports, summaries, validate)

CURRENT_SHA = 'a' * 64
CURRENT_SOURCE = 'b' * 40


def fixture(minecraft='1.21.4', mode='timing', label='current'):
    data = dict(schema=1, minecraft=minecraft, java=ENGINES[minecraft], mode=mode, label=label,
                source_sha=BASELINE_SOURCE if label == 'baseline' else CURRENT_SOURCE,
                jar_sha256=BASELINE_SHA256 if label == 'baseline' else CURRENT_SHA,
                timing_scope=TIMING_SCOPE[minecraft], items=256, item_stack_count=64,
                warmup_per_phase=100, samples_per_phase=600, repetitions=3, order=[0, 1, 1, 0],
                cpu_supported=True, allocated_bytes_supported=True,
                settings=dict(width=1920, height=1080, fps_limit=260, vsync=False, gui_scale=2,
                              render_distance=3, simulation_distance=5, pause_on_lost_focus=False), phases=[])
    for case in ('STACKS', 'BOOST'):
        for repetition in range(3):
            for phase, enabled in enumerate((0, 1, 1, 0)):
                index = len(data['phases'])
                start = 1_000_000_000 + index * 100_000_000_000
                duration = 590 * 10_000_000 + 9 * 20_000_000 + 50_000_000
                data['phases'].append(dict(start_ns=start, end_ns=start + duration,
                    start_epoch_ms=1_800_000_000_000 + index * 100_000,
                    end_epoch_ms=1_800_000_000_000 + index * 100_000 + duration // 1_000_000, case=case, repetition=repetition, phase=phase, enabled=enabled,
                    raw_ns=[10_000_000] * 590 + [20_000_000] * 9 + [50_000_000],
                    raw_cpu_ns=[1_000_000] * 600, raw_bytes=[1024] * 600,
                    raw_copies=[enabled * (768 if case == 'STACKS' else 3)] * 600,
                    raw_duplicates=[enabled * (255 if case == 'BOOST' else 0)] * 600,
                    active_verified=True, items_verified_start=True, items_verified_end=True,
                    limiter_reason='NONE' if minecraft == '26.3' else 'LEGACY_ACTIVE', limiter_limit=260))
    return data


def verify(data):
    return validate(data, data['minecraft'], CURRENT_SHA, CURRENT_SOURCE, data['mode'], 'current')


class StackDiagnosticsTest(unittest.TestCase):
    def test_complete_reports_on_both_engines_and_both_modes(self):
        for minecraft in ENGINES:
            for mode in ('timing', 'profile'):
                with self.subTest(minecraft=minecraft, mode=mode):
                    data = fixture(minecraft, mode)
                    clean = copy.deepcopy(data)
                    self.assertIs(data, verify(data))
                    self.assertEqual(clean, data)
                    rows = summaries(data)
                    self.assertEqual(12, len(rows))
                    self.assertTrue(all(row['frames'] == 1200 for row in rows))
                    self.assertEqual({'p50': 10, 'p95': 10, 'p99': 20, 'max': 50}, rows[0]['frame_ms'])

    def test_identity_configuration_and_measurement_metadata_are_pinned(self):
        patches = [('schema', True), ('minecraft', '26.3'), ('java', 25), ('jar_sha256', 'c' * 64),
                   ('source_sha', 'c' * 40), ('mode', 'profile'), ('label', 'baseline'),
                   ('timing_scope', 'GPU time'), ('items', 255), ('item_stack_count', 63),
                   ('warmup_per_phase', 99), ('samples_per_phase', 599), ('repetitions', 2),
                   ('order', [False, 1, 1, 0]), ('cpu_supported', 1), ('allocated_bytes_supported', None)]
        for key, value in patches:
            with self.subTest(key=key):
                data = fixture()
                data[key] = value
                with self.assertRaises(ValueError):
                    validate(data, '1.21.4', CURRENT_SHA, CURRENT_SOURCE, 'timing', 'current')
        for key, value in [('width', 1280), ('height', 720), ('fps_limit', 30), ('vsync', True),
                           ('gui_scale', 3), ('render_distance', 4), ('simulation_distance', 4),
                           ('pause_on_lost_focus', True)]:
            with self.subTest(setting=key):
                data = fixture()
                data['settings'][key] = value
                with self.assertRaises(ValueError):
                    verify(data)

    def test_phase_count_order_markers_and_active_scene_guards(self):
        for key, value in [('case', 'BOOST'), ('repetition', 1), ('phase', 1), ('enabled', False),
                           ('active_verified', False), ('items_verified_start', False),
                           ('items_verified_end', False), ('limiter_reason', 'SHORT_AFK'), ('limiter_limit', 30)]:
            with self.subTest(key=key):
                data = fixture()
                data['phases'][0][key] = value
                with self.assertRaises(ValueError):
                    verify(data)
        for length in (0, 23, 25):
            data = fixture()
            data['phases'] = (data['phases'] + [copy.deepcopy(data['phases'][-1])])[:length]
            with self.subTest(length=length), self.assertRaises(ValueError):
                verify(data)
        data = fixture()
        data['phases'][1], data['phases'][2] = data['phases'][2], data['phases'][1]
        with self.assertRaises(ValueError):
            verify(data)

    def test_partial_noninteger_negative_and_nonfinite_samples_are_rejected(self):
        for key in ('raw_ns', 'raw_cpu_ns', 'raw_bytes', 'raw_copies', 'raw_duplicates'):
            for value in (None, [], [1] * 599, [1] * 601, [True] * 600,
                          [-1] * 600, [float('nan')] * 600, [float('inf')] * 600):
                with self.subTest(key=key, kind=type(value).__name__, size=len(value) if isinstance(value, list) else 0):
                    data = fixture()
                    data['phases'][0][key] = value
                    with self.assertRaises(ValueError):
                        verify(data)
        data = fixture()
        data['phases'][0]['raw_ns'][0] = 0
        with self.assertRaises(ValueError):
            verify(data)

    def test_clock_markers_bound_exact_raw_samples_without_assuming_epoch_is_monotonic(self):
        for key, value in [('start_ns', 0), ('end_ns', 1), ('start_epoch_ms', True), ('end_epoch_ms', 0)]:
            data = fixture()
            data['phases'][0][key] = value
            with self.subTest(key=key), self.assertRaises(ValueError):
                verify(data)
        data = fixture()
        data['phases'][0]['end_ns'] += 1
        with self.assertRaises(ValueError):
            verify(data)
        data = fixture()
        row = data['phases'][1]
        row['start_ns'] = data['phases'][0]['end_ns'] - 1
        row['end_ns'] = row['start_ns'] + sum(row['raw_ns'])
        with self.assertRaises(ValueError):
            verify(data)
        data = fixture()
        data['phases'][0]['end_epoch_ms'] = data['phases'][0]['start_epoch_ms'] - 1
        verify(data)


    def test_every_measured_frame_must_preserve_expected_work_and_entity_markers(self):
        for index, key in ((1, 'raw_copies'), (1, 'raw_duplicates'), (0, 'raw_copies'),
                           (13, 'raw_copies'), (13, 'raw_duplicates'), (12, 'raw_duplicates')):
            with self.subTest(index=index, key=key):
                data = fixture()
                data['phases'][index][key][-1] += 1
                with self.assertRaises(ValueError):
                    verify(data)

    def test_unsupported_cpu_and_allocation_are_null_instead_of_fake_zeroes(self):
        for flag, key, field in (('cpu_supported', 'raw_cpu_ns', 'cpu_ms'),
                                 ('allocated_bytes_supported', 'raw_bytes', 'allocated_bytes')):
            data = fixture()
            data[flag] = False
            with self.assertRaises(ValueError):
                verify(data)
            for row in data['phases']:
                row[key] = None
            verify(data)
            self.assertTrue(all(row[field] is None for row in summaries(data)))
            self.assertIn('unsupported', markdown(data))

    def test_regressions_and_each_repetition_are_retained(self):
        baseline, current = fixture(label='baseline'), fixture()
        for row in current['phases']:
            row['raw_ns'] = [value * 2 for value in row['raw_ns']]
            row['end_ns'] = row['start_ns'] + sum(row['raw_ns'])
        verify(current)
        validate(baseline, '1.21.4', BASELINE_SHA256, BASELINE_SOURCE, 'timing', 'baseline')
        pairs = pair_reports(baseline, current)
        self.assertEqual(12, len(pairs))
        self.assertTrue(all(new['frame_ms']['p99'] == old['frame_ms']['p99'] * 2 for old, new in pairs))
        report = markdown(current, baseline)
        self.assertIn('20.000 → 40.000 (2.000x)', report)
        for repetition in (1, 2, 3):
            self.assertIn(f'| STACKS | {repetition} |', report)
            self.assertIn(f'| BOOST | {repetition} |', report)

    def test_profile_and_mismatched_settings_are_never_pooled_with_timing(self):
        baseline, current = fixture(label='baseline'), fixture()
        for key, value in [('mode', 'profile'), ('minecraft', '26.3'),
                           ('timing_scope', 'different callback'), ('cpu_supported', False)]:
            changed = copy.deepcopy(current)
            changed[key] = value
            with self.subTest(key=key), self.assertRaises(ValueError):
                pair_reports(baseline, changed)
        current['settings']['width'] = 1280
        with self.assertRaises(ValueError):
            pair_reports(baseline, current)

    def test_json_loading_rejects_duplicate_keys_and_nonfinite_constants(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / 'report.json'
            for text in ('{"schema":1,"schema":1}', '{"raw":NaN}', '{"raw":Infinity}', 'invalid'):
                path.write_text(text)
                with self.subTest(text=text), self.assertRaises(ValueError):
                    load(path)

    def test_cli_writes_matched_comparison_and_checks_baseline_provenance(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            baseline, current, output = root / 'baseline.json', root / 'current.json', root / 'summary.md'
            baseline.write_text(json.dumps(fixture(label='baseline')))
            current.write_text(json.dumps(fixture()))
            argv = ['stack_diagnostics.py', str(current), '--minecraft', '1.21.4', '--sha256', CURRENT_SHA,
                    '--source-sha', CURRENT_SOURCE, '--label', 'current', '--compare', str(baseline), '--output', str(output)]
            with patch.object(sys, 'argv', argv), contextlib.redirect_stdout(io.StringIO()):
                main()
            self.assertIn('Pinned baseline → current', output.read_text())
            changed = fixture(label='baseline')
            changed['jar_sha256'] = 'f' * 64
            baseline.write_text(json.dumps(changed))
            with patch.object(sys, 'argv', argv), self.assertRaises(ValueError):
                main()


if __name__ == '__main__':
    unittest.main()
