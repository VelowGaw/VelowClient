package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WeatherEffectRenderer.class)
abstract class WeatherMixin {
    @ModifyExpressionValue(method = "extractRenderState",at = @At(value = "INVOKE",target = "Ljava/lang/Integer;intValue()I"))
    private int velow$radius(int original) { return VelowClient.BUDGET.weather(original); }
}
