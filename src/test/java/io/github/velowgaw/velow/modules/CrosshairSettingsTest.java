package io.github.velowgaw.velow.modules;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class CrosshairSettingsTest {
    @TempDir Path temp;
    @Test void defaultsAreWhiteSixPixelCrossAndDoNotOptIn() {
        var m=new Modules();var c=m.crosshair();
        assertEquals(CrosshairSettings.Style.CROSS,c.style());assertEquals(6,c.size());
        assertEquals(1,c.thickness());assertEquals(2,c.gap());assertEquals(0xffffff,c.rgb());
        assertFalse(m.enabled(Modules.Feature.CROSSHAIR));assertSame(c,m.crosshair());
    }
    @Test void oldSavedPreferencesLoadDefaultsWithoutChangingExistingConsent() throws Exception {
        Path file=temp.resolve("old");Files.writeString(file,"FPS=true\nHOME=false\nZOOM_FACTOR=4.5\nCROSSHAIR=true\n");
        var m=Modules.load(file);assertTrue(m.enabled(Modules.Feature.CROSSHAIR));assertTrue(m.enabled(Modules.Feature.FPS));
        assertFalse(m.home());assertEquals(4.5,m.zoomFactor());assertEquals(6,m.crosshair().size());assertEquals(0xffffff,m.crosshair().rgb());
    }
    @Test void everyShapeAndAllChannelsRoundTripIndependentlyOfConsent() throws Exception {
        Path file=temp.resolve("crosshair");var m=new Modules();
        for(var style:CrosshairSettings.Style.values()) {
            var c=m.crosshair();c.style(style);c.size(21);c.thickness(4.5);c.gap(7);c.rgb(0x18d25a);
            m.save(file);var n=Modules.load(file);var d=n.crosshair();
            assertEquals(style,d.style());assertEquals(21,d.size());assertEquals(4.5,d.thickness());assertEquals(7,d.gap());
            assertEquals(24,d.channel(16));assertEquals(210,d.channel(8));assertEquals(90,d.channel(0));
            assertFalse(n.enabled(Modules.Feature.CROSSHAIR));assertFalse(n.anyEnabled());
        }
        try(var files=Files.list(temp)){assertEquals(1,files.count());}
    }
    @Test void malformedAndNonfiniteSettingsFallBackSafely() throws Exception {
        Path file=temp.resolve("invalid");
        for(String thickness:new String[]{"broken","NaN","Infinity","-Infinity"}) {
            Files.writeString(file,"CROSSHAIR_STYLE=unknown\nCROSSHAIR_SIZE=no\nCROSSHAIR_THICKNESS="+thickness+"\nCROSSHAIR_GAP=no\nCROSSHAIR_RED=no\n");
            var m=Modules.load(file);var c=m.crosshair();assertEquals(CrosshairSettings.Style.CROSS,c.style());
            assertEquals(6,c.size());assertEquals(1,c.thickness());assertEquals(2,c.gap());assertEquals(0xffffff,c.rgb());assertFalse(m.anyEnabled());
        }
    }
    @Test void dimensionsAndColorsClampExtremeInputs() {
        var c=new CrosshairSettings();c.size(Integer.MIN_VALUE);c.gap(Integer.MIN_VALUE);c.thickness(-100);
        assertEquals(1,c.size());assertEquals(0,c.gap());assertEquals(.5,c.thickness());
        c.size(Integer.MAX_VALUE);c.gap(Integer.MAX_VALUE);c.thickness(10000);
        assertEquals(30,c.size());assertEquals(15,c.gap());assertEquals(10,c.thickness());
        c.thickness(1.26);assertEquals(1.5,c.thickness());c.thickness(Double.NaN);assertEquals(1,c.thickness());
        c.channel(16,-1);c.channel(8,1000);c.channel(0,17);assertEquals(0x00ff11,c.rgb());
        c.rgb(0xff123456);assertEquals(0x123456,c.rgb());
        assertThrows(IllegalArgumentException.class,()->c.channel(4));assertThrows(IllegalArgumentException.class,()->c.channel(24,0));
    }
    @Test void savedOutOfRangeValuesAreBoundedAndNeverEnableGameplay() throws Exception {
        Path file=temp.resolve("bounds");Files.writeString(file,"CROSSHAIR_STYLE=circle\nCROSSHAIR_SIZE=100000\nCROSSHAIR_THICKNESS=-10\nCROSSHAIR_GAP=-8\nCROSSHAIR_RED=-5\nCROSSHAIR_GREEN=999\nCROSSHAIR_BLUE=90\nCROSSHAIR=yes\n");
        var m=Modules.load(file);var c=m.crosshair();assertEquals(CrosshairSettings.Style.CIRCLE,c.style());
        assertEquals(30,c.size());assertEquals(.5,c.thickness());assertEquals(0,c.gap());assertEquals(0x00ff5a,c.rgb());assertFalse(m.anyEnabled());
    }
    @Test void resetOnlyAffectsCrosshairOptionsNotConsentLayoutOrZoom() {
        var m=new Modules();m.set(Modules.Feature.CROSSHAIR,true);m.set(Modules.Feature.AUTO_GG,true);var active=m.active();
        m.zoomFactor(5);m.crosshair().size(25);m.crosshair().rgb(0);m.crosshair().nextStyle();m.crosshair().reset();
        assertSame(active,m.active());assertTrue(m.enabled(Modules.Feature.CROSSHAIR));assertTrue(m.enabled(Modules.Feature.AUTO_GG));
        assertEquals(5,m.zoomFactor());assertEquals(6,m.crosshair().size());assertEquals(0xffffff,m.crosshair().rgb());
        m.set(Modules.Feature.CROSSHAIR,false);m.crosshair().reset();assertFalse(m.enabled(Modules.Feature.CROSSHAIR));
    }
    @Test void styleCycleIsStableAndNullUsesTheDefault() {
        var c=new CrosshairSettings();
        for(var expected:new CrosshairSettings.Style[]{CrosshairSettings.Style.DOT,CrosshairSettings.Style.CIRCLE,CrosshairSettings.Style.SQUARE,CrosshairSettings.Style.CROSS}) {
            c.nextStyle();assertEquals(expected,c.style());assertEquals(expected.name().toLowerCase(java.util.Locale.ROOT),expected.key());
        }
        c.nextStyle();c.style(null);assertEquals(CrosshairSettings.Style.CROSS,c.style());
    }
    @Test void repeatedGeometryReadsAndColorOnlyEditsReuseTheSameGeometry() {
        var c=new CrosshairSettings();var shape=c.geometry();
        for(int i=0;i<1000;i++)assertSame(shape,c.geometry());
        c.rgb(0x123456);c.channel(0,99);assertSame(shape,c.geometry());
        c.size(6);c.thickness(1);c.gap(2);c.style(CrosshairSettings.Style.CROSS);assertSame(shape,c.geometry());
    }
    @Test void changingGeometryInvalidatesOnlyUntilTheNextRead() {
        var c=new CrosshairSettings();var old=c.geometry();c.size(7);assertNotSame(old,c.geometry());
        old=c.geometry();c.thickness(1.5);assertNotSame(old,c.geometry());
        old=c.geometry();c.gap(3);assertNotSame(old,c.geometry());
        old=c.geometry();c.nextStyle();assertNotSame(old,c.geometry());
    }
    @Test void crossHasFourArmsAndPreservesTheEmptyCenterGap() {
        var c=new CrosshairSettings();c.gap(3);c.size(7);c.thickness(1.5);var g=c.geometry();
        assertEquals(4,g.count());assertFalse(covers(g,0,0));assertTrue(covers(g,6,0));assertTrue(covers(g,-7,0));
        assertFalse(covers(g,20,0));assertEquals(3,g.height(0));assertEquals(14,g.width(0));
    }
    @Test void circleAndDotMatchTheirAnalyticHalfPixelMasks() {
        var c=new CrosshairSettings();
        for(var style:new CrosshairSettings.Style[]{CrosshairSettings.Style.DOT,CrosshairSettings.Style.CIRCLE})
            for(int size:new int[]{1,6,30})for(double thickness:new double[]{.5,1.5,10}) {
                c.style(style);c.size(size);c.thickness(thickness);var g=c.geometry();
                double outer=size*2,inner=style==CrosshairSettings.Style.DOT?0:Math.max(0,outer-thickness*2);
                for(int y=-size*2-1;y<=size*2;y++)for(int x=-size*2-1;x<=size*2;x++) {
                    double d=(x+.5)*(x+.5)+(y+.5)*(y+.5);
                    assertEquals(d<=outer*outer && d>=inner*inner,covers(g,x,y),style+" "+size+" @ "+x+","+y);
                }
            }
    }
    @Test void squareOutlineAndSolidExtremeHaveCorrectHoles() {
        var c=new CrosshairSettings();c.style(CrosshairSettings.Style.SQUARE);c.size(6);c.thickness(.5);
        assertFalse(covers(c.geometry(),0,0));assertTrue(covers(c.geometry(),11,0));assertTrue(covers(c.geometry(),-12,0));
        c.size(1);c.thickness(10);assertTrue(covers(c.geometry(),0,0));assertFalse(covers(c.geometry(),2,0));
    }
    @Test void allLegalShapesHavePositiveBoundedRectanglesAndAFixedStorageLimit() {
        var c=new CrosshairSettings();
        for(var style:CrosshairSettings.Style.values())for(int size:new int[]{1,6,30})for(double thickness:new double[]{.5,1.5,10}) {
            c.style(style);c.size(size);c.thickness(thickness);c.gap(15);var g=c.geometry();
            assertTrue(g.count()>0 && g.count()<=240);
            for(int i=0;i<g.count();i++) {
                assertTrue(g.width(i)>0 && g.height(i)>0);assertTrue(g.x(i)>=-90 && g.y(i)>=-90);
                assertTrue(g.x(i)+g.width(i)<=90 && g.y(i)+g.height(i)<=90);
            }
        }
    }
    private static boolean covers(CrosshairSettings.Geometry g,int x,int y) {
        for(int i=0;i<g.count();i++)if(x>=g.x(i) && x<g.x(i)+g.width(i) && y>=g.y(i) && y<g.y(i)+g.height(i))return true;
        return false;
    }
}
