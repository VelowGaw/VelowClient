package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Crowd;
import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
abstract class PlayerDetailMixin {
    @Inject(method = "setModelPose", at = @At("TAIL"))
    private void velow$detail(AbstractClientPlayerEntity player, CallbackInfo ci) {
        if (!Crowd.reduce(player, Settings.Option.CROWD)) return;
        // Vanilla initializes visibility again for each player, including the first-person arms.
        var model = ((PlayerEntityRenderer) (Object) this).getModel();
        model.jacket.visible = model.leftSleeve.visible = model.rightSleeve.visible = false;
        model.leftPants.visible = model.rightPants.visible = false;
        VelowClient.BUDGET.simplified();
    }
}
