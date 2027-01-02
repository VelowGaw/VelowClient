package io.github.velowgaw.velow;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.client.world.ClientWorld;

final class ScenePlayer extends OtherClientPlayerEntity {
    static Object cape(net.minecraft.client.MinecraftClient client){return client.player.getSkinTextures().capeTexture();}
    ScenePlayer(ClientWorld world, GameProfile profile) { super(world, profile); }
    @Override public void tick() { }
    @Override public boolean isPartVisible(PlayerModelPart part) { return true; }
}
