package io.github.velowgaw.velow.modules;

import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class CosmeticSettingsTest {
    @TempDir Path temp;
    @Test void catalogContainsOnlyTheTenOriginalCapesInTheirSavedOrder() {
        assertArrayEquals(new Slot[]{Slot.CAPE},Slot.values());
        assertEquals(List.of("velocity","aurora","ember","lunar","tidal","verdant","solar","prism","glacier","circuit"),
                CosmeticCatalog.all().stream().map(CosmeticCatalog.Item::id).toList());
        var ids=new HashSet<String>();var paths=new HashSet<String>();
        for(int index=0;index<10;index++) {
            var item=CosmeticCatalog.all().get(index);
            assertEquals(Slot.CAPE,item.slot());assertEquals(index,item.previewIndex());
            assertEquals("textures/capes/"+item.id()+".png",item.texturePath());
            assertTrue(ids.add(item.id()));assertTrue(paths.add(item.texturePath()));
            assertSame(item,CosmeticCatalog.find(item.id()));assertSame(item,CosmeticCatalog.find(Slot.CAPE,item.id()));
        }
        assertSame(CosmeticCatalog.all(),CosmeticCatalog.all());
        assertSame(CosmeticCatalog.all(),CosmeticCatalog.items(Slot.CAPE));
        assertThrows(UnsupportedOperationException.class,()->CosmeticCatalog.all().clear());
        assertEquals(512,CosmeticCatalog.PREVIEW_WIDTH);assertEquals(16,CosmeticCatalog.PREVIEW_HEIGHT);
    }
    @Test void capeStartsOffAndSelectionDoesNotEnableGameplayModules() throws Exception {
        var m=new Modules();assertSame(m.cosmetics(),m.cosmetics());
        assertNull(m.cosmetics().selected(Slot.CAPE));assertFalse(m.cosmetics().anySelected());
        assertFalse(m.anyEnabled());assertEquals(Modules.Cape.VANILLA,m.cape());
        assertTrue(m.cosmetics().select(Slot.CAPE,"tidal"));m.zoomFactor(4.5);
        Path file=temp.resolve("modules");m.save(file);var loaded=Modules.load(file);
        assertSame(m.cosmetics().selected(Slot.CAPE),loaded.cosmetics().selected(Slot.CAPE));
        assertEquals(4.5,loaded.zoomFactor());assertEquals(Modules.Cape.TIDAL,loaded.cape());assertFalse(loaded.anyEnabled());
        loaded.cosmetics().clear(Slot.CAPE);loaded.save(file);
        assertEquals(Modules.Cape.VANILLA,Modules.load(file).cape());
    }
    @Test void oldAccessoryPreferencesCannotReviveRemovedCosmeticsAndAreRemovedOnSave() throws Exception {
        var p=new Properties();p.setProperty("LOCAL_CAPE","AURORA");p.setProperty("LOCAL_HEAD","halo");
        p.setProperty("LOCAL_BACK","banner");p.setProperty("LOCAL_WINGS","phoenix");
        p.setProperty("COSMETIC_REDUCED_MOTION","true");p.setProperty("UNRELATED","keep");
        var settings=new CosmeticSettings();settings.load(p);
        assertEquals("aurora",settings.selected(Slot.CAPE).id());assertFalse(settings.reducedMotion());
        settings.reducedMotion(true);assertFalse(settings.reducedMotion());settings.store(p);
        assertEquals("AURORA",p.getProperty("LOCAL_CAPE"));assertEquals("keep",p.getProperty("UNRELATED"));
        for(String key:List.of("LOCAL_HEAD","LOCAL_BACK","LOCAL_WINGS","COSMETIC_REDUCED_MOTION"))assertFalse(p.containsKey(key));
        Path file=temp.resolve("old-accessories");
        Files.writeString(file,"LOCAL_CAPE=GLACIER\nLOCAL_HEAD=crown\nLOCAL_BACK=jetpack\nLOCAL_WINGS=dragon\nCOSMETIC_REDUCED_MOTION=true\nFPS=true\n");
        var modules=Modules.load(file);modules.save(file);
        String saved=Files.readString(file);
        for(String key:List.of("LOCAL_HEAD","LOCAL_BACK","LOCAL_WINGS","COSMETIC_REDUCED_MOTION"))assertFalse(saved.contains(key));
        assertEquals(Modules.Cape.GLACIER,Modules.load(file).cape());assertTrue(Modules.load(file).enabled(Modules.Feature.FPS));
        settings.load(new Properties());assertFalse(settings.anySelected());settings.store(p);
        assertEquals("VANILLA",p.getProperty("LOCAL_CAPE"));
    }
    @Test void everyLegacyCapeAndVanillaStillUseTheSamePreferenceKey() throws Exception {
        Path file=temp.resolve("legacy");
        for(Modules.Cape cape:Modules.Cape.values()) {
            Files.writeString(file,"LOCAL_CAPE="+cape.name()+"\nFPS=true\nHOME=false\nZOOM_FACTOR=5\n");
            var m=Modules.load(file);assertEquals(cape,m.cape());assertTrue(m.enabled(Modules.Feature.FPS));
            assertFalse(m.home());assertEquals(5,m.zoomFactor());m.save(file);
            var p=new Properties();try(var reader=Files.newBufferedReader(file)){p.load(reader);}
            assertEquals(cape.name(),p.getProperty("LOCAL_CAPE"));assertEquals(cape,Modules.load(file).cape());
        }
    }
    @Test void removedIdsAndUntrustedPathsFailClosedWithoutChangingTheCape() {
        var settings=new CosmeticSettings();assertTrue(settings.select(Slot.CAPE,"aurora"));
        for(String id:new String[]{"crown","halo","banner","phoenix","missing","../aurora","https://example.invalid/asset","AURORA",""}) {
            assertNull(CosmeticCatalog.find(id));assertFalse(settings.select(Slot.CAPE,id));
        }
        assertFalse(settings.select(Slot.CAPE,null));assertFalse(settings.select((CosmeticCatalog.Item)null));
        assertEquals("aurora",settings.selected(Slot.CAPE).id());assertNull(CosmeticCatalog.find(null));
        var forged=new CosmeticCatalog.Item("unlisted",Slot.CAPE,"Unlisted","Unlisted","textures/capes/unlisted.png",0);
        assertFalse(settings.select(forged));assertEquals("aurora",settings.selected(Slot.CAPE).id());
        assertThrows(IllegalArgumentException.class,()->new CosmeticCatalog.Item("aurora",Slot.CAPE,"Aurora","Aurora","textures/cosmetics/aurora.png",0));
        assertThrows(IllegalArgumentException.class,()->new CosmeticCatalog.Item("aurora",Slot.CAPE,"Aurora","Aurora","textures/capes/aurora.png",10));
        var invalid=new Properties();invalid.setProperty("LOCAL_CAPE","CROWN");invalid.setProperty("LOCAL_WINGS","phoenix");
        settings.load(invalid);assertFalse(settings.anySelected());
    }
    @Test void everyCapeLookupPreservesExactLocalPlayerIdentityAndRoundTrips() throws Exception {
        var m=new Modules();Object local=new String("same-player-value"),remote=new String("same-player-value");
        assertEquals(local,remote);assertNotSame(local,remote);assertEquals(Modules.Cape.VANILLA,m.cape(local,local));
        for(var item:CosmeticCatalog.items(Slot.CAPE)) {
            var expected=Modules.Cape.valueOf(item.id().toUpperCase(Locale.ROOT));m.cape(expected);
            assertSame(item,m.cosmetics().selected(Slot.CAPE));assertEquals(expected,m.cape(local,local));
            m.cosmetics().clear(Slot.CAPE);assertEquals(Modules.Cape.VANILLA,m.cape());
            assertTrue(m.cosmetics().select(item));assertEquals(expected,m.cape(local,local));
            assertEquals(Modules.Cape.VANILLA,m.cape(remote,local));assertEquals(Modules.Cape.VANILLA,m.cape(local,remote));
            assertEquals(Modules.Cape.VANILLA,m.cape(null,local));assertEquals(Modules.Cape.VANILLA,m.cape(local,null));
            assertEquals(Modules.Cape.VANILLA,m.cape(null,null));
            var p=new Properties();p.setProperty("LOCAL_CAPE",expected.name());m.cosmetics().load(p);
            assertEquals(expected,m.cape(local,local));m.save(temp.resolve("cape-lookup"));
            assertEquals(expected,Modules.load(temp.resolve("cape-lookup")).cape(local,local));
            m.cape(Modules.Cape.VANILLA);assertNull(m.cosmetics().selected(Slot.CAPE));
        }
        assertFalse(m.anyEnabled());assertThrows(NullPointerException.class,()->m.cape(null));
    }
}
