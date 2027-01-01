package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Cape;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Only replace the local player's cape. Retain the original skin, model, elytra and trust flag. */
@Mixin(AbstractClientPlayerEntity.class)
abstract class CapeMixin {
    @Unique private Cape velow$choice;
    @Unique private SkinTextures velow$source,velow$appearance;

    @ModifyReturnValue(method="getSkinTextures",at=@At("RETURN"))
    private SkinTextures velow$cape(SkinTextures original){
        Cape choice=ClientTools.OPTIONS.cape();
        var player=MinecraftClient.getInstance().player;
        if(choice==Cape.VANILLA || (Object)this!=player)return original;
        // Vanilla can use the cape as an elytra fallback even when its explicit elytra texture is null.
        // Keep the original skin descriptor while elytra is equipped, restoring its exact appearance.
        if(player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST).isOf(net.minecraft.item.Items.ELYTRA))return original;
        if(choice!=velow$choice || original!=velow$source){
            var texture=Identifier.of("velowclient",choice.path);
            velow$appearance=new SkinTextures(original.texture(),original.textureUrl(),texture,original.elytraTexture(),original.model(),original.secure());
            velow$choice=choice;velow$source=original;
        }
        return velow$appearance;
    }
}
