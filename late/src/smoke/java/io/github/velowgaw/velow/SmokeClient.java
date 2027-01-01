package io.github.velowgaw.velow;

import io.github.velowgaw.velow.ui.*;
import io.github.velowgaw.velow.modules.Modules.Feature;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.world.Difficulty;
import net.minecraft.world.gen.WorldPresets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.io.UncheckedIOException;

/** Production-only 1.21.11 smoke driver. Not included in the release engine. */
public final class SmokeClient implements ClientModInitializer {
    private int ticks,home,shown,hubTicks,editorTicks,worldTicks,captures,zoomSettingsTicks,crosshairSettingsTicks;
    private HudCheck hud;
    private boolean opened,creating,worldStarted,checkedModules,checkedZoomSettings,checkedCrosshairSettings,checkedWorld,done;
    private ZoomCheck zoom;
    private CrosshairCheck crosshair;
    private CosmeticRenderCheck cosmetics;
    private StackRenderScene stacks;
    private boolean waitingForResize;
    private int resizeWidth,resizeHeight,resizePaints;
    private long resizeStarted;
    private Screen resizePaintScreen;
    @Override public void onInitializeClient(){
        var loader=FabricLoader.getInstance();
        if(loader.isDevelopmentEnvironment() || !"true".equals(System.getenv("GITHUB_ACTIONS")))throw new AssertionError("Production CI only");
        var root=loader.getModContainer("velowclient").orElseThrow();var engine=loader.getModContainer("velowclient_engine").orElseThrow();
        if(!engine.getMetadata().getVersion().getFriendlyString().equals(root.getMetadata().getVersion().getFriendlyString()+"-mc.1.21.11")
                || !engine.getContainingMod().orElseThrow().equals(root) || root.getContainedMods().size()!=1)throw new AssertionError("Incorrect universal engine selection");
        if(System.getProperty("velow.peers")!=null){new PeerCheck().start();return;}
        ScreenEvents.AFTER_INIT.register((client,screen,width,height)->{
            if(waitingForResize){resizePaintScreen=null;resizePaints=0;}
            ScreenEvents.afterRender(screen).register((painted,draw,mouseX,mouseY,delta)->{
                if(waitingForResize && client.currentScreen==painted
                        && client.getWindow().getFramebufferWidth()==resizeWidth
                        && client.getWindow().getFramebufferHeight()==resizeHeight){
                    if(resizePaintScreen!=painted){resizePaintScreen=painted;resizePaints=0;}
                    if(resizePaints<2)resizePaints++;
                }
            });
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(
                net.minecraft.util.Identifier.of("velowtest","stack_scene"), (g,delta)->{
                    if(stacks!=null) stacks.record();
                });
    }
    private void tick(MinecraftClient c){
        if(done)return;if(++ticks>4000+CosmeticRenderCheck.ANIMATION_TICK_BUDGET+CosmeticVolumeCheck.TICK_BUDGET+CosmeticRenderCheck.STAGE_WARMUP_TICKS)throw new AssertionError("1.21.11 timeout: "+c.currentScreen);
        if(c.getOverlay()!=null)return;Screen s=c.currentScreen;
        if(!resizeReady(c))return;
        if(hud==null)hud=new HudCheck();
        if(hud.recording()){
            hud.record(()->c.setScreen(new VelowScreen(null)),()->c.setScreen(null),
                    name->press(c.currentScreen,name),name->clickModuleControl(c,name),name->capture(c,name));
            return;
        }
        if(crosshair!=null && !crosshair.done()){crosshair.tick();return;}
        if(cosmetics!=null && !cosmetics.done()){cosmetics.tick();return;}
        if(!opened && (s instanceof HomeScreen || s instanceof io.github.velowgaw.velow.ui.LibraryScreen)){
            if(!hud.home(++home,name->clickModuleControl(c,name),name->capture(c,name),()->c.currentScreen,
                    size->{int old=c.options.getGuiScale().getValue();c.options.getGuiScale().setValue(size);c.onResolutionChanged();return old;},
                    ()->resize(c,1280,720),()->resize(c,1920,1080)))return;
            resize(c,1920,1080);
            press(s,"VelowClient");opened=true;
        }else if(s instanceof VelowScreen && !creating){
            shown++;
            if(shown==5)press(s,"Optimizer");
            if(shown==10)capture(c,"optimizer.png");
            if(shown==12){press(s,"Search settings...");for(char letter:"ambient".toCharArray())s.charTyped(new CharInput(letter,0));button(s,"Ambient particles");}
            if(shown==15)capture(c,"search.png");
            if(shown==20){s.keyPressed(new KeyInput(256,0,0));press(s,"Players");}
            if(shown==25)capture(c,"players.png");
            if(shown==30)resize(c,720,480);
            if(shown==35)capture(c,"players-compact.png");
            if(shown==40){resize(c,1920,1080);press(s,"Style");}
            if(shown>=45 && shown<85 && shown%5==0){var theme=Appearance.Theme.values()[(shown-45)/5];press(s,theme.name().substring(0,1)+theme.name().substring(1).toLowerCase(java.util.Locale.ROOT));}
            if(shown>=47 && shown<87 && (shown-47)%5==0)capture(c,"theme-"+VelowClient.LOOK.theme().name().toLowerCase(java.util.Locale.ROOT)+".png");
            if(shown==85){press(s,"Reset Defaults");press(s,"Monitor");}
            if(shown==90)capture(c,"reset.png");
            if(shown==95 && !hud.sidebar(name->clickModuleControl(c,name),name->press(c.currentScreen,name),
                    name->capture(c,name),name->button(c.currentScreen,name).getY(),
                    ()->resize(c,1280,720),()->resize(c,1920,1080))){shown--;return;}
            if(shown==100){creating=true;s.close();}
        }else if(s instanceof HubScreen hub){
            if(++hubTicks==1){
                for(var f:Feature.values())if(ClientTools.OPTIONS.enabled(f))throw new AssertionError("Unexpected default "+f);
                press(s,"FPS");press(s,"Coordinates");press(s,"Auto sprint");
                VelowClient.SETTINGS.apply(Settings.Profile.MOBILE);
                if(!ClientTools.OPTIONS.enabled(Feature.FPS)||ClientTools.OPTIONS.enabled(Feature.AUTO_GG))throw new AssertionError("Profile changed module consent");
                VelowClient.SETTINGS.apply(Settings.Profile.VANILLA);
                checkHomePreference(s);
            }
            if(hubTicks==5 && !hud.modulesGallery(name->capture(c,name),()->resize(c,1280,720),
                    ()->resize(c,1920,1080))){hubTicks--;return;}
            if(hubTicks==6)clickModuleControl(c,"Settings · Coordinates");
            if(hubTicks==7){clickModuleControl(c,"↓");clickModuleControl(c,"Settings · Keystrokes");}
            if(hubTicks==10){clickModuleControl(c,"Comfort");clickModuleControl(c,"Settings · Zoom");}
            if(hubTicks==11)clickModuleControl(c,"Settings · Crosshair");
            if(hubTicks==12)press(s,"Edit HUD layout");
            if(hubTicks==13 && checkedModules)s.close();
        }else if(s instanceof ModuleSettingsScreen page && page.feature().hud()){
            hud.settings(page.feature(),name->clickModuleControl(c,name),
                    text->{for(char letter:text.toCharArray())c.currentScreen.charTyped(new CharInput(letter,0));},name->capture(c,name));
        }else if(s instanceof ModuleSettingsScreen settings && settings.feature()==Feature.ZOOM){
            if(++zoomSettingsTicks==1){
                ZoomCheck.editSettings(name->clickModuleControl(c,name));
                int scale=c.options.getGuiScale().getValue();
                for(int size:new int[]{1,3}){
                    c.options.getGuiScale().setValue(size);c.onResolutionChanged();
                    clickModuleControl(c,"Increase zoom factor");clickModuleControl(c,"Decrease zoom factor");
                    ZoomCheck.settings(3.5,false,true);
                }
                c.options.getGuiScale().setValue(scale);c.onResolutionChanged();
                clickModuleControl(c,"Close");clickModuleControl(c,"Settings · Zoom");
                ZoomCheck.settings(3.5,false,true);
            }
            if(zoomSettingsTicks==5)capture(c,"zoom-settings.png");
            if(zoomSettingsTicks==6){ZoomCheck.resetSettings(name->clickModuleControl(c,name));checkedZoomSettings=true;clickModuleControl(c,"Close");}
        }else if(s instanceof ModuleSettingsScreen){
            if(++crosshairSettingsTicks==1){
                CrosshairCheck.editSettings(name->clickModuleControl(c,name),text->{for(char letter:text.toCharArray())c.currentScreen.charTyped(new CharInput(letter,0));});
                clickModuleControl(c,"Shape");int scale=c.options.getGuiScale().getValue();
                for(int size:new int[]{1,3}){
                    c.options.getGuiScale().setValue(size);c.onResolutionChanged();
                    clickModuleControl(c,"Increase crosshair size");clickModuleControl(c,"Decrease crosshair size");
                }
                c.options.getGuiScale().setValue(scale);c.onResolutionChanged();
                clickModuleControl(c,"Close");clickModuleControl(c,"Settings · Crosshair");
                CrosshairCheck.settings(io.github.velowgaw.velow.modules.CrosshairSettings.Style.SQUARE,7,1.5,3,0x18d25a);
                clickModuleControl(c,"Color");
            }
            if(crosshairSettingsTicks==5)capture(c,"crosshair-settings.png");
            if(crosshairSettingsTicks==6){CrosshairCheck.resetSettings(name->clickModuleControl(c,name));checkedCrosshairSettings=true;clickModuleControl(c,"Close");}
        }else if(s instanceof HudEditorScreen editor){
            if(editorTicks++==0){checkHudDrag(c);HudCheck.scaleControls(name->press(editor,name));return;}
            if(editor.paintedFrames()>=4){capture(c,"hud-editor.png");checkedModules=true;s.close();}
        }else if(creating && !worldStarted && s instanceof HomeScreen){
            resize(c,1280,720);worldStarted=true;CreateWorldScreen.show(c,()->c.setScreen(s));
        }else if(s instanceof CreateWorldScreen create){
            createWorld(create);
        }else if(c.world!=null && c.player!=null && s==null){
            if(++worldTicks==5)for(var feature:Feature.values())if(feature.hud())ClientTools.OPTIONS.set(feature,true);
            if(worldTicks>=20 && !checkZoom(c))return;
            if(worldTicks>=20 && !checkCrosshair(c))return;
            if(worldTicks>=20 && !checkCosmeticRender(c))return;
            if(worldTicks<40)return;
            if(!hud.gallery(name->capture(c,name),()->resize(c,1920,1080),()->resize(c,1280,720)))return;
            if(!checkedWorld && !hud.gameplay(name->capture(c,name)))return;
            if(!checkedModules || !checkedZoomSettings || !checkedCrosshairSettings)throw new AssertionError("Modules, zoom or crosshair settings untested");
            if(!checkedWorld){checkWorld(c);capture(c,"hud.png");checkedWorld=true;return;}
            if(captures<18)return;
            if(!stackScene(c))return;
            try{Files.writeString(Path.of("world-check.txt"),"Java "+Runtime.version().feature()+"\nEngine 1.21.11\nUI search, reset and tap access passed\n1.21.11 world, item coalescing, particles and relay badge opt-out passed\n2.0 home, module defaults, profile isolation, HUD editor and gameplay HUD passed\nAll opt-in HUD samplers and client daylight passed\nAmbient particle density and close/combat safeguards passed\n"+ZoomCheck.EVIDENCE+"\n"+CrosshairCheck.EVIDENCE+"\n"+HudCheck.EVIDENCE+"\n"+HudCheck.MENU+"\n"+CosmeticRenderCheck.EVIDENCE+"\n"+HudCheck.WARDROBE+"\n");}
            catch(IOException e){throw new UncheckedIOException(e);}done=true;c.scheduleStop();
        }
    }
    private void resize(MinecraftClient c,int width,int height){
        resizeWidth=width;resizeHeight=height;resizePaints=0;resizePaintScreen=null;
        resizeStarted=System.nanoTime();
        // In-world HUD scenes retain their existing frame/tick waits; screen events cannot fire there.
        waitingForResize=c.currentScreen!=null;
        c.getWindow().setWindowedSize(width,height);
    }
    private boolean resizeReady(MinecraftClient c){
        if(!waitingForResize)return true;
        if(c.currentScreen==null){waitingForResize=false;return true;}
        var window=c.getWindow();
        if(System.nanoTime()-resizeStarted>30_000_000_000L)
            throw new AssertionError("Menu resize timed out: requested "+resizeWidth+"x"+resizeHeight
                    +", actual "+window.getFramebufferWidth()+"x"+window.getFramebufferHeight()
                    +", screen "+c.currentScreen+", paints "+resizePaints);
        if(window.getFramebufferWidth()!=resizeWidth || window.getFramebufferHeight()!=resizeHeight
                || resizePaintScreen!=c.currentScreen || resizePaints<2)return false;
        waitingForResize=false;return true;
    }
    static void createWorld(CreateWorldScreen create){
        var creator=create.getWorldCreator();creator.setWorldName("Velow CI");creator.setSeed("147");creator.setGenerateStructures(false);creator.setDifficulty(Difficulty.PEACEFUL);
        creator.setWorldType(creator.getNormalWorldTypes().stream().filter(t->t.preset()!=null && t.preset().matchesKey(WorldPresets.FLAT)).findFirst().orElseThrow());
        press(create,Text.translatable("selectWorld.create").getString());
    }
    private boolean stackScene(MinecraftClient c) {
        var limiter=c.getInactivityFpsLimiter();
        if(stacks==null)System.out.println("Before active scene: "+limiter.getLimitReason()+" / "+limiter.update());
        limiter.onInput(); // The unattended 60 s Monitor check can otherwise trip Vanilla's AFK cap.
        if(stacks==null) {
            c.options.getEnableVsync().setValue(false); c.options.getMaxFps().setValue(260);
            System.out.println("Active scene: "+limiter.getLimitReason()+" / "+limiter.update());
            if(limiter.update()!=260)throw new AssertionError("Stack scene is throttled");
            var pos=c.gameRenderer.getCamera().getCameraPos().add(c.player.getRotationVec(1).multiply(8));
            for(int i=0;i<StackRenderScene.ITEMS;i++) {
                var item=new ItemEntity(c.world,pos.x,pos.y-.3,pos.z,new ItemStack(Items.STONE,64)) {
                    @Override public void tick() { } // Keep the same resting pose in all four phases.
                };
                item.setId(-2000-i); item.setVelocity(0,0,0); item.setOnGround(true);
                c.world.addEntity(item);
            }
            stacks=new StackRenderScene();
            return false;
        }
        if(!stacks.done())return false;
        for(int i=0;i<StackRenderScene.ITEMS;i++) {
            if(!(c.world.getEntityById(-2000-i) instanceof ItemEntity item) || item.getStack().getCount()!=64)
                throw new AssertionError("Lost stack or changed item count: "+i);
            c.world.removeEntity(-2000-i,net.minecraft.entity.Entity.RemovalReason.DISCARDED);
        }
        stacks.write();
        return true;
    }
    private boolean checkCosmeticRender(MinecraftClient c) {
        if(cosmetics==null) {
            var perspective=c.options.getPerspective();boolean hidden=c.options.hudHidden;
            int captureWidth=c.getWindow().getWidth(),captureHeight=c.getWindow().getHeight();
            c.getWindow().setWindowedSize(1920,1080);
            var position=new net.minecraft.util.math.Vec3d(c.player.getX(),c.player.getY(),c.player.getZ());
            var velocity=c.player.getVelocity();var pose=c.player.getPose();
            float yaw=c.player.getYaw(),pitch=c.player.getPitch(),bodyYaw=c.player.bodyYaw,headYaw=c.player.headYaw;int age=c.player.age;
            boolean invisible=c.player.isInvisible(),sneak=c.options.sneakKey.isPressed(),noGravity=c.player.hasNoGravity();
            boolean allowFlying=c.player.getAbilities().allowFlying,flying=c.player.getAbilities().flying;
            var mode=c.interactionManager.getCurrentGameMode();
            var head=c.player.getEquippedStack(net.minecraft.entity.EquipmentSlot.HEAD).copy();
            var chest=c.player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST).copy();
            var movementKeys=java.util.List.of(c.options.forwardKey,c.options.backKey,c.options.leftKey,c.options.rightKey,c.options.jumpKey,c.options.sprintKey);
            boolean[] movementDown=new boolean[movementKeys.size()];
            for(int i=0;i<movementKeys.size();i++){movementDown[i]=movementKeys.get(i).isPressed();movementKeys.get(i).setPressed(false);}
            var server=c.getServer();var playerId=c.player.getUuid();
            if(server==null)throw new AssertionError("Cosmetic fixture requires its isolated integrated server");
            double stageX=position.x,stageZ=position.z;
            var stagePosition=new net.minecraft.util.math.Vec3d(stageX,256,stageZ);
            record ServerState(net.minecraft.util.math.Vec3d position,net.minecraft.util.math.Vec3d velocity,
                               float yaw,float pitch,boolean noGravity,boolean allowFlying,boolean flying) {}
            // Keep the real production player above terrain, mobs and animated block/chunk content.
            var placement=server.submit(()->{
                var p=server.getPlayerManager().getPlayer(playerId);
                if(p==null)throw new AssertionError("Cosmetic fixture server player missing");
                var saved=new ServerState(new net.minecraft.util.math.Vec3d(p.getX(),p.getY(),p.getZ()),p.getVelocity(),
                        p.getYaw(),p.getPitch(),p.hasNoGravity(),p.getAbilities().allowFlying,p.getAbilities().flying);
                p.setNoGravity(true);p.getAbilities().allowFlying=true;p.getAbilities().flying=false;
                p.requestTeleport(stageX,256,stageZ);p.setVelocity(0,0,0);
                return saved;
            });
            var expectedPlayer=c.player;var expectedWorld=c.world;
            cosmetics=new CosmeticRenderCheck(new CosmeticRenderCheck.Driver() {
                private CosmeticRenderCheck.Guard guard=CosmeticRenderCheck.Guard.NORMAL;
                private CosmeticVolumeCheck.Angle volumeAngle;
                private java.util.concurrent.CompletableFuture<Void> restoration,modeChange;
                private net.minecraft.world.GameMode requestedMode=mode;
                private long waitingSince=System.nanoTime();
                public boolean ready() {
                    var task=restoration!=null?restoration:modeChange!=null?modeChange:placement;
                    if(!task.isDone()) {
                        if(System.nanoTime()-waitingSince>30_000_000_000L)throw new AssertionError("Cosmetic server fixture timed out");
                        return false;
                    }
                    task.join();
                    // A server task may complete before its game-mode packets reach the real player.
                    if(c.interactionManager.getCurrentGameMode()!=requestedMode || c.player.isSpectator()!=(requestedMode==net.minecraft.world.GameMode.SPECTATOR)) {
                        if(System.nanoTime()-waitingSince>30_000_000_000L)throw new AssertionError("Cosmetic game-mode acknowledgement timed out: "+requestedMode);
                        return false;
                    }
                    return true;
                }
                public void scene(CosmeticRenderCheck.View view,CosmeticRenderCheck.Guard next) {
                    volumeAngle=null;guard=next;c.setScreen(null);c.options.hudHidden=true;
                    c.options.setPerspective(guard==CosmeticRenderCheck.Guard.FIRST_PERSON?net.minecraft.client.option.Perspective.FIRST_PERSON:
                            view==CosmeticRenderCheck.View.FRONT?net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT:net.minecraft.client.option.Perspective.THIRD_PERSON_BACK);
                    var targetMode=guard==CosmeticRenderCheck.Guard.SPECTATOR?net.minecraft.world.GameMode.SPECTATOR:mode;
                    if(requestedMode!=targetMode) {
                        requestedMode=targetMode;waitingSince=System.nanoTime();
                        final var nextMode=targetMode;
                        modeChange=server.submit(()->{
                            var p=server.getPlayerManager().getPlayer(playerId);
                            if(p==null)throw new AssertionError("Cosmetic game-mode server player missing");
                            p.changeGameMode(nextMode);
                        });
                    }
                    c.player.equipStack(net.minecraft.entity.EquipmentSlot.HEAD,guard==CosmeticRenderCheck.Guard.HELMET?new ItemStack(Items.DIAMOND_HELMET):ItemStack.EMPTY);
                    c.player.equipStack(net.minecraft.entity.EquipmentSlot.CHEST,guard==CosmeticRenderCheck.Guard.CHEST?new ItemStack(Items.DIAMOND_CHESTPLATE):
                            guard==CosmeticRenderCheck.Guard.ELYTRA?new ItemStack(Items.ELYTRA):ItemStack.EMPTY);
                    c.player.setInvisible(guard==CosmeticRenderCheck.Guard.INVISIBLE);
                    c.options.sneakKey.setPressed(guard==CosmeticRenderCheck.Guard.CROUCH);
                }
                public void volumeScene(CosmeticVolumeCheck.Angle angle) {
                    scene(angle==CosmeticVolumeCheck.Angle.FRONT?CosmeticRenderCheck.View.FRONT:CosmeticRenderCheck.View.BACK,CosmeticRenderCheck.Guard.NORMAL);
                    volumeAngle=angle;
                }
                public void prepareCostFrame() { c.getInactivityFpsLimiter().onInput(); }
                public int costFrameLimit() { return c.getInactivityFpsLimiter().update(); }
                public String costFrameReason() { return c.getInactivityFpsLimiter().getLimitReason().name(); }
                public boolean frameActive() { return c.player==expectedPlayer&&c.world==expectedWorld&&c.player.isAlive()&&c.currentScreen==null&&c.getOverlay()==null&&c.isWindowFocused()&&!c.isPaused()&&c.options.getPerspective()==net.minecraft.client.option.Perspective.THIRD_PERSON_BACK&&!c.options.getEnableVsync().getValue()&&c.options.getMaxFps().getValue()==260&&c.getWindow().getWidth()==1920&&c.getWindow().getHeight()==1080; }
                public void hold() {
                    // Pin both paired frames and test spectator independently of the invisibility guard.
                    c.player.setInvisible(guard==CosmeticRenderCheck.Guard.INVISIBLE);
                    float look=guard==CosmeticRenderCheck.Guard.LOOK?-20:0,body=guard==CosmeticRenderCheck.Guard.LOOK?140:180,posedHead=180;
                    // Camera still follows player yaw 180; rotate only the rendered head/torso for a real side view.
                    if(volumeAngle==CosmeticVolumeCheck.Angle.SIDE)body=posedHead=90;
                    c.player.setNoGravity(true);c.player.getAbilities().allowFlying=true;c.player.getAbilities().flying=false;
                    c.player.refreshPositionAndAngles(stageX,256,stageZ,180,look);
                    c.player.lastX=c.player.lastRenderX=stageX;c.player.lastY=c.player.lastRenderY=256;c.player.lastZ=c.player.lastRenderZ=stageZ;
                    c.player.lastYaw=180;c.player.lastPitch=look;
                    c.player.age=0;c.player.setVelocity(0,0,0);
                    c.player.setBodyYaw(body);c.player.lastBodyYaw=body;c.player.setHeadYaw(posedHead);c.player.lastHeadYaw=posedHead;
                    c.player.setSneaking(guard==CosmeticRenderCheck.Guard.CROUCH);
                    c.player.setPose(guard==CosmeticRenderCheck.Guard.CROUCH?net.minecraft.entity.EntityPose.CROUCHING:net.minecraft.entity.EntityPose.STANDING);
                    c.player.getState().tick(stagePosition,net.minecraft.util.math.Vec3d.ZERO);
                    c.player.getState().tickMovement(0);c.player.getState().tickMovement(0);c.player.limbAnimator.reset();
                }
                public void capture(String name,Runnable verify) { ScreenshotRecorder.takeScreenshot(c.getFramebuffer(),image->{try(image){image.writeTo(Path.of(name));}catch(IOException e){throw new UncheckedIOException(e);}verify.run();}); }
                public String engine() { return System.getProperty("velow.expected","1.21.11"); }
                public void restore() {
                    var saved=placement.join();requestedMode=mode;waitingSince=System.nanoTime();
                    restoration=server.submit(()->{
                        var p=server.getPlayerManager().getPlayer(playerId);
                        if(p==null)throw new AssertionError("Cosmetic fixture server player lost during restoration");
                        p.changeGameMode(mode);
                        p.setNoGravity(saved.noGravity());p.getAbilities().allowFlying=saved.allowFlying();p.getAbilities().flying=saved.flying();
                        p.requestTeleport(saved.position().x,saved.position().y,saved.position().z);
                        p.setYaw(saved.yaw());p.setPitch(saved.pitch());p.setVelocity(saved.velocity());
                    });
                    c.player.equipStack(net.minecraft.entity.EquipmentSlot.HEAD,head);c.player.equipStack(net.minecraft.entity.EquipmentSlot.CHEST,chest);
                    c.player.setInvisible(invisible);c.options.sneakKey.setPressed(sneak);c.player.setSneaking(sneak);
                    c.player.setPose(pose);c.player.age=age;c.player.setNoGravity(noGravity);
                    c.player.getAbilities().allowFlying=allowFlying;c.player.getAbilities().flying=flying;
                    c.player.refreshPositionAndAngles(position.x,position.y,position.z,yaw,pitch);
                    c.player.lastX=c.player.lastRenderX=position.x;c.player.lastY=c.player.lastRenderY=position.y;c.player.lastZ=c.player.lastRenderZ=position.z;
                    c.player.lastYaw=yaw;c.player.lastPitch=pitch;
                    c.player.setBodyYaw(bodyYaw);c.player.lastBodyYaw=bodyYaw;c.player.setHeadYaw(headYaw);c.player.lastHeadYaw=headYaw;c.player.setVelocity(velocity);
                    c.player.getState().tick(position,velocity);
                    for(int i=0;i<movementKeys.size();i++)movementKeys.get(i).setPressed(movementDown[i]);
                    c.options.setPerspective(perspective);c.options.hudHidden=hidden;
                    c.getWindow().setWindowedSize(captureWidth,captureHeight);
                }
            });
        }
        return cosmetics.tick();
    }

    private boolean checkCrosshair(MinecraftClient c){
        if(crosshair==null){
            var perspective=c.options.getPerspective();boolean hidden=c.options.hudHidden;float pitch=c.player.getPitch();
            crosshair=new CrosshairCheck(new CrosshairCheck.Driver(){
                public void mode(int phase){
                    c.options.setPerspective(phase==8?net.minecraft.client.option.Perspective.THIRD_PERSON_BACK:net.minecraft.client.option.Perspective.FIRST_PERSON);
                    c.options.hudHidden=phase==0 || phase==9;c.player.setPitch(-90);c.setScreen(phase==10?new HubScreen(null):null);
                }
                public int guiWidth(){return c.getWindow().getScaledWidth();}
                public int guiHeight(){return c.getWindow().getScaledHeight();}
                public void capture(String name,Runnable verify){
                    ScreenshotRecorder.takeScreenshot(c.getFramebuffer(),image->{try(image){image.writeTo(Path.of(name));}catch(IOException e){throw new UncheckedIOException(e);}verify.run();});
                }
                public void restore(){c.setScreen(null);c.options.setPerspective(perspective);c.options.hudHidden=hidden;c.player.setPitch(pitch);}
            });
        }
        return crosshair.tick();
    }
    private boolean checkZoom(MinecraftClient c){
        if(zoom==null){
            var renderer=c.gameRenderer;
            var fov=ZoomCheck.method(renderer,"method_3196",net.minecraft.client.render.Camera.class,float.class,boolean.class);
            var key=ZoomCheck.method(c.keyboard,"method_1466",long.class,int.class,KeyInput.class);
            zoom=new ZoomCheck(new ZoomCheck.Driver(){
                public double fov(){return ZoomCheck.readFov(fov,renderer,renderer.getCamera(),1f,true);}
                public int savedFov(){return c.options.getFov().getValue();}
                public void key(int action){ZoomCheck.invoke(key,c.keyboard,c.getWindow().getHandle(),action,new KeyInput(67,0,0));}
                public void menu(boolean open){c.setScreen(open?new HubScreen(null):null);}
            });
        }
        return zoom.tick();
    }
    private static void clickModuleControl(MinecraftClient c,String name){
        var control=button(c.currentScreen,name);var w=c.getWindow();
        var view=MenuViewport.of(w.getFramebufferWidth(),w.getFramebufferHeight(),w.getScaledWidth(),w.getScaledHeight(),VelowClient.LOOK.uiScale());
        double x=control.getX()+control.getWidth()/2.0,y=control.getY()+control.getHeight()/2.0;
        var event=new net.minecraft.client.gui.Click(x*view.scaleX(),y*view.scaleY(),new net.minecraft.client.input.MouseInput(0,0));
        if(x<0 || x>=view.width() || y<0 || y>=view.height() || !c.currentScreen.mouseClicked(event,false))
            throw new AssertionError("Missed module control: "+name);
    }
    private static void checkHomePreference(Screen screen){
        for(int i=0;i<2;i++){
            boolean before=ClientTools.OPTIONS.home();
            press(screen,"Velow home menu · "+(before?"On":"Off"));
            if(ClientTools.OPTIONS.home()==before)throw new AssertionError("Home menu toggle did not change");
            try{
                if(io.github.velowgaw.velow.modules.Modules.load(Path.of("config/velowclient-modules.properties")).home()==before)
                    throw new AssertionError("Home menu preference did not persist");
            }catch(IOException e){throw new UncheckedIOException(e);}
        }
    }
    private static void checkHudDrag(MinecraftClient c){
        var before=ClientTools.OPTIONS.position(Feature.FPS);
        int w=c.getWindow().getScaledWidth(),h=c.getWindow().getScaledHeight();
        var info=new net.minecraft.client.input.MouseInput(0,0);
        var press=new net.minecraft.client.gui.Click(before.pixelX(w,80)+6,before.pixelY(h,22)+6,info);
        if(!c.currentScreen.mouseClicked(press,false))throw new AssertionError("Default top-row HUD cannot be selected");
        var move=new net.minecraft.client.gui.Click(w/3.0,h/2.0,info);
        if(!c.currentScreen.mouseDragged(move,20,20))throw new AssertionError("1.21.11 HUD drag not handled");
        c.currentScreen.mouseReleased(move);
        var after=ClientTools.OPTIONS.position(Feature.FPS);
        if(before.equals(after))throw new AssertionError("HUD position did not change");
        try{
            if(!io.github.velowgaw.velow.modules.Modules.load(Path.of("config/velowclient-modules.properties")).position(Feature.FPS).equals(after))throw new AssertionError("HUD drag not persisted");
        }catch(IOException e){throw new UncheckedIOException(e);}
        press(c.currentScreen,"Grid");press(c.currentScreen,"Snap");
        double rx=after.pixelX(w,80)+77,ry=after.pixelY(h,22)+19;
        var grip=new net.minecraft.client.gui.Click(rx,ry,info);var end=new net.minecraft.client.gui.Click(rx+16,ry+4,info);
        if(!c.currentScreen.mouseClicked(grip,false) || !c.currentScreen.mouseDragged(end,16,4))throw new AssertionError("FPS resize handle not reachable");
        c.currentScreen.mouseReleased(end);HudCheck.resized();
    }
    private static void checkWorld(MinecraftClient c){
        HudCheck.cape(()->{var cape=c.player.getSkin().cape();return cape==null?null:cape.texturePath();});
        for(var feature:Feature.values())if(feature.hud() && ClientTools.lines(feature).length==0)throw new AssertionError("HUD sampler produced no lines: "+feature);
        long originalTime=c.world.getTimeOfDay();
        ClientTools.OPTIONS.set(Feature.DAYLIGHT,true);
        if(Math.floorMod(c.world.getTimeOfDay(),24000)!=6000)throw new AssertionError("Client daylight did not affect the visual clock");
        ClientTools.OPTIONS.set(Feature.DAYLIGHT,false);
        if(c.world.getTimeOfDay()!=originalTime)throw new AssertionError("Disabling daylight did not restore the world clock");
        var pos=c.gameRenderer.getCamera().getCameraPos();
        for(var profile:new Settings.Profile[]{Settings.Profile.VANILLA,Settings.Profile.BOOST}){
            VelowClient.SETTINGS.apply(profile);VelowClient.BUDGET.reset();Optimizer.beginFrame();int accepted=0;
            for(int i=0;i<128;i++){var item=new ItemEntity(c.world,pos.x+6,pos.y,pos.z,new ItemStack(Items.STONE));item.setOnGround(true);item.setVelocity(0,0,0);if(!Optimizer.skip(item,pos.x,pos.y,pos.z))accepted++;}
            if(accepted!=(profile==Settings.Profile.VANILLA?128:1))throw new AssertionError("Coalescing "+profile+": "+accepted);
            var stack = new ItemEntity(c.world,pos.x+8,pos.y,pos.z,new ItemStack(Items.STONE,64));
            stack.setOnGround(true); stack.setVelocity(0,0,0);
            var renderer = (net.minecraft.client.render.entity.ItemEntityRenderer)c.getEntityRenderDispatcher().getRenderer(stack);
            var state = renderer.createRenderState();
            renderer.updateRenderState(stack,state,1f);
            if(state.renderedAmount!=(profile==Settings.Profile.BOOST?2:5) || stack.getStack().getCount()!=64)
                throw new AssertionError("Stack models: "+state.renderedAmount);
            stack.setCustomName(Text.literal("Keep me")); renderer.updateRenderState(stack,state,1f);
            if(state.renderedAmount!=5)throw new AssertionError("Named stack models reduced");
            if(profile==Settings.Profile.BOOST && c.particleManager.addParticle(ParticleTypes.SMOKE,pos.x+36,pos.y,pos.z,0,0,0)!=null)throw new AssertionError("Distant smoke");
            if(c.particleManager.addParticle(ParticleTypes.SMOKE,pos.x+2,pos.y,pos.z,0,0,0)==null)throw new AssertionError("Nearby smoke");
            VelowClient.BUDGET.sample(60,260);
            c.world.addBlockBreakParticles(c.player.getBlockPos().add(30,0,0),net.minecraft.block.Blocks.STONE.getDefaultState());
            VelowClient.BUDGET.sample(60,260);
            if(VelowClient.BUDGET.lastSkipped()!=(profile==Settings.Profile.BOOST?1:0))throw new AssertionError("Moved block-debris hook did not run");
        }
        Text original=Text.literal("Player");
        if(!Badges.tab(original,c.player.getUuid()).getString().contains("\ue001"))throw new AssertionError("Local badge missing");
        VelowClient.SETTINGS.step(Settings.Option.BADGES,1);
        if(Badges.tab(original,c.player.getUuid())!=original)throw new AssertionError("Badge opt-out ignored");
        VelowClient.SETTINGS.step(Settings.Option.BADGES,1);
        checkAmbientDensity(c);
    }
    private static void checkAmbientDensity(MinecraftClient c){
        var pos=c.gameRenderer.getCamera().getCameraPos();
        for(var profile:new Settings.Profile[]{Settings.Profile.VANILLA,Settings.Profile.BOOST}){
            VelowClient.SETTINGS.apply(profile);VelowClient.BUDGET.reset();VelowClient.BUDGET.beginTick();
            int ambient=0,nearby=0,combat=0;
            for(int i=0;i<64;i++){
                if(c.particleManager.addParticle(ParticleTypes.SMOKE,pos.x+6,pos.y,pos.z,0,0,0)!=null)ambient++;
                if(c.particleManager.addParticle(ParticleTypes.SMOKE,pos.x+2,pos.y,pos.z,0,0,0)!=null)nearby++;
                if(c.particleManager.addParticle(ParticleTypes.CRIT,pos.x+6,pos.y,pos.z,0,0,0)!=null)combat++;
            }
            if(ambient!=(profile==Settings.Profile.VANILLA?64:1) || nearby!=64 || combat!=64)
                throw new AssertionError("Ambient density "+profile+": "+ambient+"/"+nearby+"/"+combat);
        }
        ParticleBenchmark.run("1.21.11",()->{
            int accepted=0;
            for(int i=0;i<64;i++)if(c.particleManager.addParticle(ParticleTypes.SMOKE,pos.x+6,pos.y,pos.z,0,0,0)!=null)accepted++;
            return accepted;
        });
    }
    private void capture(MinecraftClient c,String name){
        ScreenshotRecorder.takeScreenshot(c.getFramebuffer(),image->{try(image){image.writeTo(Path.of(name));captures++;}catch(IOException e){throw new UncheckedIOException(e);}});
    }
    private static PressableWidget button(Screen s,String text){return s.children().stream().filter(PressableWidget.class::isInstance).map(PressableWidget.class::cast).filter(b->b.getMessage().getString().equals(text)).findFirst().orElseThrow(()->new AssertionError("Missing control: "+text));}
    private static void press(Screen s,String text){button(s,text).onPress(new KeyInput(257,0,0));}
}


