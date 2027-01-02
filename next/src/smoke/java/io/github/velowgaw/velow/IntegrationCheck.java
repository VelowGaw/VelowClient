package io.github.velowgaw.velow;

import io.github.velowgaw.velow.trace.StackBudgetTrace;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.velowgaw.velow.ui.VelowScreen;
import io.github.velowgaw.velow.ui.MenuLayout;
import io.github.velowgaw.velow.ui.MenuViewport;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** CI-only, separate production test mod. Never packaged with the engine. */
public final class IntegrationCheck implements ClientModInitializer {
    private boolean uiResizeWaiting;
    private volatile boolean uiResizeProbePending;
    private volatile int uiResizeReadbacks;
    private int uiResizeWidth,uiResizeHeight;
    private long uiResizeStarted,uiResizeGeneration;
    private net.minecraft.client.gui.screens.Screen uiResizeScreen;
    private int tick,shown,worldTicks,captures,homeTicks,moduleTicks,editorTicks,zoomSettingsTicks,crosshairSettingsTicks;
    private HudCheck hud;
    private boolean checkedModules,checkedZoomSettings,checkedCrosshairSettings,checkedWorld;
    private ZoomCheck zoom;
    private CrosshairCheck crosshair;
    private CosmeticRenderCheck cosmetics;
    private StackRenderScene stacks;
    private boolean diagnosticPrepared;
    private int diagnosticReadyTicks;
    private int sidebarReadyTicks;
    private boolean sidebarStarted;
    private static final String DEBRIS_CHECK = "Native debris UI, queue counts, close range and tick reset passed";
    private boolean opened,creating,started,done;
    @Override public void onInitializeClient() {
        if (!"true".equals(System.getenv("GITHUB_ACTIONS")) || FabricLoader.getInstance().isDevelopmentEnvironment()) throw new AssertionError("Production CI only");
        var loader = FabricLoader.getInstance();
        var root = loader.getModContainer("velowclient").orElseThrow();
        var engine = loader.getModContainer("velowclient_engine").orElseThrow();
        if (!engine.getMetadata().getVersion().getFriendlyString().equals(root.getMetadata().getVersion().getFriendlyString() + "-mc.26.3")
                || !engine.getContainingMod().orElseThrow().equals(root) || root.getContainedMods().size() != 1)
            throw new AssertionError("Expected only the matching 26.3 engine from the universal JAR");
        if (Boolean.getBoolean("velow.menuBenchmark")) { MenuBenchmark.start(); return; }
        if(System.getProperty("velow.peers")!=null){new PeerCheck().start();return;}
        ClientTickEvents.START_CLIENT_TICK.register(game->StackBudgetTrace.event("CLIENT_TICK.START"));
        ClientTickEvents.END_CLIENT_TICK.register(game->StackBudgetTrace.event("CLIENT_TICK.END_BEFORE_TEST"));
        ClientTickEvents.END_CLIENT_TICK.register(game->{
            try{tick(game);}
            catch(RuntimeException|Error failure){StackBudgetTrace.failed(game,failure);throw failure;}
        });
        net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(
                net.minecraft.resources.Identifier.fromNamespaceAndPath("velowtest","stack_scene"),(g,delta)->{
                    if(stacks!=null){
                        StackBudgetTrace.event("HUD.HEAD");
                        try{stacks.record();}
                        catch(RuntimeException|Error failure){StackBudgetTrace.failed(Minecraft.getInstance(),failure);throw failure;}
                        finally{StackBudgetTrace.event("HUD.RETURN");}
                    }
                });
    }
    private void tick(Minecraft game) {
        if (done) return;
        if (++tick > (StackRenderScene.diagnosticsRequested()?60000:3600+CosmeticRenderCheck.RENDER_TICK_BUDGET+CosmeticVolumeCheck.TICK_BUDGET+CosmeticRenderCheck.STAGE_WARMUP_TICKS+CosmeticRenderCheck.STAGE_CONVERGENCE_TICK_BUDGET)) throw new AssertionError("26.3 timeout: " + game.gui.screen());
        if (game.gui.overlay() != null) return;
        if (!uiResizeReady(game)) return;
        if(StackRenderScene.diagnosticsRequested()){
            diagnosticTick(game);
            return;
        }
        if(hud==null)hud=new HudCheck();
        if(hud.recording()){
            hud.record(()->game.gui.setScreen(new VelowScreen(null)),()->game.gui.setScreen(null),
                    name->press(game.gui.screen(),name),name->clickModuleControl(game,name),name->capture(game,name));
            return;
        }
        if(crosshair!=null && !crosshair.done()){crosshair.tick();return;}
        if(cosmetics!=null && !cosmetics.done()){cosmetics.tick();return;}
        var screen = game.gui.screen();
        if (!opened && (screen instanceof TitleScreen || screen instanceof io.github.velowgaw.velow.ui.HomeScreen || screen instanceof io.github.velowgaw.velow.ui.LibraryScreen)) {
            if(!hud.home(++homeTicks,name->clickModuleControl(game,name),name->capture(game,name),()->game.gui.screen(),
                    size->{int old=game.options.guiScale().get();game.options.guiScale().set(size);game.resizeGui();return old;},
                    ()->resizeUi(game,1280,720),()->resizeUi(game,1920,1080)))return;
            for (var option : Settings.Option.values()) if (VelowClient.SETTINGS.enabled(option) != (option == Settings.Option.BADGES))
                throw new AssertionError("Fresh setting: " + option);
            game.getWindow().setWindowed(1920,1080);
            press(screen,"VelowClient");
            if (!(game.gui.screen() instanceof VelowScreen)) throw new AssertionError("Menu shortcut did not open panel");
            opened = true;
        } else if (!creating && screen instanceof VelowScreen) {
            shown++;
            if (shown == 5) {
                checkUiSize(game); checkGuiScale(game,1); checkGuiScale(game,3); checkGuiScale(game,2);
            }
            if (shown == 10) {
                press(screen,"Search settings...");
                for (char letter : "ambient".toCharArray()) screen.charTyped(new net.minecraft.client.input.CharacterEvent(letter));
                button(screen,"Ambient particles");
                if (screen.children().stream().anyMatch(c -> c instanceof AbstractButton b && b.getMessage().getString().equals("TAB logo")))
                    throw new AssertionError("Search did not filter unrelated settings");
            }
            if (shown == 15) capture(game,"search.png");
            if (shown == 20) {
                screen.keyPressed(new KeyEvent(InputConstants.KEY_ESCAPE,0,0)); press(screen,"Optimizer");
                press(screen,"Chunk pacing");
                if (VelowClient.SETTINGS.enabled(Settings.Option.CHUNKS)) throw new AssertionError("Unavailable option changed");
            }
            if (shown == 25) capture(game,"optimizer.png");
            if (shown == 30) press(screen,"Players");
            if (shown == 35) capture(game,"players.png");
            if (shown == 40) press(screen,"Style");
            if (shown >= 45 && shown < 85 && shown % 5 == 0) {
                var theme = Appearance.Theme.values()[(shown - 45) / 5];
                press(screen,theme.name().substring(0,1) + theme.name().substring(1).toLowerCase(java.util.Locale.ROOT));
            }
            if (shown >= 47 && shown < 87 && (shown - 47) % 5 == 0) capture(game,"theme-" + VelowClient.LOOK.theme().name().toLowerCase(java.util.Locale.ROOT) + ".png");
            if (shown == 85) {
                press(screen,"Slate"); press(screen,"Preset"); press(screen,"Mobile");
                if (VelowClient.BUDGET.cap(120,true,false) != 45) throw new AssertionError("Mobile cap");
                press(screen,"Reset Defaults");
                if (!VelowClient.SETTINGS.matches(Settings.Profile.VANILLA) || VelowClient.LOOK.theme() != Appearance.Theme.SLATE
                        || !VelowClient.SETTINGS.enabled(Settings.Option.BADGES)) throw new AssertionError("Reset defaults");
                press(screen,"Players"); game.getWindow().setWindowed(720,480);
            }
            if (shown == 90) {capture(game,"players-compact.png");game.getWindow().setWindowed(1920,1080);}
            if (shown == 91 && !checkedModules) {
                if (!sidebarStarted) {
                    // SDL window changes are asynchronous; wait for the resized menu to paint before input.
                    if (game.getWindow().getWidth()!=1920 || game.getWindow().getHeight()!=1080) {
                        sidebarReadyTicks=0;shown--;return;
                    }
                    if (sidebarReadyTicks++==0) game.resizeGui();
                    if (sidebarReadyTicks<7) {shown--;return;}
                    sidebarStarted=true;
                }
                if (!hud.sidebar(name->{
                            clickUi(game,name);
                            if (name.equals("HUD") && !(game.gui.screen() instanceof io.github.velowgaw.velow.ui.HudEditorScreen))
                                throw new AssertionError("HUD click did not open editor: "+game.gui.screen());
                        },name->{
                            press(game.gui.screen(),name);
                            if (name.equals("Done") && !(game.gui.screen() instanceof VelowScreen))
                                throw new AssertionError("HUD Done did not return to workspace: "+game.gui.screen());
                        },name->capture(game,name),name->button(game.gui.screen(),name).getY(),
                        ()->resizeUi(game,1280,720),()->resizeUi(game,1920,1080))) {
                    shown--;return;
                }
            }
            if (shown == 95) { game.getWindow().setWindowed(1280,720); press(screen,"Optimizer"); }
            if (shown == 100) {
                capture(game,"reset.png");
                creating = true; shift(game);
            }
        } else if (screen instanceof io.github.velowgaw.velow.ui.HubScreen hub) {
            if(++moduleTicks==1){
                for(var f:io.github.velowgaw.velow.modules.Modules.Feature.values())if(ClientTools.OPTIONS.enabled(f))throw new AssertionError("Unexpected module default: "+f);
                press(hub,"FPS");press(hub,"Coordinates");press(hub,"Auto sprint");
                VelowClient.SETTINGS.apply(Settings.Profile.MOBILE);
                if(!ClientTools.OPTIONS.enabled(io.github.velowgaw.velow.modules.Modules.Feature.FPS)
                        || ClientTools.OPTIONS.enabled(io.github.velowgaw.velow.modules.Modules.Feature.AUTO_GG))throw new AssertionError("Profile changed module consent");
                VelowClient.SETTINGS.apply(Settings.Profile.VANILLA);
                checkHomePreference(hub);
            }
            if(moduleTicks==5){
                if(!hud.modulesGallery(name->capture(game,name),()->resizeUi(game,1280,720),
                        ()->resizeUi(game,1920,1080))){moduleTicks--;return;}
                clickModuleControl(game,"Settings · Coordinates");
            }
            if(moduleTicks==6){clickModuleControl(game,"↓");clickModuleControl(game,"Settings · Keystrokes");}
            if(moduleTicks==7){clickModuleControl(game,"Comfort");clickModuleControl(game,"Settings · Zoom");}
            if(moduleTicks==8)clickModuleControl(game,"Settings · Crosshair");
            if(moduleTicks==9)press(hub,"Edit HUD layout");
            if(moduleTicks==10 && checkedModules)hub.onClose();
        } else if(screen instanceof io.github.velowgaw.velow.ui.ModuleSettingsScreen page && page.feature().hud()){
            hud.settings(page.feature(),name->clickModuleControl(game,name),
                    text->{for(char letter:text.toCharArray())game.gui.screen().charTyped(new net.minecraft.client.input.CharacterEvent(letter));},name->capture(game,name));
        } else if(screen instanceof io.github.velowgaw.velow.ui.ModuleSettingsScreen settings
                && settings.feature()==io.github.velowgaw.velow.modules.Modules.Feature.ZOOM){
            if(++zoomSettingsTicks==1){
                ZoomCheck.editSettings(name->clickModuleControl(game,name));
                int scale=game.options.guiScale().get();
                for(int size:new int[]{1,3}){
                    game.options.guiScale().set(size);game.resizeGui();
                    clickModuleControl(game,"Increase zoom factor");clickModuleControl(game,"Decrease zoom factor");
                    ZoomCheck.settings(3.5,false,true);
                }
                game.options.guiScale().set(scale);game.resizeGui();
                clickModuleControl(game,"Close");clickModuleControl(game,"Settings · Zoom");
                ZoomCheck.settings(3.5,false,true);
            }
            if(zoomSettingsTicks==5)capture(game,"zoom-settings.png");
            if(zoomSettingsTicks==6){ZoomCheck.resetSettings(name->clickModuleControl(game,name));checkedZoomSettings=true;clickModuleControl(game,"Close");}
        } else if(screen instanceof io.github.velowgaw.velow.ui.ModuleSettingsScreen){
            if(++crosshairSettingsTicks==1){
                CrosshairCheck.editSettings(name->clickModuleControl(game,name),text->{for(char letter:text.toCharArray())game.gui.screen().charTyped(new net.minecraft.client.input.CharacterEvent(letter));});
                clickModuleControl(game,"Shape");int scale=game.options.guiScale().get();
                for(int size:new int[]{1,3}){
                    game.options.guiScale().set(size);game.resizeGui();
                    clickModuleControl(game,"Increase crosshair size");clickModuleControl(game,"Decrease crosshair size");
                }
                game.options.guiScale().set(scale);game.resizeGui();
                clickModuleControl(game,"Close");clickModuleControl(game,"Settings · Crosshair");
                CrosshairCheck.settings(io.github.velowgaw.velow.modules.CrosshairSettings.Style.SQUARE,7,1.5,3,0x18d25a);
                clickModuleControl(game,"Color");
            }
            if(crosshairSettingsTicks==5)capture(game,"crosshair-settings.png");
            if(crosshairSettingsTicks==6){CrosshairCheck.resetSettings(name->clickModuleControl(game,name));checkedCrosshairSettings=true;clickModuleControl(game,"Close");}
        } else if(screen instanceof io.github.velowgaw.velow.ui.HudEditorScreen editor){
            if(editorTicks++==0){checkHudDrag(game);HudCheck.scaleControls(name->press(editor,name));return;}
            if(editor.paintedFrames()>=4){capture(game,"hud-editor.png");checkedModules=true;editor.onClose();}
        } else if (creating && !started && (screen instanceof TitleScreen || screen instanceof io.github.velowgaw.velow.ui.HomeScreen)) {
            started = true;
            CreateWorldScreen.openFresh(game,() -> game.gui.setScreen(screen));
        } else if (screen instanceof CreateWorldScreen create) {
            createWorld(create);
        } else if (game.level != null && game.player != null && screen == null) {
            if(++worldTicks==5)for(var feature:io.github.velowgaw.velow.modules.Modules.Feature.values())if(feature.hud())ClientTools.OPTIONS.set(feature,true);
            if(worldTicks>=20 && !checkZoom(game))return;
            if(worldTicks>=20 && !checkCrosshair(game))return;
            if(worldTicks>=20 && !checkCosmeticRender(game))return;
            if (worldTicks < 40) return;
            if(!hud.gallery(name->capture(game,name),()->resizeUi(game,1920,1080),()->resizeUi(game,1280,720)))return;
            if(!checkedWorld && !hud.gameplay(name->capture(game,name)))return;
            if(!checkedModules || !checkedZoomSettings || !checkedCrosshairSettings)throw new AssertionError("Module workspace, zoom or crosshair settings not tested");
            if(!checkedWorld){checkWorld(game);capture(game,"hud.png");checkedWorld=true;return;}
            if (captures < 18) return;
            if(!stackScene(game))return;
            try { Files.writeString(Path.of("world-check.txt"),"Java " + Runtime.version().feature() + "\nEngine 26.3\nUI search, reset and tap access passed\nIndependent UI size, persisted resize/reset and GUI-scale 1/3 click mapping passed\nNative world, item coalescing and particles passed\n2.0 home, module defaults, profile isolation, HUD editor and gameplay HUD passed\nAll opt-in HUD samplers and client daylight passed\nAmbient particle density and close/combat safeguards passed\n"+ZoomCheck.EVIDENCE+"\n"+CrosshairCheck.EVIDENCE+"\n"+DEBRIS_CHECK+"\n"+HudCheck.EVIDENCE+"\n"+HudCheck.MENU+"\n"+CosmeticRenderCheck.EVIDENCE+"\n"+HudCheck.WARDROBE+"\n"); }
            catch (IOException e) { throw new UncheckedIOException(e); }
            done = true; game.stop();
        }
    }
    static void createWorld(CreateWorldScreen create){
        var ui = create.getUiState();
        ui.setName("Velow CI"); ui.setSeed("147"); ui.setGenerateStructures(false); ui.setDifficulty(Difficulty.PEACEFUL);
        ui.setWorldType(ui.getNormalPresetList().stream().filter(t -> t.preset() != null && t.preset().is(WorldPresets.FLAT)).findFirst().orElseThrow());
        press(create,net.minecraft.network.chat.Component.translatable("selectWorld.create").getString());
    }
    /** Matched diagnostics enter the same scene directly on both pinned and current JARs. */
    private void diagnosticTick(Minecraft game){
        var screen=game.gui.screen();
        if(game.level!=null && game.player!=null && screen==null){
            if(++worldTicks<30)return;
            if(stackScene(game)){StackBudgetTrace.finished(game);done=true;game.stop();}
            return;
        }
        if(!creating && (screen instanceof TitleScreen || screen instanceof io.github.velowgaw.velow.ui.HomeScreen)){
            creating=true;
            game.getWindow().setWindowed(720,480);
            game.options.renderDistance().set(3);
            game.options.simulationDistance().set(5);
            CreateWorldScreen.openFresh(game,()->game.gui.setScreen(screen));
        }else if(screen instanceof CreateWorldScreen create)createWorld(create);
    }

    private boolean stackScene(Minecraft game) {
        var limiter=game.getFramerateLimitTracker();
        if(stacks==null)System.out.println("Before active scene: "+limiter.getThrottleReason()+" / "+limiter.getFramerateLimit());
        limiter.onInputReceived();
        if(StackRenderScene.diagnosticsRequested()&&stacks==null){
            if(!diagnosticPrepared){
                game.options.enableVsync().set(false);game.options.framerateLimit().set(260);
                game.options.renderDistance().set(3);game.options.simulationDistance().set(5);
                game.options.guiScale().set(2);game.getWindow().setWindowed(1920,1080);game.resizeGui();
                diagnosticPrepared=true;
                return false;
            }
            if(!diagnosticActive(game)||game.getWindow().getWidth()!=1920||game.getWindow().getHeight()!=1080){
                diagnosticReadyTicks=0;return false;
            }
            if(++diagnosticReadyTicks<20)return false;
        }
        if(stacks==null) {
            game.options.enableVsync().set(false); game.options.framerateLimit().set(260);
            System.out.println("Active scene: "+limiter.getThrottleReason()+" / "+limiter.getFramerateLimit());
            if(limiter.getFramerateLimit()!=260)throw new AssertionError("Stack scene is throttled");
            var pos=game.gameRenderer.mainCamera().position().add(game.player.getViewVector(1).scale(8));
            for(int i=0;i<StackRenderScene.ITEMS;i++) {
                var item=new ItemEntity(game.level,pos.x,pos.y-.3,pos.z,new ItemStack(Items.STONE,64)) {
                    @Override public void tick() { } // Keep the same resting pose in all four phases.
                };
                item.setId(-2000-i); item.setDeltaMovement(0,0,0); item.setOnGround(true);
                game.level.addEntity(item);
            }
            stacks=StackRenderScene.diagnosticsRequested()?new StackRenderScene(false,diagnosticProbe(game)):new StackRenderScene();
            return false;
        }
        if(!stacks.done())return false;
        if(StackRenderScene.diagnosticsRequested())StackBudgetTrace.beforeCleanup(game);
        for(int i=0;i<StackRenderScene.ITEMS;i++) {
            if(!(game.level.getEntity(-2000-i) instanceof ItemEntity item) || item.getItem().getCount()!=64)
                throw new AssertionError("Lost stack or changed item count: "+i);
            game.level.removeEntity(-2000-i,net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
        }
        stacks.write();
        return true;
    }
    private void resizeUi(Minecraft game,int width,int height) {
        uiResizeWidth=width;uiResizeHeight=height;
        uiResizeScreen=game.gui.screen();
        uiResizeStarted=System.nanoTime();uiResizeGeneration++;
        uiResizeReadbacks=0;uiResizeProbePending=false;uiResizeWaiting=true;
        game.getWindow().setWindowed(width,height);
    }
    private boolean uiResizeReady(Minecraft game) {
        if(!uiResizeWaiting)return true;
        if(System.nanoTime()-uiResizeStarted>15_000_000_000L)
            throw new AssertionError("Native UI resize did not produce painted "+uiResizeWidth+"x"+uiResizeHeight+" frames");
        var window=game.getWindow();var screen=game.gui.screen();
        boolean sized=window.getWidth()==uiResizeWidth && window.getHeight()==uiResizeHeight
                && screen==uiResizeScreen
                && (screen==null || (screen.width==window.getGuiScaledWidth() && screen.height==window.getGuiScaledHeight()));
        if(!sized){uiResizeReadbacks=0;return false;}
        if(uiResizeReadbacks>=2){uiResizeWaiting=false;return true;}
        if(!uiResizeProbePending){
            uiResizeProbePending=true;long generation=uiResizeGeneration;
            int width=uiResizeWidth,height=uiResizeHeight;
            Screenshot.takeScreenshot(game.gameRenderer.mainRenderTarget(),image->{
                try(image){
                    if(generation!=uiResizeGeneration)return;
                    boolean ready=image.getWidth()==width && image.getHeight()==height && game.gui.screen()==uiResizeScreen;
                    uiResizeReadbacks=ready?uiResizeReadbacks+1:0;
                    uiResizeProbePending=false;
                }
            });
        }
        return false;
    }

    private boolean checkCosmeticRender(Minecraft game) {
        if(cosmetics==null) {
            var camera=game.options.getCameraType();boolean hidden=game.gui.hud.isHidden();
            int captureWidth=game.getWindow().getWidth(),captureHeight=game.getWindow().getHeight();
            game.getWindow().setWindowed(1920,1080);
            var position=game.player.position();var velocity=game.player.getDeltaMovement();var pose=game.player.getPose();
            float yaw=game.player.getYRot(),pitch=game.player.getXRot(),bodyYaw=game.player.yBodyRot,headYaw=game.player.yHeadRot;int age=game.player.tickCount;
            boolean invisible=game.player.isInvisible(),sneak=game.options.keyShift.isDown(),noGravity=game.player.isNoGravity();
            boolean allowFlying=game.player.getAbilities().mayfly,flying=game.player.getAbilities().flying;
            var mode=game.gameMode.getPlayerMode();
            var head=game.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).copy();
            var chest=game.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).copy();
            var movementKeys=java.util.List.of(game.options.keyUp,game.options.keyDown,game.options.keyLeft,game.options.keyRight,game.options.keyJump,game.options.keySprint);
            boolean[] movementDown=new boolean[movementKeys.size()];
            for(int i=0;i<movementKeys.size();i++){movementDown[i]=movementKeys.get(i).isDown();movementKeys.get(i).setDown(false);}
            var server=game.getSingleplayerServer();var playerId=game.player.getUUID();
            if(server==null)throw new AssertionError("Cosmetic fixture requires its isolated integrated server");
            double stageX=position.x,stageZ=position.z;
            var stagePosition=new net.minecraft.world.phys.Vec3(stageX,256,stageZ);
            record ServerState(net.minecraft.world.phys.Vec3 position,net.minecraft.world.phys.Vec3 velocity,
                               float yaw,float pitch,boolean noGravity,boolean allowFlying,boolean flying) {}
            // Keep the real production player above terrain, mobs and animated block/chunk content.
            var placement=server.submit(()->{
                var p=server.getPlayerList().getPlayer(playerId);
                if(p==null)throw new AssertionError("Cosmetic fixture server player missing");
                var saved=new ServerState(p.position(),p.getDeltaMovement(),p.getYRot(),p.getXRot(),
                        p.isNoGravity(),p.getAbilities().mayfly,p.getAbilities().flying);
                p.setNoGravity(true);p.getAbilities().mayfly=true;p.getAbilities().flying=false;
                p.teleportTo(stageX,256,stageZ);p.setDeltaMovement(0,0,0);
                return saved;
            });
            cosmetics=new CosmeticRenderCheck(new CosmeticRenderCheck.Driver() {
                private CosmeticRenderCheck.Guard guard=CosmeticRenderCheck.Guard.NORMAL;
                private CosmeticVolumeCheck.Angle volumeAngle;
                private java.util.concurrent.CompletableFuture<Void> restoration,modeChange;
                private net.minecraft.world.level.GameType requestedMode=mode;
                private long waitingSince=System.nanoTime();
                public boolean ready() {
                    var task=restoration!=null?restoration:modeChange!=null?modeChange:placement;
                    if(!task.isDone()) {
                        if(System.nanoTime()-waitingSince>30_000_000_000L)throw new AssertionError("Cosmetic server fixture timed out");
                        return false;
                    }
                    task.join();
                    // A server task may complete before its game-mode packets reach the real player.
                    if(game.gameMode.getPlayerMode()!=requestedMode || game.player.isSpectator()!=(requestedMode==net.minecraft.world.level.GameType.SPECTATOR)) {
                        if(System.nanoTime()-waitingSince>30_000_000_000L)throw new AssertionError("Cosmetic game-mode acknowledgement timed out: "+requestedMode);
                        return false;
                    }
                    return true;
                }
                public void scene(CosmeticRenderCheck.View view,CosmeticRenderCheck.Guard next) {
                    volumeAngle=null;guard=next;game.gui.setScreen(null);CrosshairCheck.nativeHidden(game.gui.hud,true);
                    game.options.setCameraType(guard==CosmeticRenderCheck.Guard.FIRST_PERSON?net.minecraft.client.CameraType.FIRST_PERSON:
                            view==CosmeticRenderCheck.View.FRONT?net.minecraft.client.CameraType.THIRD_PERSON_FRONT:net.minecraft.client.CameraType.THIRD_PERSON_BACK);
                    var targetMode=guard==CosmeticRenderCheck.Guard.SPECTATOR?net.minecraft.world.level.GameType.SPECTATOR:mode;
                    if(requestedMode!=targetMode) {
                        requestedMode=targetMode;waitingSince=System.nanoTime();
                        final var nextMode=targetMode;
                        modeChange=server.submit(()->{
                            var p=server.getPlayerList().getPlayer(playerId);
                            if(p==null)throw new AssertionError("Cosmetic game-mode server player missing");
                            p.setGameMode(nextMode);
                        });
                    }
                    game.player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,guard==CosmeticRenderCheck.Guard.HELMET?new ItemStack(Items.DIAMOND_HELMET):ItemStack.EMPTY);
                    game.player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST,guard==CosmeticRenderCheck.Guard.CHEST?new ItemStack(Items.DIAMOND_CHESTPLATE):
                            guard==CosmeticRenderCheck.Guard.ELYTRA?new ItemStack(Items.ELYTRA):ItemStack.EMPTY);
                    game.player.setInvisible(guard==CosmeticRenderCheck.Guard.INVISIBLE);
                    game.options.keyShift.setDown(guard==CosmeticRenderCheck.Guard.CROUCH);
                }
                public void volumeScene(CosmeticVolumeCheck.Angle angle) {
                    scene(angle==CosmeticVolumeCheck.Angle.FRONT?CosmeticRenderCheck.View.FRONT:CosmeticRenderCheck.View.BACK,CosmeticRenderCheck.Guard.NORMAL);
                    volumeAngle=angle;
                }
                public void hold() {
                    // Pin both paired frames and test spectator independently of the invisibility guard.
                    game.player.setInvisible(guard==CosmeticRenderCheck.Guard.INVISIBLE);
                    float look=guard==CosmeticRenderCheck.Guard.LOOK?-20:0,body=guard==CosmeticRenderCheck.Guard.LOOK?140:180,posedHead=180;
                    // Camera still follows player yaw 180; rotate only the rendered head/torso for a real side view.
                    if(volumeAngle==CosmeticVolumeCheck.Angle.SIDE)body=posedHead=90;
                    game.player.setNoGravity(true);game.player.getAbilities().mayfly=true;game.player.getAbilities().flying=false;
                    game.player.setPos(stagePosition);game.player.setYRot(180);game.player.setXRot(look);game.player.setOldPosAndRot();
                    game.player.tickCount=0;game.player.setDeltaMovement(0,0,0);
                    game.player.setYBodyRot(body);game.player.yBodyRotO=body;game.player.setYHeadRot(posedHead);game.player.yHeadRotO=posedHead;
                    game.player.setShiftKeyDown(guard==CosmeticRenderCheck.Guard.CROUCH);
                    game.player.setPose(guard==CosmeticRenderCheck.Guard.CROUCH?net.minecraft.world.entity.Pose.CROUCHING:net.minecraft.world.entity.Pose.STANDING);
                    game.player.avatarState().tick(stagePosition,net.minecraft.world.phys.Vec3.ZERO);
                    game.player.avatarState().resetBob();game.player.avatarState().resetBob();game.player.walkAnimation.stop();
                }
                public void capture(String name,Runnable verify) {
                    Screenshot.takeScreenshot(game.gameRenderer.mainRenderTarget(),image->{try(image){image.writeToFile(Path.of(name));}catch(IOException e){throw new UncheckedIOException(e);}verify.run();});
                }
                public java.util.Map<String,Object> snapshot() {
                    var result=new java.util.LinkedHashMap<String,Object>();
                    result.put("requestedMode",requestedMode.name());result.put("acknowledgedMode",game.gameMode.getPlayerMode().name());
                    result.put("guard",guard.name());result.put("pose",game.player.getPose().name());
                    result.put("spectator",game.player.isSpectator());result.put("invisible",game.player.isInvisible());
                    result.put("position",java.util.List.of(game.player.getX(),game.player.getY(),game.player.getZ()));
                    result.put("rotation",java.util.List.of(game.player.getYRot(),game.player.getXRot(),game.player.yBodyRot,game.player.yHeadRot));
                    result.put("velocity",java.util.List.of(game.player.getDeltaMovement().x,game.player.getDeltaMovement().y,game.player.getDeltaMovement().z));
                    result.put("client",cosmeticWorldSnapshot(game.level,game.player.blockPosition()));
                    try {
                        result.put("server",server.submit(()->{
                            var p=server.getPlayerList().getPlayer(playerId);
                            if(p==null)return java.util.Map.<String,Object>of("missingPlayer",true);
                            return cosmeticWorldSnapshot(p.level(),p.blockPosition());
                        }).get(5,java.util.concurrent.TimeUnit.SECONDS));
                    } catch(InterruptedException failure) {
                        Thread.currentThread().interrupt();result.put("server",java.util.Map.of("snapshotError",failure.toString()));
                    } catch(java.util.concurrent.ExecutionException|java.util.concurrent.TimeoutException failure) {
                        result.put("server",java.util.Map.of("snapshotError",failure.toString()));
                    }
                    return result;
                }
                public String engine() { return "26.3"; }
                public void restore() {
                    var saved=placement.join();requestedMode=mode;waitingSince=System.nanoTime();
                    restoration=server.submit(()->{
                        var p=server.getPlayerList().getPlayer(playerId);
                        if(p==null)throw new AssertionError("Cosmetic fixture server player lost during restoration");
                        p.setGameMode(mode);
                        p.setNoGravity(saved.noGravity());p.getAbilities().mayfly=saved.allowFlying();p.getAbilities().flying=saved.flying();
                        p.teleportTo(saved.position().x,saved.position().y,saved.position().z);
                        p.setYRot(saved.yaw());p.setXRot(saved.pitch());p.setDeltaMovement(saved.velocity());
                    });
                    game.player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,head);game.player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST,chest);
                    game.player.setInvisible(invisible);game.options.keyShift.setDown(sneak);game.player.setShiftKeyDown(sneak);
                    game.player.setPose(pose);game.player.tickCount=age;game.player.setNoGravity(noGravity);
                    game.player.getAbilities().mayfly=allowFlying;game.player.getAbilities().flying=flying;
                    game.player.setPos(position);game.player.setYRot(yaw);game.player.setXRot(pitch);game.player.setOldPosAndRot();
                    game.player.setYBodyRot(bodyYaw);game.player.yBodyRotO=bodyYaw;game.player.setYHeadRot(headYaw);game.player.yHeadRotO=headYaw;game.player.setDeltaMovement(velocity);
                    game.player.avatarState().tick(position,velocity);
                    for(int i=0;i<movementKeys.size();i++)movementKeys.get(i).setDown(movementDown[i]);
                    game.options.setCameraType(camera);CrosshairCheck.nativeHidden(game.gui.hud,hidden);
                    game.getWindow().setWindowed(captureWidth,captureHeight);
                }
            });
        }
        return cosmetics.tick();
    }

    /** Native API probing is diagnostic-only; unsupported getters are explicit, never fabricated values. */
    private static java.util.Map<String,Object> cosmeticWorldSnapshot(Object world,BlockPos position) {
        var row=new java.util.LinkedHashMap<String,Object>();
        row.put("class",world.getClass().getName());
        row.put("gameTime",cosmeticWorldValue(world,"getGameTime"));
        row.put("dayTime",cosmeticWorldValue(world,"getDayTime"));
        row.put("overworldClockTime",cosmeticWorldValue(world,"getOverworldClockTime"));
        row.put("rain",cosmeticWorldValue(world,"getRainLevel",new Class<?>[]{float.class},new Object[]{1f}));
        row.put("thunder",cosmeticWorldValue(world,"getThunderLevel",new Class<?>[]{float.class},new Object[]{1f}));
        row.put("skyDarken",cosmeticWorldValue(world,"getSkyDarken"));
        row.put("skyLight",cosmeticWorldValue(world,"getBrightness",new Class<?>[]{net.minecraft.world.level.LightLayer.class,BlockPos.class},new Object[]{net.minecraft.world.level.LightLayer.SKY,position}));
        row.put("blockLight",cosmeticWorldValue(world,"getBrightness",new Class<?>[]{net.minecraft.world.level.LightLayer.class,BlockPos.class},new Object[]{net.minecraft.world.level.LightLayer.BLOCK,position}));
        return row;
    }
    private static Object cosmeticWorldValue(Object world,String name) {
        return cosmeticWorldValue(world,name,new Class<?>[0],new Object[0]);
    }
    private static Object cosmeticWorldValue(Object world,String name,Class<?>[] parameters,Object[] arguments) {
        try { return world.getClass().getMethod(name,parameters).invoke(world,arguments); }
        catch(ReflectiveOperationException|SecurityException failure) { return java.util.Map.of("unavailable",failure.getClass().getSimpleName(),"method",name); }
    }
    private boolean checkCrosshair(Minecraft game){
        if(crosshair==null){
            var camera=game.options.getCameraType();boolean hidden=game.gui.hud.isHidden();float pitch=game.player.getXRot();
            crosshair=new CrosshairCheck(new CrosshairCheck.Driver(){
                public void mode(int phase){
                    game.options.setCameraType(phase==8?net.minecraft.client.CameraType.THIRD_PERSON_BACK:net.minecraft.client.CameraType.FIRST_PERSON);
                    CrosshairCheck.nativeHidden(game.gui.hud,phase==0 || phase==9);game.player.setXRot(-90);
                    game.gui.setScreen(phase==10?new io.github.velowgaw.velow.ui.HubScreen(null):null);
                }
                public int guiWidth(){return game.getWindow().getGuiScaledWidth();}
                public int guiHeight(){return game.getWindow().getGuiScaledHeight();}
                public void capture(String name,Runnable verify){
                    Screenshot.takeScreenshot(game.gameRenderer.mainRenderTarget(),image->{try(image){image.writeToFile(Path.of(name));}catch(IOException e){throw new UncheckedIOException(e);}verify.run();});
                }
                public void restore(){game.gui.setScreen(null);game.options.setCameraType(camera);CrosshairCheck.nativeHidden(game.gui.hud,hidden);game.player.setXRot(pitch);}
            });
        }
        return crosshair.tick();
    }
    private boolean checkZoom(Minecraft game){
        if(zoom==null){
            var camera=game.gameRenderer.mainCamera();
            var fov=ZoomCheck.method(camera,"calculateFov",float.class);
            zoom=new ZoomCheck(new ZoomCheck.Driver(){
                public double fov(){return ZoomCheck.readFov(fov,camera,1f);}
                public int savedFov(){return game.options.fov().get();}
                public void key(int action){
                    int nativeAction=action==0?InputConstants.RELEASE:action==1?InputConstants.PRESS:InputConstants.REPEAT;
                    game.keyboardHandler.keyPress(game.getWindow().handle(),nativeAction,new KeyEvent(InputConstants.KEY_C,0,0));
                }
                public void menu(boolean open){game.gui.setScreen(open?new io.github.velowgaw.velow.ui.HubScreen(null):null);}
            });
        }
        return zoom.tick();
    }
    private static void clickModuleControl(Minecraft game,String name){
        var control=button(game.gui.screen(),name);var view=viewport(game);
        double x=control.getX()+control.getWidth()/2.0,y=control.getY()+control.getHeight()/2.0;
        var event=new net.minecraft.client.input.MouseButtonEvent(x*view.scaleX(),y*view.scaleY(),new net.minecraft.client.input.MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT,0));
        if(x<0 || x>=view.width() || y<0 || y>=view.height() || !game.gui.screen().mouseClicked(event,false))
            throw new AssertionError("Missed module control: "+name);
    }
    private static void checkHomePreference(Screen screen) {
        for(int i=0;i<2;i++) {
            boolean before=ClientTools.OPTIONS.home();
            press(screen,"Velow home menu · "+(before?"On":"Off"));
            if(ClientTools.OPTIONS.home()==before)throw new AssertionError("Home menu toggle did not change");
            try {
                if(io.github.velowgaw.velow.modules.Modules.load(Path.of("config/velowclient-modules.properties")).home()==before)
                    throw new AssertionError("Home menu preference did not persist");
            } catch(IOException e){throw new UncheckedIOException(e);}
        }
    }
    private static void checkHudDrag(Minecraft game) {
        var feature=io.github.velowgaw.velow.modules.Modules.Feature.FPS;
        var before=ClientTools.OPTIONS.position(feature);
        int w=game.getWindow().getGuiScaledWidth(),h=game.getWindow().getGuiScaledHeight();
        var info=new net.minecraft.client.input.MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT,0);
        var press=new net.minecraft.client.input.MouseButtonEvent(before.pixelX(w,80)+6,before.pixelY(h,22)+6,info);
        if(!game.gui.screen().mouseClicked(press,false))throw new AssertionError("Default top-row HUD cannot be selected");
        var move=new net.minecraft.client.input.MouseButtonEvent(w/3.0,h/2.0,info);
        if(!game.gui.screen().mouseDragged(move,20,20))throw new AssertionError("Native HUD drag not handled");
        game.gui.screen().mouseReleased(move);
        var after=ClientTools.OPTIONS.position(feature);
        if(before.equals(after))throw new AssertionError("Native HUD position did not change");
        try {
            if(!io.github.velowgaw.velow.modules.Modules.load(Path.of("config/velowclient-modules.properties")).position(feature).equals(after))
                throw new AssertionError("Native HUD drag did not persist");
        } catch(IOException e){throw new UncheckedIOException(e);}
        press(game.gui.screen(),"Grid");press(game.gui.screen(),"Snap");
        double rx=after.pixelX(w,80)+77,ry=after.pixelY(h,22)+19;
        var grip=new net.minecraft.client.input.MouseButtonEvent(rx,ry,info);
        var end=new net.minecraft.client.input.MouseButtonEvent(rx+16,ry+4,info);
        if(!game.gui.screen().mouseClicked(grip,false) || !game.gui.screen().mouseDragged(end,16,4))throw new AssertionError("FPS resize handle not reachable");
        game.gui.screen().mouseReleased(end);HudCheck.resized();
    }
    private void capture(Minecraft game,String name) {
        Screenshot.takeScreenshot(game.gameRenderer.mainRenderTarget(),image -> {
            try (image) { image.writeToFile(Path.of(name)); captures++; }
            catch (IOException e) { throw new UncheckedIOException(e); }
        });
    }
    private static void checkWorld(Minecraft game) {
        HudCheck.cape(()->{var cape=game.player.getSkin().cape();return cape==null?null:cape.texturePath();});
        for(var feature:io.github.velowgaw.velow.modules.Modules.Feature.values())if(feature.hud() && ClientTools.lines(feature).length==0)
            throw new AssertionError("HUD sampler produced no lines: "+feature);
        long originalTime=game.level.getOverworldClockTime();
        ClientTools.OPTIONS.set(io.github.velowgaw.velow.modules.Modules.Feature.DAYLIGHT,true);
        if(Math.floorMod(game.level.getOverworldClockTime(),24000)!=6000)throw new AssertionError("Native daylight did not affect the visual clock");
        ClientTools.OPTIONS.set(io.github.velowgaw.velow.modules.Modules.Feature.DAYLIGHT,false);
        if(game.level.getOverworldClockTime()!=originalTime)throw new AssertionError("Disabling daylight did not restore the native world clock");
        var camera = game.gameRenderer.mainCamera();
        var pos = camera.position();
        for (var profile : new Settings.Profile[]{Settings.Profile.VANILLA,Settings.Profile.BOOST}) {
            VelowClient.SETTINGS.apply(profile); VelowClient.BUDGET.reset(); Optimizer.beginFrame();
            int accepted = 0;
            for (int i = 0; i < 128; i++) {
                var item = new ItemEntity(game.level,pos.x + 6,pos.y,pos.z,new ItemStack(Items.STONE));
                // 26.3 assigns IDs when entities enter a level, not in their constructor.
                // These isolated render fixtures are deliberately never added to the world.
                item.setId(-10_000 - i);
                item.setOnGround(true); item.setDeltaMovement(0,0,0);
                if (!Optimizer.skip(item,pos.x,pos.y,pos.z)) accepted++;
                if (i == 0 && Optimizer.skip(item,pos.x,pos.y,pos.z))
                    throw new AssertionError("Representative hidden on a repeated visibility check");
            }
            if (accepted != (profile == Settings.Profile.VANILLA ? 128 : 1)) throw new AssertionError("Items: " + profile + " " + accepted);
            var stack = new ItemEntity(game.level,pos.x+8,pos.y,pos.z,new ItemStack(Items.STONE,64));
            // The production renderer reads the ID; this fixture never enters the level.
            stack.setId(-11_000);
            stack.setOnGround(true); stack.setDeltaMovement(0,0,0);
            var renderer = (net.minecraft.client.renderer.entity.ItemEntityRenderer)game.getEntityRenderDispatcher().getRenderer(stack);
            var state = renderer.createRenderState();
            renderer.extractRenderState(stack,state,1f);
            if(state.count!=(profile==Settings.Profile.BOOST?2:5) || stack.getItem().getCount()!=64)
                throw new AssertionError("Stack models: "+state.count);
            stack.setCustomName(net.minecraft.network.chat.Component.literal("Keep me")); renderer.extractRenderState(stack,state,1f);
            if(state.count!=5)throw new AssertionError("Named stack models reduced");
            if (profile == Settings.Profile.BOOST && game.particleEngine.createParticle(ParticleTypes.SMOKE,pos.x + 36,pos.y,pos.z,0,0,0) != null)
                throw new AssertionError("Distant smoke not filtered");
            if (game.particleEngine.createParticle(ParticleTypes.SMOKE,pos.x + 2,pos.y,pos.z,0,0,0) == null) throw new AssertionError("Nearby smoke filtered");
        }
        checkDebris(game);
        checkAmbientDensity(game);
    }
    private static void checkDebris(Minecraft game) {
        // Observe the real queue immediately after each burst, before vanilla drains it on tick.
        java.util.Queue<?> queue;
        try {
            var field=net.minecraft.client.particle.ParticleEngine.class.getDeclaredField("particlesToAdd");
            field.setAccessible(true);
            queue=(java.util.Queue<?>)field.get(game.particleEngine);
        } catch(ReflectiveOperationException e) { throw new AssertionError(e); }
        var eye=BlockPos.containing(game.gameRenderer.mainCamera().position());
        var medium=eye.offset(9,0,0);
        var far=eye.offset(30,0,0);
        VelowClient.SETTINGS.apply(Settings.Profile.VANILLA); VelowClient.BUDGET.reset();
        debris(game,queue,far,64);
        VelowClient.SETTINGS.apply(Settings.Profile.BOOST); VelowClient.BUDGET.reset();
        game.level.addDestroyBlockEffect(medium,Blocks.AIR.defaultBlockState());
        debris(game,queue,far,0);
        debris(game,queue,medium,64); debris(game,queue,medium,64);
        debris(game,queue,medium,0);
        debris(game,queue,eye.offset(2,0,0),64);
        VelowClient.BUDGET.beginTick();
        debris(game,queue,medium,64);
        VelowClient.BUDGET.sample(90,260);
        if(VelowClient.BUDGET.lastSkipped()!=2)throw new AssertionError("Incorrect debris accounting");
        VelowClient.SETTINGS.step(Settings.Option.DEBRIS,1);
        debris(game,queue,far,64);
    }
    private static void debris(Minecraft game,java.util.Queue<?> queue,BlockPos pos,int expected) {
        int before=queue.size();
        game.level.addDestroyBlockEffect(pos,Blocks.STONE.defaultBlockState());
        int actual=queue.size()-before;
        if(actual!=expected)throw new AssertionError("Stone burst at "+pos+": "+actual+" != "+expected);
    }
    private static void checkAmbientDensity(Minecraft game) {
        var pos=game.gameRenderer.mainCamera().position();
        for(var profile:new Settings.Profile[]{Settings.Profile.VANILLA,Settings.Profile.BOOST}) {
            VelowClient.SETTINGS.apply(profile);VelowClient.BUDGET.reset();VelowClient.BUDGET.beginTick();
            int ambient=0,nearby=0,combat=0;
            for(int i=0;i<64;i++) {
                if(game.particleEngine.createParticle(ParticleTypes.SMOKE,pos.x+6,pos.y,pos.z,0,0,0)!=null)ambient++;
                if(game.particleEngine.createParticle(ParticleTypes.SMOKE,pos.x+2,pos.y,pos.z,0,0,0)!=null)nearby++;
                if(game.particleEngine.createParticle(ParticleTypes.CRIT,pos.x+6,pos.y,pos.z,0,0,0)!=null)combat++;
            }
            if(ambient!=(profile==Settings.Profile.VANILLA?64:1) || nearby!=64 || combat!=64)
                throw new AssertionError("Native ambient density "+profile+": "+ambient+"/"+nearby+"/"+combat);
        }
        ParticleBenchmark.run("26.3",()->{
            int accepted=0;
            for(int i=0;i<64;i++)if(game.particleEngine.createParticle(ParticleTypes.SMOKE,pos.x+6,pos.y,pos.z,0,0,0)!=null)accepted++;
            return accepted;
        });
    }

    private static void shift(Minecraft game) {
        var event = new KeyEvent(InputConstants.KEY_RSHIFT,0,0);
        game.keyboardHandler.keyPress(game.getWindow().handle(),InputConstants.PRESS,event);
        game.keyboardHandler.keyPress(game.getWindow().handle(),InputConstants.RELEASE,event);
    }
    private static void press(Screen screen,String name) {
        button(screen,name).onPress(new KeyEvent(InputConstants.KEY_RETURN,0,0));
    }
    private static MenuViewport viewport(Minecraft game) {
        var window = game.getWindow();
        return MenuViewport.of(window.getWidth(),window.getHeight(),window.getGuiScaledWidth(),window.getGuiScaledHeight(),VelowClient.LOOK.uiScale());
    }
    private static void clickUi(Minecraft game,String name) {
        var control = button(game.gui.screen(),name);
        var view = viewport(game);
        double x = control.getX() + control.getWidth() / 2.0, y = control.getY() + control.getHeight() / 2.0;
        int offset = menuShift(game.gui.screen(),"lift");
        if (MenuLayout.of(view.width(),view.height()).containsRows(x,y)) offset += menuShift(game.gui.screen(),"slide");
        var event = new net.minecraft.client.input.MouseButtonEvent(x * view.scaleX(),
                 (y + offset) * view.scaleY(),new net.minecraft.client.input.MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT,0));
        if (!game.gui.screen().mouseClicked(event,false)) throw new AssertionError("Missed scaled control: " + name);
    }
    private static int menuShift(Screen screen,String name) {
        // Test-only reflection: tap the last painted position, not a pre-animation widget rectangle.
        try {
            var field = VelowScreen.class.getDeclaredField(name); field.setAccessible(true);
            return field.getInt(screen);
        } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
    }
    private static void checkUiSize(Minecraft game) {
        clickUi(game,"Smaller UI");
        if (VelowClient.LOOK.uiScale() != 90) throw new AssertionError("UI did not shrink");
        clickUi(game,"Larger UI"); clickUi(game,"Larger UI");
        if (VelowClient.LOOK.uiScale() != 110) throw new AssertionError("UI did not grow");
        try {
            if (Appearance.load(Path.of("config/velowclient-ui.properties")).uiScale() != 110)
                throw new AssertionError("UI size did not persist");
        } catch (IOException e) { throw new UncheckedIOException(e); }
        clickUi(game,"Reset UI size to 100% (independent of Minecraft GUI scale)");
        if (VelowClient.LOOK.uiScale() != 100) throw new AssertionError("UI size reset failed");
    }
    private static void checkGuiScale(Minecraft game,int scale) {
        var before = viewport(game);
        var layout = MenuLayout.of(before.width(),before.height());
        game.options.guiScale().set(scale); game.resizeGui();
        var after = viewport(game);
        if (!layout.equals(MenuLayout.of(after.width(),after.height())) || VelowClient.LOOK.uiScale() != 100)
            throw new AssertionError("Minecraft GUI scale changed menu size");
        clickUi(game,"Ambient particles");
        if (!VelowClient.SETTINGS.enabled(Settings.Option.PARTICLES)) throw new AssertionError("Scaled row click missed");
        clickUi(game,"Ambient particles");
        if (VelowClient.SETTINGS.enabled(Settings.Option.PARTICLES)) throw new AssertionError("Scaled row click did not restore");
        clickUi(game,"Block debris");
        if (!VelowClient.SETTINGS.enabled(Settings.Option.DEBRIS)) throw new AssertionError("Native debris unavailable");
        clickUi(game,"Block debris");
        if (VelowClient.SETTINGS.enabled(Settings.Option.DEBRIS)) throw new AssertionError("Debris toggle did not restore");
    }
    private static AbstractButton button(Screen screen,String name) {
        return screen.children().stream().filter(c -> c instanceof AbstractButton b && b.getMessage().getString().equals(name))
                .map(c -> (AbstractButton)c).findFirst().orElseThrow(() -> new AssertionError("Missing control: " + name));
    }

    private boolean diagnosticActive(Minecraft game){
        return game.level!=null&&game.player!=null&&game.player.isAlive()
                &&game.gui.screen()==null&&game.gui.overlay()==null&&game.isWindowActive()&&!game.isPaused()
                &&game.gameRenderer.mainCamera()!=null&&!game.options.enableVsync().get()
                &&game.options.framerateLimit().get()==260&&game.options.guiScale().get()==2
                &&game.options.renderDistance().get()==3&&game.options.simulationDistance().get()==5;
    }
    private StackRenderScene.Probe diagnosticProbe(Minecraft game){
        return new StackRenderScene.Probe(){
            public boolean active(){return diagnosticActive(game);}
            public int fpsLimit(){return game.getFramerateLimitTracker().getFramerateLimit();}
            public String limiterReason(){return game.getFramerateLimitTracker().getThrottleReason().name();}
            public int width(){return game.getWindow().getWidth();}
            public int height(){return game.getWindow().getHeight();}
            public void phaseStarted(String name,int repetition,int phase,int enabled){StackBudgetTrace.phaseStarted(game,name,repetition,phase,enabled);}
            public void frameStarted(String name,int repetition,int phase,int enabled,int frame,int sample){StackBudgetTrace.frameStarted(name,repetition,phase,enabled,frame,sample);}
            public void beforeSampleAssertion(String name,int repetition,int phase,int enabled,int frame,int sample,
                                              int copies,int duplicates,int expectedCopies,int expectedDuplicates){
                StackBudgetTrace.beforeSampleAssertion(game,name,repetition,phase,enabled,frame,sample,copies,duplicates,expectedCopies,expectedDuplicates);
            }
            public void phaseEnding(String name,int repetition,int phase,int enabled,int frame,int sample){StackBudgetTrace.phaseEnding(game,name,repetition,phase,enabled,frame,sample);}
            public void verifyItems(){
                try{
                    // The isolated run directory supplies this option before launch; also require actual !isPaused each frame.
                    if(!Files.readAllLines(Path.of("options.txt")).contains("pauseOnLostFocus:false"))
                        throw new AssertionError("Diagnostic lost-focus pause configuration changed");
                }catch(IOException failure){throw new UncheckedIOException(failure);}
                for(int i=0;i<StackRenderScene.ITEMS;i++){
                    if(!(game.level.getEntity(-2000-i) instanceof ItemEntity item)
                            ||item.getItem().getCount()!=64||!item.getItem().is(Items.STONE)
                            ||!item.onGround()||item.getDeltaMovement().lengthSqr()!=0)
                        throw new AssertionError("Lost, moved or changed diagnostic stack: "+i);
                }
            }
        };
    }
}

