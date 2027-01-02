package io.github.velowgaw.velow.mixin;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Feature;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChatComponent.class)
abstract class ChatTimeMixin {
    @ModifyVariable(method="addMessage",at=@At("HEAD"),argsOnly=true)
    private Component velow$time(Component original) {
        return ClientTools.OPTIONS.enabled(Feature.CHAT_TIMESTAMPS)
                ? Component.empty().append(Component.literal("["+java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))+"] ").withStyle(s->s.withColor(0x9096a6))).append(original) : original;
    }
}
