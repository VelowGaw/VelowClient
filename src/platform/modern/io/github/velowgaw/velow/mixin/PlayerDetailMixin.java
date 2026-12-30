package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.velowgaw.velow.Crowd;
import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
abstract class PlayerDetailMixin {
    @Inject(method = "updateRenderState(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V", at = @At("TAIL"))
    private void velow$detail(AbstractClientPlayerEntity player, PlayerEntityRenderState state, float delta, CallbackInfo ci) {
        if (!Crowd.reduce(player, Settings.Option.CROWD)) return;
        state.jacketVisible = state.leftSleeveVisible = state.rightSleeveVisible = false;
        state.leftPantsLegVisible = state.rightPantsLegVisible = state.capeVisible = false;
        VelowClient.BUDGET.simplified();
    }

    @ModifyReturnValue(method = "shouldRenderFeatures(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)Z", at = @At("RETURN"))
    private boolean velow$gear(boolean visible, PlayerEntityRenderState state) {
        if (!visible || !Crowd.hideGear(state.id)) return visible;
        VelowClient.BUDGET.skippedDraw();
        return false;
    }
}
