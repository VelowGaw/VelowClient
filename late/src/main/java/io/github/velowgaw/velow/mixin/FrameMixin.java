package io.github.velowgaw.velow.mixin;
import io.github.velowgaw.velow.Optimizer;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(WorldRenderer.class)
abstract class FrameMixin {
    @Inject(method="render",at=@At("HEAD"))
    private void velow$frame(CallbackInfo ci){
        Optimizer.beginFrame();var c=MinecraftClient.getInstance();
        if(c.currentScreen==null && c.isWindowFocused() && !c.isPaused() && c.getOverlay()==null)VelowClient.BUDGET.frame(System.nanoTime());
        else VelowClient.BUDGET.interrupt();
    }
}
