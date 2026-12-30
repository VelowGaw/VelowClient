package io.github.velowgaw.velow;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import io.github.velowgaw.velow.mixin.PlayerPartsAccess;

/** Two independent production clients on a loopback-only integrated test server. CI test mod only. */
final class PeerCheck {
    private static final int PORT = 25799;
    private final boolean host = "host".equals(System.getProperty("velow.peers"));
    private boolean creating, started, found, done;
    private int ticks;
    private Process guest;
    private int lastBit = -1;

    void start() {
        if (!"true".equals(System.getenv("GITHUB_ACTIONS"))) throw new AssertionError("CI only");
        ServerPlayNetworking.unregisterGlobalReceiver(Identifier.of("velowclient", "presence_v1"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            try { tick(client); }
            catch (IOException e) { throw new UncheckedIOException(e); }
        });
    }

    private void tick(MinecraftClient client) throws IOException {
        if (done) return;
        if (++ticks > 2400) throw new AssertionError("Peer timeout: " + client.currentScreen + " / " + Badges.status());
        if (guest != null && !guest.isAlive()) {
            if (!found || guest.exitValue() != 0 || !Files.exists(Path.of("guest/guest.txt")))
                throw new AssertionError("Guest stopped: " + guest.exitValue());
            done = true;
            client.scheduleStop();
            return;
        }
        if (client.getOverlay() != null) return;
        if (host && !creating && (client.currentScreen instanceof TitleScreen || client.currentScreen instanceof io.github.velowgaw.velow.ui.HomeScreen)) {
            creating = true;
            IntegrationCheck.openWorldCreator(client);
        } else if (host && !started && client.currentScreen instanceof CreateWorldScreen create) {
            started = true;
            IntegrationCheck.createWorld(create);
        }
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        if (BadgeClientPackets.supported()) throw new AssertionError("Relay still available");
        if (!Badges.status().equals("badges.nearby")) return;
        if (host && guest == null) {
            var server = client.getServer();
            server.setOnlineMode(false);
            server.getNetworkIo().bind(InetAddress.getByName("127.0.0.1"), PORT);
            guest = launchGuest();
            return;
        }
        if (found && !host && Files.isRegularFile(Path.of("../host.txt"))) {
            VelowClient.SETTINGS.step(Settings.Option.BADGES, 1);
            if (Badges.tab(Text.literal("local"), client.player.getUuid()).getString().contains("\ue001"))
                throw new AssertionError("Off switch did not hide badge");
            done = true;
            client.scheduleStop();
            return;
        }
        if (found) return;
        String target = host ? "VelowGuest" : "Player123";
        for (var other : client.world.getPlayers()) {
            if (other == client.player || !target.equals(other.getGameProfile().getName())) continue;
            var entry = client.getNetworkHandler().getPlayerListEntry(other.getUuid());
            if (entry == null) continue;
            int bit = other.getDataTracker().get(PlayerPartsAccess.velow$modelParts()) & 128;
            if (bit != lastBit) {
                lastBit = bit;
                System.out.println("Peer metadata: " + target + " tick=" + ticks + " bit=" + bit);
            }
            var tab = client.inGameHud.getPlayerListHud().getPlayerName(entry);
            var label = Badges.label(other.getDisplayName(), other.getUuid());
            if (!tab.getString().equals(target + " \ue001") || !label.getString().equals(tab.getString())) continue;
            String role = host ? "host" : "guest";
            String report = role + " saw " + target + " in TAB and nametag without relay";
            System.out.println(report);
            Files.writeString(Path.of(role + ".txt"), report + "\n");
            found = true;
        }
    }

    private static Process launchGuest() throws IOException {
        Path dir = Files.createDirectories(Path.of("guest")).toAbsolutePath();
        Files.copy(Path.of("options.txt"), dir.resolve("options.txt"));
        // Reuse Loom's game, classpath and asset cache. Give the second client its own profile and game directory.
        // The JVM's native argument list can be unavailable with Loom's long classpath on Linux.
        var args = List.of(System.getProperty("sun.java.command").split(" +"));
        if (!args.contains("--assetIndex") || !args.contains("--assetsDir")) throw new AssertionError("Missing Loom asset options");
        return new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-Xmx1536m", "-Dvelow.peers=guest", "-Dvelow.expected=" + System.getProperty("velow.expected"),
                "-Dfabric.addMods=" + System.getProperty("fabric.addMods"), "-cp", System.getProperty("java.class.path"),
                "net.fabricmc.loader.impl.launch.knot.KnotClient", "--username", "VelowGuest", "--accessToken", "0",
                "--version", System.getProperty("velow.expected"), "--gameDir", dir.toString(),
                "--assetIndex", args.get(args.indexOf("--assetIndex") + 1), "--assetsDir", args.get(args.indexOf("--assetsDir") + 1),
                "--quickPlayMultiplayer", "127.0.0.1:" + PORT).directory(dir.toFile()).inheritIO().start();
    }
}
