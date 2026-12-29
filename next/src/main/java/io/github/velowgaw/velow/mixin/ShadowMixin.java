package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Crowd;
import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
abstract class ShadowMixin {
    @Inject(method = "extractShadow",at = @At("HEAD"),cancellable = true)
    private void velow$shadow(EntityRenderState state,Minecraft game,Level level,CallbackInfo ci) {
        if (VelowClient.BUDGET.skipShadow(state.distanceToCameraSq)
                || state instanceof AvatarRenderState p && Crowd.reduce(p.id,Settings.Option.CROWD)) {
            state.shadowPieces.clear(); ci.cancel();
        }
    }
}
