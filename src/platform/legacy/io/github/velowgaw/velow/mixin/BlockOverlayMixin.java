package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.ClientTools;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Change only Vanilla's selected-shape color, without argument-array allocation. */
@Mixin(WorldRenderer.class)
abstract class BlockOverlayMixin {
    @ModifyConstant(method="drawBlockOutline",constant=@Constant(floatValue=0f,ordinal=0))
    private float velow$red(float original){return ClientTools.customBlockOutline()?ClientTools.OPTIONS.blockOverlay().red():original;}
    @ModifyConstant(method="drawBlockOutline",constant=@Constant(floatValue=0f,ordinal=1))
    private float velow$green(float original){return ClientTools.customBlockOutline()?ClientTools.OPTIONS.blockOverlay().green():original;}
    @ModifyConstant(method="drawBlockOutline",constant=@Constant(floatValue=0f,ordinal=2))
    private float velow$blue(float original){return ClientTools.customBlockOutline()?ClientTools.OPTIONS.blockOverlay().blue():original;}
    @ModifyConstant(method="drawBlockOutline",constant=@Constant(floatValue=.4f))
    private float velow$alpha(float original){return ClientTools.customBlockOutline()?ClientTools.OPTIONS.blockOverlay().alpha():original;}
}
