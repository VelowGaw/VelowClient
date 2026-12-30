package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Feature;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.option.Perspective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
abstract class CrosshairMixin {
    @Inject(method="renderCrosshair",at=@At("HEAD"),cancellable=true)
    private void velow$replace(CallbackInfo ci) {
        var c=MinecraftClient.getInstance();
        if(c.player!=null && ClientTools.OPTIONS.enabled(Feature.CROSSHAIR) && c.options.getPerspective()==Perspective.FIRST_PERSON && !c.player.isSpectator()) ci.cancel();
    }
}
