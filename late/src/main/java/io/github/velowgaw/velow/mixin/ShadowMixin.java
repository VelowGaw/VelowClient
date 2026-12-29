package io.github.velowgaw.velow.mixin;
import io.github.velowgaw.velow.Crowd;
import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(EntityRenderer.class)
abstract class ShadowMixin {
    @Inject(method="updateShadow(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/entity/state/EntityRenderState;)V",at=@At("HEAD"),cancellable=true)
    private void velow$shadow(Entity entity,EntityRenderState state,CallbackInfo ci){
        var camera=net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera();
        if(VelowClient.BUDGET.skipShadow(entity.squaredDistanceTo(camera.getCameraPos())) || Crowd.reduce(entity,Settings.Option.CROWD)){
            state.shadowPieces.clear();ci.cancel();
        }
    }
}
