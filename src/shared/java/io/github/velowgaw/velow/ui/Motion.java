package io.github.velowgaw.velow.ui;

/** Shared monotonic transitions, independent of frame rate and game ticks. */
final class Motion {
    private static final long OPEN = 220_000_000L, CLOSE = 135_000_000L, PAGE = 170_000_000L;
    private long start, change;
    private double from, railFrom;
    private int destination, direction;
    private boolean closing;

    Motion(long now) { start = now; change = now - PAGE; }
    void open(long now) { start = now; from = 0; closing = false; }

    private static double ease(long elapsed, long duration) {
        double t = Math.max(0, Math.min(1, (double) elapsed / duration));
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }

    double visibility(long now) {
        if (closing) {
            double t = Math.min(1, Math.max(0, (double) (now - start) / CLOSE));
            return from * (1 - t * t);
        }
        return from + (1 - from) * ease(now - start, OPEN);
    }

    void toggle(long now) {
        from = visibility(now);
        closing = !closing;
        start = now;
    }

    boolean closing() { return closing; }
    boolean finished(long now) { return closing && now - start >= CLOSE; }
    void select(int index, long now) {
        railFrom = selection(now);
        direction = Integer.compare(index, destination);
        destination = index;
        change = now;
    }
    double selection(long now) { return railFrom + (destination - railFrom) * ease(now - change, PAGE); }
    int slide(long now) { return (int) Math.round(9 * direction * (1 - ease(now - change, PAGE))); }
}
