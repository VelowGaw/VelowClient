package io.github.velowgaw.velow.trace.mixin;

import io.github.velowgaw.velow.trace.StackBudgetTrace;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemEntityRenderer.class)
abstract class ItemTraceMixin {
    @WrapMethod(method="extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V")
    private void traceItem(ItemEntity item,ItemEntityRenderState state,float delta,Operation<Void> original){
        original.call(item,state,delta);StackBudgetTrace.item(item,state.count);
    }
}
