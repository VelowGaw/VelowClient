package io.github.velowgaw.velow.mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.render.WeatherRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(WeatherRendering.class)
abstract class WeatherMixin {
    @ModifyExpressionValue(method="buildPrecipitationPieces",at=@At(value="INVOKE",target="Ljava/lang/Integer;intValue()I"))
    private int velow$rain(int radius){return VelowClient.BUDGET.weather(radius);}
}
