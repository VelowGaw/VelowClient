package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Badges;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(GameOptions.class)
abstract class BadgeOptionsMixin {
    @ModifyArg(method = "sendClientSettings", index = 4, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/packet/c2s/play/ClientSettingsC2SPacket;<init>(Ljava/lang/String;ILnet/minecraft/client/option/ChatVisibility;ZILnet/minecraft/util/Arm;ZZ)V"))
    private int velow$badge(int parts) { return Badges.modelParts(parts); }
}
