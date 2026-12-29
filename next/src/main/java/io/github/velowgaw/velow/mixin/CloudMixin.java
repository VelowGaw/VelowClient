package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.Options;
import net.minecraft.client.CloudStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Options.class)
abstract class CloudMixin {
    @Inject(method = "getCloudStatus",at = @At("HEAD"),cancellable = true)
    private void velow$clouds(CallbackInfoReturnable<CloudStatus> cir) {
        if (VelowClient.SETTINGS.enabled(Settings.Option.CLOUDS)) cir.setReturnValue(CloudStatus.OFF);
    }
}
