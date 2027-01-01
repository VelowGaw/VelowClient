package io.github.velowgaw.velow.modules;

import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import io.github.velowgaw.velow.modules.CosmeticGeometry.Box;
import io.github.velowgaw.velow.modules.CosmeticGeometry.Part;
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
    @Test void reducedMotionMigratesAndPersistsWithoutTouchingSelections() throws Exception {
        var settings=new CosmeticSettings();assertFalse(settings.reducedMotion());
        settings.select(Slot.WINGS,"phoenix");settings.reducedMotion(true);
        var p=new Properties();p.setProperty("UNRELATED","keep");settings.store(p);
        var loaded=new CosmeticSettings();loaded.load(p);
        assertTrue(loaded.reducedMotion());assertEquals("phoenix",loaded.selected(Slot.WINGS).id());
        assertEquals("keep",p.getProperty("UNRELATED"));
        loaded.load(new Properties());assertFalse(loaded.reducedMotion());
        p.setProperty("COSMETIC_REDUCED_MOTION","malformed");loaded.load(p);assertFalse(loaded.reducedMotion());
        Path file=temp.resolve("reduced-motion");var modules=new Modules();
        modules.cosmetics().reducedMotion(true);modules.cosmetics().select(Slot.HEAD,"halo");
        modules.save(file);var roundTrip=Modules.load(file);
        assertTrue(roundTrip.cosmetics().reducedMotion());assertEquals("halo",roundTrip.cosmetics().selected(Slot.HEAD).id());
        assertFalse(roundTrip.anyEnabled());
    }
    @TempDir Path temp;
    @Test void everySlotStartsOffAndReadsReuseTheSameDefinitions() {
        var m=new Modules();var c=m.cosmetics();assertSame(c,m.cosmetics());
        for(Slot slot:Slot.values())assertNull(c.selected(slot));
        assertFalse(c.anySelected());assertFalse(m.anyEnabled());assertEquals(Modules.Cape.VANILLA,m.cape());
        assertSame(CosmeticCatalog.all(),CosmeticCatalog.all());
        for(Slot slot:Slot.values())assertSame(CosmeticCatalog.items(slot),CosmeticCatalog.items(slot));
    }
    @Test void exactThirtyTwoDistinctItemsHaveStableSlotCountsAndOriginalCapeIds() {
        assertEquals(32,CosmeticCatalog.all().size());
        assertEquals(List.of(10,8,8,6),java.util.Arrays.stream(Slot.values()).map(s->CosmeticCatalog.items(s).size()).toList());
        var ids=new HashSet<String>();var paths=new HashSet<String>();var geometry=new HashSet<String>();
        for(int index=0;index<32;index++) {
            var item=CosmeticCatalog.all().get(index);assertEquals(index,item.previewIndex());
            assertTrue(ids.add(item.id()));assertTrue(paths.add(item.texturePath()));
            assertSame(item,CosmeticCatalog.find(item.id()));assertSame(item,CosmeticCatalog.find(item.slot(),item.id()));
            if(item.slot()==Slot.CAPE)assertTrue(item.boxes().isEmpty());
            else { assertFalse(item.boxes().isEmpty());assertTrue(geometry.add(item.boxes().toString())); }
            assertThrows(UnsupportedOperationException.class,()->item.boxes().clear());
        }
        assertEquals(List.of("velocity","aurora","ember","lunar"),CosmeticCatalog.items(Slot.CAPE).subList(0,4).stream().map(CosmeticCatalog.Item::id).toList());
        assertThrows(UnsupportedOperationException.class,()->CosmeticCatalog.all().clear());
        assertThrows(UnsupportedOperationException.class,()->CosmeticCatalog.items(Slot.HEAD).clear());
    }
    @Test void allFourSelectionsRoundTripIndependentlyWithoutEnablingModules() throws Exception {
        Path file=temp.resolve("modules");var m=new Modules();
        assertTrue(m.cosmetics().select(Slot.CAPE,"tidal"));assertTrue(m.cosmetics().select(Slot.HEAD,"crown"));
        assertTrue(m.cosmetics().select(Slot.BACK,"explorer_pack"));assertTrue(m.cosmetics().select(Slot.WINGS,"phoenix"));
        m.zoomFactor(4.5);m.save(file);var loaded=Modules.load(file);
        for(Slot slot:Slot.values())assertSame(m.cosmetics().selected(slot),loaded.cosmetics().selected(slot));
        assertEquals(4.5,loaded.zoomFactor());assertFalse(loaded.anyEnabled());
        assertEquals(Modules.Cape.TIDAL,loaded.cape());
        loaded.cosmetics().clear(Slot.HEAD);loaded.save(file);var cleared=Modules.load(file);
        assertNull(cleared.cosmetics().selected(Slot.HEAD));
        for(Slot slot:List.of(Slot.CAPE,Slot.BACK,Slot.WINGS))assertSame(loaded.cosmetics().selected(slot),cleared.cosmetics().selected(slot));
    }
    @Test void everyLegacyCapeAndVanillaStillMigrateThroughTheSamePreferenceKey() throws Exception {
        Path file=temp.resolve("legacy");
        for(Modules.Cape cape:Modules.Cape.values()) {
            Files.writeString(file,"LOCAL_CAPE="+cape.name()+"\nFPS=true\nHOME=false\nZOOM_FACTOR=5\n");
            var m=Modules.load(file);assertEquals(cape,m.cape());assertTrue(m.enabled(Modules.Feature.FPS));
            assertFalse(m.home());assertEquals(5,m.zoomFactor());
            assertNull(m.cosmetics().selected(Slot.HEAD));assertNull(m.cosmetics().selected(Slot.BACK));assertNull(m.cosmetics().selected(Slot.WINGS));
            m.save(file);var p=new Properties();try(var r=Files.newBufferedReader(file)){p.load(r);}
            assertEquals(cape.name(),p.getProperty("LOCAL_CAPE"));assertEquals(cape,Modules.load(file).cape());
        }
    }
    @Test void invalidPathsAndWrongSlotsFailClosedAndNeverChangeAnotherSlot() {
        var c=new CosmeticSettings();assertTrue(c.select(Slot.HEAD,"halo"));assertTrue(c.select(Slot.WINGS,"dragon"));
        for(String id:new String[]{"dragon","missing","../halo","https://example.invalid/asset","HALO",""})
            assertFalse(c.select(Slot.HEAD,id));
        assertFalse(c.select(Slot.HEAD,null));assertFalse(c.select((CosmeticCatalog.Item)null));
        assertEquals("halo",c.selected(Slot.HEAD).id());assertEquals("dragon",c.selected(Slot.WINGS).id());
        assertNull(CosmeticCatalog.find(Slot.BACK,"halo"));assertNull(CosmeticCatalog.find(null));
        var p=new Properties();p.setProperty("LOCAL_CAPE","CROWN");p.setProperty("LOCAL_HEAD","dragon");
        p.setProperty("LOCAL_BACK","../quiver");p.setProperty("LOCAL_WINGS","NONE");c.load(p);
        assertFalse(c.anySelected());
    }
    @Test void legacyCapeSetterAndSlotSelectionStayInSyncWithoutTouchingOtherChoices() {
        var m=new Modules();m.cosmetics().select(Slot.HEAD,"headphones");m.cosmetics().select(Slot.BACK,"jetpack");
        m.cape(Modules.Cape.AURORA);assertEquals("aurora",m.cosmetics().selected(Slot.CAPE).id());
        m.cosmetics().select(Slot.CAPE,"glacier");assertEquals(Modules.Cape.GLACIER,m.cape());
        m.cape(Modules.Cape.VANILLA);assertNull(m.cosmetics().selected(Slot.CAPE));
        assertEquals("headphones",m.cosmetics().selected(Slot.HEAD).id());assertEquals("jetpack",m.cosmetics().selected(Slot.BACK).id());
        assertFalse(m.anyEnabled());
    }
    @Test void everyCapeLookupTracksLegacyDirectAndLoadedChoicesAndKeepsPlayerIdentity() throws Exception {
        var m=new Modules();Object local=new String("same-player-value"),remote=new String("same-player-value");
        assertEquals(local,remote);assertNotSame(local,remote);
        assertEquals(Modules.Cape.VANILLA,m.cape());
        assertEquals(Modules.Cape.VANILLA,m.cape(local,local));
        int checked=0;
        for(var item:CosmeticCatalog.items(Slot.CAPE)) {
            var expected=Modules.Cape.valueOf(item.id().toUpperCase(Locale.ROOT));
            m.cape(expected);
            assertSame(item,m.cosmetics().selected(Slot.CAPE));
            assertEquals(expected,m.cape());assertEquals(expected,m.cape(local,local));
            m.cosmetics().clear(Slot.CAPE);assertEquals(Modules.Cape.VANILLA,m.cape());
            assertTrue(m.cosmetics().select(item));
            assertEquals(expected,m.cape());assertEquals(expected,m.cape(local,local));
            assertEquals(Modules.Cape.VANILLA,m.cape(remote,local));
            assertEquals(Modules.Cape.VANILLA,m.cape(local,remote));
            assertEquals(Modules.Cape.VANILLA,m.cape(null,local));
            assertEquals(Modules.Cape.VANILLA,m.cape(local,null));
            assertEquals(Modules.Cape.VANILLA,m.cape(null,null));
            for(var slot:List.of(Slot.HEAD,Slot.BACK,Slot.WINGS)) {
                assertTrue(m.cosmetics().select(CosmeticCatalog.items(slot).get(0)));
                assertEquals(expected,m.cape(local,local));
                m.cosmetics().clear(slot);assertEquals(expected,m.cape());
            }
            var p=new Properties();p.setProperty("LOCAL_CAPE",expected.name());
            m.cosmetics().load(p);assertEquals(expected,m.cape(local,local));
            m.save(temp.resolve("cape-lookup"));
            assertEquals(expected,Modules.load(temp.resolve("cape-lookup")).cape(local,local));
            m.cape(Modules.Cape.VANILLA);assertEquals(Modules.Cape.VANILLA,m.cape(local,local));
            assertNull(m.cosmetics().selected(Slot.CAPE));checked++;
        }
        assertEquals(10,checked);assertFalse(m.anyEnabled());
        var invalid=new Properties();invalid.setProperty("LOCAL_CAPE","../aurora");
        m.cosmetics().load(invalid);assertEquals(Modules.Cape.VANILLA,m.cape(local,local));
        m.cosmetics().load(new Properties());assertEquals(Modules.Cape.VANILLA,m.cape());
        assertThrows(NullPointerException.class,()->m.cape(null));
    }
    @Test void everyGeometryHasPositiveBoundsAndAFixedSmallModelBudget() {
        for(var item:CosmeticCatalog.all()) {
            assertSame(item.boxes(),item.boxes());assertTrue(item.boxes().size()<=32);
            for(Box box:item.boxes()) {
                assertTrue(box.width()>0 && box.height()>0 && box.depth()>0);
                assertTrue(box.x()>=-24 && box.y()>=-24 && box.z()>=-24);
                assertTrue(box.x()+box.width()<=24 && box.y()+box.height()<=24 && box.z()+box.depth()<=24);
                assertTrue(box.textureU()+2*(box.width()+box.depth())<=64);
                assertTrue(box.textureV()+box.height()+box.depth()<=64);
                boolean wingPart=box.part()==Part.LEFT_WING||box.part()==Part.RIGHT_WING||box.part()==Part.LEFT_TIP||box.part()==Part.RIGHT_TIP;
                assertEquals(item.slot()==Slot.WINGS,wingPart);
            }
        }
        assertThrows(IllegalArgumentException.class,()->new Box(Float.NaN,0,0,1,1,1,0,0,Part.FIXED));
        assertThrows(IllegalArgumentException.class,()->new Box(0,0,0,0,1,1,0,0,Part.FIXED));
        assertThrows(IllegalArgumentException.class,()->new Box(0,0,0,1,1,1,63,0,Part.FIXED));
    }
    @Test void everyWingHasMatchingMirroredPartsWithoutSharingMutableStorage() {
        for(var item:CosmeticCatalog.items(Slot.WINGS)) {
            var boxes=item.boxes();assertEquals(0,boxes.size()%2);
            for(int i=0;i<boxes.size();i+=2) {
                Box left=boxes.get(i),right=boxes.get(i+1);assertTrue(left.part()==Part.LEFT_WING||left.part()==Part.LEFT_TIP);
                assertEquals(left.part()==Part.LEFT_TIP?Part.RIGHT_TIP:Part.RIGHT_WING,right.part());
                assertEquals(-left.x()-left.width(),right.x());assertEquals(left.y(),right.y());assertEquals(left.z(),right.z());
                assertEquals(left.width(),right.width());assertEquals(left.height(),right.height());assertEquals(left.depth(),right.depth());
            }
        }
    }
}
