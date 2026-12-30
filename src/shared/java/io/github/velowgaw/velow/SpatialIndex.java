package io.github.velowgaw.velow;

import java.util.Arrays;

/** Shared fixed-size index. Collisions and overflow always keep the original effect. */
public final class SpatialIndex {
    private final Object[] kinds;
    private final int[] stamps, xs, ys, zs, variants, owners;
    private int pass = 1;

    public SpatialIndex(int capacity) {
        if (capacity < 4 || Integer.bitCount(capacity) != 1) throw new IllegalArgumentException("Power of two required");
        kinds = new Object[capacity];
        stamps = new int[capacity];
        xs = new int[capacity]; ys = new int[capacity]; zs = new int[capacity];
        variants = new int[capacity]; owners = new int[capacity];
    }

    public void begin() {
        if (++pass == 0) { Arrays.fill(stamps, 0); pass = 1; }
    }

    /** Store stable registry objects only. Rechecking the first entity in a pass must stay visible. */
    public boolean duplicate(Object kind, int variant, int x, int y, int z, int owner) {
        return duplicate(kind, variant, x, y, z, owner, false);
    }

    public boolean repeatedSound(Object kind, int category, int x, int y, int z) {
        return repeatedEffect(kind, category, x, y, z);
    }

    public boolean repeatedEffect(Object kind, int variant, int x, int y, int z) {
        return duplicate(kind, variant, x, y, z, 0, true);
    }

    private boolean duplicate(Object kind, int variant, int x, int y, int z, int owner, boolean sound) {
        int hash = x * 73856093 ^ y * 19349663 ^ z * 83492791 ^ kind.hashCode() ^ variant;
        hash ^= hash >>> 16;
        for (int i = 0; i < 4; i++) {
            int slot = (hash + i) & (kinds.length - 1);
            if (stamps[slot] != pass) {
                stamps[slot] = pass; kinds[slot] = kind; variants[slot] = variant;
                xs[slot] = x; ys[slot] = y; zs[slot] = z; owners[slot] = owner;
                return false;
            }
            if (xs[slot] == x && ys[slot] == y && zs[slot] == z && variants[slot] == variant
                    && kind.equals(kinds[slot])) return sound || owner != owners[slot];
        }
        return false;
    }
}
