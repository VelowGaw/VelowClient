package io.github.velowgaw.velow.mixin;
import io.github.velowgaw.velow.VelowClient;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.ui.*;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Keyboard.class)
abstract class KeyboardMixin {
    @Inject(method="onKey",at=@At("HEAD"),cancellable=true)
    private void velow$menu(long window,int action,KeyInput input,CallbackInfo ci){
        var c=MinecraftClient.getInstance();
        if(window!=c.getWindow().getHandle())return;
        ClientTools.zoomKey(input,action);
        if(action==0 || !VelowClient.isMenuKey(input) || c.getOverlay()!=null)return;
        var s=c.currentScreen;
        if(!(s==null || s instanceof VelowScreen || s instanceof HubScreen || s instanceof HomeScreen || s instanceof TitleScreen || s instanceof GameMenuScreen))return;
        ci.cancel();if(action!=1)return;
        if(s instanceof VelowScreen panel)panel.toggle();else if(s instanceof HubScreen hub)hub.dismiss();else c.setScreen(new VelowScreen(s));
    }
}
