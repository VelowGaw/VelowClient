import copy
import json
import tempfile
from pathlib import Path
import unittest

from frame_evidence import verify, monitor_sample


def recording(raw):
    import statistics
    ordered = sorted(raw)
    median = statistics.median(ordered)
    k = (len(raw) + 99) // 100
    environment = dict.fromkeys(('os_name', 'os_version', 'architecture', 'java_runtime', 'java_vendor',
                                 'cpu_description', 'cpu_description_source', 'os_reported_memory_source',
                                 'gl_vendor', 'gl_renderer', 'gl_version', 'velow_sha256'))
    environment.update(available_processors=4, jvm_max_heap_bytes=2_147_483_648,
                       os_reported_memory_bytes=None, loaded_mods={'minecraft': '1.21.4'})
    return dict(schema=2, minecraft='1.21.4', java=21, width=720, height=480, fps_limit=260,
                vsync=False, hud_hidden=False, hud=['FPS', 'COORDINATES', 'KEYSTROKES'],
                options=dict(TARGET=240, GAME=0, PARTICLES=1, STACKS=1, DEBRIS=1, BLOCKS=1,
                             GEAR=0, PROJECTILES=0, BURSTS=0, CARTS=0, CHUNKS=0),
                frames=len(raw), elapsed_ns=sum(raw), raw_ns=raw,
                median_fps=round(1e9 / median, 3), p50_ms=median / 1e6,
                p95_ms=ordered[(95 * len(raw) + 99) // 100 - 1] / 1e6,
                p99_ms=ordered[(99 * len(raw) + 99) // 100 - 1] / 1e6,
                average_fps=round(len(raw) * 1e9 / sum(raw), 3),
                minimum_instantaneous_fps=round(1e9 / ordered[-1], 3),
                peak_instantaneous_fps=round(1e9 / ordered[0], 3),
                low_1_percent_fps=round(k * 1e9 / sum(ordered[-k:]), 3), low_1_percent_frames=k,
                measurement='active_gameplay_callback_intervals', environment=environment)


class FrameEvidenceTest(unittest.TestCase):
    def test_uneven_intervals_keep_the_stall_and_weight_elapsed_time(self):
        sample = recording([10_000_000] * 100 + [59_000_000_000])
        self.assertIs(verify(sample, '1.21.4', 21), sample)
        self.assertEqual(1.683, sample['average_fps'])
        self.assertEqual(.017, sample['minimum_instantaneous_fps'])
        self.assertEqual(100, sample['peak_instantaneous_fps'])
        self.assertEqual(.034, sample['low_1_percent_fps'])
        self.assertEqual(2, sample['low_1_percent_frames'])
        self.assertEqual(10, sample['p99_ms'])
        for field, wrong in (('average_fps', 99), ('minimum_instantaneous_fps', 100),
                             ('peak_instantaneous_fps', 1), ('low_1_percent_fps', 100),
                             ('low_1_percent_frames', 1), ('average_fps', True),
                             ('low_1_percent_fps', float('nan'))):
            with self.subTest(field=field, wrong=wrong), self.assertRaisesRegex(ValueError, 'Monitor'):
                verify({**sample, field: wrong}, '1.21.4', 21)

    def test_ceiling_boundary_single_frame_and_historical_records(self):
        for raw, count in (([60_000_000_000], 1), ([600_000_000] * 100, 1),
                           ([100_000_000] * 600, 6)):
            sample = recording(raw)
            self.assertEqual(count, sample['low_1_percent_frames'])
            verify(sample, '1.21.4', 21)
        old = recording([100_000_000] * 600)
        old['schema'] = 1
        for key in ('environment', 'measurement', 'average_fps', 'minimum_instantaneous_fps',
                    'peak_instantaneous_fps', 'low_1_percent_fps', 'low_1_percent_frames'):
            old.pop(key)
        verify(old, '1.21.4', 21)

    def test_metadata_unknowns_json_escaping_and_heap_are_distinct(self):
        sample = recording([100_000_000] * 600)
        sample['environment']['gl_renderer'] = 'GPU \\"A"\n\t\x01'
        parsed = json.loads(json.dumps(sample))
        verify(parsed, '1.21.4', 21)
        self.assertEqual(sample['environment'], parsed['environment'])
        for key, value in (('available_processors', True), ('jvm_max_heap_bytes', 0),
                           ('os_reported_memory_bytes', -1), ('os_reported_memory_bytes', 4_000_000_000),
                           ('cpu_description', 'unattributed CPU'), ('velow_sha256', 'guessed'),
                           ('loaded_mods', {'minecraft': None})):
            bad = copy.deepcopy(sample)
            bad['environment'][key] = value
            with self.subTest(key=key), self.assertRaisesRegex(ValueError, 'Monitor'):
                verify(bad, '1.21.4', 21)
        bad = copy.deepcopy(sample)
        del bad['environment']['gl_renderer']
        with self.assertRaisesRegex(ValueError, 'Monitor'):
            verify(bad, '1.21.4', 21)

    def test_current_candidate_requires_current_schema_and_exact_jar(self):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            (root / 'velow-frames').mkdir()
            file = root / 'velow-frames/frames-test.json'
            sample = recording([100_000_000] * 600)
            for schema, digest, minecraft in ((1, 'a' * 64, '1.21.4'),
                                               (2, None, '1.21.4'), (2, 'b' * 64, '1.21.4'),
                                               (2, 'a' * 64, '1.21.1')):
                bad = copy.deepcopy(sample)
                bad['schema'] = schema
                bad['environment']['velow_sha256'] = digest
                bad['environment']['loaded_mods']['minecraft'] = minecraft
                file.write_text(json.dumps(bad))
                with self.subTest(schema=schema, digest=digest, minecraft=minecraft), self.assertRaisesRegex(ValueError, 'Monitor'):
                    monitor_sample(root, '1.21.4', 21, 'a' * 64)
            sample['environment']['velow_sha256'] = 'a' * 64
            file.write_text(json.dumps(sample))
            self.assertEqual(sample, monitor_sample(root, '1.21.4', 21, 'a' * 64))
