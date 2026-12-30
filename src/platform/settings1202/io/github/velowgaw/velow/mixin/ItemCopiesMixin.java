package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.velowgaw.velow.Optimizer;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemEntityRenderer.class)
abstract class ItemCopiesMixin {
    // 1.21.1 also uses this static helper for non-entity stacks. Require the live drop's own stack.
    @ModifyExpressionValue(method = "renderStack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/ItemEntityRenderer;getRenderedAmount(I)I"))
    private static int velow$copies(int amount, @Local(argsOnly = true) ItemStack stack) {
        return amount > 2 && stack.getHolder() instanceof ItemEntity item && item.getStack() == stack
                ? Optimizer.stackCopies(item, amount) : amount;
    }
}
