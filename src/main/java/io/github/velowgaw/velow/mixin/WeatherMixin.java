package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.render.WeatherRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(WeatherRendering.class)
abstract class WeatherMixin {
    // Second int parameter is the radius of the precipitation mesh, in blocks.
    @ModifyVariable(method = "buildPrecipitationPieces", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int velow$weatherRadius(int radius) { return VelowClient.BUDGET.weather(radius); }
}
