package io.github.velowgaw.velow;

import com.google.gson.GsonBuilder;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/** CI-only ABBA menu/control measurements. Never shipped in the client. */
final class MenuMetrics {
    private static final int WARMUP = 80, SAMPLES = 240;
    private final long[][] cpu = new long[2][SAMPLES * 2], frame = new long[2][SAMPLES * 2], bytes = new long[2][SAMPLES * 2];
    private final int[] counts = new int[2];
    private final com.sun.management.ThreadMXBean allocations;
    private int phase, index;
    private long previous, coldCpu;

    MenuMetrics() {
        var bean = ManagementFactory.getThreadMXBean();
        allocations = bean instanceof com.sun.management.ThreadMXBean b && b.isThreadAllocatedMemorySupported() ? b : null;
        if (allocations != null) allocations.setThreadAllocatedMemoryEnabled(true);
    }
    boolean menu() { return phase == 1 || phase == 2; }
    long allocated() { return allocations == null ? 0 : allocations.getThreadAllocatedBytes(Thread.currentThread().getId()); }
    boolean record(long start, long end, long allocated) {
        if (menu() && index == 0 && phase == 1) coldCpu = end - start;
        if (++index > WARMUP) {
            int group = menu() ? 1 : 0, slot = counts[group]++;
            cpu[group][slot] = end - start; frame[group][slot] = start - previous; bytes[group][slot] = allocated;
        }
        previous = start;
        if (index == WARMUP + SAMPLES) { index = 0; phase++; }
        return phase == 4;
    }
    void write(String version, String engine, int width, int height, int cap, boolean vsync) {
        var report = new LinkedHashMap<String,Object>();
        report.put("schema",1);
        report.put("release",version); report.put("minecraft",engine);
        report.put("sha256",System.getProperty("velow.benchSha256",""));
        report.put("settings",Map.of("width",width,"height",height,"fps_limit",cap,"vsync",vsync,"profile","VANILLA"));
        report.put("warmup_per_phase",WARMUP); report.put("samples_per_phase",SAMPLES);
        report.put("method","ABBA blank/menu/menu/blank; 80 warmup + 240 samples per phase; 720x480; VSync off; cap 260; Linux software rendering");
        report.put("timing_scope",engine.equals("26.3") ? "CPU extraction; frame intervals include renderer and submission" : "CPU menu submission; frame intervals include renderer and submission");
        report.put("cold_menu_cpu_ms",coldCpu / 1e6);
        report.put("allocated_bytes_supported",allocations != null);
        for (int group = 0; group < 2; group++) {
            var stats = new LinkedHashMap<String,Object>();
            stats.put("frames",counts[group]);
            stats.put("cpu_ms",percentiles(cpu[group],1e6));
            stats.put("frame_ms",percentiles(frame[group],1e6));
            stats.put("allocated_bytes",allocations == null ? null : percentiles(bytes[group],1));
            report.put(group == 0 ? "blank" : "menu",stats);
        }
        try {
            Files.writeString(Path.of("menu-" + System.getProperty("velow.benchLabel","current") + ".json"),
                    new GsonBuilder().serializeNulls().setPrettyPrinting().create().toJson(report) + "\n");
        } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }
    private static Map<String,Double> percentiles(long[] values, double divisor) {
        Arrays.sort(values);
        return Map.of("p50",(values[values.length / 2 - 1] + values[values.length / 2]) / (2 * divisor),
                "p95",values[(int)Math.ceil(values.length * .95) - 1] / divisor);
    }
}
