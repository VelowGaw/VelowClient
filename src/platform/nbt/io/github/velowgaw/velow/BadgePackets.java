package io.github.velowgaw.velow;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.UUID;

final class BadgePackets {
    static final Identifier JOIN = Identifier.of("velowclient", "presence_v1");
    static final Identifier STATE = Identifier.of("velowclient", "member_v1");

    static void init() {
        ServerPlayNetworking.registerGlobalReceiver(JOIN, (server, player, handler, buf, response) -> {
            if (buf.readableBytes() != 1) return;
            boolean on = buf.readBoolean();
            server.execute(() -> BadgeRelay.request(handler, on));
        });
    }

    static void send(ServerPlayerEntity player, UUID id, boolean on) {
        var buf = PacketByteBufs.create();
        buf.writeUuid(id);
        buf.writeBoolean(on);
        ServerPlayNetworking.send(player, STATE, buf);
    }
}
