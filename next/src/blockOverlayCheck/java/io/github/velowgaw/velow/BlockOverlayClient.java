package io.github.velowgaw.velow;

import io.github.velowgaw.velow.modules.Modules.Feature;
import io.github.velowgaw.velow.ui.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.Screenshot;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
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
    private void tick(Minecraft c){
        if(done)return;if(++ticks>2400)throw new AssertionError("Block outline driver timeout: "+c.gui.screen());
        if(c.gui.overlay()!=null)return;
        if(!opened && (c.gui.screen() instanceof net.minecraft.client.gui.screens.TitleScreen || c.gui.screen() instanceof HomeScreen || c.gui.screen() instanceof LibraryScreen)){
            opened=true;parent=c.gui.screen();c.gui.setScreen(new ModuleSettingsScreen(parent,Feature.BLOCK_OVERLAY));return;
        }
        if(opened && !creating){
            ++uiTicks;
            if(uiTicks==5)BlockOverlayCheck.edit(name->click(c,name),text->{for(char a:text.toCharArray())c.gui.screen().charTyped(new net.minecraft.client.input.CharacterEvent(a));});
            if(uiTicks==10)capture(c,"block-outline-settings.png",()->{});
            if(uiTicks==15){BlockOverlayCheck.reset(name->click(c,name));c.gui.setScreen(new ModuleSettingsScreen(parent,Feature.BLOCK_OVERLAY));BlockOverlayCheck.settings(0xffffff,102);}
            if(uiTicks==20)capture(c,"block-outline-reset.png",()->{});
            if(uiTicks==25){creating=true;c.gui.setScreen(parent);openWorld(c);}
            return;
        }
        if(c.gui.screen() instanceof CreateWorldScreen create){
            var ui=create.getUiState();ui.setName("Block outline CI");ui.setSeed("147");ui.setGenerateStructures(false);ui.setDifficulty(Difficulty.PEACEFUL);
            ui.setWorldType(ui.getNormalPresetList().stream().filter(t->t.preset()!=null && t.preset().is(WorldPresets.FLAT)).findFirst().orElseThrow());
            button(create,net.minecraft.network.chat.Component.translatable("selectWorld.create").getString()).onPress(new net.minecraft.client.input.KeyEvent(com.mojang.blaze3d.platform.InputConstants.KEY_RETURN,0,0));return;
        }
        if(c.level==null || c.player==null)return;
        if(placement==null){
            if(c.gui.screen()!=null || ++worldTicks<30)return;
            x=Math.floor(c.player.getX())+.5;z=Math.floor(c.player.getZ())+.5;block=new BlockPos((int)Math.floor(x),81,(int)Math.floor(z)+3);
            var server=c.getSingleplayerServer();var id=c.player.getUUID();
            placement=server.submit(()->{
                var p=server.getPlayerList().getPlayer(id);var w=server.overworld();var pos=new net.minecraft.world.phys.Vec3(p.getX(),p.getY(),p.getZ());var velocity=p.getDeltaMovement();var old=w.getBlockState(block);boolean gravity=p.isNoGravity();
                w.setBlock(block,Blocks.STONE.defaultBlockState(),3);p.setNoGravity(true);p.teleportTo(x,80,z);p.setDeltaMovement(0,0,0);
                return (Runnable)()->server.submit(()->{w.setBlock(block,old,3);p.setNoGravity(gravity);p.teleportTo(pos.x,pos.y,pos.z);p.setDeltaMovement(velocity);}).join();
            });return;
        }
        if(!placement.isDone())return;placement.join();
        c.player.setNoGravity(true);c.player.setPos(x,80,z);c.player.setYRot(0);c.player.setXRot(3);c.player.setOldPosAndRot();c.player.setDeltaMovement(0,0,0);
        if(check==null){
            var perspective=c.options.getCameraType();boolean hidden=c.gui.hud.isHidden();
            c.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            check=new BlockOverlayCheck(new BlockOverlayCheck.Driver(){
                public void mode(int phase){hidden(c,phase==6);c.gui.setScreen(phase==5?new HubScreen(null):null);}
                public boolean target(){return c.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit && hit.getBlockPos().equals(block);}
                public void capture(String file,Runnable verify){BlockOverlayClient.capture(c,file,verify);}
                public void restore(){c.gui.setScreen(null);hidden(c,hidden);c.options.setCameraType(perspective);placement.join().run();}
            });
        }
        if(check.tick()){done=true;c.stop();}
    }
    private static void openWorld(Minecraft c){var parent=c.gui.screen();CreateWorldScreen.openFresh(c,()->c.gui.setScreen(parent));}
    private static void hidden(Minecraft c,boolean value){try{var field=c.gui.hud.getClass().getDeclaredField("isHidden");field.setAccessible(true);field.setBoolean(c.gui.hud,value);}catch(ReflectiveOperationException e){throw new AssertionError(e);}}
    private static AbstractButton button(Screen screen,String name){return screen.children().stream().filter(AbstractButton.class::isInstance).map(AbstractButton.class::cast).filter(b->b.getMessage().getString().equals(name)).findFirst().orElseThrow(()->new AssertionError("Missing control: "+name));}
    private static void click(Minecraft c,String name){
        var b=button(c.gui.screen(),name);var w=c.getWindow();var view=MenuViewport.of(w.getWidth(),w.getHeight(),w.getGuiScaledWidth(),w.getGuiScaledHeight(),VelowClient.LOOK.uiScale());
        double x=(b.getX()+b.getWidth()/2.0)*view.scaleX(),y=(b.getY()+b.getHeight()/2.0)*view.scaleY();
        var event=new net.minecraft.client.input.MouseButtonEvent(x,y,new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT,0));
        if(!c.gui.screen().mouseClicked(event,false))throw new AssertionError("Missed control: "+name);
    }
    private static void capture(Minecraft c,String file,Runnable verify){Screenshot.takeScreenshot(c.gameRenderer.mainRenderTarget(),image->{try(image){image.writeToFile(Path.of(file));}catch(IOException e){throw new UncheckedIOException(e);}verify.run();});}
}
