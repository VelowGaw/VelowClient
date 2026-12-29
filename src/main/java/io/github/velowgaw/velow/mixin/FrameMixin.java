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
    @Unique private int velow$remaining;
    @Unique private int velow$overflow, velow$priority;
    @Unique private long velow$firstSubmission;

    @Inject(method = "render", at = @At("HEAD"))
    private void velow$beginFrame(CallbackInfo ci) {
        Optimizer.beginFrame();
        var client = MinecraftClient.getInstance();
        if (client.currentScreen == null && client.isWindowFocused() && !client.isPaused() && client.getOverlay() == null)
            VelowClient.BUDGET.frame(System.nanoTime());
        else VelowClient.BUDGET.interrupt();
        // Rotate one extra slot when the same nearby sections keep becoming dirty.
        velow$priority = velow$priority < velow$overflow ? velow$priority + 1 : 0;
        velow$overflow = 0;
        velow$firstSubmission = 0;
        velow$remaining = VelowClient.BUDGET.workTier() == 2 ? 2 : 3;
    }

    @WrapOperation(method = "updateChunks", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/chunk/ChunkBuilder$BuiltChunk;needsRebuild()Z"))
    private boolean velow$limitSubmissions(ChunkBuilder.BuiltChunk section, Operation<Boolean> vanilla) {
        if (!vanilla.call(section)) return false;
        if (!VelowClient.SETTINGS.enabled(Settings.Option.CHUNKS) || section.needsImportantRebuild()) return true;
        var pos = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
        if (section.getBoundingBox().contains(pos)) return true;
        if (velow$remaining > 0) {
            if (!section.shouldBuild()) return true; // Missing neighbors cannot consume a slot.
            long now = System.nanoTime();
            if (velow$firstSubmission == 0) velow$firstSubmission = now;
            if (now - velow$firstSubmission < 900_000L) {
                velow$remaining--;
                return true;
            }
            velow$remaining = 0;
        }
        if (++velow$overflow == velow$priority) return true;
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
        if (ChunkWork.pump(((UploadAccess) builder).velow$uploads(), VelowClient.BUDGET.workTier(), System::nanoTime)) {
            VelowClient.BUDGET.paced();
        }
    }

    @WrapOperation(method = "updateChunks", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/chunk/ChunkBuilder;rebuild(Lnet/minecraft/client/render/chunk/ChunkBuilder$BuiltChunk;Lnet/minecraft/client/render/chunk/ChunkRendererRegionBuilder;)V"))
    private void velow$rebuild(ChunkBuilder builder, ChunkBuilder.BuiltChunk section,
                               ChunkRendererRegionBuilder region, Operation<Void> vanilla) {
        // Never delay a player edit or the section containing the camera.
        if (VelowClient.SETTINGS.enabled(Settings.Option.CHUNKS)
                && !section.needsImportantRebuild() && !section.getBoundingBox().contains(
                MinecraftClient.getInstance().gameRenderer.getCamera().getPos())) {
            section.scheduleRebuild(builder, region);
            VelowClient.BUDGET.paced();
        } else vanilla.call(builder, section, region);
    }
}
