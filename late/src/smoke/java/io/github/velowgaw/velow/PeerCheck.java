package io.github.velowgaw.velow;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.nio.file.Path;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Separate 1.21.11 production processes; only the test server listens on loopback. */
final class PeerCheck {
    private final PeerCheckSession session=new PeerCheckSession();
    private boolean creating,started,placed,done;

    void start(){
        ServerPlayNetworking.unregisterGlobalReceiver(Identifier.of("velowclient","presence_v1"));
        ClientTickEvents.END_CLIENT_TICK.register(c->{
            try{tick(c);}catch(IOException e){throw new UncheckedIOException(e);}
        });
    }
    private void tick(MinecraftClient c)throws IOException{
        if(done)return;
        var screen=c.currentScreen;
        if(session.finished(screen)){done=true;c.scheduleStop();return;}
        if(c.getOverlay()!=null)return;
        if(session.host && !creating && (screen instanceof TitleScreen || screen instanceof io.github.velowgaw.velow.ui.HomeScreen)){
            creating=true;CreateWorldScreen.show(c,()->c.setScreen(screen));
        }else if(session.host && !started && screen instanceof CreateWorldScreen create){
            started=true;SmokeClient.createWorld(create);
        }
        if(c.player==null || c.world==null || screen!=null)return;
        if(BadgeClientPackets.supported())throw new AssertionError("Relay was advertised");
        if(!Badges.status().equals("badges.nearby"))return;
        if(session.host && !session.started()){
            var server=c.getServer();server.setOnlineMode(false);
            server.getNetworkIo().bind(InetAddress.getByName("127.0.0.1"),PeerCheckSession.PORT);
            session.launch();return;
        }
        if(session.bothReady()){
            VelowClient.SETTINGS.step(Settings.Option.BADGES,1);
            if(Badges.tab(Text.literal("local"),c.player.getUuid()).getString().contains("\ue001"))throw new AssertionError("Opt-out ignored");
            done=true;c.scheduleStop();return;
        }
        for(var other:c.world.getPlayers()){
            if(other==c.player || !session.target.equals(other.getGameProfile().name()))continue;
            var id=other.getUuid();var entry=c.getNetworkHandler().getPlayerListEntry(id);
            if(entry==null)continue;
            if(session.host && !placed){
                placed=true;var server=c.getServer();var mine=c.player.getUuid();
                server.execute(()->{
                    var from=server.getPlayerManager().getPlayer(mine);
                    server.getPlayerManager().getPlayer(id).requestTeleport(from.getX(),from.getY(),from.getZ()+5);
                });
            }
            c.player.setYaw(session.host?0:180);c.player.setPitch(0);c.options.playerListKey.setPressed(true);
            var tab=c.inGameHud.getPlayerListHud().getPlayerName(entry).getString();
            if(!tab.equals(session.target+" \ue001") || !Badges.label(other.getDisplayName(),id).getString().equals(tab))continue;
            if(!session.settled(other.getX()-c.player.getX(),other.getY()-c.player.getY(),other.getZ()-c.player.getZ()))continue;
            if(Badges.detected()!=1)throw new AssertionError("Wrong count: "+Badges.detected());
            session.capturing();
            ScreenshotRecorder.takeScreenshot(c.getFramebuffer(),image->{
                try(image){image.writeTo(Path.of(session.picture));}catch(IOException e){throw new UncheckedIOException(e);}
                session.verify();
            });
        }
    }
}
