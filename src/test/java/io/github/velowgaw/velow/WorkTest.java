package io.github.velowgaw.velow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static io.github.velowgaw.velow.Settings.Option.*;
import static org.junit.jupiter.api.Assertions.*;

class WorkTest {
    @Test void onlyBadgesStartEnabled(@TempDir Path root) throws IOException {
        var path = root.resolve("velow.properties");
        var settings = Settings.load(path);
        for (var key : Settings.Option.values()) assertEquals(key == BADGES ? 1 : 0, settings.get(key));
        Files.writeString(path, "PARTICLES=1\n");
        assertTrue(Settings.load(path).enabled(BADGES));
        Files.writeString(path, "PARTICLES=1\nMENU=45\nBADGES=2\n");
        settings = Settings.load(path);
        assertTrue(settings.enabled(PARTICLES));
        assertEquals(45, settings.get(MENU));
        assertFalse(settings.enabled(CHUNKS));
        assertFalse(settings.enabled(CROWD));
        assertFalse(settings.enabled(BADGES));
        Files.writeString(path, "BADGES=1\nMENU=\\u1\n");
        assertThrows(IOException.class, () -> Settings.load(path));
    }

    @Test void profilesNeverOverrideBadgeChoiceOrEnableGearHiding(@TempDir Path root) throws IOException {
        var settings = new Settings();
        for (var p : Settings.Profile.values()) {
            settings.apply(p);
            assertFalse(settings.enabled(GEAR));
            assertTrue(settings.enabled(BADGES));
        }
        settings.step(BADGES, 1);
        for (var p : Settings.Profile.values()) {
            settings.apply(p);
            assertFalse(settings.enabled(BADGES));
        }
        settings.apply(Settings.Profile.VANILLA);
        assertTrue(settings.matches(Settings.Profile.VANILLA));
        var file = root.resolve("test.properties");
        settings.save(file);
        assertFalse(Settings.load(file).enabled(BADGES));
    }

    @Test void badgePositionsAreIndependentLocalChoices(@TempDir Path root) throws IOException {
        var settings = new Settings();
        var path = root.resolve("sides.properties");
        assertEquals(0, settings.get(NAMETAG_SIDE));
        assertEquals(0, settings.get(TAB_SIDE));
        settings.step(NAMETAG_SIDE, 1);
        for (var p : Settings.Profile.values()) {
            settings.apply(p);
            assertTrue(settings.matches(p));
            assertEquals(1, settings.get(NAMETAG_SIDE));
            assertEquals(0, settings.get(TAB_SIDE));
            assertTrue(settings.enabled(BADGES));
        }
        settings.step(NAMETAG_SIDE, -1);
        settings.step(TAB_SIDE, 1);
        settings.save(path);
        var restored = Settings.load(path);
        assertEquals(0, restored.get(NAMETAG_SIDE));
        assertEquals(1, restored.get(TAB_SIDE));
        assertTrue(restored.enabled(BADGES));
    }

    @Test void uploadPumpPreservesOrderAndMakesProgressWhenOverBudget() {
        var queue = new ArrayDeque<Runnable>();
        var clock = new AtomicLong();
        var results = new ArrayList<Integer>();
        for (int i = 0; i < 50; i++) {
            int number = i;
            queue.add(() -> { results.add(number); clock.addAndGet(2_000_000); });
        }
        assertTrue(ChunkWork.pump(queue, 0, clock::get));
        assertEquals(1, results.size());
        assertTrue(ChunkWork.pump(queue, 2, () -> 0));
        assertEquals(4, results.size());
        while (ChunkWork.pump(queue, 0, () -> 0)) { }
        assertFalse(ChunkWork.pump(queue, 0, clock::get));
        assertEquals(50, results.size());
        for (int i = 0; i < 50; i++) assertEquals(i, results.get(i));
    }

    @Test void presenceOnlySendsChangesAndOnlyToParticipants() {
        var a = UUID.randomUUID();
        var b = UUID.randomUUID();
        var roster = new Presence();
        var events = new ArrayList<String>();
        Presence.Sender send = (to, id, on) -> events.add(to + ":" + id + ":" + on);
        roster.update(a, true, send);
        roster.update(a, true, send);
        assertEquals(1, events.size());
        roster.update(b, true, send);
        assertEquals(4, events.size());
        assertEquals(a + ":" + b + ":true", events.get(1));
        assertEquals(b + ":" + a + ":true", events.get(2));
        roster.update(a, false, send);
        assertEquals(b + ":" + a + ":false", events.get(4));
        roster.clear();
        roster.update(a, true, send);
        assertEquals(7, events.size());
    }

    @Test void explosionBudgetIsIndependentAndResetsPerTick() {
        var settings = new Settings();
        var budget = new RenderBudget(settings);
        for (int i = 0; i < 50; i++) assertFalse(budget.skipBurst(900));
        settings.step(BURSTS, 1);
        for (int i = 0; i < 6; i++) assertFalse(budget.skipBurst(900));
        assertTrue(budget.skipBurst(900));
        assertFalse(budget.skipBurst(64));
        budget.beginTick();
        assertFalse(budget.skipBurst(900));
    }

    @Test void shortSpikesAffectOnlyNewWorkAndRecover() {
        var settings = new Settings();
        var budget = new RenderBudget(settings);
        settings.step(TARGET, 3);
        budget.sample(60, 120);
        long now = 1;
        budget.frame(now);
        for (int i = 0; i < 2; i++) budget.frame(now += 32_000_000);
        assertEquals(0, budget.workTier());
        budget.frame(now += 32_000_000);
        assertEquals(1, budget.workTier());
        assertEquals(18, budget.particleRange());
        assertEquals(16, budget.itemRange());
        assertEquals(0, budget.tier());
        for (int i = 0; i < 28; i++) budget.frame(now += 16_000_000);
        assertEquals(0, budget.workTier());
        budget.interrupt();
        for (int i = 0; i < 10; i++) budget.frame(now += 75_000_000);
        assertEquals(0, budget.workTier());
    }

    @Test void debrisPreservesNearbyBreaksAndResets() {
        var settings = new Settings();
        var budget = new RenderBudget(settings);
        assertFalse(budget.skipDebris(1000));
        settings.step(DEBRIS, 1);
        assertTrue(budget.skipDebris(577));
        for (int i = 0; i < 3; i++) assertFalse(budget.skipDebris(576));
        assertTrue(budget.skipDebris(37));
        assertFalse(budget.skipDebris(36));
        budget.beginTick();
        assertFalse(budget.skipDebris(37));
    }

    @Test void debrisReliefOnlyAppliesToNewDistantBurstsAndExpires() {
        var settings = new Settings();
        settings.apply(Settings.Profile.BOOST);
        var budget = new RenderBudget(settings);
        budget.prepare(260);
        budget.frame(1);
        for (int n=1; n<=3; n++) budget.frame(1 + n * 25_000_000L);
        assertEquals(2,budget.workTier());
        assertTrue(budget.skipDebris(145));
        assertFalse(budget.skipDebris(144));
        assertTrue(budget.skipDebris(37));
        assertFalse(budget.skipDebris(36));
        for (int n=1; n<=32; n++) budget.frame(75_000_001L + n * 10_000_000L);
        budget.beginTick();
        assertEquals(1,budget.workTier());
        assertFalse(budget.skipDebris(324));
        assertFalse(budget.skipDebris(37));
        assertTrue(budget.skipDebris(37));
    }

    @Test void blockDetailAndEmbeddedArrowsAreIndependent() {
        var settings = new Settings();
        var budget = new RenderBudget(settings);
        assertEquals(8, budget.hitMarks(8));
        settings.step(MARKS, 1);
        assertEquals(2, budget.hitMarks(8));
        assertEquals(6, budget.pendingDraws());
        assertFalse(budget.skipBlockDetail(625));
        settings.step(BLOCKS, 1);
        assertFalse(budget.skipBlockDetail(576));
        assertTrue(budget.skipBlockDetail(577));
        settings.step(DETAIL, 2);
        budget.reset();
        assertEquals(1, budget.hitMarks(2));
        assertEquals(0, budget.hitMarks(0));
        assertTrue(budget.skipBlockDetail(145));
    }
}
