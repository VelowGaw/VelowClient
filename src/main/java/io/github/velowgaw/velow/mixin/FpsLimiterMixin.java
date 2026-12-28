package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.option.InactivityFpsLimiter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InactivityFpsLimiter.class)
abstract class FpsLimiterMixin {
    @Shadow @Final private MinecraftClient client;

    @Inject(method = "update", at = @At("RETURN"), cancellable = true)
    private void velow$cap(CallbackInfoReturnable<Integer> cir) {
        // Never throttle inventory, chat or other gameplay screens as a main menu.
        boolean menu = client.world == null || client.isPaused() || client.currentScreen instanceof GameMenuScreen;
        int original = cir.getReturnValueI();
        int limit = VelowClient.BUDGET.cap(original, client.isWindowFocused(), menu);
        if (limit < original) cir.setReturnValue(limit);
    }
}
