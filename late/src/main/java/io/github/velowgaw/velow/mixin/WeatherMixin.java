package io.github.velowgaw.velow.mixin;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.render.WeatherRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
@Mixin(WeatherRendering.class)
abstract class WeatherMixin {
    @ModifyConstant(method="buildPrecipitationPieces",constant=@Constant(intValue=10))
    private int velow$rain(int radius){return VelowClient.BUDGET.weather(radius);}
}
