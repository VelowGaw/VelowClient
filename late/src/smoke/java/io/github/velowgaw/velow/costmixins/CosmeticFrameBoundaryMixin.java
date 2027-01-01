package io.github.velowgaw.velow.costmixins;
import io.github.velowgaw.velow.CosmeticFrameCost;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MinecraftClient.class)
abstract class CosmeticFrameBoundaryMixin {
    @Dynamic("Production remapped MinecraftClient.render")
    @Inject(method={"render","method_1523"},remap=false,at=@At("HEAD")) private void velowTest$begin(CallbackInfo ci){CosmeticFrameCost.frameHead();}
    @Dynamic("Production remapped MinecraftClient.render")
    @Inject(method={"render","method_1523"},remap=false,at=@At("RETURN")) private void velowTest$end(CallbackInfo ci){CosmeticFrameCost.frameReturn();}
}
