package io.github.velowgaw.velow.modules;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static io.github.velowgaw.velow.modules.Modules.Feature.*;
import static org.junit.jupiter.api.Assertions.*;

class ReadoutSettingsTest {
    @TempDir Path dir;
    @Test void oldPreferencesKeepTheExistingFpsAppearanceAndOptIn() throws Exception {
        var file=dir.resolve("old");
        Files.writeString(file,"FPS=false\nFPS.x=765\nFPS.y=432\nFPS.scale=120\nLOCAL_CAPE=EMBER\n");
        var m=Modules.load(file);var f=m.readout(FPS);
        assertFalse(m.anyEnabled());assertTrue(f.background());assertEquals(210,f.opacity());
        assertTrue(f.theme());assertEquals(0xffffff,f.rgb());
        assertFalse(f.average() || f.minimum() || f.dynamic());assertEquals(0xff123456,f.ink(0xff123456,120));
        assertEquals(new Modules.Position(765,432),m.position(FPS));assertEquals(120,m.panelScale(FPS));
        assertEquals(Modules.Cape.EMBER,m.cape());
    }
    @Test void everyFpsControlPersistsWithoutEnablingOrMovingPanels() throws Exception {
        var file=dir.resolve("fps");var m=new Modules();var f=m.readout(FPS);
        m.position(FPS,new Modules.Position(765,432));m.panelScale(FPS,120);m.scale(75);
        m.cape(Modules.Cape.GLACIER);m.readout(DIRECTION).toggleAngle();
        f.toggleAverage();f.toggleMinimum();f.toggleBackground();f.opacity(123);f.rgb(0x123456);f.nextColorMode();
        m.save(file);var restored=Modules.load(file);var r=restored.readout(FPS);
        assertFalse(restored.anyEnabled());assertTrue(r.average() && r.minimum() && r.dynamic());
        assertFalse(r.background() || r.theme());assertEquals(125,r.opacity());assertEquals(0x123456,r.rgb());
        assertEquals(m.position(FPS),restored.position(FPS));assertEquals(120,restored.panelScale(FPS));assertEquals(75,restored.scale());
        assertEquals(Modules.Cape.GLACIER,restored.cape());assertTrue(restored.readout(DIRECTION).angle());
        restored.set(FPS,true);r.reset();restored.save(file);restored=Modules.load(file);r=restored.readout(FPS);
        assertTrue(restored.enabled(FPS));assertEquals(1,restored.active().size());
        assertEquals(m.position(FPS),restored.position(FPS));assertEquals(120,restored.panelScale(FPS));
        assertEquals(Modules.Cape.GLACIER,restored.cape());assertTrue(restored.readout(DIRECTION).angle());
        assertTrue(r.background() && r.theme());assertFalse(r.average() || r.minimum() || r.dynamic());assertEquals(210,r.opacity());
    }
    @Test void colorModesCycleAndCustomInputSelectsCustomMode() {
        var f=new Modules().readout(FPS);int theme=0xff112233;
        f.nextColorMode();assertFalse(f.theme() || f.dynamic());assertEquals(0xffffffff,f.ink(theme,60));
        f.rgb(0xab123456);assertEquals(0x123456,f.rgb());f.nextColorMode();assertTrue(f.dynamic());
        assertEquals(0xffff9393,f.ink(theme,29));assertEquals(0xffffcf80,f.ink(theme,30));
        assertEquals(0xffffcf80,f.ink(theme,59));assertEquals(0xff95e5ad,f.ink(theme,60));
        assertEquals(0xff123456,f.ink(theme,0));
        f.nextColorMode();assertTrue(f.theme());assertFalse(f.dynamic());assertEquals(theme,f.ink(theme,1));
        f.toggleDynamic();f.rgb(0x445566);assertFalse(f.theme() || f.dynamic());assertEquals(0xff445566,f.ink(theme,120));
    }
    @Test void invalidNumbersClampAndUnknownFieldsDoNotEnableFeatures() throws Exception {
        var file=dir.resolve("invalid");
        Files.writeString(file,"FPS.alpha=2147483647\nFPS.rgb=broken\nFPS.mean=invalid\nFPS.min=invalid\nFPS.dynamic=invalid\n");
        var m=Modules.load(file);var f=m.readout(FPS);
        assertEquals(255,f.opacity());assertEquals(0xffffff,f.rgb());assertFalse(m.anyEnabled());
        assertFalse(f.average() || f.minimum() || f.dynamic());
        f.opacity(Integer.MIN_VALUE);assertEquals(0,f.opacity());f.opacity(212);assertEquals(210,f.opacity());
    }
}
