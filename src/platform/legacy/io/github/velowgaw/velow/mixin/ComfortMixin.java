package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Feature;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
abstract class ComfortMixin {
    @Inject(method="getFov",at=@At("RETURN"),cancellable=true)
    private void velow$zoom(CallbackInfoReturnable<Double> cir) {
        if(ClientTools.zooming())cir.setReturnValue(cir.getReturnValueD()/3.0);
    }
    @Inject(method="tiltViewWhenHurt",at=@At("HEAD"),cancellable=true)
    private void velow$steady(CallbackInfo ci) {
        if(ClientTools.OPTIONS.enabled(Feature.NO_HURT_CAM))ci.cancel();
    }
}
