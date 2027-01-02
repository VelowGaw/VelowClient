package io.github.velowgaw.velow.modules;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class ModulesTest {
    @TempDir Path temp;
    @Test void everythingIsOptIn() { var m = new Modules(); for(var f:Modules.Feature.values()) assertFalse(m.enabled(f),f.name()); }
    @Test void activeSnapshotsAreImmutableStableAndOnlyRebuiltOnChange() {
        var m=new Modules(); assertFalse(m.anyEnabled()); assertTrue(m.hud().isEmpty());
        m.set(Modules.Feature.FPS,true); var active=m.active(); var hud=m.hud();
        assertTrue(m.anyEnabled()); assertEquals(java.util.List.of(Modules.Feature.FPS),hud);
        assertThrows(UnsupportedOperationException.class,()->active.clear());
        m.set(Modules.Feature.FPS,true); assertSame(active,m.active()); assertSame(hud,m.hud());
        m.set(Modules.Feature.SPRINT,true); assertEquals(2,m.active().size()); assertEquals(hud,m.hud());
        m.disableAll(); assertFalse(m.anyEnabled()); assertTrue(m.hud().isEmpty());
        assertEquals(java.util.List.of(Modules.Feature.FPS),active); // Old snapshots cannot mutate.
    }
    @Test void roundTripPreservesOptOutAndLayout() throws Exception {
        var m = new Modules(); m.toggle(Modules.Feature.SPRINT); m.quickText("well played"); m.scale(125);
        m.position(Modules.Feature.FPS,new Modules.Position(900,600)); m.toggleHome();
        Path file=temp.resolve("modules.properties"); m.save(file); var n=Modules.load(file);
        assertTrue(n.enabled(Modules.Feature.SPRINT)); assertFalse(n.enabled(Modules.Feature.AUTO_GG));
        assertEquals("well played",n.quickText()); assertEquals(125,n.scale()); assertFalse(n.home());
        assertEquals(m.position(Modules.Feature.FPS),n.position(Modules.Feature.FPS));
        try(var files=Files.list(temp)) { assertEquals(1,files.count()); }
    }
    @Test void malformedNumbersAreBoundedAndNeverOptIn() throws Exception {
        Path file=temp.resolve("x"); Files.writeString(file,"HUD_SCALE=9999\nFPS.x=-123\nFPS.y=no\nAUTO_GG=yes\nQUICK_MESSAGE=/op attacker\n");
        var m=Modules.load(file); assertEquals(150,m.scale()); assertEquals(0,m.position(Modules.Feature.FPS).x());
        assertFalse(m.enabled(Modules.Feature.AUTO_GG)); assertEquals("",m.quickText());
    }
    @Test void pixelPositionsStayInsideTinyAndResizedWindows() {
        var p=new Modules.Position(1000,1000); assertEquals(180,p.pixelX(200,20)); assertEquals(0,p.pixelY(10,20));
        assertEquals(p,Modules.Position.fromPixels(180,80,20,20,200,100));
        assertEquals(new Modules.Position(0,0),Modules.Position.fromPixels(-9,-9,20,20,10,10));
        assertEquals(new Modules.Position(1000,1000),Modules.Position.fromPixels(Integer.MAX_VALUE,Integer.MAX_VALUE,0,0,1,1));
        assertEquals(Integer.MAX_VALUE,new Modules.Position(1000,1000).pixelX(Integer.MAX_VALUE,0));
    }
    @Test void defaultHudPositionsUseDistinctColumnsAndRows() {
        var m=new Modules();var positions=new java.util.HashSet<Modules.Position>();
        for(var f:Modules.Feature.values()) if(f.hud()) assertTrue(positions.add(m.position(f)),f.name());
    }
    @Test void quickTextCannotSendCommandsOrControlCharacters() {
        assertEquals("",Modules.safeMessage(" /kill")); assertEquals("gg hello",Modules.safeMessage("gg\n hello\u0000"));
        assertTrue(Modules.safeMessage("x".repeat(300)).length()<=120);
    }
    @Test void zoomSettingsRoundTripWithoutEnablingZoom() throws Exception {
        var m=new Modules();m.zoomFactor(4.5);m.toggleZoomHold();m.toggleZoomSmooth();
        Path file=temp.resolve("zoom");m.save(file);var loaded=Modules.load(file);
        assertEquals(4.5,loaded.zoomFactor());assertFalse(loaded.zoomHold());assertTrue(loaded.zoomSmooth());
        assertFalse(loaded.enabled(Modules.Feature.ZOOM));
    }
    @Test void oldPreferencesKeepThreeTimesHoldZoomWithoutAnimation() throws Exception {
        Path file=temp.resolve("old");Files.writeString(file,"FPS=true\nHOME=false\n");
        var m=Modules.load(file);assertEquals(3,m.zoomFactor());assertTrue(m.zoomHold());assertFalse(m.zoomSmooth());
        assertTrue(m.enabled(Modules.Feature.FPS));assertFalse(m.enabled(Modules.Feature.ZOOM));assertFalse(m.home());
    }
    @Test void zoomFactorIsFiniteBoundedAndUsesHalfSteps() {
        var m=new Modules();m.zoomFactor(0);assertEquals(1.5,m.zoomFactor());
        m.zoomFactor(10000);assertEquals(10,m.zoomFactor());m.zoomFactor(4.26);assertEquals(4.5,m.zoomFactor());
        m.zoomFactor(Double.NaN);assertEquals(3,m.zoomFactor());m.zoomFactor(Double.POSITIVE_INFINITY);assertEquals(3,m.zoomFactor());
    }
    @Test void malformedZoomPreferencesUseSafeDefaults() throws Exception {
        Path file=temp.resolve("invalid-zoom");
        for(String factor:new String[]{"bad","NaN","Infinity"}) {
            Files.writeString(file,"ZOOM_FACTOR="+factor+"\nZOOM_HOLD=bad\nZOOM_SMOOTH=bad\n");
            var m=Modules.load(file);assertEquals(3,m.zoomFactor());assertTrue(m.zoomHold());assertFalse(m.zoomSmooth());
        }
    }
    @Test void resettingZoomNeverChangesModuleConsentOrOtherPreferences() {
        var m=new Modules();m.zoomFactor(8);m.toggleZoomHold();m.toggleZoomSmooth();m.quickText("wp");
        m.resetZoom();assertEquals(3,m.zoomFactor());assertTrue(m.zoomHold());assertFalse(m.zoomSmooth());
        assertFalse(m.enabled(Modules.Feature.ZOOM));assertEquals("wp",m.quickText());
        m.set(Modules.Feature.ZOOM,true);m.resetZoom();assertTrue(m.enabled(Modules.Feature.ZOOM));
    }
    @Test void editingQuickTextPreservesSpacesBetweenTypedWords() throws Exception {
        var m=new Modules(); m.quickText("well "); assertEquals("well ",m.quickText());
        m.quickText(m.quickText()+"played "); assertEquals("well played ",m.quickText());
        assertEquals("well played",Modules.safeMessage(m.quickText()));
        Path file=temp.resolve("editing"); m.save(file); assertEquals(m.quickText(),Modules.load(file).quickText());
    }
    @Test void autoGgIsDelayedDeduplicatedAndSessionScoped() {
        var c=new ChatActions(); Object s=new Object(); c.reset(s);
        c.systemMessage("Victory!",1,s,false); assertNull(c.poll(3_000_000_001L,s,true,true));
        c.systemMessage("Victory!",4_000_000_000L,s,true); assertNull(c.poll(5_000_000_000L,s,true,true));
        assertEquals("gg",c.poll(6_000_000_000L,s,true,true)); assertNull(c.poll(7_000_000_000L,s,true,true));
        c.systemMessage("Defeat!",7_000_000_000L,s,true); assertNull(c.poll(10_000_000_000L,s,true,true));
        c.reset(new Object()); c.systemMessage("Victory!",12_000_000_000L,s,true); assertNull(c.poll(15_000_000_000L,s,true,true));
    }
    @Test void autoGgRejectsPlayerChatAndStaleSends() {
        var c=new ChatActions(); Object s=new Object(); c.reset(s);
        for(String text:new String[]{"<Player> Victory!","gg","Winner: Player","Victory! "+"x".repeat(600)}) c.systemMessage(text,1,s,true);
        assertNull(c.poll(3_000_000_000L,s,true,true));
        c.systemMessage("Victory!",4_000_000_000L,s,true); assertNull(c.poll(6_000_000_000L,s,true,false));
        c.reset(s); c.systemMessage("Victory!",1,s,true); assertNull(c.poll(20_000_000_000L,s,true,true));
    }
    @Test void quickTextIsOneShotAndRateLimited() {
        var c=new ChatActions(); assertNull(c.quick("gg",1,false)); assertEquals("gg",c.quick("gg",1,true));
        assertNull(c.quick("gg",2,true)); assertEquals("wp",c.quick("wp",3_000_000_001L,true));
    }
    @Test void cpsCountsEdgesOnlyWithinOneSecondWithBoundedStorage() {
        var c=new ClickWindow(); c.click(1); c.click(3); assertEquals(2,c.count(4)); assertEquals(1,c.count(1_000_000_002L));
        for(int i=0;i<500;i++) c.click(2_000_000_000L+i); assertEquals(128,c.count(2_000_001_000L)); c.clear(); assertEquals(0,c.count(4));
    }
}
