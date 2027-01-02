package io.github.velowgaw.velow.modules;

import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CosmeticPlayersTest {
    private static Map<Slot,String> choices() { return Map.of(Slot.CAPE,"aurora"); }
    @Test void localCapeWorksWithoutConnectionAndUnknownPlayersStayVanilla() {
        var local=UUID.randomUUID();var settings=new CosmeticSettings();settings.select(Slot.CAPE,"velocity");
        assertEquals("velocity",CosmeticPlayers.selected(local,local,Slot.CAPE,settings).id());
        assertNull(CosmeticPlayers.selected(UUID.randomUUID(),local,Slot.CAPE,settings));
        assertNull(CosmeticPlayers.selected(local,null,Slot.CAPE,settings));
        assertFalse(CosmeticPlayers.reducedMotion(local,local,settings));
    }
    @Test void bindingRequiresObservedEntityAndTheSingleCatalogValidatedCape() {
        var local=UUID.randomUUID();var target=UUID.randomUUID();var entity=new Object();
        var world=new HashMap<UUID,Object>();world.put(target,entity);var settings=new CosmeticSettings();var clock=new AtomicLong(100);
        try(var connection=CosmeticPlayers.openConnection(local,world::get,clock::get)) {
            assertFalse(connection.bindVerified(target,new Object(),choices(),false,1,30));
            for(String removed:new String[]{"halo","banner","phoenix","../aurora"})
                assertFalse(connection.bindVerified(target,entity,Map.of(Slot.CAPE,removed),false,1,30));
            assertFalse(connection.bindVerified(target,entity,Map.of(),false,1,30));
            assertFalse(connection.bindVerified(target,entity,null,false,1,30));
            assertFalse(connection.bindVerified(target,entity,choices(),false,1,0));
            assertFalse(connection.bindVerified(target,entity,choices(),false,1,31));
            assertNull(CosmeticPlayers.selected(target,local,Slot.CAPE,settings));
            assertTrue(connection.bindVerified(target,entity,choices(),true,2,30));
            assertEquals("aurora",CosmeticPlayers.selected(target,local,Slot.CAPE,settings).id());
            assertFalse(CosmeticPlayers.reducedMotion(target,local,settings));
            assertFalse(connection.bindVerified(target,entity,choices(),false,1,30));
            assertFalse(connection.bindVerified(target,entity,Map.of(Slot.CAPE,"tidal"),false,2,30));
            assertTrue(connection.bindVerified(target,entity,choices(),false,2,30));
            assertNull(CosmeticPlayers.selected(target,UUID.randomUUID(),Slot.CAPE,settings));
            world.put(target,new Object());assertNull(CosmeticPlayers.selected(target,local,Slot.CAPE,settings));
        }
    }
    @Test void expiryDisconnectNewConnectionAndForgetClearRemoteCape() {
        var local=UUID.randomUUID();var target=UUID.randomUUID();var entity=new Object();var settings=new CosmeticSettings();var clock=new AtomicLong();
        var connection=CosmeticPlayers.openConnection(local,id->entity,clock::get);
        assertTrue(connection.bindVerified(target,entity,choices(),false,0,1));clock.set(1_000_000_000L);
        assertNull(CosmeticPlayers.selected(target,local,Slot.CAPE,settings));
        assertTrue(connection.bindVerified(target,entity,choices(),false,1,1));connection.forget(target);
        assertNull(CosmeticPlayers.selected(target,local,Slot.CAPE,settings));
        assertTrue(connection.bindVerified(target,entity,choices(),false,2,1));
        try(var next=CosmeticPlayers.openConnection(local,id->entity,clock::get)) {
            assertFalse(connection.bindVerified(target,entity,choices(),false,3,1));
            assertNull(CosmeticPlayers.selected(target,local,Slot.CAPE,settings));
            assertTrue(next.bindVerified(target,entity,Map.of(Slot.CAPE,""),false,0,30));
            assertNull(CosmeticPlayers.selected(target,local,Slot.CAPE,settings));
        }
        settings.reducedMotion(true);assertFalse(CosmeticPlayers.reducedMotion(target,local,settings));
    }
}
