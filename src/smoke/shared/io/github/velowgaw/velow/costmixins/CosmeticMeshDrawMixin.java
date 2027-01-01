package io.github.velowgaw.velow.costmixins;
import io.github.velowgaw.velow.CosmeticFrameCost;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Test mod instruments the real override, including late/native deferred execution. */
@Mixin(targets="io.github.velowgaw.velow.cosmetics.CosmeticMeshPart$MeshCuboid",remap=false)
abstract class CosmeticMeshDrawMixin {
    @Shadow @Final private float[] mesh;
    @Dynamic("The production Minecraft override is named in dev/native, intermediary on remapped engines")
    @Inject(method={"renderCuboid","method_32089","compile"},at=@At("HEAD"),remap=false,require=1)
    private void velowTest$draw(CallbackInfo ci){CosmeticFrameCost.meshDraw(mesh.length/8);}
}
