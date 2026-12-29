package io.github.velowgaw.velow.mixin;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.entity.AbstractSignBlockEntityRenderer;
import net.minecraft.client.render.block.entity.state.SignBlockEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(AbstractSignBlockEntityRenderer.class)
abstract class SignMixin {
    @Inject(method="renderText",at=@At("HEAD"),cancellable=true)
    private void velow$text(SignBlockEntityRenderState state,MatrixStack matrices,OrderedRenderCommandQueue queue,boolean front,CallbackInfo ci){
        var camera=MinecraftClient.getInstance().gameRenderer.getCamera();var eye=camera.getCameraPos();
        var text=front?state.frontText:state.backText;
        if(text!=null && !text.isGlowing() && camera.isReady() && VelowClient.BUDGET.skipSign(state.pos.getSquaredDistanceFromCenter(eye.x,eye.y,eye.z))){VelowClient.BUDGET.skippedDraw();ci.cancel();}
    }
}
