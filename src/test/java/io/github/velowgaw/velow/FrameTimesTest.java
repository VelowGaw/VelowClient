package io.github.velowgaw.velow;

import org.junit.jupiter.api.Test;
import static io.github.velowgaw.velow.Settings.Option.*;
import static org.junit.jupiter.api.Assertions.*;

class FrameTimesTest {
    @Test void p99SurfacesOutliersThatP95Misses() {
        var times = new FrameTimes(); long now = 0; times.frame(now);
        for (int i=0;i<100;i++) times.frame(now += i<98 ? 12_000_000 : 900_000_000);
        times.pause();
        assertEquals(12_000_000, times.p95Nanos());
        assertEquals(900_000_000, times.p99Nanos());
        times.reset(); assertEquals(0,times.p99Nanos());
    }

    @Test void periodicHitchesTriggerReliefEvenWhenAverageFpsIsHigh() {
        var settings = new Settings(); settings.apply(Settings.Profile.BALANCED);
        var budget = new RenderBudget(settings); budget.prepare(260);
        long now = 0; budget.frame(now);
        for(int second=0;second<3;second++) {
            for(int i=1;i<=80;i++) budget.frame(now += i%8==0 ? 30_000_000 : 10_000_000);
            assertEquals(1,budget.workTier());
            assertEquals(0,budget.tier());
            budget.sample(80,260);
        }
        assertEquals(1,budget.tier());
        assertEquals(260,budget.cap(260,true,false));
        for(int second=0;second<8;second++) {
            for(int i=0;i<100;i++) budget.frame(now += 10_000_000);
            budget.sample(100,260);
        }
        assertEquals(0,budget.tier());
    }

    @Test void durationOfReliefIsIndependentOfRefreshAndOneStallCannotTriggerIt() {
        for (int interval : new int[]{4,8,16,20}) {
            var pressure = new FramePressure(); pressure.target(60); pressure.frame(0);
            pressure.frame(800_000_000); assertFalse(pressure.active());
            pressure.frame(30_000_000); assertFalse(pressure.active());
            pressure.frame(30_000_000); assertTrue(pressure.active());
            for(int ms=interval;ms<320;ms+=interval) pressure.frame(interval*1_000_000L);
            assertTrue(pressure.active()); pressure.frame(interval*1_000_000L);
            assertFalse(pressure.active());
        }
    }

    @Test void framePressureSamplesDoNotLeakAcrossCapsInterruptsOrSeconds() {
        var pressure = new FramePressure(); pressure.target(90); pressure.frame(0);
        for(int i=0;i<3;i++) pressure.frame(20_000_000);
        assertTrue(pressure.finishSample()); assertFalse(pressure.finishSample());
        assertTrue(pressure.target(30)); assertFalse(pressure.active());
        for(int i=0;i<100;i++) pressure.frame(33_333_333);
        assertFalse(pressure.finishSample()); assertFalse(pressure.active());
        pressure.reset();
        for(int i=0;i<200;i++) pressure.frame(200_000_000);
        assertFalse(pressure.finishSample()); assertFalse(pressure.active());
    }

    @Test void percentilesExposeStallsRatherThanAveragingThemAway() {
        var times = new FrameTimes(); long now = 1;
        times.frame(now);
        for (int i = 0; i < 100; i++) times.frame(now += (i < 90 ? 16 : 80) * 1_000_000L);
        times.sample(); assertEquals(100,times.count());
        assertEquals(16_000_000,times.medianNanos()); assertEquals(80_000_000,times.p95Nanos());
    }
    @Test void windowIsBoundedAndOldStallsExpire() {
        var times = new FrameTimes(); long now = 1; times.frame(now);
        for (int i = 0; i < 1000; i++) times.frame(now += (i < 200 ? 100 : 10) * 1_000_000L);
        times.sample(); assertEquals(120,times.count()); assertEquals(10_000_000,times.p95Nanos());
    }
    @Test void pausesExcludeInactiveTimeAndMonitorKeepsItsLastReading() {
        var times = new FrameTimes(); times.frame(1); times.frame(16_000_001); times.sample();
        times.pause(); assertEquals(16_000_000,times.medianNanos());
        assertEquals(0,times.frame(9_000_000_000L));
        times.pause();
        assertEquals(0,times.frame(19_000_000_000L)); assertEquals(0,times.count());
        times.frame(19_010_000_000L); times.sample(); assertEquals(10_000_000,times.p95Nanos());
        times.reset(); assertEquals(0,times.p95Nanos()); assertEquals(0,times.count());
        assertEquals(0,times.sampledFrames());
    }
    @Test void actualGameplayStallsAboveHalfASecondAreNotDiscarded() {
        for (int stall : new int[]{900,5000}) {
            var times = new FrameTimes(); long now = 1; times.frame(now);
            for (int i = 0; i < 100; i++) times.frame(now += (i < 90 ? 16 : stall) * 1_000_000L);
            times.sample();
            assertEquals(100,times.sampledFrames());
            assertEquals(stall * 1_000_000L,times.p95Nanos());
        }
    }
    @Test void openingMonitorSamplesEvenAPartialFirstSecond() {
        var times = new FrameTimes(); times.frame(0); times.frame(20_000_000);
        times.pause(); times.pause();
        assertEquals(1,times.sampledFrames()); assertEquals(20_000_000,times.p95Nanos());
        times.frame(99_000_000_000L); times.pause();
        assertEquals(20_000_000,times.p95Nanos());
    }
    @Test void monotonicClockCanStartNegativeAndInvalidIntervalsResetTheWindow() {
        var times = new FrameTimes(); times.frame(-20_000_000);
        assertEquals(10_000_000,times.frame(-10_000_000));
        assertEquals(10_000_000,times.frame(0));
        assertEquals(0,times.frame(-1)); assertEquals(0,times.count());
        times.frame(9_999_999); times.sample(); assertEquals(10_000_000,times.p95Nanos());
    }
    @Test void adaptiveReliefWorksBeforeTheFirstFpsSampleAndRespectsCaps() {
        var settings = new Settings(); settings.step(TARGET,1);
        var budget = new RenderBudget(settings); budget.prepare(260);
        for (int i = 1; i <= 5; i++) budget.frame(i * 100_000_000L);
        assertTrue(budget.workTier() > budget.tier());
        assertEquals(260,budget.cap(260,true,false)); // An adaptive target is NOT a hidden FPS cap.
        budget.interrupt(); assertEquals(budget.tier(),budget.workTier());
        settings.apply(Settings.Profile.MOBILE); budget.reset(); budget.prepare(260);
        for (int i = 1; i <= 10; i++) budget.frame(i * 25_000_000L);
        assertEquals(1,budget.workTier()); // 40 FPS should not chase a higher, impossible target.
    }
    @Test void disabledAdaptationNeverChangesEnabledFiltersOrQuality() {
        var settings = new Settings(); var budget = new RenderBudget(settings); budget.prepare(260);
        for (int i = 1; i <= 20; i++) budget.frame(i * 100_000_000L);
        assertEquals(0,budget.workTier()); assertEquals(0,budget.tier());
        assertFalse(settings.enabled(PARTICLES)); assertFalse(settings.enabled(CHUNKS));
        budget.sample(10,260); assertEquals(100_000_000,budget.timings().p95Nanos());
    }
    @Test void changingTargetsCannotReusePressureFromAnOldCap() {
        var settings = new Settings(); settings.apply(Settings.Profile.BALANCED);
        var budget = new RenderBudget(settings); budget.prepare(260);
        for (int i = 1; i <= 5; i++) budget.frame(i * 100_000_000L);
        assertTrue(budget.workTier() > budget.tier());
        budget.prepare(10);
        assertEquals(budget.tier(),budget.workTier());
        for (int i = 6; i <= 15; i++) budget.frame(i * 100_000_000L);
        assertEquals(budget.tier(),budget.workTier());
    }
}
