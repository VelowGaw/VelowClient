package io.github.velowgaw.velow.mixin;

import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerEntity.class)
public interface PlayerPartsAccess {
    @Accessor("PLAYER_MODEL_PARTS")
    static TrackedData<Byte> velow$modelParts() { throw new AssertionError(); }
}
