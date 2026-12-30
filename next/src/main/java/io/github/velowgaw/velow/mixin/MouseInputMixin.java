package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.ClientTools;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
abstract class MouseInputMixin {
    @Inject(method="onButton",at=@At("HEAD"))
    private void velow$press(long window,MouseButtonInfo input,int action,CallbackInfo ci) {
        if(window!=Minecraft.getInstance().getWindow().handle())return;
        ClientTools.zoomMouse(input.button(),action);
        if(action==InputConstants.PRESS) {
            int button=input.button()==InputConstants.MOUSE_BUTTON_LEFT?0:input.button()==InputConstants.MOUSE_BUTTON_RIGHT?1:-1;
            ClientTools.mousePress(button);
        }
    }
}
