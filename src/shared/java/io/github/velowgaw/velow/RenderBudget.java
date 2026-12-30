package io.github.velowgaw.velow;

import static io.github.velowgaw.velow.Settings.Option.*;

/** Shared render-thread budgets. No changes to game options, simulation, or network traffic. */
public final class RenderBudget {
    private record Level(int particleRange, int particlesPerTick, int itemRange, int weatherRange, int shadowRange) {}

    private static final Level[] LEVELS = {
        new Level(24, 96, 16, 7, 12),
        new Level(18, 56, 12, 5, 8),
        new Level(12, 32, 9, 3, 5)
    };
    public static final int HISTORY = 30;
    private final int[] history = new int[HISTORY];
    private final Settings settings;
    private final FrameTimes timings = new FrameTimes();
    private final AmbientDensity ambient = new AmbientDensity(256);
    private int cursor, count, slow, fast, tier, admitted;
    private int skipped, lastSkipped, draws, lastDraws, sounds, lastSounds;
    private int paced, lastPaced, simplified, lastSimplified, bursts;
    private int debris, slowFrames, relief;
    private long lastFrame, slowThreshold;

    public RenderBudget(Settings settings) {
        this.settings = settings;
        reset();
    }

    public int tier() { return tier; }
    public FrameTimes timings() { return timings; }
    // Short spikes only affect newly created effects and queued work, never visibility of existing items.
    public int workTier() { return relief > 0 ? Math.min(2, tier + 1) : tier; }
    public int samples() { return count; }
    public int fps(int secondsAgo) {
        return secondsAgo < 0 || secondsAgo >= count ? 0 : history[(cursor + HISTORY - secondsAgo - 1) % HISTORY];
    }
    public int lastSkipped() { return lastSkipped; }
    public int lastDraws() { return lastDraws; }
    public int lastSounds() { return lastSounds; }
    int pendingDraws() { return draws; }
    public void skippedDraw() { draws++; }
    public void skippedSound() { sounds++; }
    public void paced() { paced++; }
    public void simplified() { simplified++; }
    public int lastPaced() { return lastPaced; }
    public int lastSimplified() { return lastSimplified; }
    int pendingPaced() { return paced; }
    int pendingSimplified() { return simplified; }
    public int signRange() { return 24 - 6 * tier; }
    public int decorRange() { return 48 - 12 * tier; }
    public int particleRange() { return LEVELS[workTier()].particleRange; }
    public int itemRange() { return LEVELS[tier].itemRange; }
    public int shadowRange() { return LEVELS[tier].shadowRange; }
    public int weatherRange() { return LEVELS[tier].weatherRange; }

    public void reset() {
        timings.reset();
        tier = settings.get(DETAIL);
        cursor = count = lastSkipped = lastDraws = lastSounds = 0;
        lastPaced = lastSimplified = 0;
        interrupt();
    }

    public void beginTick() { admitted = bursts = debris = 0; ambient.begin(); }

    // Ignore pauses, menus, loading spikes and intentionally slow background frames.
    public void interrupt() {
        admitted = bursts = debris = skipped = draws = sounds = paced = simplified = slow = fast = 0;
        lastFrame = slowThreshold = slowFrames = relief = 0;
        ambient.begin();
        timings.pause();
    }

    /** Prime the work budget before the first one-second FPS sample; never change the frame cap. */
    public void prepare(int vanillaLimit) {
        int target = Math.min(settings.get(TARGET),cap(vanillaLimit,true,false));
        long threshold = target <= 0 ? 0 : 1_600_000_000L / target;
        if (slowThreshold != threshold) {
            lastFrame = 0; slowFrames = relief = slow = fast = 0;
        }
        slowThreshold = threshold;
        if (target <= 0) { tier = settings.get(DETAIL); slowFrames = relief = 0; }
    }

    public void frame(long now) {
        timings.frame(now);
        if (slowThreshold == 0) return;
        long elapsed = now - lastFrame;
        if (lastFrame == 0 || elapsed > 500_000_000L || elapsed <= 0) {
            slowFrames = relief = 0;
        } else {
            slowFrames = ((slowFrames << 1) | (elapsed > slowThreshold ? 1 : 0)) & 255;
            if (Integer.bitCount(slowFrames) >= 3) relief = 20;
            else if (relief > 0) relief--;
        }
        lastFrame = now;
    }

    public int cap(int vanilla, boolean focused, boolean menu) {
        int result = vanilla;
        if (!menu) result = limit(result, settings.get(GAME));
        else result = limit(result, settings.get(MENU));
        if (!focused) result = limit(result, settings.get(BACKGROUND));
        return result;
    }

    private static int limit(int original, int cap) {
        return cap == 0 ? original : Math.min(original, cap);
    }

    /** Called at most once per second. Hysteresis prevents oscillating on a single slow frame. */
    public void sample(int fps, int vanillaLimit) {
        if (fps <= 0) { interrupt(); return; }
        prepare(vanillaLimit);
        history[cursor] = fps;
        cursor = (cursor + 1) % HISTORY;
        count = Math.min(count + 1, HISTORY);
        timings.sample();
        lastSkipped = skipped;
        lastDraws = draws;
        lastSounds = sounds;
        lastPaced = paced;
        lastSimplified = simplified;
        skipped = draws = sounds = paced = simplified = 0;
        int base = settings.get(DETAIL);
        int target = Math.min(settings.get(TARGET), cap(vanillaLimit, true, false));
        if (target <= 0) { tier = base; slow = fast = relief = 0; slowThreshold = 0; return; }
        slowThreshold = 1_600_000_000L / target;
        slow = fps < target * 0.84 && tier < LEVELS.length - 1 ? slow + 1 : 0;
        fast = fps >= target * 0.97 && tier > base ? fast + 1 : 0;
        if (slow >= 3) { tier++; slow = 0; }
        if (fast >= 8) { tier--; fast = 0; }
    }

    public boolean skipAmbient(double distanceSquared) {
        return skipAmbient(distanceSquared, 0);
    }

    public boolean skipBurst(double distanceSquared) {
        if (!settings.enabled(BURSTS) || distanceSquared <= 64 || bursts++ < 6 - workTier() * 2) return false;
        skipped++;
        return true;
    }

    public boolean skipDebris(double distanceSquared) {
        if (!settings.enabled(DEBRIS) || distanceSquared <= 36) return false;
        int level = workTier();
        if (distanceSquared <= square(24 - 6 * level) && debris++ < 3 - level) return false;
        skipped++;
        return true;
    }

    public boolean skipBlockDetail(double distanceSquared) {
        return settings.enabled(BLOCKS) && distanceSquared > square(24 - 6 * tier);
    }

    public int hitMarks(int original) {
        if (!settings.enabled(MARKS)) return original;
        int kept = Math.min(original, tier == 0 ? 2 : 1);
        draws += original - kept;
        return kept;
    }

    public boolean skipAmbient(double distanceSquared, double forward) {
        if (distanceSquared <= 16) return false;
        if (settings.enabled(BEHIND) && distanceSquared > 64 && forward < -2) {
            skipped++;
            return true;
        }
        if (!settings.enabled(PARTICLES)) return false;
        Level level = LEVELS[workTier()];
        if (distanceSquared > square(level.particleRange) || admitted >= level.particlesPerTick) {
            skipped++;
            return true;
        }
        admitted++;
        return false;
    }

    /** Called only for the built-in ambient allow-list, before particle construction. */
    public boolean skipAmbient(Object kind, double distanceSquared, double forward,
                               double x, double y, double z, double vx, double vy, double vz) {
        if (skipAmbient(distanceSquared, forward)) return true;
        if (distanceSquared <= 16 || !settings.enabled(PARTICLES)
                || !ambient.duplicate(kind, x, y, z, vx, vy, vz, workTier())) return false;
        // A duplicate must not consume the quota of a different nearby ambient cell.
        admitted--;
        skipped++;
        return true;
    }

    public boolean skipItem(double distanceSquared) {
        return settings.enabled(ITEMS) && distanceSquared > square(itemRange());
    }

    public boolean skipShadow(double distanceSquared) {
        return settings.enabled(SHADOWS) && distanceSquared > square(shadowRange());
    }

    public boolean skipSign(double distanceSquared) {
        return settings.enabled(SIGNS) && distanceSquared > square(signRange());
    }

    public boolean skipDecor(double distanceSquared) {
        return settings.enabled(DECOR) && distanceSquared > square(decorRange());
    }

    public int weather(int vanilla) {
        return settings.enabled(WEATHER) ? Math.min(vanilla, weatherRange()) : vanilla;
    }

    private static int square(int n) { return n * n; }
}
