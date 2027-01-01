"""Validate and describe isolated draw-instrumented frame data; no hardware/FPS claim."""
import hashlib
import json
import math
import os
from pathlib import Path
import statistics
import sys

def require(value, message):
    if not value:
        raise ValueError(message)

def main(path):
    report=json.loads(path.read_text())
    require(report['schema']==2 and report['passed'] is True,'Incomplete benchmark')
    engine=os.environ['TARGET_MC']
    require(report['engine']==engine,'Engine mismatch')
    require(report['java']==(25 if engine=='26.3' else 17 if engine=='1.20.1' else 21),'Wrong game Java')
    require(report['sourceJarSha256']==os.environ['TESTED_JAR_HASH'],'Exact tested JAR mismatch')
    samples=report['samples']
    require(len(samples)==3456 and report['totalFrames']==4896,'Incomplete paired frames')
    require(report['warmupFramesPerPhase']==20 and report['measuredFramesPerPhase']==48,'Warmup/sample contract changed')
    pairs=[('OFF','FULL'),('OFF','REDUCED'),('FULL','REDUCED')]
    grouped={}
    for i,row in enumerate(samples):
        phase=i//48
        local=phase%24
        loadout=phase//24
        pair=local//8
        round_=local//4%2
        part=local%4
        index=0 if part in (0,3) else 1
        mode=pairs[pair][index if round_==0 else 1-index]
        require((row['loadout'],row['pair'],row['round'],row['order'],row['phase'],row['mode'],row['sample'])==(loadout,pair,round_,'ABBA' if round_==0 else 'BAAB',part,mode,i%48),'Sequence changed')
        legacy=engine in ('1.20.1','1.21.1')
        reason='CONFIGURED_ONLY' if legacy else 'ACTIVE_LIMIT_260' if engine=='1.21.4' else 'NONE'
        require(row['actualFrameLimit']==(None if legacy else 260) and row['limiterReason']==reason,'Unverified or throttled frame limiter')
        require(type(row['wallNanos']) is int and row['wallNanos']>0,'Invalid wall clock')
        for key,supported in [('cpuNanos','cpuSupported'),('allocatedBytes','allocationSupported')]:
            require((type(row[key]) is int and row[key]>=0) if report[supported] else row[key] is None,'Invalid/unsupported '+key)
        profile=report['loadouts'][loadout]
        expected=(0,0) if mode=='OFF' else (profile['expectedDrawCalls'],profile['expectedVertices'])
        require((row['meshDrawCalls'],row['vertices'])==expected and (mode=='OFF' or expected[0]>0 and expected[1]>0),'Actual mesh execution missing')
        grouped.setdefault((loadout,pair,mode),[]).append(row)
    summary=[]
    for (loadout,pair,mode),rows in grouped.items():
        entry={'loadout':loadout,'pair':pair,'mode':mode,'samples':len(rows)}
        for key in ('wallNanos','cpuNanos','allocatedBytes'):
            values=sorted(row[key] for row in rows if row[key] is not None)
            entry[key]=None if not values else {'median':statistics.median(values),'p95':values[math.ceil(len(values)*.95)-1],'p99':values[math.ceil(len(values)*.99)-1]}
        summary.append(entry)
    provenance={'productionSource':os.environ['PRODUCTION_SOURCE'],'driverSource':os.environ['GITHUB_SHA'],'runId':os.environ['GITHUB_RUN_ID'],'rawSha256':hashlib.sha256(path.read_bytes()).hexdigest()}
    output={'measurement':report['measurement'],'limiterControl':report['limiterControl'],'provenance':provenance,'loadouts':report['loadouts'],'summary':summary,'validatedSamples':len(samples)}
    path.with_name('cosmetics-frame-cost-summary.json').write_text(json.dumps(output,indent=2)+'\n')
    print(json.dumps(output,indent=2))

if __name__=='__main__':
    main(Path(sys.argv[1]))
