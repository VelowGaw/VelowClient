import copy
import json
from pathlib import Path
import sys
import tempfile
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from cosmetic_animation_cost import (measurement, SCOPE, EXCLUDES, PROFILES, LOCOMOTION,
                                     MODES, ROUNDS, SAMPLES, WARMUP, FRAMES, VISITS)


def fixture(minecraft='1.21.4', sha256='a' * 64):
    rows = []
    for round_index in range(ROUNDS):
        for comparison in range(3):
            compared = MODES[(comparison + round_index) % 3]
            order = ('baseline', compared, compared, 'baseline') if round_index % 2 == 0 else \
                    (compared, 'baseline', 'baseline', compared)
            for phase, mode in enumerate(order):
                for sample in range(SAMPLES):
                    # Deliberately unfavorable full/reduced timings are valid evidence.
                    rows.append(dict(round=round_index, comparison=compared, phase=phase, mode=mode, sample=sample,
                                     elapsed_ns=100 if mode in ('baseline', 'disabled') else 400,
                                     cpu_ns=0, allocated_bytes=0,
                                     checksum={'baseline': 10.0, 'disabled': 10.0, 'full': 12.0, 'reduced': 11.0}[mode]))
    return dict(schema=1, engine=minecraft, sourceJarSha256=sha256,
                java=25 if minecraft == '26.3' else 17 if minecraft == '1.20.1' else 21,
                javaRuntimeVersion='fixture-runtime', vmName='fixture-vm', scope=SCOPE, excludes=EXCLUDES,
                thread=dict(id=1, name='Render thread', renderThread=True), rounds=ROUNDS,
                samplesPerPhase=SAMPLES, warmupPerPhase=WARMUP, logicalFramesPerSample=FRAMES,
                policyVisitsPerSample=VISITS, profiles=PROFILES, locomotionCases=LOCOMOTION,
                capabilities=dict(threadCpuTime=True, threadAllocatedBytes=True), samples=rows)


def write_fixture(game, minecraft='1.21.4', sha256='a' * 64):
    value = fixture(minecraft, sha256)
    (Path(game) / 'cosmetics-animation-cost.json').write_text(json.dumps(value))
    return value


class CosmeticAnimationCostTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.game = Path(self.temp.name)
        self.path = self.game / 'cosmetics-animation-cost.json'
        self.clean = fixture()
        self.write(self.clean)

    def write(self, value):
        self.path.write_text(json.dumps(value))

    def read(self):
        return measurement(self.game, '1.21.4', 'a' * 64)

    def reject(self, data):
        self.write(data)
        with self.assertRaisesRegex(ValueError, 'cosmetic animation cost'):
            self.read()

    def test_preserves_raw_regressions_zero_supported_counters_and_scope(self):
        result = self.read()
        self.assertEqual(self.clean, result['raw'])
        self.assertEqual(192, result['summary']['baseline']['samples'])
        for mode in MODES:
            self.assertEqual(64, result['summary'][mode]['samples'])
        self.assertEqual(400, result['summary']['full']['elapsed_ns']['p95'])
        self.assertEqual(0, result['summary']['full']['cpu_ns']['p99'])
        self.assertIn('excludes geometry transforms', result['scope'])
        self.assertEqual(result, json.loads(json.dumps(result)))

    def test_missing_oversized_malformed_duplicate_and_nonfinite_json_rejected(self):
        self.path.unlink()
        with self.assertRaisesRegex(ValueError, 'missing raw'):
            self.read()
        for value in ('x' * 2_000_001, '{', '{"schema":1,"schema":1}', '{"schema":NaN}'):
            self.path.write_text(value)
            with self.subTest(value=value[:24]), self.assertRaises(ValueError):
                self.read()

    def test_provenance_runtime_scope_and_workload_cannot_change(self):
        mutations = [('schema', True), ('engine', '26.3'), ('sourceJarSha256', 'b' * 64), ('java', 25),
                     ('java', 21.0), ('scope', 'FPS improvement'), ('excludes', []), ('rounds', 3),
                     ('samplesPerPhase', 7), ('warmupPerPhase', 0), ('logicalFramesPerSample', 1),
                     ('policyVisitsPerSample', VISITS - 1), ('profiles', PROFILES[:-1]),
                     ('locomotionCases', []), ('javaRuntimeVersion', ''), ('vmName', None)]
        for key, value in mutations:
            data = copy.deepcopy(self.clean)
            data[key] = value
            with self.subTest(key=key, value=value):
                self.reject(data)
        for field, value in (('movement', True), ('flying', 0)):
            data = copy.deepcopy(self.clean)
            data['locomotionCases'][0][field] = value
            self.reject(data)

    def test_requires_actual_render_thread_identity_and_explicit_capabilities(self):
        for key, value in (('id', True), ('id', 0), ('name', ''), ('renderThread', False), ('renderThread', 1)):
            data = copy.deepcopy(self.clean)
            data['thread'][key] = value
            with self.subTest(key=key, value=value):
                self.reject(data)
        for field in ('threadCpuTime', 'threadAllocatedBytes'):
            data = copy.deepcopy(self.clean)
            data['capabilities'][field] = 1
            self.reject(data)

    def test_exact_abba_baab_order_all_rounds_and_samples_are_required(self):
        data = copy.deepcopy(self.clean)
        data['samples'].pop()
        self.reject(data)
        for index, field, value in ((0, 'phase', 1), (128, 'round', 0), (32, 'comparison', 'disabled'),
                                     (0, 'mode', 'full'), (1, 'sample', 0), (0, 'sample', False)):
            data = copy.deepcopy(self.clean)
            data['samples'][index][field] = value
            with self.subTest(index=index, field=field):
                self.reject(data)
        data = copy.deepcopy(self.clean)
        data['samples'][0], data['samples'][1] = data['samples'][1], data['samples'][0]
        self.reject(data)

    def test_all_supported_raw_counters_require_finite_nonnegative_integers(self):
        for field in ('elapsed_ns', 'cpu_ns', 'allocated_bytes'):
            invalid = (None, True, -1, .5, float('inf')) + ((0,) if field == 'elapsed_ns' else ())
            for value in invalid:
                data = copy.deepcopy(self.clean)
                data['samples'][0][field] = value
                with self.subTest(field=field, value=value):
                    self.reject(data)

    def test_unsupported_counters_are_null_for_every_sample(self):
        for capability, metric in (('threadCpuTime', 'cpu_ns'), ('threadAllocatedBytes', 'allocated_bytes')):
            data = copy.deepcopy(self.clean)
            data['capabilities'][capability] = False
            self.reject(data)
            for row in data['samples']:
                row[metric] = None
            self.write(data)
            self.assertIsNone(self.read()['summary']['full'][metric])
            data['samples'][-1][metric] = 0
            self.reject(data)

    def test_escaped_checksums_are_finite_repeatable_and_distinguish_policy_paths(self):
        for value in (None, True, float('nan'), float('inf'), 99):
            data = copy.deepcopy(self.clean)
            data['samples'][0]['checksum'] = value
            self.reject(data)
        data = copy.deepcopy(self.clean)
        for row in data['samples']:
            row['checksum'] = 1
        self.reject(data)
        data = copy.deepcopy(self.clean)
        for row in data['samples']:
            if row['mode'] == 'disabled':
                row['checksum'] = 13
        self.reject(data)

    def test_report_and_sample_fields_cannot_be_omitted_or_invented(self):
        for extra in (False, True):
            data = copy.deepcopy(self.clean)
            if extra:
                data['FPS'] = 60
            else:
                data.pop('thread')
            self.reject(data)
            data = copy.deepcopy(self.clean)
            if extra:
                data['samples'][0]['FPS'] = 60
            else:
                data['samples'][0].pop('elapsed_ns')
            self.reject(data)

    def test_all_five_engines_pin_their_exact_java_and_jar(self):
        for minecraft in ('1.20.1', '1.21.1', '1.21.4', '1.21.11', '26.3'):
            with self.subTest(minecraft=minecraft):
                write_fixture(self.game, minecraft, 'b' * 64)
                self.assertEqual(minecraft, measurement(self.game, minecraft, 'b' * 64)['raw']['engine'])
                with self.assertRaises(ValueError):
                    measurement(self.game, minecraft, 'a' * 64)


if __name__ == '__main__':
    unittest.main()
