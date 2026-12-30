package io.github.velowgaw.velow.mixin;

import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.entity.data.TrackedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Since 1.21.9 the skin-layer data belongs to PlayerLikeEntity, not PlayerEntity. */
@Mixin(PlayerLikeEntity.class)
public interface PlayerPartsAccess {
    @Accessor("PLAYER_MODE_CUSTOMIZATION_ID")
    static TrackedData<Byte> velow$modelParts() { throw new AssertionError(); }
}
