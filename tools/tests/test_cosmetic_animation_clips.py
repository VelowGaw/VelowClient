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


class ClipPixelEvidenceTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        from io import BytesIO
        from PIL import Image, ImageDraw
        def png(position=None):
            image = Image.new('RGB',(1920,1080),'white')
            if position is not None:
                ImageDraw.Draw(image).rectangle((position,450,position+31,481),fill=(30,80,180))
            output = BytesIO();image.save(output,format='PNG');image.close()
            return output.getvalue()
        cls.control = png()
        cls.model = png(900)
        cls.moved = png(904)

    def setUp(self):
        import hashlib
        self.report = fixture()
        self.files = {}
        for clip in self.report['clips']:
            for row in clip['frames']:
                data = self.control if clip['itemId'] is None else self.moved if not clip['reducedMotion'] and row['index']%2 else self.model
                self.files[row['file']] = data
                row['sha256'] = hashlib.sha256(data).hexdigest()

    def replace(self,clip_id,index,data):
        import hashlib
        clip = next(clip for clip in self.report['clips'] if clip['id']==clip_id)
        row = clip['frames'][index]
        self.files[row['file']] = data
        row['sha256'] = hashlib.sha256(data).hexdigest()

    def validate(self):
        from functools import lru_cache
        from types import SimpleNamespace
        from unittest.mock import patch
        files = self.files
        class Root:
            def __truediv__(self,name):
                return SimpleNamespace(read_bytes=lambda:files[name])
        # Reuse the real PNG decoder and RGB20 pixel counter; cache only repeated
        # synthetic images/pairs so all 3,120 manifest rows remain practical in CI.
        decoder = lru_cache(maxsize=8)(clips._frame.__wrapped__)
        actual_difference = clips._different
        differences = {}
        def difference(image,baseline):
            key = (id(image),id(baseline))
            if key not in differences:
                differences[key] = actual_difference(image,baseline)
            return differences[key]
        with patch.object(clips,'_frame',SimpleNamespace(__wrapped__=decoder)),patch.object(clips,'_different',difference):
            return clips.validate(self.report,Root(),SOURCE,JAR)

    def test_original_png_controls_full_motion_and_reduced_poses_pass(self):
        summaries = self.validate()
        self.assertEqual(26,len(summaries))
        self.assertTrue(all(row['frameCount']==120 for row in summaries))
        self.assertTrue(all(row['maximumChangeFromFirst']==0 for row in summaries if row['id'].startswith('control-') or row['id'].endswith('-reduced')))
        self.assertTrue(all(row['maximumChangeFromFirst']>12 for row in summaries if row['id'].endswith('-full')))

    def test_png_bytes_must_match_recorded_hash(self):
        self.report['clips'][0]['frames'][0]['sha256'] = 'f'*64
        with self.assertRaisesRegex(ValueError,'Original PNG hash mismatch'):
            self.validate()

    def test_a_moving_vanilla_control_is_rejected(self):
        self.replace('control-front',1,self.model)
        with self.assertRaisesRegex(ValueError,'Vanilla control is moving'):
            self.validate()

    def test_a_disappearing_model_is_rejected(self):
        self.replace('halo-full',7,self.control)
        with self.assertRaisesRegex(ValueError,'Model disappeared'):
            self.validate()

    def test_a_motionless_full_model_is_rejected(self):
        for index in range(120):
            self.replace('halo-full',index,self.model)
        with self.assertRaisesRegex(ValueError,'No visible model motion'):
            self.validate()

    def test_a_moving_reduced_pose_is_rejected(self):
        self.replace('halo-reduced',7,self.moved)
        with self.assertRaisesRegex(ValueError,'Reduced-motion pose moved'):
            self.validate()

    def test_corrupt_png_with_matching_manifest_hash_is_rejected(self):
        data = bytearray(self.control);data[29] ^= 1
        self.replace('control-front',0,bytes(data))
        with self.assertRaisesRegex(ValueError,'PNG CRC'):
            self.validate()


if __name__ == '__main__':
    unittest.main()
