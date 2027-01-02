package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.ClientTools;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Keep Vanilla's high-contrast passes, debug colors, geometry and depth state. */
@Mixin(LevelRenderer.class)
abstract class BlockOverlayMixin {
    @ModifyVariable(method="submitHitOutline",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private int velow$outline(int original){return ClientTools.blockOutlineColor(original);}
}
