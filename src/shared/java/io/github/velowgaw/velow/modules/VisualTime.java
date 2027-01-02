package io.github.velowgaw.velow.modules;

/** Preserve the day count; alter only the client-side visual clock. */
public final class VisualTime {
    private VisualTime() { }
    public static long noon(long original) {
        long delta=6000-Math.floorMod(original,24000L);
        // Saturate at extreme synthetic clock values, never overflow into a different era.
        if(delta<0 && original<Long.MIN_VALUE-delta) return Long.MIN_VALUE;
        if(delta>0 && original>Long.MAX_VALUE-delta) return Long.MAX_VALUE;
        return original+delta;
    }
}
