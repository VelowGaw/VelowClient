import copy
import unittest
import cosmetic_animation_clips as clips

SOURCE = 'a'*40
JAR = 'b'*64

def fixture():
    report = dict(schema=1,engine='1.21.4',java=21,sourceSha=SOURCE,sourceJarSha256=JAR,measurement=clips.SCOPE,logicalPoseRate=60,framesPerClip=120,restoredFixture=True,clips=[])
    frame = 0
    for name,view,item,reduced in clips.expected_clips():
        rows = []
        for index in range(120):
            frame += 1
            rows.append(dict(index=index,seconds=index/60,clockSeconds=index/60,renderFrame=frame,file='cosmetic-clips/'+name+'/frames/frame-'+str(index).zfill(4)+'.png',sha256='c'*64,width=1920,height=1080))
        report['clips'].append(dict(id=name,view=view,itemId=item,reducedMotion=reduced,frames=rows))
    return report

class ClipManifestTest(unittest.TestCase):
    def setUp(self):
        self.report = fixture()

    def test_complete_logical_pose_sequence_is_accepted(self):
        self.assertIs(self.report,clips.manifest(self.report,SOURCE,JAR))

    def test_wrong_source_jar_or_scope_is_rejected(self):
        for key,value in (('sourceSha','d'*40),('sourceJarSha256','d'*64),('measurement','60 FPS achieved'),('java',17),('logicalPoseRate',30),('restoredFixture',False),('schema',True)):
            report = copy.deepcopy(self.report);report[key] = value
            with self.subTest(key=key),self.assertRaises(ValueError):
                clips.manifest(report,SOURCE,JAR)

    def test_missing_or_reordered_models_are_rejected(self):
        for change in ('missing','order','mode'):
            report = copy.deepcopy(self.report)
            if change=='missing': report['clips'].pop()
            elif change=='order': report['clips'][2],report['clips'][3] = report['clips'][3],report['clips'][2]
            else: report['clips'][2]['reducedMotion'] = True
            with self.subTest(change=change),self.assertRaises(ValueError):
                clips.manifest(report,SOURCE,JAR)

    def test_missing_pose_or_reused_render_boundary_is_rejected(self):
        for change in ('missing','index','repeat','reset'):
            report = copy.deepcopy(self.report)
            rows = report['clips'][1]['frames']
            if change=='missing': rows.pop()
            elif change=='index': rows[1]['index'] = 0
            elif change=='repeat': rows[1]['renderFrame'] = rows[0]['renderFrame']
            else: rows[0]['renderFrame'] = 1
            with self.subTest(change=change),self.assertRaises(ValueError):
                clips.manifest(report,SOURCE,JAR)

    def test_shifted_clock_nonfinite_and_bool_time_are_rejected(self):
        for key,value in (('seconds',.05),('clockSeconds',.05),('seconds',float('nan')),('clockSeconds',float('inf')),('clockSeconds',True)):
            report = copy.deepcopy(self.report);report['clips'][3]['frames'][1][key] = value
            with self.subTest(key=key,value=value),self.assertRaises(ValueError):
                clips.manifest(report,SOURCE,JAR)

    def test_traversal_dimensions_hash_and_unknown_fields_are_rejected(self):
        for key,value in (('file','../../private.png'),('width',1280),('height',720),('sha256','bad'),('extra','bad')):
            report = copy.deepcopy(self.report);report['clips'][2]['frames'][0][key] = value
            with self.subTest(key=key),self.assertRaises(ValueError):
                clips.manifest(report,SOURCE,JAR)

if __name__ == '__main__':
    unittest.main()
