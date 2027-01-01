package io.github.velowgaw.velow;

import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import io.github.velowgaw.velow.modules.CosmeticMesh;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;

/** Isolated, instrumented production-render benchmark. Never packaged in the production JAR. */
public final class CosmeticFrameCost {
    private enum Mode { OFF,FULL,REDUCED }
    private static final Mode[][] PAIRS={{Mode.OFF,Mode.FULL},{Mode.OFF,Mode.REDUCED},{Mode.FULL,Mode.REDUCED}};
    private static final int WARMUP=20,SAMPLES=48,PHASES=3*3*2*4,ROWS=PHASES*SAMPLES;
    private static CosmeticFrameCost active;
    private final CosmeticRenderCheck.Driver driver;
    private final String jarHash;
    private final Runnable restoreOnFailure;
    private final int[] savedOptions=new int[Settings.Option.values().length];
    private final Item[][] loadouts=new Item[3][3];
    private final int[] expectedVertices=new int[3],expectedCalls=new int[3];
    private final long[] wall=new long[ROWS],cpu=new long[ROWS],allocated=new long[ROWS];
    private final int[] drawCalls=new int[ROWS],vertices=new int[ROWS],limiterLimits=new int[ROWS];
    private final String[] limiterReasons=new String[ROWS];
    private final java.lang.management.ThreadMXBean threads=ManagementFactory.getThreadMXBean();
    private final com.sun.management.ThreadMXBean allocation=threads instanceof com.sun.management.ThreadMXBean bean?bean:null;
    private final Thread renderThread=Thread.currentThread();
    private final long threadId=renderThread.getId();
    private final boolean cpuSupported,allocationSupported;
    private long wallStart,cpuStart,allocationStart;
    private int phase,within,calls,vertexCount;
    private boolean started,inFrame,done;
    public static boolean requested(){return Boolean.getBoolean("velow.cosmeticFrameCost");}
    public CosmeticFrameCost(CosmeticRenderCheck.Driver driver,String jarHash,Runnable restoreOnFailure) {
        if(active!=null)throw new AssertionError("Duplicate frame cost collector");
        this.driver=driver;this.jarHash=jarHash;this.restoreOnFailure=restoreOnFailure;
        for(var option:Settings.Option.values())savedOptions[option.ordinal()]=VelowClient.SETTINGS.get(option);
        VelowClient.SETTINGS.apply(Settings.Profile.VANILLA);
        if(!RenderSystem.isOnRenderThread())throw new AssertionError("Collector not on actual render thread");
        cpuSupported=threads.isCurrentThreadCpuTimeSupported();
        if(cpuSupported&&!threads.isThreadCpuTimeEnabled())threads.setThreadCpuTimeEnabled(true);
        allocationSupported=allocation!=null&&allocation.isThreadAllocatedMemorySupported();
        if(allocationSupported&&!allocation.isThreadAllocatedMemoryEnabled())allocation.setThreadAllocatedMemoryEnabled(true);
        loadouts[0]=items("halo","jetpack","dragon");loadouts[1]=items("crystal","clockwork","butterfly");
        int column=0;
        for(Slot slot:new Slot[]{Slot.HEAD,Slot.BACK,Slot.WINGS})
            loadouts[2][column++]=CosmeticCatalog.items(slot).stream().max(Comparator.comparingInt(CosmeticFrameCost::vertexCount)).orElseThrow();
        for(int i=0;i<3;i++)for(Item item:loadouts[i])for(var surface:CosmeticMesh.parts(item.id()))if(!surface.vertices().isEmpty()) {
            expectedCalls[i]++;expectedVertices[i]+=surface.vertices().size();
        }
        driver.volumeScene(CosmeticVolumeCheck.Angle.SIDE);
        active=this;
    }
    private static Item[] items(String a,String b,String c){return new Item[]{CosmeticCatalog.find(a),CosmeticCatalog.find(b),CosmeticCatalog.find(c)};}
    private static int vertexCount(Item item){return CosmeticMesh.parts(item.id()).stream().mapToInt(s->s.vertices().size()).sum();}
    public boolean done(){return done;}
    public void hold(){if(!done)driver.hold();}
    private int loadout(){return phase/24;}
    private Mode mode(){int local=phase%24,pair=local/8,round=local/4%2,part=local%4;int index=(part==0||part==3)?0:1;return PAIRS[pair][round==0?index:1-index];}
    private void thread(){if(Thread.currentThread()!=renderThread||!RenderSystem.isOnRenderThread())throw new AssertionError("Frame/draw left render thread");}
    /** MinecraftClient.render / Minecraft.runTick HEAD: setup occurs before measured interval. */
    public static void frameHead(){var collector=active;if(collector!=null)try{collector.begin();}catch(RuntimeException|Error failure){collector.abort();throw failure;}}
    private void begin(){
        thread();if(inFrame)throw new AssertionError("Nested cosmetic frame");
        if(!driver.ready())return;
        driver.prepareCostFrame();verifyLimiter();
        if(!driver.frameActive())throw new AssertionError("Cosmetic benchmark lost its active game/fixture");
        if(within==0){
            var wardrobe=ClientTools.OPTIONS.cosmetics();for(Slot slot:Slot.values())wardrobe.clear(slot);
            Mode mode=mode();if(mode!=Mode.OFF)for(Item item:loadouts[loadout()])if(!wardrobe.select(item))throw new AssertionError("Loadout selection failed");
            wardrobe.reducedMotion(mode==Mode.REDUCED);
        }
        driver.hold();CosmeticRenderCheck.animationTime(within/60.0);
        calls=vertexCount=0;started=true;inFrame=true;
        allocationStart=allocationSupported?allocation.getThreadAllocatedBytes(threadId):-1;
        cpuStart=cpuSupported?threads.getCurrentThreadCpuTime():-1;
        wallStart=System.nanoTime();
    }
    /** Draw execution only, injected into the production MeshCuboid override by the isolated test mod. */
    public static void meshDraw(int count){
        CosmeticFrameCost collector=active;if(collector==null)return;
        try {
            collector.thread();if(!collector.started)return;if(!collector.inFrame)throw new AssertionError("Cosmetic draw escaped whole-frame boundary");
            collector.calls++;collector.vertexCount+=count;
        } catch(RuntimeException|Error failure){collector.abort();throw failure;}
    }
    public static void frameReturn(){var collector=active;if(collector!=null)try{collector.end();}catch(RuntimeException|Error failure){collector.abort();throw failure;}}
    private void end(){
        long elapsed=System.nanoTime()-wallStart;
        long cpuEnd=cpuSupported?threads.getCurrentThreadCpuTime():-1;
        long allocationEnd=allocationSupported?allocation.getThreadAllocatedBytes(threadId):-1;
        if(!inFrame)return;thread();inFrame=false;
        verifyLimiter();
        if(!driver.frameActive())throw new AssertionError("Cosmetic benchmark became inactive during frame");
        int expected=mode()==Mode.OFF?0:expectedVertices[loadout()],expectedDraws=mode()==Mode.OFF?0:expectedCalls[loadout()];
        if(vertexCount!=expected||calls!=expectedDraws)throw new AssertionError("Actual mesh draw mismatch phase="+phase+" frame="+within+" mode="+mode()+" calls="+calls+"/"+expectedDraws+" vertices="+vertexCount+"/"+expected);
        if(within>=WARMUP){int row=phase*SAMPLES+within-WARMUP;wall[row]=elapsed;cpu[row]=cpuStart<0||cpuEnd<0?-1:cpuEnd-cpuStart;allocated[row]=allocationStart<0||allocationEnd<0?-1:allocationEnd-allocationStart;drawCalls[row]=calls;vertices[row]=vertexCount;limiterLimits[row]=driver.costFrameLimit();limiterReasons[row]=driver.costFrameReason();}
        if(++within==WARMUP+SAMPLES){within=0;if(++phase==PHASES){active=null;done=true;restoreOptions();write();}}
    }
    private void verifyLimiter(){
        int limit=driver.costFrameLimit();String reason=driver.costFrameReason();
        boolean legacy=driver.engine().equals("1.20.1")||driver.engine().equals("1.21.1");
        String expected=legacy?"CONFIGURED_ONLY":driver.engine().equals("1.21.4")?"ACTIVE_LIMIT_260":"NONE";
        if(limit!=(legacy?-1:260)||!reason.equals(expected))throw new AssertionError("Frame limiter changed: "+limit+" / "+reason);
    }
    private void restoreOptions(){for(var option:Settings.Option.values()){int guard=0;while(VelowClient.SETTINGS.get(option)!=savedOptions[option.ordinal()]){if(++guard>32)throw new AssertionError("Cannot restore setting "+option);VelowClient.SETTINGS.step(option,1);}}}
    private void abort(){active=null;inFrame=false;try{restoreOptions();}finally{restoreOnFailure.run();}}
    private void write(){
        var report=new LinkedHashMap<String,Object>();report.put("schema",2);report.put("engine",driver.engine());report.put("java",Runtime.version().feature());report.put("sourceJarSha256",jarHash);
        report.put("measurement","Instrumented whole-frame Minecraft loop wall time, render-thread CPU and allocated bytes; includes ticks, rendering, deferred mesh execution, display/driver waits and test-counter overhead. CI software rendering is not GPU timing, displayed FPS or physical-device performance; no device speedup is established.");
        report.put("limiterControl","Test-only input refresh before each measured frame on engines with an inactivity tracker; exact actual limit is checked at HEAD and RETURN. Older 1.20.1/1.21.1 engines have no tracker probe: configured 260 cap, active world/focus and no menu are checked; actual limit remains null.");
        report.put("boundary",driver.engine().equals("26.3")?"Minecraft.runTick HEAD through RETURN":"MinecraftClient.render HEAD through RETURN");
        report.put("renderThread",renderThread.getName());report.put("renderThreadId",threadId);report.put("cpuSupported",cpuSupported);report.put("allocationSupported",allocationSupported);
        report.put("warmupFramesPerPhase",WARMUP);report.put("measuredFramesPerPhase",SAMPLES);report.put("totalFrames",PHASES*(WARMUP+SAMPLES));
        var profiles=new ArrayList<Object>();for(int i=0;i<loadouts.length;i++){var profile=new LinkedHashMap<String,Object>();profile.put("items",List.of(loadouts[i][0].id(),loadouts[i][1].id(),loadouts[i][2].id()));profile.put("expectedDrawCalls",expectedCalls[i]);profile.put("expectedVertices",expectedVertices[i]);profiles.add(profile);}report.put("loadouts",profiles);
        var rows=new ArrayList<Object>(ROWS);
        for(int p=0;p<PHASES;p++){int local=p%24,pair=local/8,round=local/4%2,part=local%4,index=(part==0||part==3)?0:1;Mode mode=PAIRS[pair][round==0?index:1-index];
            for(int f=0;f<SAMPLES;f++){int i=p*SAMPLES+f;var row=new LinkedHashMap<String,Object>();row.put("loadout",p/24);row.put("pair",pair);row.put("round",round);row.put("order",round==0?"ABBA":"BAAB");row.put("phase",part);row.put("mode",mode.name());row.put("sample",f);row.put("wallNanos",wall[i]);row.put("cpuNanos",cpu[i]<0?null:cpu[i]);row.put("allocatedBytes",allocated[i]<0?null:allocated[i]);row.put("meshDrawCalls",drawCalls[i]);row.put("vertices",vertices[i]);row.put("actualFrameLimit",limiterLimits[i]<0?null:limiterLimits[i]);row.put("limiterReason",limiterReasons[i]);rows.add(row);}}
        report.put("samples",rows);report.put("passed",true);
        try{Files.writeString(Path.of("cosmetics-frame-cost.json"),new GsonBuilder().serializeNulls().setPrettyPrinting().create().toJson(report)+System.lineSeparator());}catch(IOException e){throw new UncheckedIOException(e);}
    }
}
