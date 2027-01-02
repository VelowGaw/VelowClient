package io.github.velowgaw.velow.trace.mixin;

import io.github.velowgaw.velow.trace.StackBudgetTrace;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
abstract class FrameTraceMixin {
    @Inject(method="extract",at=@At("HEAD"))
    private void traceHead(CallbackInfo ci){StackBudgetTrace.levelBegin();}
    @Inject(method="extract",at=@At("RETURN"))
    private void traceReturn(CallbackInfo ci){StackBudgetTrace.levelEnd();}
    @WrapMethod(method="isEntityVisible")
    private boolean traceVisible(Entity entity,Frustum frustum,double x,double y,double z,float distance,long tick,Operation<Boolean> original){
        boolean accepted=original.call(entity,frustum,x,y,z,distance,tick);
        StackBudgetTrace.visibility(entity,accepted);return accepted;
    }
}
