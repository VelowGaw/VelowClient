package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
abstract class ParticleManagerMixin {
    @Inject(method = "createParticle",at = @At("HEAD"),cancellable = true)
    private void velow$particle(ParticleOptions options,double x,double y,double z,double vx,double vy,double vz,CallbackInfoReturnable<Particle> cir) {
        var camera = Minecraft.getInstance().gameRenderer.mainCamera();
        if (!camera.isInitialized()) return;
        var type = options.getType();
        var pos = camera.position();
        double distance = pos.distanceToSqr(x,y,z);
        if (type == ParticleTypes.EXPLOSION) {
            if (VelowClient.BUDGET.skipBurst(distance)) cir.setReturnValue(null);
            return;
        }
        if (!VelowClient.SETTINGS.enabled(Settings.Option.PARTICLES) && !VelowClient.SETTINGS.enabled(Settings.Option.BEHIND)) return;
        if (!velow$ambient(type)) return;
        var view = camera.forwardVector();
        double forward = (x - pos.x) * view.x() + (y - pos.y) * view.y() + (z - pos.z) * view.z();
        if (VelowClient.BUDGET.skipAmbient(distance,forward)) cir.setReturnValue(null);
    }
    @Unique private static boolean velow$ambient(ParticleType<?> type) {
        return type == ParticleTypes.RAIN || type == ParticleTypes.SNOWFLAKE || type == ParticleTypes.ASH
                || type == ParticleTypes.WHITE_ASH || type == ParticleTypes.CRIMSON_SPORE || type == ParticleTypes.WARPED_SPORE
                || type == ParticleTypes.SPORE_BLOSSOM_AIR || type == ParticleTypes.FALLING_SPORE_BLOSSOM || type == ParticleTypes.MYCELIUM
                || type == ParticleTypes.PORTAL || type == ParticleTypes.ENCHANT || type == ParticleTypes.SMOKE
                || type == ParticleTypes.LARGE_SMOKE || type == ParticleTypes.CAMPFIRE_COSY_SMOKE;
    }
}
