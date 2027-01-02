package io.github.velowgaw.velow;

import io.github.velowgaw.velow.modules.Modules.Feature;
import io.github.velowgaw.velow.ui.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.gen.WorldPresets;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

/** Dedicated production client: no integration-suite or benchmark substitution. */
public final class BlockOverlayClient implements ClientModInitializer {
    private int ticks,uiTicks,worldTicks;
    private boolean opened,creating,done;
    private Screen parent;
    private BlockOverlayCheck check;
    private BlockPos block;
    private double x,z;
    private java.util.concurrent.CompletableFuture<Runnable> placement;
    @Override public void onInitializeClient(){
        if(!"true".equals(System.getenv("GITHUB_ACTIONS")) || FabricLoader.getInstance().isDevelopmentEnvironment())throw new AssertionError("Production CI only");
        var loader=FabricLoader.getInstance();var root=loader.getModContainer("velowclient").orElseThrow();var engine=loader.getModContainer("velowclient_engine").orElseThrow();
        if(!engine.getContainingMod().orElseThrow().equals(root) || root.getContainedMods().size()!=1)throw new AssertionError("Expected one nested production engine");
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }
    private void tick(MinecraftClient c){
        if(done)return;if(++ticks>2400)throw new AssertionError("Block outline driver timeout: "+c.currentScreen);
        if(c.getOverlay()!=null)return;
        if(!opened && (c.currentScreen instanceof net.minecraft.client.gui.screen.TitleScreen || c.currentScreen instanceof HomeScreen || c.currentScreen instanceof LibraryScreen)){
            opened=true;parent=c.currentScreen;c.setScreen(new ModuleSettingsScreen(parent,Feature.BLOCK_OVERLAY));return;
        }
        if(opened && !creating){
            ++uiTicks;
            if(uiTicks==5)BlockOverlayCheck.edit(name->click(c,name),text->{for(char a:text.toCharArray())c.currentScreen.charTyped(new net.minecraft.client.input.CharInput(a,0));});
            if(uiTicks==10)capture(c,"block-outline-settings.png",()->{});
            if(uiTicks==15){BlockOverlayCheck.reset(name->click(c,name));c.setScreen(new ModuleSettingsScreen(parent,Feature.BLOCK_OVERLAY));BlockOverlayCheck.settings(0xffffff,102);}
            if(uiTicks==20)capture(c,"block-outline-reset.png",()->{});
            if(uiTicks==25){creating=true;c.setScreen(parent);openWorld(c);}
            return;
        }
        if(c.currentScreen instanceof CreateWorldScreen create){
            var ui=create.getWorldCreator();ui.setWorldName("Block outline CI");ui.setSeed("147");ui.setGenerateStructures(false);ui.setDifficulty(Difficulty.PEACEFUL);
            ui.setWorldType(ui.getNormalWorldTypes().stream().filter(t->t.preset()!=null && t.preset().matchesKey(WorldPresets.FLAT)).findFirst().orElseThrow());
            button(create,net.minecraft.text.Text.translatable("selectWorld.create").getString()).onPress(new net.minecraft.client.input.KeyInput(257,0,0));return;
        }
        if(c.world==null || c.player==null)return;
        if(placement==null){
            if(c.currentScreen!=null || ++worldTicks<30)return;
            x=Math.floor(c.player.getX())+.5;z=Math.floor(c.player.getZ())+.5;block=new BlockPos((int)Math.floor(x),81,(int)Math.floor(z)+3);
            var server=c.getServer();var id=c.player.getUuid();
            placement=server.submit(()->{
                var p=server.getPlayerManager().getPlayer(id);var w=server.getOverworld();var pos=new net.minecraft.util.math.Vec3d(p.getX(),p.getY(),p.getZ());var velocity=p.getVelocity();var old=w.getBlockState(block);boolean gravity=p.hasNoGravity();
                w.setBlockState(block,Blocks.STONE.getDefaultState(),3);p.setNoGravity(true);p.requestTeleport(x,80,z);p.setVelocity(0,0,0);
                return (Runnable)()->server.submit(()->{w.setBlockState(block,old,3);p.setNoGravity(gravity);p.requestTeleport(pos.x,pos.y,pos.z);p.setVelocity(velocity);}).join();
            });return;
        }
        if(!placement.isDone())return;placement.join();
        c.player.setNoGravity(true);c.player.refreshPositionAndAngles(x,80,z,0,3);c.player.setVelocity(0,0,0);
        c.player.lastX=c.player.lastRenderX=x;c.player.lastY=c.player.lastRenderY=80;c.player.lastZ=c.player.lastRenderZ=z;c.player.lastYaw=0;c.player.lastPitch=3;
        if(check==null){
            var perspective=c.options.getPerspective();boolean hidden=c.options.hudHidden;
            c.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON);
            check=new BlockOverlayCheck(new BlockOverlayCheck.Driver(){
                public void mode(int phase){c.options.hudHidden=phase==6;c.setScreen(phase==5?new HubScreen(null):null);}
                public boolean target(){return c.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult hit && hit.getBlockPos().equals(block);}
                public void capture(String file,Runnable verify){BlockOverlayClient.capture(c,file,verify);}
                public void restore(){c.setScreen(null);c.options.hudHidden=hidden;c.options.setPerspective(perspective);placement.join().run();}
            });
        }
        if(check.tick()){done=true;c.scheduleStop();}
    }
    private static void openWorld(MinecraftClient c){var parent=c.currentScreen;CreateWorldScreen.show(c,()->c.setScreen(parent));}
    private static PressableWidget button(Screen screen,String name){return screen.children().stream().filter(PressableWidget.class::isInstance).map(PressableWidget.class::cast).filter(b->b.getMessage().getString().equals(name)).findFirst().orElseThrow(()->new AssertionError("Missing control: "+name));}
    private static void click(MinecraftClient c,String name){
        var b=button(c.currentScreen,name);var w=c.getWindow();var view=MenuViewport.of(w.getFramebufferWidth(),w.getFramebufferHeight(),w.getScaledWidth(),w.getScaledHeight(),VelowClient.LOOK.uiScale());
        double x=(b.getX()+b.getWidth()/2.0)*view.scaleX(),y=(b.getY()+b.getHeight()/2.0)*view.scaleY();
        var event=new net.minecraft.client.gui.Click(x,y,new net.minecraft.client.input.MouseInput(0,0));
        if(!c.currentScreen.mouseClicked(event,false))throw new AssertionError("Missed control: "+name);
    }
    private static void capture(MinecraftClient c,String file,Runnable verify){ScreenshotRecorder.takeScreenshot(c.getFramebuffer(),image->{try(image){image.writeTo(Path.of(file));}catch(IOException e){throw new UncheckedIOException(e);}verify.run();});}
}
