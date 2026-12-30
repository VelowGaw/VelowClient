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
    // Only the baked-model overload computes the count. The World overload delegates to it.
    @ModifyExpressionValue(method = "renderStack(Lnet/minecraft/client/render/item/ItemRenderer;"
            + "Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;"
            + "ILnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/BakedModel;"
            + "ZLnet/minecraft/util/math/random/Random;)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/ItemEntityRenderer;getRenderedAmount(I)I"))
    private static int velow$copies(int amount, @Local(argsOnly = true) ItemStack stack) {
        // Other renderers also call this static helper. Require the live drop's own stack.
        return amount > 2 && stack.getHolder() instanceof ItemEntity item && item.getStack() == stack
                ? Optimizer.stackCopies(item, amount) : amount;
    }
}
