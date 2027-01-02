package io.github.velowgaw.velow.trace.mixin;

import io.github.velowgaw.velow.trace.StackBudgetTrace;

import io.github.velowgaw.velow.RenderBudget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observes production budget methods without replacing arguments, returns or counters. */
@Mixin(value=RenderBudget.class,remap=false)
abstract class BudgetTraceMixin {
    @Inject(method="frame",at=@At("HEAD"),remap=false)
    private void traceFrameHead(long now,CallbackInfo ci){StackBudgetTrace.event("BUDGET.frame.HEAD",(RenderBudget)(Object)this);}
    @Inject(method="frame",at=@At("RETURN"),remap=false)
    private void traceFrameReturn(long now,CallbackInfo ci){StackBudgetTrace.event("BUDGET.frame.RETURN",(RenderBudget)(Object)this);}
    @Inject(method="sample",at=@At("HEAD"),remap=false)
    private void traceSampleHead(int fps,int limit,CallbackInfo ci){StackBudgetTrace.event("BUDGET.sample.HEAD",(RenderBudget)(Object)this);}
    @Inject(method="sample",at=@At("RETURN"),remap=false)
    private void traceSampleReturn(int fps,int limit,CallbackInfo ci){StackBudgetTrace.event("BUDGET.sample.RETURN",(RenderBudget)(Object)this);}
    @Inject(method="interrupt",at=@At("HEAD"),remap=false)
    private void traceInterruptHead(CallbackInfo ci){StackBudgetTrace.event("BUDGET.interrupt.HEAD",(RenderBudget)(Object)this);}
    @Inject(method="interrupt",at=@At("RETURN"),remap=false)
    private void traceInterruptReturn(CallbackInfo ci){StackBudgetTrace.event("BUDGET.interrupt.RETURN",(RenderBudget)(Object)this);}
    @Inject(method="reset",at=@At("HEAD"),remap=false)
    private void traceResetHead(CallbackInfo ci){StackBudgetTrace.event("BUDGET.reset.HEAD",(RenderBudget)(Object)this);}
    @Inject(method="reset",at=@At("RETURN"),remap=false)
    private void traceResetReturn(CallbackInfo ci){StackBudgetTrace.event("BUDGET.reset.RETURN",(RenderBudget)(Object)this);}
}
