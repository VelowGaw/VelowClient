package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.velowgaw.velow.Optimizer;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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
    @ModifyReturnValue(method = "isEntityVisible",at = @At("RETURN"))
    private boolean velow$visible(boolean visible,Entity entity,Frustum frustum,double x,double y,double z,float distance,long tick) {
        if (!visible || !Optimizer.skip(entity,x,y,z)) return visible;
        VelowClient.BUDGET.skippedDraw();
        return false;
    }
}
