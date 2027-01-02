package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Feature;
import io.github.velowgaw.velow.modules.VisualTime;
import net.minecraft.world.level.Level;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Level.class)
abstract class TimeMixin {
    @ModifyReturnValue(method={"getDefaultClockTime","getOverworldClockTime"},at=@At("RETURN"))
    private long velow$daylight(long original) {
        return (Object)this instanceof ClientLevel && ClientTools.OPTIONS.enabled(Feature.DAYLIGHT)?VisualTime.noon(original):original;
    }
}
