package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
abstract class FpsLimiterMixin {
    @Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
    private void velow$cap(CallbackInfoReturnable<Integer> cir) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        boolean menu = client.world == null || client.isPaused() || client.currentScreen instanceof GameMenuScreen;
        int original = cir.getReturnValueI();
        int limit = VelowClient.BUDGET.cap(original, client.isWindowFocused(), menu);
        if (limit < original) cir.setReturnValue(limit);
    }
}
