package io.github.velowgaw.velow;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.UUID;

final class BadgePackets {
    record Join(boolean active) implements CustomPayload {
        static final Id<Join> ID = new Id<>(Identifier.of("velowclient", "presence_v1"));
        static final PacketCodec<RegistryByteBuf, Join> CODEC = PacketCodec.ofStatic(
                (buf, data) -> buf.writeBoolean(data.active), buf -> new Join(buf.readBoolean()));
        @Override public Id<Join> getId() { return ID; }
    }

    record State(UUID id, boolean active) implements CustomPayload {
        static final Id<State> ID = new Id<>(Identifier.of("velowclient", "member_v1"));
        static final PacketCodec<RegistryByteBuf, State> CODEC = PacketCodec.ofStatic(
                (buf, data) -> { buf.writeUuid(data.id); buf.writeBoolean(data.active); },
                buf -> new State(buf.readUuid(), buf.readBoolean()));
        @Override public Id<State> getId() { return ID; }
    }

    static void init() {
        PayloadTypeRegistry.playC2S().register(Join.ID, Join.CODEC);
        PayloadTypeRegistry.playS2C().register(State.ID, State.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Join.ID, (data, context) ->
                BadgeRelay.request(context.player().networkHandler, data.active()));
    }

    static void send(ServerPlayerEntity player, UUID id, boolean on) {
        ServerPlayNetworking.send(player, new State(id, on));
    }
}
