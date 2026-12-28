package io.github.velowgaw.velow;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class Badges {
    private static final Set<UUID> MEMBERS = new HashSet<>();
    private static final Text MARK = Text.literal("\ue001").styled(s -> s.withFont(Identifier.of("velowclient", "badge"))
            .withColor(0xffffff).withItalic(false).withBold(false).withObfuscated(false));
    private static ClientPlayNetworkHandler connection;
    private static boolean requested, confirmed;
    private static int retry;

    private Badges() { }

    static void init() {
        BadgeClientPackets.init();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> reset(handler));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> reset(null));
    }

    private static void reset(ClientPlayNetworkHandler handler) {
        MEMBERS.clear();
        requested = confirmed = false;
        retry = 0;
        connection = handler;
    }

    public static String status() {
        if (connection == null) return "badges.offline";
        if (requested && confirmed) return "badges.active";
        if (!BadgeClientPackets.supported()) return "badges.unavailable";
        return requested ? "badges.pending" : "badges.available";
    }

    static void tick(MinecraftClient client) {
        if (connection == null || client.getNetworkHandler() != connection || client.player == null) return;
        boolean enabled = VelowClient.SETTINGS.enabled(Settings.Option.BADGES);
        if (enabled == requested) return;
        if (enabled && retry > 0) { retry--; return; }
        if (BadgeClientPackets.send(enabled)) {
            requested = enabled;
            confirmed = false;
            retry = enabled ? 0 : 10;
            MEMBERS.clear();
        } else retry = 20;
    }

    static void receive(ClientPlayNetworkHandler handler, UUID id, boolean active) {
        var player = MinecraftClient.getInstance().player;
        if (handler == null || handler != connection || player == null) return;
        if (id.equals(player.getUuid())) confirmed = active && requested;
        if (!requested) return;
        if (active && MEMBERS.size() < 4096) MEMBERS.add(id);
        else if (!active) MEMBERS.remove(id);
    }

    public static Text label(Text original, UUID id) {
        return decorate(original, id, Settings.Option.NAMETAG_SIDE);
    }

    public static Text tab(Text original, UUID id) {
        return decorate(original, id, Settings.Option.TAB_SIDE);
    }

    private static Text decorate(Text original, UUID id, Settings.Option position) {
        if (original == null || !confirmed || !requested || !VelowClient.SETTINGS.enabled(Settings.Option.BADGES)
                || !MEMBERS.contains(id)) return original;
        // Local layout only. Keep team prefixes, colors and the original text tree intact.
        if (VelowClient.SETTINGS.get(position) == 1) return Text.empty().append(MARK).append(" ").append(original);
        return Text.empty().append(original).append(" ").append(MARK);
    }
}
