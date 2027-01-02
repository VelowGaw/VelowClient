package io.github.velowgaw.velow;

import io.github.velowgaw.velow.mixin.PlayerPartsAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import java.util.UUID;

/** 26.3 direct discovery. The optional relay is being ported separately. */
public final class Badges {
    private static final BadgeSignal SIGNAL = new BadgeSignal();
    private static final Component MARK = Component.literal("\ue001").withStyle(s -> s
            .withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("velowclient","badge")))
            .withColor(0xffffff).withBold(false).withItalic(false).withObfuscated(false));
    private static ClientPacketListener connection;
    private static UUID local;
    private static final DecoratedNames<Component> LABELS = new DecoratedNames<>(4096,Badges::mark);
    private static final DecoratedNames<Component> TABS = new DecoratedNames<>(4096,Badges::mark);

    static void tick(Minecraft client) {
        var handler = client.getConnection();
        if (handler != connection) { SIGNAL.clear(); LABELS.clear(); TABS.clear(); local = null; connection = handler; }
        if (handler == null || client.player == null || client.level == null) return;
        if (!VelowClient.SETTINGS.enabled(Settings.Option.BADGES)) {
            if (local != null) {
                boolean restore = SIGNAL.clear(); local = null;
                if (restore) client.options.broadcastOptions();
            }
            return;
        }
        local = client.player.getUUID();
        for (var other : client.level.players()) {
            if (other == client.player) continue;
            UUID id = other.getUUID();
            SIGNAL.observe(id,handler.getPlayerInfo(id),other.getEntityData().get(PlayerPartsAccess.velow$modelParts()));
        }
        if (SIGNAL.advance(handler::getPlayerInfo)) client.options.broadcastOptions();
    }
    public static int modelParts(int original) {
        return local != null && VelowClient.SETTINGS.enabled(Settings.Option.BADGES) ? SIGNAL.modelParts(original) : original;
    }
    public static String status() {
        if (!VelowClient.SETTINGS.enabled(Settings.Option.BADGES)) return "badges.disabled";
        return connection == null ? "badges.offline" : "badges.nearby";
    }
    public static int detected(){return local!=null && VelowClient.SETTINGS.enabled(Settings.Option.BADGES)?SIGNAL.detected():0;}
    public static Component decorate(Component original,UUID id,Settings.Option side) {
        if (original == null || local == null || !VelowClient.SETTINGS.enabled(Settings.Option.BADGES)) return original;
        if (!local.equals(id) && !SIGNAL.known(id,connection.getPlayerInfo(id))) return original;
        return (side==Settings.Option.TAB_SIDE?TABS:LABELS).get(id,original,VelowClient.SETTINGS.get(side));
    }
    private static Component mark(Component original,int side) {
        return side == 1 ? Component.empty().append(MARK).append(" ").append(original)
                : Component.empty().append(original).append(" ").append(MARK);
    }
}
