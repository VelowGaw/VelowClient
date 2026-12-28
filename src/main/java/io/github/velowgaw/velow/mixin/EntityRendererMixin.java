package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
abstract class EntityRendererMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void velow$dropRange(Entity entity, Frustum frustum, double x, double y, double z,
                                 CallbackInfoReturnable<Boolean> cir) {
        if ((entity instanceof ItemEntity || entity instanceof ExperienceOrbEntity)
                && VelowClient.BUDGET.skipItem(entity.squaredDistanceTo(x, y, z))
                && !entity.hasCustomName() && !MinecraftClient.getInstance().hasOutline(entity)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
    private static void velow$shadowRange(MatrixStack matrices, VertexConsumerProvider vertices, EntityRenderState state,
                                          float opacity, float tickDelta, WorldView world, float radius, CallbackInfo ci) {
        if (VelowClient.BUDGET.skipShadow(state.squaredDistanceToCamera)) ci.cancel();
    }
}
