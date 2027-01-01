package io.github.velowgaw.velow.clipmixins;
import io.github.velowgaw.velow.CosmeticAnimationClipCheck;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MinecraftClient.class)
abstract class CosmeticAnimationFrameMixin {
    @Dynamic("Production remapped MinecraftClient.render")
    @Inject(method={"render","method_1523"},remap=false,at=@At("HEAD"),require=1)
    private void velowClips$begin(CallbackInfo ci) { CosmeticAnimationClipCheck.frameHead(); }
    @Dynamic("Production remapped MinecraftClient.render")
    @Inject(method={"render","method_1523"},remap=false,at=@At("RETURN"),require=1)
    private void velowClips$end(CallbackInfo ci) { CosmeticAnimationClipCheck.frameReturn(); }
}
