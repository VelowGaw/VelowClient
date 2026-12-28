package io.github.velowgaw.velow;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

final class BadgeClientPackets {
    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(BadgePackets.State.ID, (data, context) ->
                Badges.receive(context.player().networkHandler, data.id(), data.active()));
    }

    static boolean send(boolean on) {
        if (!ClientPlayNetworking.canSend(BadgePackets.Join.ID)) return false;
        ClientPlayNetworking.send(new BadgePackets.Join(on));
        return true;
    }
}
