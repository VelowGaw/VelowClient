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
        if(choice==Cape.VANILLA || (Object)this!=MinecraftClient.getInstance().player)return original;
        if(choice!=velow$choice){velow$choice=choice;velow$texture=Identifier.of("velowclient",choice.path);}
        return velow$texture;
    }
}
