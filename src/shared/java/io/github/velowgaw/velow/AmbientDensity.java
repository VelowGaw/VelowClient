package io.github.velowgaw.velow;

/** Tick-local ambient density. Fixed storage; collisions/invalid inputs keep the original effect. */
final class AmbientDensity {
    private final SpatialIndex cells;

    AmbientDensity(int capacity) { cells = new SpatialIndex(capacity); }
    void begin() { cells.begin(); }

    boolean duplicate(Object kind, double x, double y, double z,
                      double vx, double vy, double vz, int tier) {
        if (kind == null || !(vx >= -16 && vx < 16) || !(vy >= -16 && vy < 16)
                || !(vz >= -16 && vz < 16)) return false;
        int precision = tier == 0 ? 2 : 1;
        double sx = x * precision, sy = y * precision, sz = z * precision;
        if (!cell(sx) || !cell(sy) || !cell(sz)) return false;
        // Keep different trajectories separate, including opposite small velocities.
        int dx = (int)Math.floor(vx * 32) + 512;
        int dy = (int)Math.floor(vy * 32) + 512;
        int dz = (int)Math.floor(vz * 32) + 512;
        int motion = dx << 20 | dy << 10 | dz;
        return cells.repeatedEffect(kind, motion, (int)Math.floor(sx), (int)Math.floor(sy), (int)Math.floor(sz));
    }

    private static boolean cell(double value) {
        return value >= Integer.MIN_VALUE && value < (double)Integer.MAX_VALUE + 1;
    }
}
