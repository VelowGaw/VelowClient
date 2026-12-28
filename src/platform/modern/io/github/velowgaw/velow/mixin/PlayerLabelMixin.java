package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Badges;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
abstract class PlayerLabelMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void velow$label(Entity entity, CallbackInfoReturnable<Text> cir) {
        if (entity instanceof PlayerEntity) cir.setReturnValue(Badges.label(cir.getReturnValue(), entity.getUuid()));
    }
}
