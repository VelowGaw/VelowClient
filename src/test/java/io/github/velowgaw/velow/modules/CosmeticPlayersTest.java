package io.github.velowgaw.velow.modules;

import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CosmeticPlayersTest {
    private static EnumMap<Slot,String> choices() {
        var result=new EnumMap<Slot,String>(Slot.class);
        result.put(Slot.CAPE,"aurora");result.put(Slot.HEAD,"halo");result.put(Slot.BACK,"banner");result.put(Slot.WINGS,"phoenix");return result;
    }
    @Test void localChoicesWorkWithoutConnectionAndUnknownPlayersStayVanilla() {
        var local=UUID.randomUUID();var settings=new CosmeticSettings();settings.select(Slot.HEAD,"crown");
        assertEquals("crown",CosmeticPlayers.selected(local,local,Slot.HEAD,settings).id());
        assertNull(CosmeticPlayers.selected(UUID.randomUUID(),local,Slot.HEAD,settings));
        assertNull(CosmeticPlayers.selected(local,null,Slot.HEAD,settings));
    }
    @Test void bindingRequiresObservedEntityAndAtomicCatalogValidatedSlots() {
        var local=UUID.randomUUID();var target=UUID.randomUUID();var entity=new Object();var world=new HashMap<UUID,Object>();world.put(target,entity);
        var settings=new CosmeticSettings();var clock=new AtomicLong(100);
        try(var connection=CosmeticPlayers.openConnection(local,world::get,clock::get)) {
            assertFalse(connection.bindVerified(target,new Object(),choices(),false,1,30));
            var invalid=choices();invalid.put(Slot.HEAD,"phoenix");assertFalse(connection.bindVerified(target,entity,invalid,false,1,30));
            invalid=choices();invalid.remove(Slot.CAPE);assertFalse(connection.bindVerified(target,entity,invalid,false,1,30));
            assertNull(CosmeticPlayers.selected(target,local,Slot.WINGS,settings));
            assertTrue(connection.bindVerified(target,entity,choices(),true,2,30));
            assertEquals("phoenix",CosmeticPlayers.selected(target,local,Slot.WINGS,settings).id());
            assertTrue(CosmeticPlayers.reducedMotion(target,local,settings));
            assertFalse(connection.bindVerified(target,entity,choices(),false,1,30));
            assertNull(CosmeticPlayers.selected(target,UUID.randomUUID(),Slot.WINGS,settings));
            world.put(target,new Object());assertNull(CosmeticPlayers.selected(target,local,Slot.WINGS,settings));
        }
    }
    @Test void expiryDisconnectNewConnectionAndForgetClearRemoteAppearance() {
        var local=UUID.randomUUID();var target=UUID.randomUUID();var entity=new Object();var settings=new CosmeticSettings();var clock=new AtomicLong();
        var connection=CosmeticPlayers.openConnection(local,id->entity,clock::get);
        assertTrue(connection.bindVerified(target,entity,choices(),false,0,1));clock.set(1_000_000_000L);
        assertNull(CosmeticPlayers.selected(target,local,Slot.HEAD,settings));
        assertTrue(connection.bindVerified(target,entity,choices(),false,1,1));connection.forget(target);
        assertNull(CosmeticPlayers.selected(target,local,Slot.HEAD,settings));
        assertTrue(connection.bindVerified(target,entity,choices(),false,2,1));
        try(var next=CosmeticPlayers.openConnection(local,id->entity,clock::get)) {
            assertFalse(connection.bindVerified(target,entity,choices(),false,3,1));
            assertNull(CosmeticPlayers.selected(target,local,Slot.HEAD,settings));
            var clear=choices();clear.replaceAll((slot,id)->"");assertTrue(next.bindVerified(target,entity,clear,false,0,30));
            for(Slot slot:Slot.values())assertNull(CosmeticPlayers.selected(target,local,slot,settings));
        }
        settings.reducedMotion(true);assertTrue(CosmeticPlayers.reducedMotion(target,local,settings));
    }
}
