package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.ClientTools;
import net.minecraft.client.Mouse;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.MouseInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
abstract class MouseInputMixin {
    @Inject(method="onMouseButton",at=@At("HEAD"))
    private void velow$press(long window,MouseInput input,int action,CallbackInfo ci) {
        if(window!=MinecraftClient.getInstance().getWindow().getHandle())return;
        ClientTools.zoomMouse(input.button(),action);
        if(action==1)ClientTools.mousePress(input.button());
    }
}
