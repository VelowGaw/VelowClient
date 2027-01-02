package io.github.velowgaw.velow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static io.github.velowgaw.velow.Settings.Option.*;
import static io.github.velowgaw.velow.Settings.Profile.*;
import static org.junit.jupiter.api.Assertions.*;

class RenderBudgetTest {
    private final Settings config = new Settings();
    private final RenderBudget budget = new RenderBudget(config);

    @org.junit.jupiter.api.BeforeEach void balanced() {
        config.apply(BALANCED);
        budget.reset();
    }

    private void play(int seconds, int fps) {
        for (int i = 0; i < seconds; i++) budget.sample(fps, 144);
    }

    @Test void repeatedStackModelsAreOptionalAndNeverChangeTheActualStack(@TempDir Path root) throws IOException {
        assertEquals(5,budget.stackCopies(5,64,0,0));
        assertEquals(0,budget.frameCopies());
        config.apply(BOOST); budget.reset();
        assertEquals(5,budget.stackCopies(5,36,0,0));
        assertEquals(5,budget.stackCopies(5,64,.001,0));
        assertEquals(5,budget.stackCopies(5,64,0,-.13));
        assertEquals(5,budget.stackCopies(5,Double.NaN,0,0));
        assertEquals(5,budget.stackCopies(5,64,0,Double.NaN));
        assertEquals(1,budget.stackCopies(1,64,0,0));
        assertEquals(2,budget.stackCopies(2,64,0,0));
        assertEquals(2,budget.stackCopies(5,64,0,0));
        assertEquals(3,budget.frameCopies()); assertEquals(3,budget.pendingDraws());
        budget.frame(1); assertEquals(0,budget.frameCopies()); assertEquals(3,budget.pendingDraws());
        assertEquals(2,budget.stackCopies(5,64,0,0));
        budget.sample(90,260); assertEquals(0,budget.frameCopies()); assertEquals(6,budget.lastDraws());
        var file=root.resolve("old.properties"); Files.writeString(file,"DROPS=1\nDETAIL=1\n");
        assertFalse(Settings.load(file).enabled(STACKS));
        config.step(STACKS,1); assertEquals(5,budget.stackCopies(5,64,0,0));
    }

    @Test void respondsToSustainedPressureAndGraduallyRecovers() {
        play(2, 35);
        assertEquals(0, budget.tier());
        play(1, 35);
        assertEquals(1, budget.tier());
        play(30, 25);
        assertEquals(2, budget.tier());
        play(7, 60);
        assertEquals(2, budget.tier());
        play(1, 60);
        assertEquals(1, budget.tier());
        play(8, 60);
        assertEquals(0, budget.tier());
    }

    @Test void frameDropCountIsIndependentOfMeshCopiesAndMonitorTotals(){
        config.apply(BOOST);budget.reset();budget.frame(1);
        for(int i=0;i<255;i++){budget.duplicateDrop();budget.skippedDraw();}
        assertEquals(2,budget.stackCopies(5,64,0,0));
        assertEquals(255,budget.frameDuplicateDrops());assertEquals(3,budget.frameCopies());
        budget.frame(2);assertEquals(0,budget.frameDuplicateDrops());assertEquals(0,budget.frameCopies());
        budget.sample(60,260);assertEquals(258,budget.lastDraws());
        budget.duplicateDrop();budget.interrupt();assertEquals(0,budget.frameDuplicateDrops());
    }

    @Test void fpsReadoutUsesOnlyTheMostRecentThirtyValidGameplaySamples(){
        assertEquals(0,budget.averageFps());assertEquals(0,budget.minimumFps());
        play(1,19);play(1,60);play(3,0);budget.interrupt();
        assertEquals(40,budget.averageFps());assertEquals(19,budget.minimumFps());
        play(28,120);assertEquals(19,budget.minimumFps());
        play(1,120);assertEquals(60,budget.minimumFps());assertEquals(118,budget.averageFps());
        play(30,Integer.MAX_VALUE);assertEquals(Integer.MAX_VALUE,budget.averageFps());
        budget.reset();assertEquals(0,budget.minimumFps());assertEquals(0,budget.averageFps());
    }

    @Test void ignoresPausesAndRespectsFpsCeilings() {
        play(2, 10);
        budget.interrupt();
        play(2, 10);
        assertEquals(0, budget.tier());
        for (int i = 0; i < 12; i++) budget.sample(30, 30);
        assertEquals(0, budget.tier());
        config.step(GAME, 1);
        play(10, 30);
        assertEquals(0, budget.tier());
    }

    @Test void respectsVanillaAndNeverRaisesACap() {
        assertEquals(144, budget.cap(144, true, false));
        assertEquals(45, budget.cap(144, true, true));
        assertEquals(15, budget.cap(144, false, true));
        assertEquals(10, budget.cap(10, false, false));
        config.apply(BATTERY);
        assertEquals(30, budget.cap(144, true, false));
        assertEquals(10, budget.cap(144, false, false));
    }

    @Test void limitsAmbientBurstsWithoutDroppingNearbyEffects() {
        assertTrue(budget.skipAmbient(625));
        for (int i = 0; i < 96; i++) assertFalse(budget.skipAmbient(100));
        assertTrue(budget.skipAmbient(100));
        assertFalse(budget.skipAmbient(16));
        budget.beginTick();
        assertFalse(budget.skipAmbient(100));
        budget.sample(60, 144);
        assertEquals(2, budget.lastSkipped());
    }

    @Test void respectsIndependentSwitchesAndVanillaPreset() {
        assertEquals(5, budget.weather(5));
        assertEquals(7, budget.weather(10));
        assertTrue(budget.skipItem(289));
        assertTrue(budget.skipShadow(169));
        config.step(ITEMS, 1);
        assertFalse(budget.skipItem(289));
        assertTrue(budget.skipShadow(169));
        config.apply(VANILLA);
        budget.reset();
        play(20, 2);
        assertEquals(0, budget.tier());
        assertEquals(10, budget.weather(10));
        assertFalse(budget.skipItem(9999));
        assertFalse(budget.skipShadow(9999));
        assertFalse(budget.skipAmbient(9999));
        assertEquals(144, budget.cap(144, false, true));
    }

    @Test void boundedHistoryAndBaseDetail() {
        config.apply(BOOST);
        budget.reset();
        for (int i = 1; i <= 120; i++) budget.sample(i, 144);
        assertEquals(30, budget.samples());
        assertEquals(120, budget.fps(0));
        assertEquals(91, budget.fps(29));
        assertEquals(0, budget.fps(30));
        assertEquals(2, budget.tier()); // 120 is still below the effective 144 FPS target.
        play(8,144);
        assertEquals(1, budget.tier());
        budget.reset();
        assertEquals(0, budget.samples());
    }

    @Test void boostPreservesCombatCuesAndAdaptsWithoutAddingACap(@TempDir Path root) throws IOException {
        config.apply(MOBILE);config.step(GEAR,1);config.step(BADGES,1);config.step(TAB_SIDE,1);
        config.apply(BOOST);budget.reset();
        for(var o:java.util.List.of(GEAR,CHUNKS,PROJECTILES,BURSTS,CARTS,BADGES))assertFalse(config.enabled(o),o.name());
        for(var o:java.util.List.of(PARTICLES,ITEMS,WEATHER,SHADOWS,DROPS,STACKS,STANDS,SOUNDS,CLOUDS,SIGNS,
                SPAWNERS,DECOR,BEHIND,CROWD,DEBRIS,BLOCKS,MARKS,TAB_SIDE))assertTrue(config.enabled(o),o.name());
        assertEquals(240,config.get(TARGET));assertEquals(0,config.get(GAME));
        assertEquals(260,budget.cap(260,true,false));assertEquals(60,budget.cap(60,true,false));
        for(int i=0;i<10;i++)budget.sample(60,60);
        assertEquals(1,budget.tier());
        for(int i=0;i<3;i++)budget.sample(150,260);
        assertEquals(2,budget.tier());
        for(int i=0;i<8;i++)budget.sample(240,260);
        assertEquals(1,budget.tier());
        var path=root.resolve("old.properties");Files.writeString(path,"TARGET=90\nPROJECTILES=1\n");
        var saved=Settings.load(path);assertEquals(90,saved.get(TARGET));assertTrue(saved.enabled(PROJECTILES));
    }

    @Test void presetsRoundTripAndCorruptValuesFallBack(@TempDir Path root) throws IOException {
        Path path = root.resolve("config/velowclient.properties");
        assertTrue(Settings.load(path).matches(VANILLA));
        for (Settings.Profile profile : Settings.Profile.values()) {
            config.apply(profile);
            config.save(path);
            assertTrue(Settings.load(path).matches(profile));
        }
        Files.writeString(path, "DETAIL=99\nBACKGROUND=-1\nPARTICLES=0\nTARGET=bad\n");
        Settings loaded = Settings.load(path);
        assertEquals(0, loaded.get(DETAIL));
        assertEquals(0, loaded.get(BACKGROUND));
        assertFalse(loaded.enabled(PARTICLES));
        assertEquals(0, loaded.get(TARGET));
        loaded.step(DETAIL, -1);
        assertEquals(2, loaded.get(DETAIL));
    }
}
