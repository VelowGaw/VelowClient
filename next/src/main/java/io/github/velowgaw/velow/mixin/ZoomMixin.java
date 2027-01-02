package io.github.velowgaw.velow.mixin;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.velowgaw.velow.ClientTools;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
abstract class ZoomMixin {
    @ModifyReturnValue(method="calculateFov",at=@At("RETURN"))
    private float velow$zoom(float original) {return (float)ClientTools.zoomFov(original);}
}
