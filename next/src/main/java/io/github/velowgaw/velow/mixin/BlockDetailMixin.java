package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderDispatcher.class)
abstract class BlockDetailMixin {
    @Inject(method = "tryExtractRenderState",at = @At("HEAD"),cancellable = true)
    private void velow$detail(BlockEntity block,float delta,ModelFeatureRenderer.CrumblingOverlay overlay,boolean flag,CallbackInfoReturnable<BlockEntityRenderState> cir) {
        var type = block.getType();
        if (type == BlockEntityTypes.MOB_SPAWNER && VelowClient.SETTINGS.enabled(Settings.Option.SPAWNERS)) {
            VelowClient.BUDGET.skippedDraw(); cir.setReturnValue(null); return;
        }
        if (!VelowClient.SETTINGS.enabled(Settings.Option.BLOCKS)) return;
        if (type != BlockEntityTypes.CAMPFIRE && type != BlockEntityTypes.ENCHANTING_TABLE && type != BlockEntityTypes.LECTERN) return;
        var camera = Minecraft.getInstance().gameRenderer.mainCamera();
        if (!camera.isInitialized()) return;
        var pos = block.getBlockPos(); var eye = camera.position();
        double dx=pos.getX()+.5-eye.x,dy=pos.getY()+.5-eye.y,dz=pos.getZ()+.5-eye.z;
        if (VelowClient.BUDGET.skipBlockDetail(dx*dx+dy*dy+dz*dz)) {
            VelowClient.BUDGET.skippedDraw(); cir.setReturnValue(null);
        }
    }
}
