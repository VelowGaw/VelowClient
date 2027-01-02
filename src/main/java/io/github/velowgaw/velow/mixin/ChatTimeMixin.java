package io.github.velowgaw.velow.mixin;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Feature;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChatHud.class)
abstract class ChatTimeMixin {
    @ModifyVariable(method="addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",at=@At("HEAD"),argsOnly=true)
    private Text velow$time(Text original) {
        return ClientTools.OPTIONS.enabled(Feature.CHAT_TIMESTAMPS)
                ? Text.empty().append(Text.literal("["+java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))+"] ").styled(s->s.withColor(0x9096a6))).append(original) : original;
    }
}
