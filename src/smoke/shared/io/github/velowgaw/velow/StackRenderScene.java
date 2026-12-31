package io.github.velowgaw.velow;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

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

    StackRenderScene(){this(false);}
    StackRenderScene(boolean alreadyMeasuredStacks) {
        first=scene=alreadyMeasuredStacks?1:0;
        var bean=java.lang.management.ManagementFactory.getThreadMXBean();
        allocationBean=bean instanceof com.sun.management.ThreadMXBean b && b.isThreadAllocatedMemorySupported()?b:null;
        if(allocationBean!=null)allocationBean.setThreadAllocatedMemoryEnabled(true);
        ClientTools.OPTIONS.disableAll();
        configure();
    }

    private int group() { return phase == 1 || phase == 2 ? 1 : 0; }

    private void configure() {
        VelowClient.SETTINGS.apply(scene==2 && group()==1?Settings.Profile.BOOST:Settings.Profile.VANILLA);
        if (scene!=2 && group()==1) VelowClient.SETTINGS.step(Settings.Option.STACKS, 1);
        VelowClient.BUDGET.reset();
        frame = 0;
    }

    boolean done() { return scene == CASES.length; }

    void record() {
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
        var out = new StringBuilder("Flat world; HUD frame intervals; ABBA; software rendering\n");
        appendTo(out);
        try { Files.writeString(Path.of("scene.txt"), out); }
        catch (IOException e) { throw new UncheckedIOException(e); }
    }
}
