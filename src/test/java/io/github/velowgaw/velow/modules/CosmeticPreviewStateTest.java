package io.github.velowgaw.velow.modules;

import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CosmeticPreviewStateTest {
    @Test void detachedPreviewSnapshotsOnlyTheCapeWithoutChangingEquippedChoices() {
        var settings=new CosmeticSettings();settings.select(CosmeticCatalog.find("aurora"));
        var original=settings.selected(Slot.CAPE);var preview=new EnumMap<Slot,String>(Slot.class);
        preview.put(Slot.CAPE,"velocity");int id=CosmeticPreviewState.newActorId();
        try {
            CosmeticPreviewState.register(id,preview,true,42.5f);preview.put(Slot.CAPE,"lunar");
            assertTrue(CosmeticPreviewState.matches(id));assertFalse(CosmeticPreviewState.matches(1));
            assertEquals("velocity",CosmeticPreviewState.selected(Slot.CAPE).id());
            assertFalse(CosmeticPreviewState.reducedMotion());assertEquals(42.5f,CosmeticPreviewState.age());
            assertSame(original,settings.selected(Slot.CAPE));
        } finally { CosmeticPreviewState.clear(id); }
        assertFalse(CosmeticPreviewState.matches(id));assertNull(CosmeticPreviewState.selected(Slot.CAPE));
    }
    @Test void clearingAnotherScreenCannotRemoveCurrentCapeAndRemovedIdsStayAbsent() {
        int old=CosmeticPreviewState.newActorId(),current=CosmeticPreviewState.newActorId();
        assertNotEquals(old,current);assertTrue(current<0);
        try {
            CosmeticPreviewState.register(current,Map.of(Slot.CAPE,"tidal"),false,0);CosmeticPreviewState.clear(old);
            assertTrue(CosmeticPreviewState.matches(current));assertEquals("tidal",CosmeticPreviewState.selected(Slot.CAPE).id());
            CosmeticPreviewState.register(current,Map.of(Slot.CAPE,"phoenix"),false,20);
            assertNull(CosmeticPreviewState.selected(Slot.CAPE));
            CosmeticPreviewState.register(current,Map.of(),false,30);assertNull(CosmeticPreviewState.selected(Slot.CAPE));
        } finally { CosmeticPreviewState.clear(current); }
    }
    @Test void invalidEntityIdsAndNonfiniteClocksCannotReplaceCurrentPreview() {
        int current=CosmeticPreviewState.newActorId();
        try {
            CosmeticPreviewState.register(current,Map.of(Slot.CAPE,"aurora"),false,0);
            assertThrows(IllegalArgumentException.class,()->CosmeticPreviewState.register(1,Map.of(),false,0));
            assertThrows(IllegalArgumentException.class,()->CosmeticPreviewState.register(0,Map.of(),false,0));
            assertThrows(IllegalArgumentException.class,()->CosmeticPreviewState.register(-1,Map.of(),false,Float.NaN));
            assertThrows(IllegalArgumentException.class,()->CosmeticPreviewState.register(-1,Map.of(),false,Float.POSITIVE_INFINITY));
            assertTrue(CosmeticPreviewState.matches(current));assertEquals("aurora",CosmeticPreviewState.selected(Slot.CAPE).id());
        } finally { CosmeticPreviewState.clear(current); }
    }
}
