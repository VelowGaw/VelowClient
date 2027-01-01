package io.github.velowgaw.velow.costmixins;
import io.github.velowgaw.velow.CosmeticFrameCost;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Minecraft.class)
abstract class CosmeticFrameBoundaryMixin {
    @Inject(method="runTick",at=@At("HEAD")) private void velowTest$begin(CallbackInfo ci){CosmeticFrameCost.frameHead();}
    @Inject(method="runTick",at=@At("RETURN")) private void velowTest$end(CallbackInfo ci){CosmeticFrameCost.frameReturn();}
}
