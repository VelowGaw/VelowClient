package io.github.velowgaw.velow;

/** Render-thread only. Track consecutive slow *samples* separately from short runs of slow frames. */
final class FramePressure {
    private static final long RELIEF_NS = 320_000_000L;
    private int target, recent, frames, misses;
    private long threshold, remaining;
    private boolean primed;

    int target() { return target; }
    boolean active() { return remaining > 0; }
    void reset() { target = 0; threshold = 0; clear(); }
    private void clear() {
        frames = misses = recent = 0;
        remaining = 0;
        primed = false;
    }

    boolean target(int fps) {
        if (target == fps) return false;
        clear();
        target = fps;
        threshold = fps > 0 ? 1_600_000_000L / fps : 0;
        return true;
    }

    void frame(long elapsed) {
        if (threshold == 0) return;
        // The interval spanning a new cap belongs to neither sample. Keep genuine gameplay stalls.
        if (elapsed <= 0 || !primed) {
            clear();
            primed = true;
            return;
        }
        frames++;
        recent <<= 1;
        if (remaining > 0) remaining = Math.max(0, remaining - elapsed);
        if (elapsed > threshold) {
            misses++;
            recent |= 1;
            // Includes periodic spikes that never occur three times in eight frames.
            if (Integer.bitCount(recent) >= 3) remaining = RELIEF_NS;
        }
    }

    boolean finishSample() {
        // Preserve the short window across sample boundaries, but never count the same miss twice.
        boolean stressed = misses >= 3 && misses * 10L >= frames;
        frames = misses = 0;
        return stressed;
    }
}
