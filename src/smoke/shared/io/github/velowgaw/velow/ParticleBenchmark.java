package io.github.velowgaw.velow;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntSupplier;

/** Isolated factory-call benchmark, not FPS/GPU timing. Never shipped with the client. */
final class ParticleBenchmark {
    private static final int WARMUP=16,SAMPLES=48;

    static void run(String engine,IntSupplier burst) {
        String input=System.getProperty("velow.testJar");
        if(input==null)throw new AssertionError("Production task must identify the exact tested JAR");
        Path jar=Path.of(input);
        var bean=ManagementFactory.getThreadMXBean();
        var allocations=bean instanceof com.sun.management.ThreadMXBean b && b.isThreadAllocatedMemorySupported()?b:null;
        if(allocations!=null)allocations.setThreadAllocatedMemoryEnabled(true);
        long thread=Thread.currentThread().getId();
        long[][] elapsed=new long[2][SAMPLES*2],bytes=new long[2][SAMPLES*2];
        int[] count=new int[2];
        boolean original=VelowClient.SETTINGS.enabled(Settings.Option.PARTICLES);
        try {
            for(int phase=0;phase<4;phase++) {
                boolean enabled=phase==1 || phase==2;
                if(VelowClient.SETTINGS.enabled(Settings.Option.PARTICLES)!=enabled)
                    VelowClient.SETTINGS.step(Settings.Option.PARTICLES,1);
                VelowClient.BUDGET.reset();
                for(int i=0;i<WARMUP+SAMPLES;i++) {
                    VelowClient.BUDGET.beginTick();
                    long before=allocations==null?0:allocations.getThreadAllocatedBytes(thread);
                    long start=System.nanoTime();
                    int accepted=burst.getAsInt();
                    long duration=System.nanoTime()-start;
                    long allocated=allocations==null?0:allocations.getThreadAllocatedBytes(thread)-before;
                    if(accepted!=(enabled?1:64))throw new AssertionError("Particle factory benchmark: "+accepted+", enabled="+enabled);
                    if(i>=WARMUP) {
                        int group=enabled?1:0,slot=count[group]++;
                        elapsed[group][slot]=duration;bytes[group][slot]=allocated;
                    }
                }
            }
        } finally {
            if(VelowClient.SETTINGS.enabled(Settings.Option.PARTICLES)!=original)
                VelowClient.SETTINGS.step(Settings.Option.PARTICLES,1);
            VelowClient.BUDGET.reset();
        }
        try {
            String version=FabricLoader.getInstance().getModContainer("velowclient").orElseThrow().getMetadata().getVersion().getFriendlyString();
            var report=new LinkedHashMap<String,Object>();
            report.put("schema",1);report.put("release",version);report.put("minecraft",engine);
            report.put("sha256",HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(jar))));
            report.put("warmup_per_phase",WARMUP);report.put("samples_per_phase",SAMPLES);
            report.put("phases",new String[]{"off","on","on","off"});
            report.put("settings",Map.of("particles_per_burst",64,"distance",6,"velocity",0,"detail",VelowClient.SETTINGS.get(Settings.Option.DETAIL)));
            report.put("allocated_bytes_supported",allocations!=null);
            report.put("scope","64 colocated built-in smoke factory calls per burst; one tick-local budget per burst; render-thread elapsed time/allocation only, not frame time or GPU time");
            for(int group=0;group<2;group++) {
                var stats=new LinkedHashMap<String,Object>();
                stats.put("bursts",count[group]);stats.put("accepted_per_burst",group==0?64:1);
                stats.put("elapsed_ns",elapsed[group]);stats.put("allocated_bytes",allocations==null?null:bytes[group]);
                report.put(group==0?"off":"on",stats);
            }
            Files.writeString(Path.of("particle-benchmark.json"),new GsonBuilder().serializeNulls().setPrettyPrinting().create().toJson(report)+"\n");
        } catch(IOException e) { throw new UncheckedIOException(e); }
        catch(java.security.NoSuchAlgorithmException e) { throw new AssertionError(e); }
    }
}
