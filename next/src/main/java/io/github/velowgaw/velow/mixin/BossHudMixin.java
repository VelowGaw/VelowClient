package io.github.velowgaw.velow.mixin;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Feature;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossHealthOverlay.class)
abstract class BossHudMixin {
    @Inject(method="extractRenderState",at=@At("HEAD"),cancellable=true)
    private void velow$hide(CallbackInfo ci) {if(ClientTools.OPTIONS.enabled(Feature.NO_BOSS_BAR))ci.cancel();}
}
