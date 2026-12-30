package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.ClientTools;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class CrosshairMixin {
    @Inject(method="extractCrosshair",at=@At("HEAD"),cancellable=true)
    private void velow$replace(CallbackInfo ci) {
        if(ClientTools.customCrosshair())ci.cancel();
    }
}
