package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Feature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class CrosshairMixin {
    @Inject(method="extractCrosshair",at=@At("HEAD"),cancellable=true)
    private void velow$replace(CallbackInfo ci) {
        var c=Minecraft.getInstance();
        if(c.player!=null && ClientTools.OPTIONS.enabled(Feature.CROSSHAIR) && c.options.getCameraType()==CameraType.FIRST_PERSON && !c.player.isSpectator()) ci.cancel();
    }
}
