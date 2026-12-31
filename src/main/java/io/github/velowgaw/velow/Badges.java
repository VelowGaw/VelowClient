package io.github.velowgaw.velow;

import io.github.velowgaw.velow.mixin.PlayerPartsAccess;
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
    private static final BadgeSignal SIGNAL = new BadgeSignal();
    private static final Text MARK = Text.literal("\ue001").styled(s -> s.withFont(Identifier.of("velowclient", "badge"))
            .withColor(0xffffff).withItalic(false).withBold(false).withObfuscated(false));
    private static ClientPlayNetworkHandler connection;
    private static final DecoratedNames<Text> LABELS = new DecoratedNames<>(4096,Badges::mark);
    private static final DecoratedNames<Text> TABS = new DecoratedNames<>(4096,Badges::mark);
    private static UUID local;
    private static boolean requested, confirmed, direct;
    private static int retry, waiting;

    private Badges() { }

    static void init() {
        BadgeClientPackets.init();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> reset(handler));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> reset(null));
    }

    private static void reset(ClientPlayNetworkHandler handler) {
        MEMBERS.clear();
        LABELS.clear(); TABS.clear();
        SIGNAL.clear();
        local = null;
        requested = confirmed = direct = false;
        retry = waiting = 0;
        connection = handler;
    }

    public static String status() {
        if (!VelowClient.SETTINGS.enabled(Settings.Option.BADGES)) return "badges.disabled";
        if (connection == null) return "badges.offline";
        if (requested && confirmed) return "badges.active";
        return direct ? "badges.nearby" : "badges.pending";
    }

    /** Seeing your own logo does not confirm another client. */
    public static int detected(){
        if(local==null || !VelowClient.SETTINGS.enabled(Settings.Option.BADGES))return 0;
        return confirmed?MEMBERS.size()-(MEMBERS.contains(local)?1:0):SIGNAL.detected();
    }

    static void tick(MinecraftClient client) {
        if (connection == null || client.getNetworkHandler() != connection || client.player == null || client.world == null) return;
        if (!VelowClient.SETTINGS.enabled(Settings.Option.BADGES)) {
            if (requested) BadgeClientPackets.send(false);
            if (local != null) {
                stopDirect(client);
                reset(connection);
            }
            return;
        }
        local = client.player.getUuid();
        if (!requested && retry-- <= 0) {
            requested = BadgeClientPackets.send(true);
            retry = 40;
            waiting = 0;
        }
        if (requested && (confirmed || ++waiting <= 60)) {
            stopDirect(client);
            return;
        }

        direct = true;
        var key = PlayerPartsAccess.velow$modelParts();
        for (var player : client.world.getPlayers()) {
            if (player == client.player) continue;
            UUID id = player.getUuid();
            SIGNAL.observe(id, connection.getPlayerListEntry(id), player.getDataTracker().get(key));
        }
        if (SIGNAL.advance(connection::getPlayerListEntry)) client.options.sendClientSettings();
    }

    private static void stopDirect(MinecraftClient client) {
        if (!direct) return;
        direct = false;
        if (SIGNAL.clear()) client.options.sendClientSettings();
    }

    public static int modelParts(int parts) {
        return direct && VelowClient.SETTINGS.enabled(Settings.Option.BADGES) ? SIGNAL.modelParts(parts) : parts;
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
        if (original == null || local == null || !VelowClient.SETTINGS.enabled(Settings.Option.BADGES)) return original;
        if (!local.equals(id) && !(confirmed && MEMBERS.contains(id))
                && !(direct && SIGNAL.known(id, connection.getPlayerListEntry(id)))) return original;
        // Local layout only. Keep team prefixes, colors and the original text tree intact.
        return (position == Settings.Option.TAB_SIDE ? TABS : LABELS).get(id,original,VelowClient.SETTINGS.get(position));
    }
    private static Text mark(Text original,int side) {
        if (side == 1) return Text.empty().append(MARK).append(" ").append(original);
        return Text.empty().append(original).append(" ").append(MARK);
    }
}
