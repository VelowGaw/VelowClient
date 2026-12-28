package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.velowgaw.velow.Crowd;
import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(LivingEntityRenderer.class)
abstract class GearMixin {
    @ModifyExpressionValue(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/entity/LivingEntityRenderer;features:Ljava/util/List;"))
    private List<?> velow$gear(List<?> layers, LivingEntity entity) {
        if (!Crowd.reduce(entity, Settings.Option.GEAR)) return layers;
        VelowClient.BUDGET.skippedDraw();
        return List.of();
    }
}
