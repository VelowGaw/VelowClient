package io.github.velowgaw.velow.mixin;
import io.github.velowgaw.velow.ClientTools;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
abstract class ToggleSneakMixin {
    @Inject(method="tick",at=@At("RETURN"))
    private void velow$sneak(CallbackInfo ci) {
        ClientInput input=(ClientInput)(Object)this;var p=input.keyPresses;
        boolean sneak=ClientTools.sneak(p.shift());
        if(sneak!=p.shift())input.keyPresses=new Input(p.forward(),p.backward(),p.left(),p.right(),p.jump(),sneak,p.sprint());
    }
}
