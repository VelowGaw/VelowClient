package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.VelowClient;
import net.minecraft.block.entity.SignText;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.AbstractSignBlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignBlockEntityRenderer.class)
abstract class SignMixin {
    @Inject(method = "renderText", at = @At("HEAD"), cancellable = true)
    private void velow$text(BlockPos pos, SignText text, MatrixStack matrices, VertexConsumerProvider vertices,
                            int light, int height, int width, boolean front, CallbackInfo ci) {
        var camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        var eye = camera.getPos();
        if (!text.isGlowing() && camera.isReady() && VelowClient.BUDGET.skipSign(pos.getSquaredDistanceFromCenter(eye.x, eye.y, eye.z))) {
            VelowClient.BUDGET.skippedDraw();
            ci.cancel();
        }
    }
}
