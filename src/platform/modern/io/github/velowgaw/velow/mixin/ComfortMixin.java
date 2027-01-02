package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Feature;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class ComfortMixin {
    @ModifyReturnValue(method="getFov",at=@At("RETURN"))
    private float velow$zoom(float original) {
        return (float)ClientTools.zoomFov(original);
    }
    @Inject(method="tiltViewWhenHurt",at=@At("HEAD"),cancellable=true)
    private void velow$steady(CallbackInfo ci) {
        if(ClientTools.OPTIONS.enabled(Feature.NO_HURT_CAM))ci.cancel();
    }
}
