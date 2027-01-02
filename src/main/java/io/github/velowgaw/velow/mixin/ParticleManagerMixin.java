package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.render.Camera;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
abstract class ParticleManagerMixin {
    @Inject(method = "addBlockBreakParticles", at = @At("HEAD"), cancellable = true)
    private void velow$debris(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (!VelowClient.SETTINGS.enabled(Settings.Option.DEBRIS)) return;
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        var eye = camera.getPos();
        if (camera.isReady() && VelowClient.BUDGET.skipDebris(pos.getSquaredDistanceFromCenter(eye.x, eye.y, eye.z))) ci.cancel();
    }

    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true)
    private void velow$filter(ParticleEffect effect, double x, double y, double z, double vx, double vy, double vz,
                              CallbackInfoReturnable<Particle> cir) {
        ParticleType<?> type = effect.getType();
        // Preserve the explosion emitter, its first flashes, and all close combat feedback.
        if (type == ParticleTypes.EXPLOSION && VelowClient.SETTINGS.enabled(Settings.Option.BURSTS)) {
            Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
            if (camera.isReady() && VelowClient.BUDGET.skipBurst(camera.getPos().squaredDistanceTo(x, y, z))) cir.setReturnValue(null);
            return;
        }
        if (!VelowClient.SETTINGS.enabled(Settings.Option.PARTICLES) && !VelowClient.SETTINGS.enabled(Settings.Option.BEHIND)) return;
        if (type.shouldAlwaysSpawn() || !velow$ambient(type)) return;
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        if (!camera.isReady()) return;
        var pos = camera.getPos();
        double distance = pos.squaredDistanceTo(x, y, z);
        double forward = 0;
        if (VelowClient.BUDGET.needsAmbientForward(distance)) {
            var view = camera.getHorizontalPlane();
            forward = (x - pos.x) * view.x() + (y - pos.y) * view.y() + (z - pos.z) * view.z();
        }
        if (VelowClient.BUDGET.skipAmbient(type, distance, forward, x, y, z, vx, vy, vz)) {
            cir.setReturnValue(null);
        }
    }

    // Allow-list only. Leave other mods, combat feedback, potion effects and task cues alone.
    @Unique private static boolean velow$ambient(ParticleType<?> type) {
        return type == ParticleTypes.RAIN || type == ParticleTypes.SNOWFLAKE || type == ParticleTypes.ASH
                || type == ParticleTypes.WHITE_ASH || type == ParticleTypes.CRIMSON_SPORE
                || type == ParticleTypes.WARPED_SPORE || type == ParticleTypes.SPORE_BLOSSOM_AIR
                || type == ParticleTypes.FALLING_SPORE_BLOSSOM || type == ParticleTypes.MYCELIUM
                || type == ParticleTypes.PORTAL || type == ParticleTypes.ENCHANT || type == ParticleTypes.SMOKE
                || type == ParticleTypes.LARGE_SMOKE || type == ParticleTypes.CAMPFIRE_COSY_SMOKE;
    }
}
