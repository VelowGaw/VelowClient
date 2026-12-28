package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Badges;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListHud.class)
abstract class TabBadgeMixin {
    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void velow$badge(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        cir.setReturnValue(Badges.label(cir.getReturnValue(), entry.getProfile().getId()));
    }
}
