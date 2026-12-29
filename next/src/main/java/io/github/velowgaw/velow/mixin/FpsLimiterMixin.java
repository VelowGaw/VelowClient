package io.github.velowgaw.velow.mixin;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FramerateLimitTracker.class)
abstract class FpsLimiterMixin {
    @Inject(method = "getFramerateLimit",at = @At("RETURN"),cancellable = true)
    private void velow$cap(CallbackInfoReturnable<Integer> cir) {
        var game = Minecraft.getInstance();
        boolean menu = game.level == null || game.isPaused() || game.gui.screen() instanceof PauseScreen;
        cir.setReturnValue(VelowClient.BUDGET.cap(cir.getReturnValueI(),game.isWindowActive(),menu));
    }
}
