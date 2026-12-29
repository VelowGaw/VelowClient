package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Badges;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Options.class)
abstract class BadgeOptionsMixin {
    @ModifyArg(method = "buildPlayerInformation",index = 4,at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ClientInformation;<init>(Ljava/lang/String;ILnet/minecraft/world/entity/player/ChatVisiblity;ZILnet/minecraft/world/entity/HumanoidArm;ZZLnet/minecraft/server/level/ParticleStatus;)V"))
    private int velow$marker(int original) { return Badges.modelParts(original); }
}
