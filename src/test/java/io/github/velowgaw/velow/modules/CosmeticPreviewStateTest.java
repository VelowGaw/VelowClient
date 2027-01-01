package io.github.velowgaw.velow.modules;

import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CosmeticPreviewStateTest {
    @Test void detachedPreviewSnapshotsAllFourSlotsWithoutChangingSavedOrLiveChoices(){
        var settings=new CosmeticSettings();
        settings.select(CosmeticCatalog.find("aurora"));
        var original=settings.selected(Slot.CAPE);
        var preview=new EnumMap<Slot,String>(Slot.class);
        preview.put(Slot.CAPE,"velocity");preview.put(Slot.HEAD,"crown");
        preview.put(Slot.BACK,"explorer_pack");preview.put(Slot.WINGS,"feather");
        int id=CosmeticPreviewState.newActorId();
        try{
            CosmeticPreviewState.register(id,preview,true,42.5f);
            preview.put(Slot.HEAD,"horns");
            assertTrue(CosmeticPreviewState.matches(id));assertFalse(CosmeticPreviewState.matches(1));
            assertEquals("crown",CosmeticPreviewState.selected(Slot.HEAD).id());
            assertEquals("velocity",CosmeticPreviewState.selected(Slot.CAPE).id());
            assertEquals("explorer_pack",CosmeticPreviewState.selected(Slot.BACK).id());
            assertEquals("feather",CosmeticPreviewState.selected(Slot.WINGS).id());
            assertTrue(CosmeticPreviewState.reducedMotion());assertEquals(42.5f,CosmeticPreviewState.age());
            assertSame(original,settings.selected(Slot.CAPE));assertNull(settings.selected(Slot.HEAD));
            assertNull(settings.selected(Slot.BACK));assertNull(settings.selected(Slot.WINGS));
        }finally{CosmeticPreviewState.clear(id);}
        assertFalse(CosmeticPreviewState.matches(id));assertNull(CosmeticPreviewState.selected(Slot.CAPE));
    }
    @Test void clearingAnotherScreensIdentityCannotRemoveTheCurrentPreview(){
        int old=CosmeticPreviewState.newActorId(),current=CosmeticPreviewState.newActorId();
        assertNotEquals(old,current);assertTrue(current<0);
        try{
            CosmeticPreviewState.register(current,Map.of(Slot.HEAD,"halo"),false,0);
            CosmeticPreviewState.clear(old);
            assertTrue(CosmeticPreviewState.matches(current));
            assertEquals("halo",CosmeticPreviewState.selected(Slot.HEAD).id());
            CosmeticPreviewState.register(current,Map.of(),false,20);
            assertNull(CosmeticPreviewState.selected(Slot.HEAD));
        }finally{CosmeticPreviewState.clear(current);}
    }
    @Test void invalidWorldEntityIdsAndNonfiniteClocksCannotRegister(){
        assertThrows(IllegalArgumentException.class,()->CosmeticPreviewState.register(1,Map.of(),false,0));
        assertThrows(IllegalArgumentException.class,()->CosmeticPreviewState.register(0,Map.of(),false,0));
        assertThrows(IllegalArgumentException.class,()->CosmeticPreviewState.register(-1,Map.of(),false,Float.NaN));
        assertThrows(IllegalArgumentException.class,()->CosmeticPreviewState.register(-1,Map.of(),false,Float.POSITIVE_INFINITY));
    }
}
