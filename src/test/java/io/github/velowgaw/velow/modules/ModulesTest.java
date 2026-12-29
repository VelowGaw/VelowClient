package io.github.velowgaw.velow.modules;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class ModulesTest {
    @TempDir Path temp;
    @Test void everythingIsOptIn() { var m = new Modules(); for(var f:Modules.Feature.values()) assertFalse(m.enabled(f),f.name()); }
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
    }
    @Test void quickTextCannotSendCommandsOrControlCharacters() {
        assertEquals("",Modules.safeMessage(" /kill")); assertEquals("gg hello",Modules.safeMessage("gg\n hello\u0000"));
        assertTrue(Modules.safeMessage("x".repeat(300)).length()<=120);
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
