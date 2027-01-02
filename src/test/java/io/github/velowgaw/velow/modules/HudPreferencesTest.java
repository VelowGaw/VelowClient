package io.github.velowgaw.velow.modules;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static io.github.velowgaw.velow.modules.Modules.Feature.*;
import static org.junit.jupiter.api.Assertions.*;

class HudPreferencesTest {
    @TempDir Path dir;
    @Test void smallGlobalScalePersistsIndependentlyOfPanelAndPosition() throws Exception {
        var options=new Modules();var file=dir.resolve("sizes");
        options.panelScale(FPS,120);options.position(FPS,new Modules.Position(750,200));
        for(int global:new int[]{50,55,75,95,100,125,150}){
            options.scale(global);options.save(file);var restored=Modules.load(file);
            assertEquals(global,restored.scale());assertEquals(120,restored.panelScale(FPS));
            assertEquals(1.2f*global/100,restored.renderScale(FPS,960,540,80,22),.0001f);
            assertEquals(global/100f,restored.renderScale(COORDINATES,960,540,80,22),.0001f);
            assertEquals(options.position(FPS),restored.position(FPS));assertFalse(restored.anyEnabled());
        }
        options.scale(Integer.MIN_VALUE);assertEquals(50,options.scale());
        options.scale(Integer.MAX_VALUE);assertEquals(150,options.scale());
    }
    @Test void portalHintsFloorNegativeCoordinatesAndTrackFractionalMovement(){
        var c=new CoordinateSettings();c.toggleDimension();c.togglePortal();
        var first=c.sample(-.25,61,-8.1,"minecraft:overworld","","");
        assertArrayEquals(new String[]{"XYZ -1 / 61 / -9","Overworld","Nether  X -1  Z -2"},first);
        assertSame(first,c.sample(-.37,61,-8.2,"minecraft:overworld","",""));
        var nether=c.sample(-.25,61,1.25,"minecraft:the_nether","","");
        assertEquals("Overworld  X -2  Z 10",nether[2]);
        assertEquals("Overworld  X -1  Z 10",c.sample(-.12,61,1.25,"minecraft:the_nether","","")[2]);
        assertEquals(2,c.sample(1,61,2,"other:the_nether","","").length);
        assertEquals(2,c.sample(1,61,2,"minecraft:the_end","","").length);
    }
    @Test void coordinateFormattingAndColorChangesReuseOnlyValidLines(){
        var c=new CoordinateSettings();c.toggleAxes();c.toggleDirection();c.toggleBiome();
        var first=c.sample(1,2,3,"minecraft:overworld","east","ice_spikes");
        assertTrue(c.split(first));assertEquals("XYZ 1",c.part(0));assertEquals("EAST",first[1]);assertEquals("ice spikes",first[2]);
        c.rgb(0x1801c2);assertEquals(0xff1801c2,c.color(-1));assertEquals(0xffff9393,c.color(0));
        c.nextMode();var detailed=c.sample(1,2,3,"minecraft:overworld","east","ice_spikes");
        assertFalse(c.split(detailed));assertEquals(5,detailed.length);assertEquals("X  1",detailed[0]);
        c.nextMode();assertEquals("1  2  3",c.sample(1,2,3,"minecraft:overworld","east","ice_spikes")[0]);
        c.reset();assertFalse(c.split(first));assertEquals(1,c.sample(1,2,3,"minecraft:overworld","east","ice_spikes").length);
    }
    @Test void keyGeometryAndContrastTrackMouseSpaceAndBounds(){
        var k=new KeySettings();assertEquals(70,k.width());assertEquals(83,k.height());
        k.toggleMouse();k.toggleSpace();assertEquals(46,k.height());
        k.size(Integer.MAX_VALUE);k.gap(Integer.MIN_VALUE);assertEquals(120,k.width());assertEquals(80,k.height());
        k.size(-1);k.gap(11);assertEquals(68,k.width());assertEquals(42,k.height());
        k.pressed(0xffffff);k.normal(0);assertNotEquals(k.ink(true),k.ink(false));
        k.reset();assertTrue(k.mouse() && k.space());assertEquals(22,k.size());
    }
    @Test void independentScaleAndSnapAreClampedWithoutLosingRequestedSize(){
        var m=new Modules();m.panelScale(FPS,Integer.MAX_VALUE);m.panelScale(COORDINATES,-1);
        assertEquals(300,m.panelScale(FPS));assertEquals(50,m.panelScale(COORDINATES));
        assertEquals(.5f,m.renderScale(FPS,40,100,80,22));assertEquals(3f,m.renderScale(FPS,400,200,80,22));
        assertEquals(36,m.align(36,22,100));m.toggleSnap();assertEquals(39,m.align(36,22,100));
        m.toggleGuides();assertEquals(40,m.align(36,22,100));assertEquals(78,m.align(99,22,100));
        assertEquals(0,m.align(30,120,100));m.resetPositions();assertEquals(100,m.panelScale(FPS));assertTrue(m.snap());
    }
    @Test void oldAndInvalidFilesKeepVanillaCapeAndDoNotOptIn() throws Exception {
        var path=dir.resolve("preferences");Files.writeString(path,"LOCAL_CAPE=unknown\nCOORD_MODE=broken\nCOORD_OPACITY=999\n");
        var m=Modules.load(path);assertEquals(Modules.Cape.VANILLA,m.cape());assertEquals(100,m.panelScale(FPS));
        assertEquals(CoordinateSettings.Mode.COMPACT,m.coordinates().mode());assertEquals(255,m.coordinates().opacity());
        m.cape(Modules.Cape.EMBER);m.coordinates().togglePortal();m.keys().normal(0x102030);m.keys().toggleSpace();
        m.panelScale(FPS,123);m.toggleGrid();m.toggleSnap();m.toggleGuides();m.save(path);var read=Modules.load(path);
        assertEquals(120,read.panelScale(FPS));assertTrue(read.grid() && read.snap() && !read.guides());
        assertEquals(Modules.Cape.EMBER,read.cape());assertTrue(read.coordinates().portal());assertFalse(read.keys().space());
        assertEquals(0xff102030,read.keys().fill(false));assertFalse(read.anyEnabled());
    }
}
