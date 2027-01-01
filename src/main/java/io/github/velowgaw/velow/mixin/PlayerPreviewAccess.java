package io.github.velowgaw.velow.mixin;

import java.util.Map;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Uses Minecraft's already registered player renderer, including production cosmetic features. */
@Mixin(EntityRenderDispatcher.class)
public interface PlayerPreviewAccess {
    @Accessor("modelRenderers")
    Map<?,?> velow$playerRenderers();
}
