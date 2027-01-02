package io.github.velowgaw.velow.modules;

/** Render-thread zoom interpolation. No game-option writes, allocations or frame-count dependence. */
public final class ZoomState {
    private static final long DURATION = 180_000_000L;
    private double from = 1, target = 1;
    private long start;
    private boolean toggled, hold = true;

    public void reset() { from = target = 1; start = 0; toggled = false; }

    /** One physical press, not an OS repeat or a tick-sampled edge. */
    public void press(boolean holdMode) {
        if (hold != holdMode) { reset(); hold = holdMode; }
        if (!holdMode) toggled = !toggled;
    }

    public double sample(boolean allowed, boolean held, boolean holdMode,
                         boolean smooth, double factor, long now) {
        if (!allowed) { reset(); hold = holdMode; return 1; }
        if (hold != holdMode) { reset(); hold = holdMode; }
        boolean active = holdMode ? held : toggled;
        double bounded = Double.isFinite(factor) ? Math.max(1.5,Math.min(10,factor)) : 3;
        double desired = active ? 1 / bounded : 1;
        if (!smooth) { from = target = desired; start = now; return desired; }
        double current = value(now);
        if (desired != target) { from = current; target = desired; start = now; }
        return current;
    }

    private double value(long now) {
        if (from == target) return target;
        double t = Math.max(0,Math.min(1,(now - start) / (double)DURATION));
        if (t == 1) { from = target; return target; }
        double remaining = 1 - t;
        return from + (target - from) * (1 - remaining * remaining * remaining);
    }
}
