package io.github.velowgaw.velow.modules;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class BlockOverlaySettingsTest {
    @TempDir Path temp;
    @Test void defaultsAreCosmeticAndNeverOptIn(){
        var m=new Modules();var b=m.blockOverlay();
        assertEquals(0xffffff,b.rgb());assertEquals(102,b.opacity());assertEquals(0x66ffffff,b.argb());
        assertFalse(m.enabled(Modules.Feature.BLOCK_OVERLAY));assertSame(b,m.blockOverlay());
    }
    @Test void oldPreferencesKeepTheirConsentCapeAndLayout() throws Exception {
        var file=temp.resolve("old");
        Files.writeString(file,"FPS=true\nAUTO_GG=false\nLOCAL_CAPE=AURORA\nFPS.x=900\nFPS.y=600\n");
        var m=Modules.load(file);
        assertTrue(m.enabled(Modules.Feature.FPS));assertFalse(m.enabled(Modules.Feature.BLOCK_OVERLAY));
        assertFalse(m.enabled(Modules.Feature.AUTO_GG));assertEquals(Modules.Cape.AURORA,m.cape());
        assertEquals(new Modules.Position(900,600),m.position(Modules.Feature.FPS));assertEquals(102,m.blockOverlay().opacity());
    }
    @Test void settingsAndConsentRoundTripIndependently() throws Exception {
        var file=temp.resolve("outline");var m=new Modules();m.blockOverlay().rgb(0x18d25a);m.blockOverlay().opacity(210);
        for(boolean enabled:new boolean[]{false,true}){
            m.set(Modules.Feature.BLOCK_OVERLAY,enabled);m.save(file);var loaded=Modules.load(file);
            assertEquals(enabled,loaded.enabled(Modules.Feature.BLOCK_OVERLAY));assertEquals(0x18d25a,loaded.blockOverlay().rgb());
            assertEquals(210,loaded.blockOverlay().opacity());assertEquals(0xd218d25a,loaded.blockOverlay().argb());
            assertFalse(loaded.enabled(Modules.Feature.SPRINT));assertFalse(loaded.enabled(Modules.Feature.AUTO_GG));
        }
        try(var files=Files.list(temp)){assertEquals(1,files.count());}
    }
    @Test void persistedMalformedAndExtremeValuesAreBoundedWithoutConsent() throws Exception {
        var file=temp.resolve("invalid");
        Files.writeString(file,"BLOCK_OVERLAY=yes\nBLOCK_OVERLAY_RGB=invalid\nBLOCK_OVERLAY_OPACITY=invalid\n");
        var m=Modules.load(file);assertFalse(m.anyEnabled());assertEquals(0xffffff,m.blockOverlay().rgb());assertEquals(102,m.blockOverlay().opacity());
        Files.writeString(file,"BLOCK_OVERLAY_RGB=-2147483648\nBLOCK_OVERLAY_OPACITY=2147483647\n");
        m=Modules.load(file);assertEquals(0,m.blockOverlay().rgb());assertEquals(255,m.blockOverlay().opacity());assertFalse(m.anyEnabled());
        m.blockOverlay().opacity(Integer.MIN_VALUE);m.blockOverlay().rgb(0xff123456);
        assertEquals(0,m.blockOverlay().opacity());assertEquals(0x123456,m.blockOverlay().rgb());assertEquals(0x00123456,m.blockOverlay().argb());
    }
    @Test void resetLeavesConsentAndOtherSettingsAlone(){
        var m=new Modules();m.set(Modules.Feature.BLOCK_OVERLAY,true);m.zoomFactor(5);m.cape(Modules.Cape.LUNAR);
        m.blockOverlay().rgb(0);m.blockOverlay().opacity(255);m.blockOverlay().reset();
        assertTrue(m.enabled(Modules.Feature.BLOCK_OVERLAY));assertEquals(5,m.zoomFactor());assertEquals(Modules.Cape.LUNAR,m.cape());
        assertEquals(0xffffff,m.blockOverlay().rgb());assertEquals(102,m.blockOverlay().opacity());
        m.set(Modules.Feature.BLOCK_OVERLAY,false);m.blockOverlay().reset();assertFalse(m.enabled(Modules.Feature.BLOCK_OVERLAY));
    }
    @Test void onlyTheStandardVanillaPassChangesAndOptOutRestoresExactly(){
        var b=new BlockOverlaySettings();b.rgb(0x18d25a);b.opacity(210);
        assertEquals(0xd218d25a,b.color(0x66000000,true));assertEquals(0x66000000,b.color(0x66000000,false));
        for(int original:new int[]{0xff000000,0xff57ffe1,0x12345678,0,0xffffffff})
            assertEquals(original,b.color(original,true));
    }
    @Test void floatAndPackedAdaptersRepresentTheSameColor(){
        var b=new BlockOverlaySettings();
        for(int channel:new int[]{0,1,17,127,254,255}){
            b.rgb(channel<<16|(255-channel)<<8|17);b.opacity(channel);
            assertEquals(channel/255f,b.red());assertEquals((255-channel)/255f,b.green());assertEquals(17/255f,b.blue());assertEquals(channel/255f,b.alpha());
            assertEquals(channel,b.argb()>>>24);assertEquals(b.rgb(),b.argb()&0xffffff);
        }
    }
    @Test void everyMissingContextAndEveryUiGuardPreservesVanilla(){
        assertTrue(BlockOverlaySettings.eligible(true,true,true,false,false,false,false));
        for(int mask=0;mask<128;mask++){
            boolean enabled=(mask&1)!=0,world=(mask&2)!=0,player=(mask&4)!=0;
            boolean screen=(mask&8)!=0,overlay=(mask&16)!=0,hidden=(mask&32)!=0,spectator=(mask&64)!=0;
            boolean expected=mask==7;
            assertEquals(expected,BlockOverlaySettings.eligible(enabled,world,player,screen,overlay,hidden,spectator),"context "+mask);
        }
    }
}
