package io.github.velowgaw.velow.mixin;

import net.minecraft.client.render.chunk.ChunkBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Queue;

@Mixin(ChunkBuilder.class)
public interface UploadAccess {
    @Accessor("uploadQueue") Queue<Runnable> velow$uploads();
}
