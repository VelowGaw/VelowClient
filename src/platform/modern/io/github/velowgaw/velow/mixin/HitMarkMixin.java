package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.render.entity.feature.StuckObjectsFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(StuckObjectsFeatureRenderer.class)
abstract class HitMarkMixin {
    @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/feature/StuckObjectsFeatureRenderer;getObjectCount(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)I"))
    private int velow$marks(int count) { return VelowClient.BUDGET.hitMarks(count); }
}
