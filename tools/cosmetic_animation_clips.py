"""Validate real-render clip exports. Presentation rate is not measured game FPS."""
import argparse
import hashlib
import json
import math
from pathlib import Path
import re
import statistics
import subprocess

from cosmetic_evidence import ANIMATION_IDS, CATALOG, _different, _frame, _nonfinite, _unique

SCOPE = 'Real Minecraft production-JAR renders of 120 consecutive logical poses sampled at 60 poses per second; exported 60 fps presentation is not measured game FPS, real-time smoothness, GPU time or physical-device performance'
FRAMES, RATE = 120, 60
BASE_KEYS = {'schema','engine','java','sourceSha','sourceJarSha256','measurement','logicalPoseRate','framesPerClip','restoredFixture','clips'}
ROW_KEYS = {'index','seconds','clockSeconds','renderFrame','file','sha256','width','height'}

def expected_clips():
    rows = [('control-front','FRONT',None,False),('control-back','BACK',None,False)]
    slots = dict(CATALOG)
    for reduced in (False,True):
        for item in ANIMATION_IDS:
            rows.append((item+('-reduced' if reduced else '-full'),'FRONT' if slots[item]=='HEAD' else 'BACK',item,reduced))
    return rows


def manifest(report, source, jar):
    if type(report) is not dict or set(report) != BASE_KEYS:
        raise ValueError('Wrong clip manifest schema')
    if not re.fullmatch('[0-9a-f]{40}', source) or not re.fullmatch('[0-9a-f]{64}', jar):
        raise ValueError('Invalid expected exact source or JAR hash')
    for key,value in (('schema',1),('engine','1.21.4'),('java',21),('sourceSha',source),('sourceJarSha256',jar),('measurement',SCOPE),('logicalPoseRate',RATE),('framesPerClip',FRAMES),('restoredFixture',True)):
        if type(report[key]) is not type(value) or report[key] != value:
            raise ValueError('Wrong clip manifest '+key)
    if type(report['clips']) is not list or len(report['clips']) != 26:
        raise ValueError('Need all 26 clips')
    last_frame = 0
    for clip,expected in zip(report['clips'],expected_clips()):
        if type(clip) is not dict or set(clip) != {'id','view','itemId','reducedMotion','frames'}:
            raise ValueError('Wrong clip record fields')
        for key,value in zip(('id','view','itemId','reducedMotion'),expected):
            if type(clip[key]) is not type(value) or clip[key] != value:
                raise ValueError('Wrong clip identity or order')
        if type(clip['frames']) is not list or len(clip['frames']) != FRAMES:
            raise ValueError('Need exactly 120 original frames per clip')
        for index,row in enumerate(clip['frames']):
            if type(row) is not dict or set(row) != ROW_KEYS:
                raise ValueError('Wrong frame fields')
            if type(row['index']) is not int or row['index'] != index:
                raise ValueError('Wrong logical frame index')
            for key in ('seconds','clockSeconds'):
                if type(row[key]) not in (int,float) or not math.isfinite(row[key]) or abs(row[key]-index/RATE)>1e-12:
                    raise ValueError('Wrong logical pose clock')
            if type(row['renderFrame']) is not int or row['renderFrame'] <= last_frame:
                raise ValueError('Missing independent actual render boundary')
            last_frame = row['renderFrame']
            if row['file'] != 'cosmetic-clips/'+clip['id']+'/frames/frame-'+str(index).zfill(4)+'.png':
                raise ValueError('Unexpected original PNG path')
            if type(row['sha256']) is not str or not re.fullmatch('[0-9a-f]{64}',row['sha256']):
                raise ValueError('Invalid original PNG hash')
            if type(row['width']) is not int or type(row['height']) is not int or (row['width'],row['height']) != (1920,1080):
                raise ValueError('Wrong original framebuffer dimensions')
    return report


def validate(report, root, source, jar):
    manifest(report,source,jar)
    controls, noise, summaries = {}, {}, []
    for clip in report['clips']:
        first = previous = None
        unique, adjacent = set(), []
        maximum = minimum_visible = 0
        for row in clip['frames']:
            data = (root/row['file']).read_bytes()
            if hashlib.sha256(data).hexdigest() != row['sha256']:
                raise ValueError('Original PNG hash mismatch: '+row['file'])
            image,digest = _frame.__wrapped__(data)
            unique.add(digest)
            if first is None:
                first = image
            difference = _different(image,first)
            maximum = max(maximum,difference)
            if previous is not None:
                adjacent.append(_different(image,previous))
            previous = image
            if clip['itemId'] is not None:
                visible = _different(image,controls[clip['view']])
                minimum_visible = visible if row['index']==0 else min(minimum_visible,visible)
                if visible <= max(12,noise[clip['view']]*3):
                    raise ValueError('Model disappeared: '+clip['id'])
        threshold = max(12,noise.get(clip['view'],0)*3)
        if clip['itemId'] is None:
            if maximum > 96:
                raise ValueError('Vanilla control is moving: '+clip['id'])
            controls[clip['view']],noise[clip['view']] = first,maximum
        elif clip['reducedMotion']:
            if maximum > max(64,threshold):
                raise ValueError('Reduced-motion pose moved: '+clip['id'])
        elif maximum <= threshold or len(unique)<2:
            raise ValueError('No visible model motion: '+clip['id'])
        summaries.append(dict(id=clip['id'],frameCount=FRAMES,uniquePlayerRegions=len(unique),maximumChangeFromFirst=maximum,minimumVisiblePixels=minimum_visible,maximumAdjacentChange=max(adjacent),medianAdjacentChange=statistics.median(adjacent)))
    return summaries


def encode(report, root, output):
    output.mkdir(parents=True,exist_ok=True)
    version = subprocess.check_output(['ffmpeg','-version'],text=True).splitlines()[0]
    exports = []
    for clip in report['clips']:
        target = output/(clip['id']+'.mp4')
        command = ['ffmpeg','-nostdin','-y','-loglevel','error','-framerate',str(RATE),'-start_number','0','-i',str(root/'cosmetic-clips'/clip['id']/'frames'/'frame-%04d.png'),'-frames:v',str(FRAMES),'-an','-c:v','libx264','-preset','veryfast','-crf','18','-pix_fmt','yuv420p','-movflags','+faststart',str(target)]
        subprocess.run(command,check=True)
        probe = json.loads(subprocess.check_output(['ffprobe','-v','error','-count_frames','-show_streams','-of','json',str(target)],text=True))
        streams = probe['streams']
        if len(streams)!=1 or streams[0]['codec_type']!='video' or streams[0]['width']!=1920 or streams[0]['height']!=1080 or streams[0]['avg_frame_rate']!='60/1' or int(streams[0]['nb_read_frames'])!=FRAMES:
            raise ValueError('Invalid silent video export: '+clip['id'])
        exports.append(dict(id=clip['id'],file=target.name,sha256=hashlib.sha256(target.read_bytes()).hexdigest(),bytes=target.stat().st_size,presentationRate=RATE,frames=FRAMES,seconds=FRAMES/RATE,command=command,streams=streams))
    for label,ids in (('all-full',[x+'-full' for x in ANIMATION_IDS]),('all-reduced',[x+'-reduced' for x in ANIMATION_IDS])):
        listing = output/(label+'.txt')
        listing.write_text(''.join("file '"+name+".mp4'"+chr(10) for name in ids))
        subprocess.run(['ffmpeg','-nostdin','-y','-loglevel','error','-f','concat','-safe','0','-i',str(listing),'-an','-c','copy','-movflags','+faststart',str(output/(label+'.mp4'))],check=True)
    return dict(ffmpeg=version,exports=exports,measurement=SCOPE,noInterpolation=True,noScaling=True,noAudio=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root',type=Path)
    parser.add_argument('--source',required=True)
    parser.add_argument('--jar',required=True)
    parser.add_argument('--encode',type=Path)
    args = parser.parse_args()
    path = args.root/'cosmetic-animation-clips.json'
    data = path.read_bytes()
    report = json.loads(data,object_pairs_hook=_unique,parse_constant=_nonfinite)
    summaries = validate(report,args.root,args.source,args.jar)
    result = dict(schema=1,sourceSha=args.source,sourceJarSha256=args.jar,originalManifestSha256=hashlib.sha256(data).hexdigest(),measurement=SCOPE,clips=summaries,originalFrames=3120,passed=True)
    if args.encode:
        result['presentation'] = encode(report,args.root,args.encode)
    (args.root/'cosmetic-animation-clips-validated.json').write_text(json.dumps(result,indent=2)+chr(10))
    print(json.dumps(dict(passed=True,clips=len(summaries),originalFrames=3120,scope=SCOPE)))

if __name__ == '__main__':
    main()
