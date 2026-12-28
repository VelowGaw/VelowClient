package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Optimizer;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
abstract class FrameMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void velow$beginFrame(CallbackInfo ci) { Optimizer.beginFrame(); }
}
