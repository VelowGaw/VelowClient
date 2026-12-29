package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Badges;
import io.github.velowgaw.velow.Settings;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerTabOverlay.class)
abstract class TabBadgeMixin {
    @Inject(method = "getNameForDisplay",at = @At("RETURN"),cancellable = true)
    private void velow$tab(PlayerInfo player,CallbackInfoReturnable<Component> cir) {
        cir.setReturnValue(Badges.decorate(cir.getReturnValue(),player.getProfile().id(),Settings.Option.TAB_SIDE));
    }
}
