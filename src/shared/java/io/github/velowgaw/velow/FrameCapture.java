package io.github.velowgaw.velow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.List;
import io.github.velowgaw.velow.modules.Modules.Feature;

/** One opt-in gameplay sample. All formatting, sorting and I/O happen on an explicit menu action. */
public final class FrameCapture {
    public enum State { IDLE, RECORDING, COMPLETE, FULL, CHANGED }
    private static final long DURATION=60_000_000_000L;
    private static final int LIMIT=65536;
    private State state=State.IDLE;
    private long[] intervals;
    private int count;
    private long elapsed;
    private String header;
    private int width,height,cap;
    private boolean vsync,hidden;
    private List<Feature> hud;

    public State state(){return state;}
    public int seconds(){return (int)Math.min(60,elapsed/1_000_000_000L);}
    public void start(Settings settings,String version,int width,int height,int cap,boolean vsync,boolean hidden,List<Feature> hud){
        start(settings,version,width,height,cap,vsync,hidden,hud,
                CaptureEnvironment.capture(null,null,null,java.util.Map.of(),null));
    }
    public void start(Settings settings,String version,int width,int height,int cap,boolean vsync,boolean hidden,List<Feature> hud,CaptureEnvironment environment){
        if(state!=State.IDLE)throw new IllegalStateException("Finish or discard the previous sample");
        if(!version.matches("[0-9A-Za-z.+_-]+") || width<1 || height<1)throw new IllegalArgumentException("Invalid capture metadata");
        java.util.Objects.requireNonNull(environment,"Capture environment");
        this.width=width;this.height=height;this.cap=cap;this.vsync=vsync;this.hidden=hidden;this.hud=List.copyOf(hud);
        var panels=new java.util.StringJoiner(",","[","]");
        for(var f:hud)panels.add("\""+f.name()+"\"");
        var options=new StringBuilder();
        for(var o:Settings.Option.values()){
            if(o.position() || o==Settings.Option.BADGES)continue;
            if(options.length()>0)options.append(',');
            options.append('"').append(o.name()).append("\":").append(settings.get(o));
        }
        header="{\"schema\":2,\"minecraft\":\""+version+"\",\"java\":"+Runtime.version().feature()+",\"width\":"+width+",\"height\":"+height+
                ",\"fps_limit\":"+cap+",\"vsync\":"+vsync+",\"hud_hidden\":"+hidden+",\"hud\":"+panels+",\"options\":{"+options+"}"+
                ",\"measurement\":\"active_gameplay_callback_intervals\",\"environment\":"+environment.json();
        intervals=new long[LIMIT];count=0;elapsed=0;state=State.RECORDING;
    }
    // Only called during opt-in captures. The HUD list is the cached, immutable module snapshot.
    public void check(int width,int height,int cap,boolean vsync,boolean hidden,List<Feature> hud){
        if(state==State.RECORDING && (this.width!=width || this.height!=height || this.cap!=cap || this.vsync!=vsync
                || this.hidden!=hidden || !this.hud.equals(hud)))invalidate();
    }
    void frame(long interval){
        if(state!=State.RECORDING || interval<=0)return;
        intervals[count++]=interval;
        elapsed+=interval;
        if(elapsed>=DURATION)state=State.COMPLETE;
        else if(count==LIMIT)state=State.FULL;
    }
    public void discard(){state=State.IDLE;intervals=null;header=null;hud=null;count=0;elapsed=0;}
    private void invalidate(){discard();state=State.CHANGED;}
    void resetSession(){if(state==State.RECORDING)invalidate();}
    public Path save(Path directory) throws IOException {
        if(state!=State.COMPLETE)throw new IllegalStateException("Need 60 seconds of active gameplay");
        long[] sorted=Arrays.copyOf(intervals,count);Arrays.sort(sorted);
        double median=(sorted[(count-1)/2]+(double)sorted[count/2])/2;
        long p95=sorted[(count*95+99)/100-1],p99=sorted[(count*99+99)/100-1];
        int lowCount=(count+99)/100;long slowTotal=0;
        for(int i=count-lowCount;i<count;i++)slowTotal+=sorted[i];
        double average=count*1_000_000_000d/elapsed;
        double minimum=1_000_000_000d/sorted[count-1],peak=1_000_000_000d/sorted[0];
        double low=lowCount*1_000_000_000d/slowTotal;
        Files.createDirectories(directory);
        Path out=Files.createTempFile(directory,"frames-"+System.currentTimeMillis()+"-",".json");
        try(var writer=Files.newBufferedWriter(out)){
            writer.write(header);
            writer.write(String.format(Locale.ROOT,",\"frames\":%d,\"elapsed_ns\":%d,\"median_fps\":%.3f,\"p50_ms\":%.3f,\"p95_ms\":%.3f,\"p99_ms\":%.3f",
                    count,elapsed,1_000_000_000d/median,median/1e6,p95/1e6,p99/1e6));
            writer.write(String.format(Locale.ROOT,",\"average_fps\":%.3f,\"minimum_instantaneous_fps\":%.3f,\"peak_instantaneous_fps\":%.3f,\"low_1_percent_fps\":%.3f,\"low_1_percent_frames\":%d,\"raw_ns\":[",
                    average,minimum,peak,low,lowCount));
            for(int i=0;i<count;i++){
                if(i!=0)writer.write(',');
                writer.write(Long.toString(intervals[i]));
            }
            writer.write("]}\n");
        }catch(IOException failure){Files.deleteIfExists(out);throw failure;}
        discard();return out;
    }
}
