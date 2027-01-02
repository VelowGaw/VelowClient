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
import java.nio.file.Path;
import io.github.velowgaw.velow.mixin.PlayerPartsAccess;

/** Two independent production clients on a loopback-only integrated test server. CI test mod only. */
final class PeerCheck {
    private final PeerCheckSession session=new PeerCheckSession();
    private final boolean host=session.host;
    private boolean creating, started, placed, done;
    private int lastBit = -1, observationTicks;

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
        if (++observationTicks%40==0) {
            String peers=client.world==null?"no-world":client.world.getPlayers().stream().map(p->p.getGameProfile().getName()+"@"+p.getX()+","+p.getY()+","+p.getZ()+" parts="+p.getDataTracker().get(PlayerPartsAccess.velow$modelParts())).collect(java.util.stream.Collectors.joining(";"));
            System.out.println("Peer observation: role="+session.role+" tick="+observationTicks+" status="+Badges.status()+" screen="+client.currentScreen+" overlay="+client.getOverlay()+" detected="+Badges.detected()+" peers="+peers);
        }
        if (session.finished(client.currentScreen)) {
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
        if (host && !session.started()) {
            var server = client.getServer();
            server.setOnlineMode(false);
            server.getNetworkIo().bind(InetAddress.getByName("127.0.0.1"), PeerCheckSession.PORT);
            session.launch();
            return;
        }
        if (session.bothReady()) {
            VelowClient.SETTINGS.step(Settings.Option.BADGES, 1);
            if (Badges.tab(Text.literal("local"), client.player.getUuid()).getString().contains("\ue001"))
                throw new AssertionError("Off switch did not hide badge");
            done = true;
            client.scheduleStop();
            return;
        }
        String target = session.target;
        for (var other : client.world.getPlayers()) {
            if (other == client.player || !target.equals(other.getGameProfile().getName())) continue;
            var entry = client.getNetworkHandler().getPlayerListEntry(other.getUuid());
            if (entry == null) continue;
            if(host && !placed){
                var server=client.getServer();var id=other.getUuid();var mine=client.player.getUuid();
                server.execute(()->{
                    var from=server.getPlayerManager().getPlayer(mine);
                    server.getPlayerManager().getPlayer(id).requestTeleport(from.getX(),from.getY(),from.getZ()+5);
                });
                placed=true;
            }
            client.player.setYaw(host?0:180);client.player.setPitch(0);
            client.options.playerListKey.setPressed(true);
            int bit = other.getDataTracker().get(PlayerPartsAccess.velow$modelParts()) & 128;
            if (bit != lastBit) {
                lastBit = bit;
                System.out.println("Peer metadata: " + target + " bit=" + bit);
            }
            var tab = client.inGameHud.getPlayerListHud().getPlayerName(entry);
            var label = Badges.label(other.getDisplayName(), other.getUuid());
            if (!tab.getString().equals(target + " \ue001") || !label.getString().equals(tab.getString())) continue;
            if(session.settled(other.getX()-client.player.getX(),other.getY()-client.player.getY(),other.getZ()-client.player.getZ())){
                if(Badges.detected()!=1)throw new AssertionError("Wrong peer count: "+Badges.detected());
                session.capturing();
                try(var image=net.minecraft.client.util.ScreenshotRecorder.takeScreenshot(client.getFramebuffer())){
                    image.writeTo(Path.of(session.picture));
                }
                session.verify();
            }
        }
    }
}
