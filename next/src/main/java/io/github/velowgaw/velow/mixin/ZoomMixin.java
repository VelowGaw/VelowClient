package io.github.velowgaw.velow.mixin;
import io.github.velowgaw.velow.ClientTools;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
abstract class ZoomMixin {
    @Inject(method="calculateFov",at=@At("RETURN"),cancellable=true)
    private void velow$zoom(CallbackInfoReturnable<Float> cir) {if(ClientTools.zooming())cir.setReturnValue(cir.getReturnValueF()/3f);}
}
