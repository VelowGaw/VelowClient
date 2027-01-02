package io.github.velowgaw.velow.trace;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Executed directly in Actions; verifies actual storage behavior without a game process. */
public final class PhaseTraceBufferCheck {
    private static PhaseTraceBuffer.Point point(int index,int frame,int sample,int copies,int duplicates){
        boolean boost=index>=12;int phase=index%4,enabled=phase==1||phase==2?1:0;
        return new PhaseTraceBuffer.Point(boost?"BOOST":"STACKS",index%12/4,phase,enabled,frame,sample,
                copies,duplicates,enabled*(boost?3:768),enabled*(boost?255:0));
    }
    private static Map<String,Object> scene(){
        var items=new ArrayList<Map<String,Object>>(256);
        for(int i=0;i<256;i++){var item=new LinkedHashMap<String,Object>();item.put("id",-2000-i);
            item.put("position",new ArrayList<>(List.of(1.0,2.0,3.0)));item.put("distance_squared",64.09);items.add(item);}
        var scene=new LinkedHashMap<String,Object>();scene.put("fixture_items",items);
        scene.put("camera_position",new ArrayList<>(List.of(1.0,2.3,-5.0)));return scene;
    }
    private static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static void reject(Runnable action){try{action.run();throw new AssertionError("Expected invalid input to fail");}catch(IllegalStateException expected){}}
    @SuppressWarnings("unchecked")
    public static void main(String[] args){
        var buffer=new PhaseTraceBuffer<Integer>();reject(buffer::requireComplete);
        for(int phase=0;phase<24;phase++){
            var start=scene();buffer.start(point(phase,0,-1,0,0),start);
            for(int event=0;event<700;event++)buffer.event(phase*1000+event);
            var last=point(phase,700,599,phase%4==1||phase%4==2?(phase>=12?3:768):0,
                    phase>=12&&(phase%4==1||phase%4==2)?255:0);
            buffer.point(last);var end=scene();buffer.end(end);
            // Simulate removeEntity and later camera movement after successful cleanup.
            ((List<?>)start.get("fixture_items")).clear();((List<?>)end.get("fixture_items")).clear();
            ((List<Double>)end.get("camera_position")).set(0,900.0);
        }
        buffer.requireComplete();var report=buffer.snapshot();require(report.size()==24,"Missing phases");
        var boost=report.get(13);var start=(Map<String,Object>)boost.get("start");var end=(Map<String,Object>)boost.get("end");
        var startScene=(Map<String,Object>)start.get("scene");var endScene=(Map<String,Object>)end.get("scene");
        require(((List<?>)startScene.get("fixture_items")).size()==256,"Cleanup erased start entity positions");
        require(((List<?>)endScene.get("fixture_items")).size()==256,"Cleanup erased end entity positions");
        require(((List<?>)endScene.get("camera_position")).get(0).equals(1.0),"Later camera mutation erased snapshot");
        var samples=(List<Integer>)boost.get("events");require(samples.size()==512,"Phase ring exceeded its bound");
        require(samples.get(0)==13188&&samples.get(511)==13699,"Final OFF erased BOOST phase events");
        require(((PhaseTraceBuffer.Point)end.get("point")).copies()==3,"BOOST counter metadata was overwritten");
        reject(()->buffer.start(point(24,0,-1,0,0),scene()));
        var invalid=new PhaseTraceBuffer<Integer>();reject(()->invalid.start(point(1,0,-1,0,0),scene()));
        invalid.start(point(0,0,-1,0,0),scene());reject(()->invalid.start(point(1,0,-1,0,0),scene()));
        var failure=new PhaseTraceBuffer<Integer>();failure.start(point(0,0,-1,0,0),scene());
        var mismatch=point(0,112,11,0,0);failure.point(mismatch);failure.event(7);
        var mutable=scene();failure.counterMismatch(mutable);failure.failure(mutable,"original assertion");
        ((List<?>)mutable.get("fixture_items")).clear();var retained=failure.snapshot().get(0);
        var failureBoundary=(Map<String,Object>)retained.get("counter_mismatch_before_assertion");
        require(failureBoundary.get("point").equals(mismatch),"Failure phase/frame/sample counters were lost");
        require(((List<?>)((Map<?,?>)failureBoundary.get("scene")).get("fixture_items")).size()==256,
                "Cleanup erased pre-assertion failure entity positions");
        failure.event(8);require(((List<?>)retained.get("events")).size()==1,"Later events mutated a retained report");
        reject(failure::requireComplete);
        System.out.println("PhaseTraceBuffer checks passed: 24 phases, bounded rings, preserved BOOST/pre-cleanup/failure snapshots");
    }
}
