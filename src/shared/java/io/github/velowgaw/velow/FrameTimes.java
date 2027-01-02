package io.github.velowgaw.velow;

import java.util.Arrays;

/** Bounded gameplay intervals. Lifecycle callers exclude menus/loading, not an arbitrary stall cutoff. */
public final class FrameTimes {
    private final long[] frames = new long[120], sorted = new long[120];
    private int cursor, count, sampledFrames;
    private long previous, median, p95, p99;
    private boolean running;

    public void reset() { running = false; previous = median = p95 = p99 = 0; cursor = count = sampledFrames = 0; }
    public void pause() {
        // Keep the final partial second when opening Monitor, even before the first FPS sample.
        if (count > 0) sample();
        running = false; cursor = count = 0;
    }
    public long frame(long now) {
        long elapsed = running ? now - previous : 0;
        previous = now;
        running = true;
        if (elapsed <= 0) { cursor = count = 0; return 0; }
        frames[cursor] = elapsed; cursor = (cursor + 1) % frames.length;
        count = Math.min(frames.length,count + 1);
        return elapsed;
    }
    public void sample() {
        sampledFrames = count;
        if (count == 0) { median = p95 = p99 = 0; return; }
        System.arraycopy(frames,0,sorted,0,count); Arrays.sort(sorted,0,count);
        median = sorted[(count - 1) / 2]; p95 = sorted[(int)Math.ceil(count * .95) - 1];
        p99 = sorted[(int)Math.ceil(count * .99) - 1];
    }
    public int count() { return count; }
    public int sampledFrames() { return sampledFrames; }
    public long medianNanos() { return median; }
    public long p95Nanos() { return p95; }
    public long p99Nanos() { return p99; }
}
