package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Badges;
import io.github.velowgaw.velow.Settings;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
abstract class PlayerLabelMixin {
    @Inject(method = "getNameTag",at = @At("RETURN"),cancellable = true)
    private void velow$name(Entity entity,CallbackInfoReturnable<Component> cir) {
        if (entity instanceof Player) cir.setReturnValue(Badges.decorate(cir.getReturnValue(),entity.getUUID(),Settings.Option.NAMETAG_SIDE));
    }
}
