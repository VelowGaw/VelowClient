package io.github.velowgaw.velow;

import org.junit.jupiter.api.Test;

import static io.github.velowgaw.velow.Settings.Option.*;
import static io.github.velowgaw.velow.Settings.Profile.*;
import static org.junit.jupiter.api.Assertions.*;

class OptimizerTest {
    @Test void onlyMatchingCellsAndKindsCanShareARepresentative() {
        SpatialIndex index = new SpatialIndex(128);
        assertFalse(index.duplicate("stone", 0, -1, 1, 1, 10));
        assertFalse(index.duplicate("stone", 0, -1, 1, 1, 10));
        assertTrue(index.duplicate("stone", 0, -1, 1, 1, 11));
        assertFalse(index.duplicate("stone", 0, 0, 1, 1, 12));
        assertFalse(index.duplicate("iron", 0, -1, 1, 1, 13));
        assertFalse(index.duplicate("stone", 1, -1, 1, 1, 14));
        index.begin();
        assertFalse(index.duplicate("stone", 0, -1, 1, 1, 11));
        assertTrue(index.duplicate("stone", 0, -1, 1, 1, 10));
    }

    @Test void collisionsOrOverflowDoNotSuppressAnUnrelatedObject() {
        SpatialIndex index = new SpatialIndex(4);
        assertEquals("Aa".hashCode(), "BB".hashCode());
        assertFalse(index.duplicate("Aa", 0, 2, 4, 6, 1));
        assertFalse(index.duplicate("BB", 0, 2, 4, 6, 2));
        for (int n = 3; n < 1000; n++) assertFalse(index.duplicate("Aa", 0, n, 4, 6, n));
        assertTrue(index.duplicate("Aa", 0, 2, 4, 6, 7));
    }

    @Test void soundDecisionsExpireAtTheNextTick() {
        SpatialIndex index = new SpatialIndex(16);
        assertFalse(index.duplicate("stone", 1, 10, 2, 3, 0));
        assertFalse(index.duplicate("stone", 1, 10, 2, 3, 0));
        assertTrue(index.duplicate("stone", 1, 10, 2, 3, 1));
        assertFalse(index.repeatedSound("rain", 1, 10, 2, 3));
        assertTrue(index.repeatedSound("rain", 1, 10, 2, 3));
        assertFalse(index.repeatedSound("rain", 2, 10, 2, 3));
        index.begin();
        assertFalse(index.repeatedSound("rain", 1, 10, 2, 3));
    }

    @Test void mobileLimitsAndPartialSwitchesAreIndependent() {
        var settings = new Settings();
        settings.apply(MOBILE);
        var budget = new RenderBudget(settings);
        assertEquals(45, budget.cap(260, true, false));
        assertEquals(30, budget.cap(260, true, true));
        assertEquals(10, budget.cap(260, false, false));
        assertEquals(1, budget.tier());
        assertTrue(budget.skipSign(19*19));
        assertFalse(budget.skipSign(18*18));
        assertTrue(budget.skipDecor(37*37));
        settings.step(PARTICLES, 1);
        assertFalse(budget.skipAmbient(10000, 12));
        assertTrue(budget.skipAmbient(100, -9));
        assertFalse(budget.skipAmbient(64, -7));
        settings.step(BEHIND, 1);
        assertFalse(budget.skipAmbient(100, -9));
        settings.apply(VANILLA);
        budget.reset();
        for (var option : Settings.Option.values()) assertEquals(option == BADGES ? 1 : 0, settings.get(option));
        assertFalse(budget.skipSign(10000));
        assertFalse(budget.skipDecor(10000));
    }

    @Test void countersTrackEachIntervalAndDiscardPausedData() {
        var budget = new RenderBudget(new Settings());
        budget.skippedSound();
        budget.skippedDraw();
        budget.skippedDraw();
        budget.sample(70, 90);
        assertEquals(1, budget.lastSounds());
        assertEquals(2, budget.lastDraws());
        budget.skippedDraw();
        budget.interrupt();
        budget.sample(65, 90);
        assertEquals(0, budget.lastSounds());
        assertEquals(0, budget.lastDraws());
    }
}
