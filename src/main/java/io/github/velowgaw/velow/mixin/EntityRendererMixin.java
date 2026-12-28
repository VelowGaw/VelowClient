package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Optimizer;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
abstract class EntityRendererMixin {
    // Only entities that survived vanilla's frustum check can represent a stack.
    @Inject(method = "shouldRender", at = @At("RETURN"), cancellable = true)
    private void velow$optimize(Entity entity, Frustum frustum, double x, double y, double z,
                                 CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && Optimizer.skip(entity, x, y, z)) {
            VelowClient.BUDGET.skippedDraw();
            cir.setReturnValue(false);
        }
    }
}
