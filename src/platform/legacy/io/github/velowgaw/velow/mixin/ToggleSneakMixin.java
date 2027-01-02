package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.ClientTools;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
abstract class ToggleSneakMixin {
    @Inject(method="tick",at=@At("RETURN"))
    private void velow$sneak(CallbackInfo ci) {
        Input input=(Input)(Object)this;
        input.sneaking=ClientTools.sneak(input.sneaking);
    }
}
