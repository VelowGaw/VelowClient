"""Meaningful parser/attribution checks; executed only in the isolated GitHub Actions job."""
from datetime import datetime, timezone
from pathlib import Path
import sys
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import stack_jfr_attribution as jfr


BUDGET = 'io.github.velowgaw.velow.RenderBudget'
OPTIMIZER = 'io.github.velowgaw.velow.Optimizer'
RETAINED = {BUDGET, OPTIMIZER}


def phase(start=1000, end=2000, index=0):
    return dict(case='STACKS', repetition=0, phase=index, enabled=index % 2,
                start_epoch_ms=start, end_epoch_ms=end)


def frame(owner=BUDGET, name='sample'):
    return {'method': {'type': {'name': owner}, 'name': name, 'descriptor': '()V'}}


def event(when=1500, kind=jfr.EVENTS[0], thread='Render thread', frames=None, weight=None):
    values = {'startTime': datetime.fromtimestamp(when/1000, timezone.utc).isoformat(),
              'stackTrace': {'truncated': False, 'frames': [frame()] if frames is None else frames}}
    if thread is not None:
        values['eventThread' if kind == jfr.ALLOCATION else 'sampledThread'] = {'javaName': thread, 'osName': 'misleading-os-name'}
    if weight is not None:
        values['weight'] = weight
    return {'type': kind, 'values': values}


class StackJfrAttributionTest(unittest.TestCase):
    def test_phase_boundaries_are_half_open_and_warmup_gaps_and_other_types_are_excluded(self):
        data = jfr.aggregate([event(when) for when in (999, 1000, 1999, 2000, 2500, 3000, 3999, 4000)]
                             + [event(1500, kind='jdk.ThreadSleep')],
                             [phase(), phase(3000, 4000, 1)], RETAINED)
        self.assertEqual(4, data['totals'][jfr.EVENTS[0]]['render_events'])
        self.assertEqual([2, 2], [p['event_types'][jfr.EVENTS[0]]['render_events'] for p in data['phases']])
        self.assertEqual(4, data['exclusions']['outside_measured_phase_windows'])
        self.assertEqual(1, data['exclusions']['other_event_type'])
        self.assertEqual(0, data['phases'][0]['event_types'][jfr.ALLOCATION]['render_events'])

    def test_real_nested_thread_identity_does_not_match_worker_or_substring_names(self):
        data = jfr.aggregate([event(thread='Server thread'), event(thread='Not Render thread'), event()], [phase()], RETAINED)
        row = data['totals'][jfr.EVENTS[0]]
        self.assertEqual(3, row['events']);self.assertEqual(2, row['non_render_thread'])
        self.assertEqual(1, row['render_events']);self.assertEqual(1, row['with_retained_method'])

    def test_inclusive_methods_deduplicate_recursion_and_first_retained_is_separate(self):
        frames = [frame('java.lang.Thread', 'run'), frame(BUDGET, 'draw'), frame(BUDGET, 'draw'), frame(OPTIMIZER, 'copy')]
        data = jfr.aggregate([event(frames=frames)], [phase(), phase(3000, 4000, 1)], RETAINED)
        row = data['totals'][jfr.EVENTS[0]]
        self.assertEqual(2, len(row['retained_inclusive']))
        self.assertEqual([1, 1], [item['samples'] for item in row['retained_inclusive']])
        self.assertEqual(BUDGET+'.draw()V', row['first_retained'][0]['method'])
        self.assertEqual(1, row['with_retained_method'])
        self.assertEqual([], data['phases'][1]['event_types'][jfr.EVENTS[0]]['retained_inclusive'])

    def test_missing_allocation_weights_are_explicit_and_signed_recorded_weights_are_preserved(self):
        data = jfr.aggregate([event(kind=jfr.ALLOCATION, weight=123), event(kind=jfr.ALLOCATION, weight=-4),
                              event(kind=jfr.ALLOCATION), event(kind=jfr.ALLOCATION, weight=True)], [phase()], RETAINED)
        row = data['totals'][jfr.ALLOCATION]
        self.assertEqual(119, row['allocation_weight_bytes_known'])
        self.assertEqual(2, row['allocation_weight_known_events'])
        self.assertEqual(2, row['allocation_weight_missing_events'])
        self.assertEqual(4, row['retained_inclusive'][0]['samples'])
        self.assertEqual(119, row['retained_inclusive'][0]['allocation_weight_bytes_known'])
        missing = jfr.aggregate([event(kind=jfr.ALLOCATION)], [phase()], RETAINED)['totals'][jfr.ALLOCATION]
        self.assertIsNone(missing['allocation_weight_bytes_known'])
        self.assertIsNone(missing['retained_inclusive'][0]['allocation_weight_bytes_known'])

    def test_missing_thread_stack_and_malformed_frames_are_counted_without_inventing_attribution(self):
        truncated = event(frames=[None, frame()]);truncated['values']['stackTrace']['truncated'] = True
        data = jfr.aggregate([event(thread=None), event(frames=[]), truncated], [phase()], RETAINED)
        row = data['totals'][jfr.EVENTS[0]]
        self.assertEqual(1, row['missing_thread']);self.assertEqual(1, row['missing_stack'])
        self.assertEqual(1, row['truncated_stack']);self.assertEqual(1, row['malformed_frames'])
        self.assertEqual(1, row['with_retained_method'])

    def test_retained_source_set_excludes_smoke_drivers_retired_accessories_and_reports_merged_mixins_separately(self):
        tree = {'truncated': False, 'tree': [
            {'path': 'src/shared/java/io/github/velowgaw/velow/RenderBudget.java', 'type': 'blob'},
            {'path': 'next/src/main/java/io/github/velowgaw/velow/Optimizer.java', 'type': 'blob'},
            {'path': 'src/smoke/shared/io/github/velowgaw/velow/StackRenderScene.java', 'type': 'blob'},
            {'path': 'src/test/java/io/github/velowgaw/velow/RenderBudgetTest.java', 'type': 'blob'}]}
        self.assertEqual(RETAINED, jfr.retained_classes(tree))
        frames = [frame('io.github.velowgaw.velow.cosmetics.CosmeticRenderer', 'draw'),
                  frame('io.github.velowgaw.velow.StackRenderScene', 'sample'),
                  frame('net.minecraft.class_1', 'handler$velowclient$copy'), frame(BUDGET+'$Entry', 'copy')]
        data = jfr.aggregate([event(frames=frames)], [phase()], RETAINED)
        self.assertEqual(2, len(data['unmapped_velow_class_frame_occurrences']))
        self.assertEqual(1, len(data['unmapped_mixin_candidate_frame_occurrences']))
        self.assertEqual(BUDGET+'$Entry.copy()V', data['totals'][jfr.EVENTS[0]]['first_retained'][0]['method'])

    def test_slash_class_names_and_os_name_fallback_are_supported(self):
        raw = event(frames=[frame(BUDGET.replace('.', '/'))])
        raw['values']['sampledThread'] = {'osName': 'Render thread'}
        data = jfr.aggregate([raw], [phase()], RETAINED)
        self.assertEqual(BUDGET+'.sample()V', data['totals'][jfr.EVENTS[0]]['first_retained'][0]['method'])

    def test_missing_or_invalid_timestamps_overlapping_windows_and_truncated_trees_fail_closed(self):
        raw = event();del raw['values']['startTime']
        with self.assertRaises(ValueError):jfr.aggregate([raw], [phase()], RETAINED)
        raw = event();raw['values']['startTime'] = '2027-01-02T01:00:00'
        with self.assertRaises(ValueError):jfr.aggregate([raw], [phase()], RETAINED)
        with self.assertRaises(ValueError):jfr.aggregate([], [phase(), phase(1500, 2500, 1)], RETAINED)
        with self.assertRaises(ValueError):jfr.retained_classes({'truncated': True, 'tree': []})


if __name__ == '__main__':
    unittest.main()
