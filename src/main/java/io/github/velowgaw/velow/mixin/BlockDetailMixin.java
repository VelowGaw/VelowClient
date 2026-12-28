package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
abstract class BlockDetailMixin {
    // Only decorative secondary models. The block itself stays in the terrain mesh.
    @Inject(method = "render(Lnet/minecraft/block/entity/BlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
            at = @At("HEAD"), cancellable = true)
    private void velow$detail(BlockEntity block, float delta, MatrixStack matrices, VertexConsumerProvider vertices,
                              CallbackInfo ci) {
        if (!VelowClient.SETTINGS.enabled(Settings.Option.BLOCKS)) return;
        var type = block.getType();
        if (type != BlockEntityType.CAMPFIRE && type != BlockEntityType.ENCHANTING_TABLE && type != BlockEntityType.LECTERN) return;
        var client = MinecraftClient.getInstance();
        var camera = client.gameRenderer.getCamera();
        if (!camera.isReady() || block.getWorld() != client.world) return;
        var eye = camera.getPos();
        if (VelowClient.BUDGET.skipBlockDetail(block.getPos().getSquaredDistanceFromCenter(eye.x, eye.y, eye.z))) {
            VelowClient.BUDGET.skippedDraw();
            ci.cancel();
        }
    }
}
