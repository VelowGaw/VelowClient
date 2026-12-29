package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Optimizer;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelExtractor.class)
abstract class FrameMixin {
    @Inject(method = "extract",at = @At("HEAD"))
    private void velow$begin(CallbackInfo ci) {
        Optimizer.beginFrame();
        var game = net.minecraft.client.Minecraft.getInstance();
        if (game.gui.screen() == null && game.isWindowActive() && !game.isPaused() && game.gui.overlay() == null)
            VelowClient.BUDGET.frame(System.nanoTime());
        else VelowClient.BUDGET.interrupt();
    }
    @Inject(method = "isEntityVisible",at = @At("RETURN"),cancellable = true)
    private void velow$visible(Entity entity,Frustum frustum,double x,double y,double z,float distance,long tick,CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && Optimizer.skip(entity,x,y,z)) { VelowClient.BUDGET.skippedDraw(); cir.setReturnValue(false); }
    }
}
