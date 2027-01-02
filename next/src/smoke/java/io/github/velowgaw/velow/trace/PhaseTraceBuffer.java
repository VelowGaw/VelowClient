package io.github.velowgaw.velow.trace;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Minecraft-independent, bounded evidence storage in the isolated test mod. */
public final class PhaseTraceBuffer<E> {
    public static final int MAX_PHASES=24, RING_CAPACITY=512;
    public record Point(String caseName,int repetition,int phase,int enabled,int frame,int sample,
                        int copies,int duplicates,int expectedCopies,int expectedDuplicates) {}
    private static final class Phase<E> {
        final Point identity;
        final Map<String,Object> start;
        final ArrayDeque<E> events=new ArrayDeque<>(RING_CAPACITY);
        long eventsSeen;
        Point latest;
        Map<String,Object> end,counterMismatch,failure;
        Phase(Point point,Map<String,Object> scene){identity=latest=point;start=boundary(point,scene);}
    }
    private final ArrayList<Phase<E>> phases=new ArrayList<>(MAX_PHASES);
    private Phase<E> current;

    public synchronized void start(Point point,Map<String,Object> scene){
        int index=phases.size();
        if(index>=MAX_PHASES)throw new IllegalStateException("More than 24 diagnostic phases");
        if(current!=null&&current.end==null)throw new IllegalStateException("Previous phase was not captured at its end");
        String expected=index<12?"STACKS":"BOOST";
        int phase=index%4;
        if(!expected.equals(point.caseName())||point.repetition()!=index%12/4||point.phase()!=phase
                ||point.enabled()!=(phase==1||phase==2?1:0))
            throw new IllegalStateException("Out-of-order diagnostic phase: "+point);
        current=new Phase<>(point,scene);phases.add(current);
    }
    public synchronized void point(Point point){
        if(current==null)throw new IllegalStateException("Diagnostic phase was not started");
        Point key=current.identity;
        if(!key.caseName().equals(point.caseName())||key.repetition()!=point.repetition()
                ||key.phase()!=point.phase()||key.enabled()!=point.enabled())
            throw new IllegalStateException("Diagnostic point belongs to another phase");
        if(current.end!=null)throw new IllegalStateException("Diagnostic phase already ended");
        current.latest=point;
    }
    public synchronized void event(E event){
        if(current==null||current.end!=null)return;
        if(current.events.size()==RING_CAPACITY)current.events.removeFirst();
        current.events.addLast(event);current.eventsSeen++;
    }
    public synchronized void counterMismatch(Map<String,Object> scene){
        if(current!=null&&current.counterMismatch==null)current.counterMismatch=boundary(current.latest,scene);
    }
    public synchronized void failure(Map<String,Object> scene,String reason){
        if(current==null||current.failure!=null)return;
        var value=new LinkedHashMap<String,Object>(boundary(current.latest,scene));
        value.put("reason",reason);current.failure=Collections.unmodifiableMap(value);
    }
    public synchronized void end(Map<String,Object> scene){
        if(current==null||current.end!=null)throw new IllegalStateException("Missing or duplicate phase end");
        current.end=boundary(current.latest,scene);
    }
    public synchronized void requireComplete(){
        if(phases.size()!=MAX_PHASES||current==null||current.end==null)
            throw new IllegalStateException("Expected all 24 diagnostic phase starts and ends");
    }
    public synchronized List<Map<String,Object>> snapshot(){
        var result=new ArrayList<Map<String,Object>>(phases.size());
        for(var phase:phases){
            var row=new LinkedHashMap<String,Object>();
            row.put("identity",phase.identity);row.put("latest",phase.latest);
            row.put("start",phase.start);row.put("end",phase.end);
            row.put("counter_mismatch_before_assertion",phase.counterMismatch);row.put("failure",phase.failure);
            row.put("events_seen",phase.eventsSeen);row.put("events",List.copyOf(phase.events));
            result.add(Collections.unmodifiableMap(row));
        }
        return List.copyOf(result);
    }
    public static Map<String,Object> sceneCopy(Map<String,Object> scene){
        return freezeMap(scene);
    }
    private static Map<String,Object> boundary(Point point,Map<String,Object> scene){
        var result=new LinkedHashMap<String,Object>();result.put("point",point);result.put("scene",freezeMap(scene));
        return Collections.unmodifiableMap(result);
    }
    private static Map<String,Object> freezeMap(Map<?,?> source){
        var copy=new LinkedHashMap<String,Object>();
        for(var entry:source.entrySet()){
            if(!(entry.getKey() instanceof String key))throw new IllegalArgumentException("Scene keys must be strings");
            copy.put(key,freeze(entry.getValue()));
        }
        return Collections.unmodifiableMap(copy);
    }
    private static Object freeze(Object value){
        if(value==null||value instanceof String||value instanceof Number||value instanceof Boolean)return value;
        if(value instanceof Map<?,?> map)return freezeMap(map);
        if(value instanceof List<?> values){var copy=new ArrayList<Object>(values.size());for(var item:values)copy.add(freeze(item));return Collections.unmodifiableList(copy);}
        throw new IllegalArgumentException("Mutable or unsupported scene value: "+value.getClass().getName());
    }
}
