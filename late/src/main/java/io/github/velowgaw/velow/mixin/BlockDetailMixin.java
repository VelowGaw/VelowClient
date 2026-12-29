package io.github.velowgaw.velow.mixin;
import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.entity.BlockEntityRenderManager;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(BlockEntityRenderManager.class)
abstract class BlockDetailMixin {
    @Inject(method="getRenderState",at=@At("HEAD"),cancellable=true)
    private void velow$detail(BlockEntity block,float delta,net.minecraft.client.render.command.ModelCommandRenderer.CrumblingOverlayCommand crumbling,CallbackInfoReturnable<BlockEntityRenderState> cir){
        var type=block.getType();
        boolean skip=type==BlockEntityType.MOB_SPAWNER && VelowClient.SETTINGS.enabled(Settings.Option.SPAWNERS);
        if(!skip && VelowClient.SETTINGS.enabled(Settings.Option.BLOCKS) && (type==BlockEntityType.CAMPFIRE || type==BlockEntityType.LECTERN || type==BlockEntityType.ENCHANTING_TABLE)){
            var camera=MinecraftClient.getInstance().gameRenderer.getCamera();var eye=camera.getCameraPos();
            skip=camera.isReady() && VelowClient.BUDGET.skipBlockDetail(block.getPos().getSquaredDistanceFromCenter(eye.x,eye.y,eye.z));
        }
        if(skip){VelowClient.BUDGET.skippedDraw();cir.setReturnValue(null);}
    }
}
