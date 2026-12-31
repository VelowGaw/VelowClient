package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.VelowClient;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.ui.VelowScreen;
import io.github.velowgaw.velow.ui.HubScreen;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
abstract class KeyboardMixin {
    // Consume the press before Minecraft queues it for gameplay or forwards it to a new screen.
    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void velow$toggle(long window, int key, int scan, int action, int mods, CallbackInfo ci) {
        var client = MinecraftClient.getInstance();
        if (window != client.getWindow().getHandle()) return;
        ClientTools.zoomKey(key,scan,action);
        if (action == GLFW.GLFW_RELEASE || !VelowClient.isMenuKey(key, scan) || client.getOverlay() != null) return;
        var screen = client.currentScreen;
        if (!(screen instanceof VelowScreen || screen instanceof HubScreen || screen instanceof io.github.velowgaw.velow.ui.HomeScreen || screen instanceof TitleScreen || screen instanceof GameMenuScreen
                || (screen == null && client.world != null && client.player != null))) return;
        ci.cancel();
        if (action != GLFW.GLFW_PRESS) return; // Holding the key must not reopen or close the panel.
        if (screen instanceof VelowScreen panel) panel.toggle();
        else if(screen instanceof HubScreen hub)hub.dismiss();
        else client.setScreen(new VelowScreen(screen));
    }
}
