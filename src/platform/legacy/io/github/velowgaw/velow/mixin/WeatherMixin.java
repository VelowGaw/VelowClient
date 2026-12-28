package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(WorldRenderer.class)
abstract class WeatherMixin {
    // Old WorldRenderer builds and draws the entire weather grid in one method.
    @ModifyConstant(method = "renderWeather", constant = {@Constant(intValue = 5), @Constant(intValue = 10)},
            require = 2, allow = 2)
    private int velow$radius(int radius) { return VelowClient.BUDGET.weather(radius); }
}
