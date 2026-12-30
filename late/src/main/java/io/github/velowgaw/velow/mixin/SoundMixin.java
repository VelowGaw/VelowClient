package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Optimizer;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundSystem.class)
abstract class SoundMixin {
    @Inject(method="play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;",at=@At("HEAD"),cancellable=true)
    private void velow$merge(SoundInstance sound,CallbackInfoReturnable<SoundSystem.PlayResult> cir) {
        if(Optimizer.skipSound(sound)) { VelowClient.BUDGET.skippedSound(); cir.setReturnValue(SoundSystem.PlayResult.NOT_STARTED); }
    }
}
