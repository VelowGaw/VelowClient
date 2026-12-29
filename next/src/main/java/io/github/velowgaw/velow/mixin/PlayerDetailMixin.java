package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Crowd;
import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AvatarRenderer.class)
abstract class PlayerDetailMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",at = @At("TAIL"))
    private void velow$detail(Avatar entity,AvatarRenderState state,float delta,CallbackInfo ci) {
        state.arrowCount = VelowClient.BUDGET.hitMarks(state.arrowCount);
        state.stingerCount = VelowClient.BUDGET.hitMarks(state.stingerCount);
        if (!Crowd.reduce(entity,Settings.Option.CROWD)) return;
        state.showJacket = state.showLeftSleeve = state.showRightSleeve = state.showLeftPants = state.showRightPants = state.showCape = false;
        VelowClient.BUDGET.simplified();
    }
    @Inject(method = "shouldRenderLayers(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)Z",at = @At("HEAD"),cancellable = true)
    private void velow$gear(AvatarRenderState state,CallbackInfoReturnable<Boolean> cir) {
        if (Crowd.reduce(state.id,Settings.Option.GEAR)) { VelowClient.BUDGET.skippedDraw(); cir.setReturnValue(false); }
    }
}
