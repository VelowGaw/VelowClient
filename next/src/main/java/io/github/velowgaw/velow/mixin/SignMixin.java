package io.github.velowgaw.velow.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignRenderer.class)
abstract class SignMixin {
    @Inject(method = "submitSignText",at = @At("HEAD"),cancellable = true)
    private void velow$text(SignRenderState state,PoseStack poses,SubmitNodeCollector collector,SignText text,CallbackInfo ci) {
        var camera = Minecraft.getInstance().gameRenderer.mainCamera();
        if (!text.hasGlowingText() && camera.isInitialized() && VelowClient.BUDGET.skipSign(Vec3.atCenterOf(state.blockPos).distanceToSqr(camera.position()))) {
            VelowClient.BUDGET.skippedDraw(); ci.cancel();
        }
    }
}
