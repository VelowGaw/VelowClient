package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.velowgaw.velow.Optimizer;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderDispatcher.class)
abstract class EntityRendererMixin {
    // Only entities that survived vanilla's frustum check can represent a stack.
    // A primitive return modifier avoids allocating a callback per entity per frame.
    @ModifyReturnValue(method = "shouldRender", at = @At("RETURN"))
    private boolean velow$optimize(boolean visible, Entity entity, Frustum frustum, double x, double y, double z) {
        if (!visible || !Optimizer.skip(entity, x, y, z)) return visible;
        VelowClient.BUDGET.skippedDraw();
        return false;
    }
}
