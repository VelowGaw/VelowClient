package io.github.velowgaw.velow.mixin;

import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only the visual burst after a block breaks. Leave cracks, mining feedback and world updates alone. */
@Mixin(ClientLevel.class)
abstract class DebrisMixin {
    // Let Vanilla reject air and states with no terrain particles before charging the tick budget.
    @Inject(method = "addDestroyBlockEffect", cancellable = true, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getShape(Lnet/minecraft/world/level/BlockGetter;"
                    + "Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private void velow$debris(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (!VelowClient.SETTINGS.enabled(Settings.Option.DEBRIS)) return;
        var client = Minecraft.getInstance();
        if (!client.isSameThread() || client.level != (Object)this) return;
        var camera = client.gameRenderer.mainCamera();
        if (camera.isInitialized() && VelowClient.BUDGET.skipDebris(pos.distToCenterSqr(camera.position()))) ci.cancel();
    }
}
