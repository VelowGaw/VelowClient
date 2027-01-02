package io.github.velowgaw.velow;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.lang.management.ManagementFactory;
import java.security.MessageDigest;
import java.util.HexFormat;
import com.google.gson.GsonBuilder;

/** The same 256 stacks throughout: first comparison, repeat comparison, then the whole preset. */
final class StackRenderScene {
    static final int ITEMS = 256;
    private static final int WARMUP = 20, SAMPLES = 60;
    private static final String[] CASES={"STACKS","STACKS_REPEAT","BOOST"};
    private final long[][] intervals = new long[CASES.length*2][2*SAMPLES];
    private final long[][] allocated = new long[CASES.length*2][2*SAMPLES];
    private final int[] counts = new int[CASES.length*2], events = new int[CASES.length*2];
    private final int first;
    private final com.sun.management.ThreadMXBean allocationBean;
    private int phase, frame, scene;
    private long previous,previousBytes;
    private final Diagnostic diagnostic;

    interface Probe {
        boolean active();
        int fpsLimit();
        String limiterReason();
        int width();
        int height();
        void verifyItems();
        default void phaseStarted(String name,int repetition,int phase,int enabled) {}
        default void frameStarted(String name,int repetition,int phase,int enabled,int frame,int sample) {}
        default void beforeSampleAssertion(String name,int repetition,int phase,int enabled,int frame,int sample,
                                           int copies,int duplicates,int expectedCopies,int expectedDuplicates) {}
        default void phaseEnding(String name,int repetition,int phase,int enabled,int frame,int sample) {}
    }

    static boolean diagnosticsRequested() { return !System.getProperty("velow.stackDiagnostics", "").isEmpty(); }

    StackRenderScene(){this(false);}
    StackRenderScene(boolean alreadyMeasuredStacks) { this(alreadyMeasuredStacks,null); }
    StackRenderScene(boolean alreadyMeasuredStacks,Probe probe) {
        first=scene=alreadyMeasuredStacks?1:0;
        var bean=java.lang.management.ManagementFactory.getThreadMXBean();
        allocationBean=bean instanceof com.sun.management.ThreadMXBean b && b.isThreadAllocatedMemorySupported()?b:null;
        if(allocationBean!=null)allocationBean.setThreadAllocatedMemoryEnabled(true);
        ClientTools.OPTIONS.disableAll();
        diagnostic=diagnosticsRequested()?new Diagnostic(probe):null;
        if(diagnostic==null)configure();
    }

    private int group() { return phase == 1 || phase == 2 ? 1 : 0; }

    private void configure() {
        VelowClient.SETTINGS.apply(scene==2 && group()==1?Settings.Profile.BOOST:Settings.Profile.VANILLA);
        if (scene!=2 && group()==1) VelowClient.SETTINGS.step(Settings.Option.STACKS, 1);
        VelowClient.BUDGET.reset();
        frame = 0;
    }

    boolean done() { return diagnostic==null ? scene == CASES.length : diagnostic.done(); }

    void record() {
        if(diagnostic!=null){diagnostic.record();return;}
        if (done()) return;
        long now = System.nanoTime();
        long bytes=allocationBean==null?0:allocationBean.getCurrentThreadAllocatedBytes();
        if (++frame > WARMUP) {
            int group=group(),slot=scene*2+group,at=counts[slot]++;
            int saved=VelowClient.BUDGET.frameCopies(),duplicates=VelowClient.BUDGET.frameDuplicateDrops();
            int expectedDrops=scene==2?group*(ITEMS-1):0;
            if(duplicates!=expectedDrops || saved!=group*3*(ITEMS-expectedDrops))throw new AssertionError(
                    CASES[scene]+" phase="+phase+", frame="+frame+", saved="+saved+", grouped="+duplicates);
            intervals[slot][at]=now-previous;
            allocated[slot][at]=bytes-previousBytes;
            events[slot]+=scene==2?duplicates:saved;
        }
        previous=now;previousBytes=bytes;
        if(frame==WARMUP+SAMPLES){
            if(++phase==4){phase=0;scene++;}
            if(!done())configure();
        }
    }

    void appendTo(StringBuilder out) {
        if(diagnostic!=null)throw new AssertionError("Diagnostic evidence must remain separate from scene.txt");
        if (!done()) throw new AssertionError("Incomplete stack comparison");
        for (int i=first*2;i<intervals.length;i++) {
            String key=CASES[i/2]+"="+(i%2);
            var sample = intervals[i];
            out.append("raw_ns ").append(key).append(' ').append(Arrays.toString(sample)).append('\n');
            if(allocationBean!=null)out.append("raw_bytes ").append(key).append(' ').append(Arrays.toString(allocated[i])).append('\n');
            Arrays.sort(sample);
            out.append(String.format(Locale.ROOT,"%s; frames=%d; events=%d; p50=%.3f ms; p95=%.3f ms%n",
                    key, counts[i], events[i], (sample[SAMPLES - 1] + sample[SAMPLES]) / 2e6,
                    sample[(int)Math.ceil(sample.length * .95) - 1] / 1e6));
        }
    }
    void write() {
        if(diagnostic!=null){diagnostic.write();return;}
        var out = new StringBuilder("Flat world; HUD frame intervals; ABBA; software rendering\n");
        appendTo(out);
        try { Files.writeString(Path.of("scene.txt"), out); }
        catch (IOException e) { throw new UncheckedIOException(e); }
    }

    /** Opt-in test-driver evidence. The shipped optimizer and the short production scenes are unchanged. */
    private final class Diagnostic {
        private static final int WARMUP=100, SAMPLES=600, REPEATS=3;
        private final String[] cases={"STACKS","BOOST"};
        private final Probe probe;
        private final String mode,label,sourceSha,jarSha,minecraft;
        private final java.lang.management.ThreadMXBean cpuBean=ManagementFactory.getThreadMXBean();
        private final boolean cpuSupported;
        private final ArrayList<Map<String,Object>> phases=new ArrayList<>(24);
        private final int width,height;
        private int selected,repetition,phase,frame;
        private long previousWall,previousCpu,previousAllocation;
        private long[] wall,cpu,bytes;
        private int[] saved,duplicates;
        private Map<String,Object> row;
        private String limiterReason;

        Diagnostic(Probe probe) {
            if(probe==null)throw new AssertionError("Diagnostic mode requires an engine scene probe");
            this.probe=probe;
            mode=System.getProperty("velow.stackDiagnostics","");
            label=System.getProperty("velow.diagnosticLabel","");
            sourceSha=System.getProperty("velow.diagnosticSource","");
            jarSha=System.getProperty("velow.diagnosticSha256","");
            minecraft=VelowClient.gameVersion();
            if((!mode.equals("timing")&&!mode.equals("profile"))
                    ||(!label.equals("baseline")&&!label.equals("current"))
                    ||!sourceSha.matches("[0-9a-f]{40}")||!jarSha.matches("[0-9a-f]{64}")
                    ||(!minecraft.equals("1.21.4")&&!minecraft.equals("26.3")))
                throw new AssertionError("Missing or invalid stack diagnostic identity");
            boolean recording=ManagementFactory.getRuntimeMXBean().getInputArguments().stream()
                    .anyMatch(arg->arg.startsWith("-XX:StartFlightRecording="));
            if(recording!=mode.equals("profile"))throw new AssertionError("Profile and timing processes must be separate");
            verifyJar();
            width=probe.width();height=probe.height();
            if(width!=1920||height!=1080)throw new AssertionError("Expected original Full HD diagnostic scene");
            cpuSupported=cpuBean.isCurrentThreadCpuTimeSupported();
            if(cpuSupported&&!cpuBean.isThreadCpuTimeEnabled())cpuBean.setThreadCpuTimeEnabled(true);
            configurePhase();
        }

        private void verifyJar() {
            String value=System.getProperty("velow.testJar","");
            Path jar=Path.of(value);
            if(value.isEmpty()||!jar.isAbsolute())throw new AssertionError("Expected the exact absolute production JAR path");
            try(var input=Files.newInputStream(jar)) {
                var digest=MessageDigest.getInstance("SHA-256");
                byte[] buffer=new byte[65536];
                int read;
                while((read=input.read(buffer))!=-1)digest.update(buffer,0,read);
                if(!HexFormat.of().formatHex(digest.digest()).equals(jarSha))
                    throw new AssertionError("Diagnostic JAR checksum mismatch");
            }catch(IOException failure){throw new UncheckedIOException(failure);}
            catch(java.security.NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}
        }

        private int enabled(){return phase==1||phase==2?1:0;}
        boolean done(){return selected==cases.length;}
        private void active() {
            String reason=probe.limiterReason();
            String expected=minecraft.equals("26.3")?"NONE":"LEGACY_ACTIVE";
            if(!probe.active()||probe.fpsLimit()!=260||!expected.equals(reason)
                    ||probe.width()!=width||probe.height()!=height)
                throw new AssertionError("Inactive, throttled or resized diagnostic scene: "+cases[selected]
                        +" repetition="+repetition+" phase="+phase+" reason="+reason+" limit="+probe.fpsLimit());
        }
        private void configurePhase() {
            boolean boost=selected==1;
            VelowClient.SETTINGS.apply(boost&&enabled()==1?Settings.Profile.BOOST:Settings.Profile.VANILLA);
            if(!boost&&enabled()==1)VelowClient.SETTINGS.step(Settings.Option.STACKS,1);
            VelowClient.BUDGET.reset();
            probe.phaseStarted(cases[selected],repetition,phase,enabled());
            active();probe.verifyItems();
            limiterReason=probe.limiterReason();
            wall=new long[SAMPLES];cpu=cpuSupported?new long[SAMPLES]:null;
            bytes=allocationBean==null?null:new long[SAMPLES];
            saved=new int[SAMPLES];duplicates=new int[SAMPLES];
            row=new LinkedHashMap<>();
            row.put("case",cases[selected]);row.put("repetition",repetition);row.put("phase",phase);
            row.put("enabled",enabled());row.put("items_verified_start",true);
            row.put("limiter_reason",limiterReason);row.put("limiter_limit",probe.fpsLimit());
            frame=0;
            System.out.printf(Locale.ROOT,"VELOW_STACK_PHASE mode=%s case=%s repetition=%d phase=%d enabled=%d%n",
                    mode,cases[selected],repetition,phase,enabled());
        }
        void record() {
            if(done())return;
            probe.frameStarted(cases[selected],repetition,phase,enabled(),frame+1,frame>=WARMUP?frame-WARMUP:-1);
            long now=System.nanoTime();
            long threadCpu=cpuSupported?cpuBean.getCurrentThreadCpuTime():0;
            long allocation=allocationBean==null?0:allocationBean.getCurrentThreadAllocatedBytes();
            active();
            if(!limiterReason.equals(probe.limiterReason()))throw new AssertionError("Diagnostic limiter changed");
            ++frame;
            if(frame==WARMUP){
                row.put("start_ns",now);row.put("start_epoch_ms",System.currentTimeMillis());
            }
            if(frame>WARMUP){
                int at=frame-WARMUP-1;
                int copies=VelowClient.BUDGET.frameCopies(),drops=VelowClient.BUDGET.frameDuplicateDrops();
                int expectedDrops=selected==1?enabled()*(ITEMS-1):0;
                int expectedCopies=enabled()*3*(ITEMS-expectedDrops);
                probe.beforeSampleAssertion(cases[selected],repetition,phase,enabled(),frame,at,
                        copies,drops,expectedCopies,expectedDrops);
                if(copies!=expectedCopies||drops!=expectedDrops)
                    throw new AssertionError("Diagnostic stack work changed: "+cases[selected]+" repetition="+repetition
                            +" phase="+phase+" sample="+at+" copies="+copies+" duplicates="+drops);
                wall[at]=now-previousWall;
                if(cpu!=null)cpu[at]=threadCpu-previousCpu;
                if(bytes!=null)bytes[at]=allocation-previousAllocation;
                if(wall[at]<=0||(cpu!=null&&cpu[at]<0)||(bytes!=null&&bytes[at]<0))
                    throw new AssertionError("Invalid diagnostic clock or allocation delta");
                saved[at]=copies;duplicates[at]=drops;
            }
            previousWall=now;previousCpu=threadCpu;previousAllocation=allocation;
            if(frame!=WARMUP+SAMPLES)return;
            row.put("end_ns",now);row.put("end_epoch_ms",System.currentTimeMillis());
            probe.phaseEnding(cases[selected],repetition,phase,enabled(),frame,SAMPLES-1);
            probe.verifyItems();
            row.put("items_verified_end",true);row.put("active_verified",true);
            row.put("raw_ns",wall);row.put("raw_cpu_ns",cpu);row.put("raw_bytes",bytes);
            row.put("raw_copies",saved);row.put("raw_duplicates",duplicates);
            phases.add(row);
            if(++phase==4){phase=0;if(++repetition==REPEATS){repetition=0;selected++;}}
            if(!done())configurePhase();
        }
        void write() {
            if(!done()||phases.size()!=24)throw new AssertionError("Incomplete long stack diagnostic");
            var report=new LinkedHashMap<String,Object>();
            report.put("schema",1);report.put("mode",mode);report.put("label",label);
            report.put("minecraft",minecraft);report.put("source_sha",sourceSha);report.put("jar_sha256",jarSha);
            report.put("java",Runtime.version().feature());
            report.put("settings",Map.of("width",width,"height",height,"fps_limit",260,"vsync",false,
                    "gui_scale",2,"render_distance",3,"simulation_distance",5,"pause_on_lost_focus",false));
            report.put("items",ITEMS);report.put("item_stack_count",64);
            report.put("warmup_per_phase",WARMUP);report.put("samples_per_phase",SAMPLES);
            report.put("repetitions",REPEATS);report.put("order",new int[]{0,1,1,0});
            report.put("cpu_supported",cpuSupported);report.put("allocated_bytes_supported",allocationBean!=null);
            report.put("timing_scope",minecraft.equals("26.3")
                    ?"HUD callback wall intervals after entity extraction; render-thread CPU and allocation deltas"
                    :"WorldRenderEvents.END wall intervals; render-thread CPU and allocation deltas");
            report.put("phases",phases);
            report.put("limits","Same-runner software rendering; diagnostic measurements do not establish physical GPU or Android FPS gains. Profile passes are separate from timing.");
            try{Files.writeString(Path.of("diagnostic.json"),new GsonBuilder().serializeNulls().setPrettyPrinting().create().toJson(report)+"\n");}
            catch(IOException failure){throw new UncheckedIOException(failure);}
        }
    }
}
