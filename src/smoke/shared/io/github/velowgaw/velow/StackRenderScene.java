package io.github.velowgaw.velow;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

/** Production driver for the two newer engines. One HUD callback per world frame. */
final class StackRenderScene {
    static final int ITEMS = 256;
    private static final int WARMUP = 20, SAMPLES = 60;
    private final long[][] intervals = new long[2][2 * SAMPLES];
    private final int[] counts = new int[2], copies = new int[2];
    private int phase, frame;
    private long previous;

    StackRenderScene() {
        ClientTools.OPTIONS.disableAll();
        configure();
    }

    private int group() { return phase == 1 || phase == 2 ? 1 : 0; }

    private void configure() {
        VelowClient.SETTINGS.apply(Settings.Profile.VANILLA);
        if (group() == 1) VelowClient.SETTINGS.step(Settings.Option.STACKS, 1);
        VelowClient.BUDGET.reset();
        frame = 0;
    }

    boolean done() { return phase == 4; }

    void record() {
        if (done()) return;
        long now = System.nanoTime();
        if (++frame > WARMUP) {
            int group = group(), saved = VelowClient.BUDGET.frameCopies();
            if (saved != group * 3 * ITEMS) throw new AssertionError(
                    "Stack copies: phase=" + phase + ", frame=" + frame + ", saved=" + saved);
            intervals[group][counts[group]++] = now - previous;
            copies[group] += saved;
        }
        previous = now;
        if (frame == WARMUP + SAMPLES && ++phase < 4) configure();
    }

    void write() {
        if (!done()) throw new AssertionError("Incomplete stack comparison");
        var out = new StringBuilder("Flat world; HUD frame intervals; ABBA; software rendering\n");
        for (int i = 0; i < 2; i++) {
            var sample = intervals[i];
            out.append("raw_ns STACKS=").append(i).append(' ').append(Arrays.toString(sample)).append('\n');
            Arrays.sort(sample);
            out.append(String.format(Locale.ROOT,"STACKS=%d; frames=%d; events=%d; p50=%.3f ms; p95=%.3f ms%n",
                    i, counts[i], copies[i], (sample[SAMPLES - 1] + sample[SAMPLES]) / 2e6,
                    sample[(int)Math.ceil(sample.length * .95) - 1] / 1e6));
        }
        try { Files.writeString(Path.of("scene.txt"), out); }
        catch (IOException e) { throw new UncheckedIOException(e); }
    }
}
