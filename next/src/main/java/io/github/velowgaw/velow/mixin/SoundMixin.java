package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Optimizer;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.resources.sounds.SoundInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundManager.class)
abstract class SoundMixin {
    @Inject(method = "play",at = @At("HEAD"),cancellable = true)
    private void velow$sound(SoundInstance sound,CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        if (Optimizer.skipSound(sound)) { VelowClient.BUDGET.skippedSound(); cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED); }
    }
}
