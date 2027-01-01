package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Cape;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractClientPlayerEntity.class)
abstract class CapeMixin {
    @Unique private Cape velow$choice;
    @Unique private Identifier velow$texture;

    @ModifyReturnValue(method="getCapeTexture",at=@At("RETURN"))
    private Identifier velow$cape(Identifier original){
        Cape choice=ClientTools.OPTIONS.cape();
        var player=MinecraftClient.getInstance().player;
        if(choice==Cape.VANILLA || (Object)this!=player)return original;
        // Vanilla can use the cape as an elytra fallback even when its explicit elytra texture is null.
        // Keep the original skin descriptor while elytra is equipped, restoring its exact appearance.
        if(player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST).isOf(net.minecraft.item.Items.ELYTRA))return original;
        if(choice!=velow$choice){velow$choice=choice;velow$texture=Identifier.of("velowclient",choice.path);}
        return velow$texture;
    }
}
