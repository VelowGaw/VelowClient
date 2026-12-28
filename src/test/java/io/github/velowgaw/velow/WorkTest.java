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
    @Test void missingAndOldConfigsOptInIndividually(@TempDir Path root) throws IOException {
        var path = root.resolve("velow.properties");
        var settings = Settings.load(path);
        for (var key : Settings.Option.values()) assertEquals(0, settings.get(key));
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

    @Test void profilesNeverGrantBadgeConsentOrEnableGearHiding(@TempDir Path root) throws IOException {
        var settings = new Settings();
        for (var p : Settings.Profile.values()) {
            settings.apply(p);
            assertFalse(settings.enabled(GEAR));
            assertFalse(settings.enabled(BADGES));
        }
        settings.step(BADGES, 1);
        settings.apply(Settings.Profile.VANILLA);
        assertTrue(settings.matches(Settings.Profile.VANILLA));
        var file = root.resolve("test.properties");
        settings.save(file);
        assertTrue(Settings.load(file).enabled(BADGES));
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
}
