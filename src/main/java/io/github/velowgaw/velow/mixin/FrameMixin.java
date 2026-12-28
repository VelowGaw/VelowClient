package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.velowgaw.velow.ChunkWork;
import io.github.velowgaw.velow.Optimizer;
import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.render.chunk.ChunkRendererRegionBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
abstract class FrameMixin {
    @Unique private int velow$immediate, velow$remaining;

    @Inject(method = "render", at = @At("HEAD"))
    private void velow$beginFrame(CallbackInfo ci) {
        Optimizer.beginFrame();
        velow$immediate = 0;
        velow$remaining = 5 - VelowClient.BUDGET.tier();
    }

    @WrapOperation(method = "updateChunks", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/chunk/ChunkBuilder$BuiltChunk;needsRebuild()Z"))
    private boolean velow$limitSubmissions(ChunkBuilder.BuiltChunk section, Operation<Boolean> vanilla) {
        if (!vanilla.call(section)) return false;
        if (!VelowClient.SETTINGS.enabled(Settings.Option.CHUNKS) || section.needsImportantRebuild()
                || !section.shouldBuild()) return true;
        var pos = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
        if (section.getBoundingBox().contains(pos) || velow$remaining-- > 0) return true;
        // Leave the dirty flag set. Vanilla revisits visible sections in camera order next frame.
        VelowClient.BUDGET.paced();
        return false;
    }

    // Alternate renderers may replace updateChunks. Never touch reload or shutdown drains.
    @WrapOperation(method = "updateChunks", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/chunk/ChunkBuilder;upload()V"))
    private void velow$upload(ChunkBuilder builder, Operation<Void> vanilla) {
        if (!VelowClient.SETTINGS.enabled(Settings.Option.CHUNKS)) {
            vanilla.call(builder);
            return;
        }
        if (ChunkWork.pump(((UploadAccess) builder).velow$uploads(), VelowClient.BUDGET.tier(), System::nanoTime)) {
            VelowClient.BUDGET.paced();
        }
    }

    @WrapOperation(method = "updateChunks", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/chunk/ChunkBuilder;rebuild(Lnet/minecraft/client/render/chunk/ChunkBuilder$BuiltChunk;Lnet/minecraft/client/render/chunk/ChunkRendererRegionBuilder;)V"))
    private void velow$rebuild(ChunkBuilder builder, ChunkBuilder.BuiltChunk section,
                               ChunkRendererRegionBuilder region, Operation<Void> vanilla) {
        // Never delay a player edit or the section containing the camera.
        if (VelowClient.SETTINGS.enabled(Settings.Option.CHUNKS) && velow$immediate++ > 0
                && !section.needsImportantRebuild() && !section.getBoundingBox().contains(
                MinecraftClient.getInstance().gameRenderer.getCamera().getPos())) {
            section.scheduleRebuild(builder, region);
            VelowClient.BUDGET.paced();
        } else vanilla.call(builder, section, region);
    }
}
