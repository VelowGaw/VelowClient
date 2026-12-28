package io.github.velowgaw.velow;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;

final class BadgeClientPackets {
    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(BadgePackets.STATE, (client, handler, buf, response) -> {
            if (buf.readableBytes() != 17) return;
            var id = buf.readUuid();
            boolean active = buf.readBoolean();
            client.execute(() -> Badges.receive(handler, id, active));
        });
    }

    static boolean supported() { return ClientPlayNetworking.canSend(BadgePackets.JOIN); }

    static boolean send(boolean on) {
        if (!supported()) return false;
        var buf = PacketByteBufs.create();
        buf.writeBoolean(on);
        ClientPlayNetworking.send(BadgePackets.JOIN, buf);
        return true;
    }
}
