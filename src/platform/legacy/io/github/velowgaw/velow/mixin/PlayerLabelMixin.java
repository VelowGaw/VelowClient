package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.velowgaw.velow.Badges;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
abstract class PlayerLabelMixin {
    @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getDisplayName()Lnet/minecraft/text/Text;"))
    private Text velow$label(Text original, Entity entity) {
        return entity instanceof PlayerEntity ? Badges.label(original, entity.getUuid()) : original;
    }
}
