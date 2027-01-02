package io.github.velowgaw.velow;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.nio.file.Path;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.network.chat.Component;

/** 26.3 uses direct discovery here. No membership is injected into either process. */
final class PeerCheck {
    private final PeerCheckSession session=new PeerCheckSession();
    private boolean creating,started,placed,done;

    void start(){
        ClientTickEvents.END_CLIENT_TICK.register(c->{
            try{tick(c);}catch(IOException e){throw new UncheckedIOException(e);}
        });
    }
    private void tick(Minecraft c)throws IOException{
        if(done)return;
        var screen=c.gui.screen();
        if(session.finished(screen)){done=true;c.stop();return;}
        if(c.gui.overlay()!=null)return;
        if(session.host && !creating && (screen instanceof TitleScreen || screen instanceof io.github.velowgaw.velow.ui.HomeScreen)){
            creating=true;CreateWorldScreen.openFresh(c,()->c.gui.setScreen(screen));
        }else if(session.host && !started && screen instanceof CreateWorldScreen create){
            started=true;IntegrationCheck.createWorld(create);
        }
        if(c.player==null || c.level==null || screen!=null || !Badges.status().equals("badges.nearby"))return;
        if(session.host && !session.started()){
            var server=c.getSingleplayerServer();server.setUsesAuthentication(false);
            server.getConnection().startTcpServerListener(InetAddress.getByName("127.0.0.1"),PeerCheckSession.PORT);
            session.launch();return;
        }
        if(session.bothReady()){
            VelowClient.SETTINGS.step(Settings.Option.BADGES,1);
            if(Badges.decorate(Component.literal("local"),c.player.getUUID(),Settings.Option.TAB_SIDE).getString().contains("\ue001"))throw new AssertionError("Opt-out ignored");
            done=true;c.stop();return;
        }
        for(var other:c.level.players()){
            if(other==c.player || !session.target.equals(other.getGameProfile().name()))continue;
            var id=other.getUUID();var entry=c.getConnection().getPlayerInfo(id);
            if(entry==null)continue;
            if(session.host && !placed){
                placed=true;var server=c.getSingleplayerServer();var mine=c.player.getUUID();
                server.execute(()->{
                    var from=server.getPlayerList().getPlayer(mine);
                    server.getPlayerList().getPlayer(id).teleportTo(from.getX(),from.getY(),from.getZ()+5);
                });
            }
            c.player.setYRot(session.host?0:180);c.player.setXRot(0);c.options.keyPlayerList.setDown(true);
            var tab=c.gui.hud.getTabList().getNameForDisplay(entry).getString();
            if(!tab.equals(session.target+" \ue001") || !Badges.decorate(other.getDisplayName(),id,Settings.Option.NAMETAG_SIDE).getString().equals(tab))continue;
            if(!session.settled(other.getX()-c.player.getX(),other.getY()-c.player.getY(),other.getZ()-c.player.getZ()))continue;
            if(Badges.detected()!=1)throw new AssertionError("Wrong count: "+Badges.detected());
            session.capturing();
            Screenshot.takeScreenshot(c.gameRenderer.mainRenderTarget(),image->{
                try(image){image.writeToFile(Path.of(session.picture));}catch(IOException e){throw new UncheckedIOException(e);}
                session.verify();
            });
        }
    }
}
