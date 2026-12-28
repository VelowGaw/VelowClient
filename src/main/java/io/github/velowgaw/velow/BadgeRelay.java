package io.github.velowgaw.velow;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayNetworkHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Optional Fabric relay, also available in LAN worlds. No external service or disk storage. */
public final class BadgeRelay implements ModInitializer {
    private static final Presence ROSTER = new Presence();
    private static final Map<ServerPlayNetworkHandler, Boolean> PENDING = new HashMap<>();

    @Override public void onInitialize() {
        BadgePackets.init();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (PENDING.isEmpty() || server.getTicks() % 5 != 0) return;
            PENDING.forEach((handler, active) -> {
                var player = handler.player;
                if (server.getPlayerManager().getPlayer(player.getUuid()) == player) {
                    ROSTER.update(player.getUuid(), active, (to, id, on) -> send(server, to, id, on));
                }
            });
            PENDING.clear();
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            PENDING.remove(handler);
            UUID leaving = handler.player.getUuid();
            ROSTER.update(leaving, false, (to, id, on) -> {
                if (!to.equals(leaving)) send(server, to, id, on);
            });
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> { ROSTER.clear(); PENDING.clear(); });
    }

    static void request(ServerPlayNetworkHandler handler, boolean active) {
        PENDING.put(handler, active);
    }

    private static void send(MinecraftServer server, UUID to, UUID id, boolean active) {
        var player = server.getPlayerManager().getPlayer(to);
        if (player != null) BadgePackets.send(player, id, active);
    }
}
