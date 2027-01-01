package io.github.velowgaw.velow.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Cape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractClientPlayer.class)
abstract class CapeMixin {
    @Unique private Cape velow$choice;
    @Unique private PlayerSkin velow$source,velow$appearance;

    @ModifyReturnValue(method="getSkin",at=@At("RETURN"))
    private PlayerSkin velow$cape(PlayerSkin original){
        Cape choice=ClientTools.OPTIONS.cape();
        var player=Minecraft.getInstance().player;
        if(choice==Cape.VANILLA || (Object)this!=player)return original;
        // Vanilla can use the cape as an elytra fallback even when its explicit elytra texture is null.
        // Keep the original skin descriptor while elytra is equipped, restoring its exact appearance.
        if(player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(net.minecraft.world.item.Items.ELYTRA))return original;
        if(choice!=velow$choice || original!=velow$source){
            var texture=Identifier.fromNamespaceAndPath("velowclient",choice.path);
            velow$appearance=new PlayerSkin(original.body(),new ClientAsset.ResourceTexture(texture,texture),original.elytra(),original.model(),original.secure());
            velow$choice=choice;velow$source=original;
        }
        return velow$appearance;
    }
}
