package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Crowd;
import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
abstract class ShadowMixin {
    @Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
    private static void velow$shadow(MatrixStack matrices, VertexConsumerProvider vertices, EntityRenderState state,
                                      float opacity, float tickDelta, WorldView world, float radius, CallbackInfo ci) {
        if (VelowClient.BUDGET.skipShadow(state.squaredDistanceToCamera)
                || (state instanceof PlayerEntityRenderState player && Crowd.reduce(player.id, Settings.Option.CROWD))) ci.cancel();
    }
}
