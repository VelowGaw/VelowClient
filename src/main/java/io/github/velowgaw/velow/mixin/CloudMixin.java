package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameOptions.class)
abstract class CloudMixin {
    @Inject(method = "getCloudRenderModeValue", at = @At("HEAD"), cancellable = true)
    private void velow$clouds(CallbackInfoReturnable<CloudRenderMode> cir) {
        if (VelowClient.SETTINGS.enabled(Settings.Option.CLOUDS)) cir.setReturnValue(CloudRenderMode.OFF);
    }
}
