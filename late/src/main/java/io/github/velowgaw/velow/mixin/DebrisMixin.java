package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientWorld.class)
abstract class DebrisMixin {
    @Inject(method="addBlockBreakParticles",at=@At("HEAD"),cancellable=true)
    private void velow$debris(BlockPos pos,BlockState state,CallbackInfo ci) {
        if(!VelowClient.SETTINGS.enabled(Settings.Option.DEBRIS))return;
        var camera=MinecraftClient.getInstance().gameRenderer.getCamera();
        var eye=camera.getCameraPos();
        if(camera.isReady() && VelowClient.BUDGET.skipDebris(pos.getSquaredDistanceFromCenter(eye.x,eye.y,eye.z)))ci.cancel();
    }
}
