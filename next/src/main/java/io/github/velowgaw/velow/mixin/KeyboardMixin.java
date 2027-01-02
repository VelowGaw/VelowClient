package io.github.velowgaw.velow.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.velowgaw.velow.VelowClient;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.ui.VelowScreen;
import io.github.velowgaw.velow.ui.HubScreen;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
abstract class KeyboardMixin {
    @Inject(method = "keyPress",at = @At("HEAD"),cancellable = true)
    private void velow$menu(long window,int action,KeyEvent key,CallbackInfo ci) {
        var client = Minecraft.getInstance();
        if (window != client.getWindow().handle()) return;
        ClientTools.zoomKey(key,action);
        if (action == InputConstants.RELEASE || !VelowClient.menuKey(key)) return;
        var screen = client.gui.screen();
        if (client.gui.overlay() != null || !(screen == null || screen instanceof TitleScreen || screen instanceof io.github.velowgaw.velow.ui.HomeScreen || screen instanceof PauseScreen || screen instanceof VelowScreen || screen instanceof HubScreen)) return;
        ci.cancel();
        if (action != InputConstants.PRESS) return;
        if (screen instanceof VelowScreen panel) panel.toggle();
        else if(screen instanceof HubScreen hub)hub.dismiss();
        else client.gui.setScreen(new VelowScreen(screen));
    }
}
