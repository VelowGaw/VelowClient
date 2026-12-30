package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Feature;
import io.github.velowgaw.velow.modules.VisualTime;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientWorld.Properties.class)
abstract class TimeMixin {
    @ModifyReturnValue(method="getTimeOfDay",at=@At("RETURN"))
    private long velow$daylight(long original) {
        return ClientTools.OPTIONS.enabled(Feature.DAYLIGHT)?VisualTime.noon(original):original;
    }
}
