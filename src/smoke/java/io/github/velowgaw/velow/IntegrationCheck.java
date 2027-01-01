package io.github.velowgaw.velow;

import io.github.velowgaw.velow.ui.VelowScreen;
import io.github.velowgaw.velow.ui.MenuLayout;
import io.github.velowgaw.velow.ui.MenuViewport;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.gen.WorldPresets;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.nio.file.Files;

/** Separate test mod: run against the public artifact in a production Fabric launch. */
public final class IntegrationCheck implements ClientModInitializer {
    private int ticks, shown, worldTicks, homeTicks, moduleTicks, editorTicks, zoomSettingsTicks, crosshairSettingsTicks;
    private HudCheck hud;
    private boolean checkedModules, checkedZoomSettings, checkedCrosshairSettings;
    private ZoomCheck zoom;
    private CrosshairCheck crosshair;
    private CosmeticRenderCheck cosmetics;
    private boolean creating, started, done, closingTitle;
    private int stage;
    private Screen pause;
    private net.minecraft.client.network.OtherClientPlayerEntity badgeExample;

    @Override public void onInitializeClient() {
        var loader = FabricLoader.getInstance();
        var root = loader.getModContainer("velowclient").orElseThrow();
        var engine = loader.getModContainer("velowclient_engine").orElseThrow();
        String version = root.getMetadata().getVersion().getFriendlyString();
        String expected = version + "-mc." + System.getProperty("velow.expected");
        if (loader.isDevelopmentEnvironment() || !engine.getMetadata().getVersion().getFriendlyString().equals(expected)
                || !engine.getContainingMod().orElseThrow().equals(root) || root.getContainedMods().size() != 1)
            throw new AssertionError("Expected exactly one engine: " + expected);
        if (Boolean.getBoolean("velow.menuBenchmark")) { MenuBenchmark.start(); return; }
        if (System.getProperty("velow.peers") != null) {
            new PeerCheck().start();
            return;
        }
        var scene = new RenderScene();
        scene.register();
        HudRenderCallback.EVENT.register((g, delta) -> {
            if (badgeExample == null) return;
            var game = MinecraftClient.getInstance();
            game.inGameHud.getPlayerListHud().render(g, game.getWindow().getScaledWidth(), game.world.getScoreboard(), null);
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (++ticks > (StackRenderScene.diagnosticsRequested() ? 60000 : 6000+CosmeticVolumeCheck.TICK_BUDGET+CosmeticRenderCheck.STAGE_WARMUP_TICKS)) throw new IllegalStateException("Smoke timeout: " + client.currentScreen + " stage=" + stage);
            if (done) return;
            if (client.getOverlay() != null) return;
            if(StackRenderScene.diagnosticsRequested()){
                diagnosticTick(client,scene);
                return;
            }
            if(hud==null)hud=new HudCheck();
            if(hud.recording()){
                hud.record(()->client.setScreen(new VelowScreen(null)),()->client.setScreen(null),
                        name->press(client.currentScreen,name),name->clickModuleControl(client,name),name->capture(client,name));
                return;
            }
            if(crosshair!=null && !crosshair.done()){crosshair.tick();return;}
            if(cosmetics!=null && !cosmetics.done()){cosmetics.tick();return;}
            // Move before the preceding UI frame, not only after it has already been captured.
            if (client.currentScreen instanceof VelowScreen)
                GLFW.glfwSetCursorPos(client.getWindow().getHandle(), 2, 2);
            if (client.world != null && client.player != null && client.gameRenderer.getCamera().isReady()) {
                if (stage == 0 && client.currentScreen != null) return;
                worldTicks++;
                if(stage==0 && worldTicks==5) {
                    for(var feature:io.github.velowgaw.velow.modules.Modules.Feature.values()) if(feature.hud()) ClientTools.OPTIONS.set(feature,true);
                }
                switch (stage) {
                    case 0 -> {
                        if (worldTicks < 30) return;
                        if (!checkZoom(client)) return;
                        if (!checkCrosshair(client)) return;
                        if (!checkCosmeticRender(client)) return;
                        if (!hud.gallery(name->capture(client,name),()->client.getWindow().setWindowedSize(1920,1080),()->client.getWindow().setWindowedSize(720,480)))return;
                        if (!hud.gameplay(name->capture(client,name))) return;
                        checkWorld(client);
                        if (!Badges.status().equals("badges.active")) throw new AssertionError("Missing automatic relay join: " + Badges.status());
                        checkBadge(client, true);
                    }
                    case 1 -> {
                        if (worldTicks == 20) {
                            checkBadge(client, true);
                            badgeExample = RenderScene.player(client, 90, 0, 5);
                            Badges.receive(client.getNetworkHandler(), badgeExample.getUuid(), true);
                        }
                        if (worldTicks == 30) {
                            checkLogos(client, "badges.png", false, false);
                            VelowClient.SETTINGS.step(Settings.Option.NAMETAG_SIDE, 1);
                        }
                        if (worldTicks == 40) {
                            checkLogos(client, "nametag-left.png", false, true);
                            VelowClient.SETTINGS.step(Settings.Option.TAB_SIDE, 1);
                        }
                        if (worldTicks == 50) {
                            checkLogos(client, "both-left.png", true, true);
                            VelowClient.SETTINGS.step(Settings.Option.NAMETAG_SIDE, 1);
                        }
                        if (worldTicks < 60) return;
                        checkLogos(client, "tab-left.png", true, false);
                        VelowClient.SETTINGS.step(Settings.Option.TAB_SIDE, 1);
                        Badges.receive(client.getNetworkHandler(), badgeExample.getUuid(), false);
                        client.world.removeEntity(badgeExample.getId(), net.minecraft.entity.Entity.RemovalReason.DISCARDED);
                        badgeExample = null;
                        VelowClient.SETTINGS.step(Settings.Option.BADGES, 1);
                        checkBadge(client, false);
                        shift(client);
                        if (!(client.currentScreen instanceof VelowScreen)) throw new AssertionError("In-game toggle failed");
                        press(client.currentScreen, "Players");
                    }
                    case 2 -> {
                        if (worldTicks < 8) return;
                        capture(client, "players-compact.png");
                        var tab = button(client.currentScreen, "TAB logo");
                        if (tab.getY() + tab.getHeight() > viewport(client).height())
                            throw new AssertionError("TAB logo button outside the panel");
                        clickUi(client,"TAB logo");
                        if (VelowClient.SETTINGS.get(Settings.Option.TAB_SIDE) != 1) throw new AssertionError("Compact TAB control");
                        press(client.currentScreen, "TAB logo");
                        shift(client);
                        if (!(client.currentScreen instanceof VelowScreen)) throw new AssertionError("No close animation");
                        shift(client);
                    }
                    case 3 -> {
                        if (worldTicks < 8) return;
                        if (!(client.currentScreen instanceof VelowScreen)) throw new AssertionError("Reverse failed");
                        shift(client);
                    }
                    case 4 -> {
                        if (client.currentScreen != null) return;
                        pause = new GameMenuScreen(true);
                        client.setScreen(pause);
                        checkLauncher(pause);
                        shift(client);
                        press(client.currentScreen, "Preset");
                        press(client.currentScreen, "Mobile");
                    }
                    case 5 -> {
                        if (worldTicks < 10) return;
                        clickUi(client,"Close");
                    }
                    case 6 -> {
                        if (client.currentScreen != pause) return;
                        shift(client);
                        shift(client);
                    }
                    case 7 -> {
                        if (client.currentScreen != pause) return;
                        client.setScreen(null);
                        client.options.getEnableVsync().setValue(false);
                        client.options.getMaxFps().setValue(260);
                    }
                    case 8 -> {
                        if (worldTicks < 30) return;
                        done = true;
                        scene.start(client);
                    }
                }
                worldTicks = 0;
                stage++;
            } else if (closingTitle && (client.currentScreen instanceof TitleScreen || client.currentScreen instanceof io.github.velowgaw.velow.ui.HomeScreen)) {
                closingTitle = false;
                creating = true;
                client.getWindow().setWindowedSize(720, 480);
                client.options.getViewDistance().setValue(3);
                client.options.getSimulationDistance().setValue(5);
                // A stationary player triggers the movement tutorial during the pixel checks.
                // Its toast covers the right TAB badge at 720x480. Only change this test world.
                client.options.tutorialStep = net.minecraft.client.tutorial.TutorialStep.NONE;
                openWorldCreator(client);
            } else if (!creating && (client.currentScreen instanceof TitleScreen || client.currentScreen instanceof io.github.velowgaw.velow.ui.HomeScreen || client.currentScreen instanceof io.github.velowgaw.velow.ui.LibraryScreen)) {
                Screen title=client.currentScreen;
                if(!hud.home(++homeTicks,name->clickModuleControl(client,name),name->capture(client,name),()->client.currentScreen,
                        size->{int old=client.options.getGuiScale().getValue();client.options.getGuiScale().setValue(size);client.onResolutionChanged();return old;},
                        ()->client.getWindow().setWindowedSize(1280,720),()->client.getWindow().setWindowedSize(1920,1080)))return;
                for (var option : Settings.Option.values()) {
                    if (VelowClient.SETTINGS.enabled(option) != (option == Settings.Option.BADGES)) throw new AssertionError("Default: " + option);
                }
                client.getWindow().setWindowedSize(1920, 1080);
                GLFW.glfwSetCursorPos(client.getWindow().getHandle(), 2, 2);
                checkLauncher(title);
                tap(client, GLFW.GLFW_KEY_LEFT_SHIFT);
                if (client.currentScreen != title) throw new AssertionError("Left Shift toggled the panel");
                var launcher = button(title,"VelowClient");
                var homeView=viewport(client);
                title.mouseClicked((launcher.getX()+5)*homeView.scaleX(),(launcher.getY()+5)*homeView.scaleY(),GLFW.GLFW_MOUSE_BUTTON_LEFT);
                if (!(client.currentScreen instanceof VelowScreen)) throw new AssertionError("Title toggle failed");
            } else if (client.currentScreen instanceof VelowScreen screen) {
                ++shown;
                if (shown == 5) checkUiSize(client);
                if (shown == 7) checkGuiScale(client,1);
                if (shown == 9) capture(client,"ui-gui-1.png");
                if (shown == 10) checkGuiScale(client,3);
                if (shown == 12) { capture(client,"ui-gui-3.png"); checkGuiScale(client,2); }
                if (shown == 15) {
                    button(screen, "Block debris");
                    clickUi(client,"Search settings...");
                    for (char letter : "ambient".toCharArray()) client.currentScreen.charTyped(letter,0);
                    button(screen,"Ambient particles");
                    if (client.currentScreen.children().stream().anyMatch(c -> c instanceof PressableWidget b && b.getMessage().getString().equals("TAB logo")))
                        throw new AssertionError("Search did not filter unrelated settings");
                }
                if (shown == 20) capture(client,"search.png");
                if (shown == 25) {
                    client.currentScreen.keyPressed(GLFW.GLFW_KEY_ESCAPE,0,0);
                    button(screen,"Block debris");
                    press(screen, "Optimizer");
                }
                if (shown == 35) {
                    // The driver is remapped in isolation. Resolve inherited methods on Minecraft's Screen.
                    if (client.currentScreen.children().size() < 14) throw new AssertionError("Missing optimizer controls");
                    capture(client, "velow-ui.png");
                    checkMenuTextures("velow-ui.png");
                    press(screen, "Chunk pacing");
                    press(screen, "Item & XP optimizer");
                    press(screen, "World");
                }
                if (shown == 45) {
                    press(screen, "Skip clouds");
                    press(screen, "Block details");
                    press(screen, "Players");
                }
                if (shown == 55) {
                    press(screen, "Nametag logo");
                    if (VelowClient.SETTINGS.get(Settings.Option.NAMETAG_SIDE) != 1
                            || VelowClient.SETTINGS.get(Settings.Option.TAB_SIDE) != 0
                            || !VelowClient.SETTINGS.enabled(Settings.Option.BADGES)) throw new AssertionError("Badge controls");
                }
                if (shown == 60) {
                    capture(client, "players.png");
                    press(screen, "Nametag logo");
                    press(screen, "TAB logo");
                    if (VelowClient.SETTINGS.get(Settings.Option.TAB_SIDE) != 1) throw new AssertionError("TAB control");
                    press(screen, "TAB logo");
                    press(screen, "Embedded arrows & stingers");
                    press(screen, "Crowd detail");
                    press(screen, "Hide distant gear");
                    press(screen, "Frame rate");
                }
                if (shown == 65) {
                    press(screen, "Gameplay limit");
                    press(screen, "Preset");
                }
                if (shown == 75) {
                    press(screen, "Battery saver");
                    if (VelowClient.BUDGET.cap(120, true, false) != 30) throw new AssertionError("Battery cap");
                    try {
                        if (!Settings.load(Path.of("config/velowclient.properties")).matches(Settings.Profile.BATTERY)) {
                            throw new AssertionError("Preset did not persist");
                        }
                    } catch (IOException e) { throw new UncheckedIOException(e); }
                    press(screen, "Mobile");
                    if (VelowClient.BUDGET.cap(120, true, false) != 45) throw new AssertionError("Mobile cap");
                    press(screen, "Balanced");
                    press(screen, "Monitor");
                }
                if (shown == 80) press(screen, "Style");
                if (shown >= 85 && shown < 125 && shown % 5 == 0) {
                    var theme = Appearance.Theme.values()[(shown - 85) / 5];
                    press(screen, theme.name().substring(0, 1) + theme.name().substring(1).toLowerCase(java.util.Locale.ROOT));
                }
                if (shown >= 87 && shown < 127 && (shown - 87) % 5 == 0) {
                    capture(client, "theme-" + VelowClient.LOOK.theme().name().toLowerCase(java.util.Locale.ROOT) + ".png");
                    try {
                        var look = Appearance.load(Path.of("config/velowclient-ui.properties"));
                        if (look.theme() != VelowClient.LOOK.theme()) throw new AssertionError("Theme not saved");
                        if (!VelowClient.SETTINGS.matches(Settings.Profile.BALANCED)) throw new AssertionError("Theme changed profile");
                    } catch (IOException e) { throw new UncheckedIOException(e); }
                }
                if (shown == 130) {
                    press(screen, "Slate");
                    press(screen, "Menu animations");
                    if (!VelowClient.LOOK.reducedMotion()) throw new AssertionError("Animation toggle");
                    press(screen, "Menu animations");
                    if (VelowClient.LOOK.reducedMotion()) throw new AssertionError("Animations not restored");
                    // Use Minecraft's Screen owner so isolated driver remapping finds the inherited method.
                    if (client.currentScreen.children().stream().anyMatch(c -> c instanceof PressableWidget b && b.getMessage().getString().equals("Menu effects")))
                        throw new AssertionError("Removed VFX control still present");
                    press(screen,"Reset Defaults");
                    if (!VelowClient.SETTINGS.matches(Settings.Profile.VANILLA)
                            || !VelowClient.SETTINGS.enabled(Settings.Option.BADGES)
                            || VelowClient.LOOK.theme() != Appearance.Theme.SLATE || VelowClient.LOOK.reducedMotion())
                        throw new AssertionError("Reset defaults or preserved badge preference");
                    press(screen, "Monitor");
                }
                if (shown == 135) capture(client,"reset.png");
                if (shown == 136 && !checkedModules && !hud.sidebar(name->clickModuleControl(client,name),name->press(client.currentScreen,name),
                        name->capture(client,name),name->button(client.currentScreen,name).getY(),
                        ()->client.getWindow().setWindowedSize(1280,720),()->client.getWindow().setWindowedSize(1920,1080))){shown--;return;}
                if (shown != 140) return;
                tap(client, GLFW.GLFW_KEY_ESCAPE);
                if (client.currentScreen != screen) throw new AssertionError("Unexpected Escape close");
                shift(client);
                closingTitle = true;
            } else if(client.currentScreen instanceof io.github.velowgaw.velow.ui.HubScreen hub) {
                if(++moduleTicks==1) {
                    for(var f:io.github.velowgaw.velow.modules.Modules.Feature.values())if(ClientTools.OPTIONS.enabled(f))throw new AssertionError("Unexpected module default: "+f);
                    press(hub,"FPS");press(hub,"Coordinates");press(hub,"Auto sprint");
                    VelowClient.SETTINGS.apply(Settings.Profile.MOBILE);
                    if(!ClientTools.OPTIONS.enabled(io.github.velowgaw.velow.modules.Modules.Feature.FPS)
                            || ClientTools.OPTIONS.enabled(io.github.velowgaw.velow.modules.Modules.Feature.AUTO_GG))throw new AssertionError("Profile changed module consent");
                    VelowClient.SETTINGS.apply(Settings.Profile.VANILLA);
                    checkHomePreference(hub);
                }
                if(moduleTicks==5){
                    if(!hud.modulesGallery(name->capture(client,name),()->client.getWindow().setWindowedSize(1280,720),
                            ()->client.getWindow().setWindowedSize(1920,1080))){moduleTicks--;return;}
                    clickModuleControl(client,"Settings · Coordinates");
                }
                if(moduleTicks==6){clickModuleControl(client,"↓");clickModuleControl(client,"Settings · Keystrokes");}
                if(moduleTicks==7){clickModuleControl(client,"Comfort");clickModuleControl(client,"Settings · Zoom");}
                if(moduleTicks==8)clickModuleControl(client,"Settings · Crosshair");
                if(moduleTicks==9)press(hub,"Edit HUD layout");
                if(moduleTicks==10 && checkedModules)client.currentScreen.close();
            } else if(client.currentScreen instanceof io.github.velowgaw.velow.ui.ModuleSettingsScreen page && page.feature().hud()) {
                hud.settings(page.feature(),name->clickModuleControl(client,name),
                        text->{for(char letter:text.toCharArray())client.currentScreen.charTyped(letter,0);},name->capture(client,name));
            } else if(client.currentScreen instanceof io.github.velowgaw.velow.ui.ModuleSettingsScreen settings
                    && settings.feature()==io.github.velowgaw.velow.modules.Modules.Feature.ZOOM) {
                if(++zoomSettingsTicks==1) {
                    ZoomCheck.editSettings(name->clickModuleControl(client,name));
                    int scale=client.options.getGuiScale().getValue();
                    for(int size:new int[]{1,3}) {
                        client.options.getGuiScale().setValue(size);client.onResolutionChanged();
                        clickModuleControl(client,"Increase zoom factor");clickModuleControl(client,"Decrease zoom factor");
                        ZoomCheck.settings(3.5,false,true);
                    }
                    client.options.getGuiScale().setValue(scale);client.onResolutionChanged();
                    clickModuleControl(client,"Close");clickModuleControl(client,"Settings · Zoom");
                    ZoomCheck.settings(3.5,false,true);
                }
                if(zoomSettingsTicks==5)capture(client,"zoom-settings.png");
                if(zoomSettingsTicks==6) {
                    ZoomCheck.resetSettings(name->clickModuleControl(client,name));checkedZoomSettings=true;
                    clickModuleControl(client,"Close");
                }
            } else if(client.currentScreen instanceof io.github.velowgaw.velow.ui.ModuleSettingsScreen) {
                if(++crosshairSettingsTicks==1) {
                    CrosshairCheck.editSettings(name->clickModuleControl(client,name),text->{for(char letter:text.toCharArray())client.currentScreen.charTyped(letter,0);});
                    clickModuleControl(client,"Shape");int scale=client.options.getGuiScale().getValue();
                    for(int size:new int[]{1,3}) {
                        client.options.getGuiScale().setValue(size);client.onResolutionChanged();
                        clickModuleControl(client,"Increase crosshair size");clickModuleControl(client,"Decrease crosshair size");
                    }
                    client.options.getGuiScale().setValue(scale);client.onResolutionChanged();
                    clickModuleControl(client,"Close");clickModuleControl(client,"Settings · Crosshair");
                    CrosshairCheck.settings(io.github.velowgaw.velow.modules.CrosshairSettings.Style.SQUARE,7,1.5,3,0x18d25a);
                    clickModuleControl(client,"Color");
                }
                if(crosshairSettingsTicks==5)capture(client,"crosshair-settings.png");
                if(crosshairSettingsTicks==6){CrosshairCheck.resetSettings(name->clickModuleControl(client,name));checkedCrosshairSettings=true;clickModuleControl(client,"Close");}
            } else if(client.currentScreen instanceof io.github.velowgaw.velow.ui.HudEditorScreen editor) {
                if(editorTicks++==0){checkHudDrag(client);HudCheck.scaleControls(name->press(editor,name));return;}
                if(editor.paintedFrames()>=4){capture(client,"hud-editor.png");checkedModules=true;client.currentScreen.close();}
            } else if (!started && client.currentScreen instanceof CreateWorldScreen create) {
                started = true;
                createWorld(create);
            }
        });
    }

    /** Baseline and current diagnostics share the same world/scene without requiring new UI APIs. */
    private void diagnosticTick(MinecraftClient client,RenderScene scene){
        if(client.world!=null && client.player!=null && client.currentScreen==null && client.gameRenderer.getCamera().isReady()){
            if(++worldTicks<30)return;
            done=true;
            scene.start(client);
            return;
        }
        if(!creating && (client.currentScreen instanceof TitleScreen || client.currentScreen instanceof io.github.velowgaw.velow.ui.HomeScreen)){
            creating=true;
            client.getWindow().setWindowedSize(720,480);
            client.options.getViewDistance().setValue(3);
            client.options.getSimulationDistance().setValue(5);
            client.options.tutorialStep=net.minecraft.client.tutorial.TutorialStep.NONE;
            openWorldCreator(client);
        }else if(client.currentScreen instanceof CreateWorldScreen create)createWorld(create);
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
            double[] cape={c.player.capeX,c.player.capeY,c.player.capeZ,c.player.prevCapeX,c.player.prevCapeY,c.player.prevCapeZ};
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
                private Runnable frameCostInput;
                private java.util.function.IntSupplier frameCostLimit;
                public void prepareCostFrame() {
                    if(!engine().equals("1.21.4"))return;
                    if(frameCostInput==null)try {
                        Object limiter=c.getClass().getMethod("method_61964").invoke(c);
                        var lookup=java.lang.invoke.MethodHandles.publicLookup();
                        var input=lookup.unreflect(limiter.getClass().getMethod("method_61939")).bindTo(limiter);
                        var update=lookup.unreflect(limiter.getClass().getMethod("method_61937")).bindTo(limiter);
                        frameCostInput=()->{try{input.invokeExact();}catch(Throwable failure){throw new AssertionError("Cannot refresh diagnostic input",failure);}};
                        frameCostLimit=()->{try{return (int)update.invokeExact();}catch(Throwable failure){throw new AssertionError("Cannot read actual diagnostic limiter",failure);}};
                    } catch(ReflectiveOperationException failure){throw new AssertionError("Missing 1.21.4 frame limiter",failure);}
                    frameCostInput.run();
                }
                public int costFrameLimit() { return frameCostLimit==null?-1:frameCostLimit.getAsInt(); }
                public String costFrameReason() { return engine().equals("1.21.4")?"ACTIVE_LIMIT_260":"CONFIGURED_ONLY"; }
                public boolean frameActive() { return c.player==expectedPlayer&&c.world==expectedWorld&&c.player.isAlive()&&c.currentScreen==null&&c.getOverlay()==null&&c.isWindowFocused()&&!c.isPaused()&&c.options.getPerspective()==net.minecraft.client.option.Perspective.THIRD_PERSON_BACK&&!c.options.getEnableVsync().getValue()&&c.options.getMaxFps().getValue()==260&&c.getWindow().getWidth()==1920&&c.getWindow().getHeight()==1080; }
                public void hold() {
                    // Pin both paired frames and test spectator independently of the invisibility guard.
                    c.player.setInvisible(guard==CosmeticRenderCheck.Guard.INVISIBLE);
                    float look=guard==CosmeticRenderCheck.Guard.LOOK?-20:0,body=guard==CosmeticRenderCheck.Guard.LOOK?140:180,posedHead=180;
                    // Camera still follows player yaw 180; rotate only the rendered head/torso for a real side view.
                    if(volumeAngle==CosmeticVolumeCheck.Angle.SIDE)body=posedHead=90;
                    c.player.setNoGravity(true);c.player.getAbilities().allowFlying=true;c.player.getAbilities().flying=false;
                    c.player.refreshPositionAndAngles(stageX,256,stageZ,180,look);
                    c.player.prevX=c.player.lastRenderX=stageX;c.player.prevY=c.player.lastRenderY=256;c.player.prevZ=c.player.lastRenderZ=stageZ;
                    c.player.prevYaw=180;c.player.prevPitch=look;
                    c.player.age=0;c.player.setVelocity(0,0,0);
                    c.player.setBodyYaw(body);c.player.prevBodyYaw=body;c.player.setHeadYaw(posedHead);c.player.prevHeadYaw=posedHead;
                    c.player.setSneaking(guard==CosmeticRenderCheck.Guard.CROUCH);
                    c.player.setPose(guard==CosmeticRenderCheck.Guard.CROUCH?net.minecraft.entity.EntityPose.CROUCHING:net.minecraft.entity.EntityPose.STANDING);
                    c.player.capeX=c.player.prevCapeX=stageX;c.player.capeY=c.player.prevCapeY=256;c.player.capeZ=c.player.prevCapeZ=stageZ;
                    c.player.limbAnimator.setSpeed(0);
                }
                public void capture(String name,Runnable verify) { IntegrationCheck.capture(c,name);verify.run(); }
                public String engine() { return System.getProperty("velow.expected","1.21.4"); }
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
                    c.player.prevX=c.player.lastRenderX=position.x;c.player.prevY=c.player.lastRenderY=position.y;c.player.prevZ=c.player.lastRenderZ=position.z;
                    c.player.prevYaw=yaw;c.player.prevPitch=pitch;
                    c.player.setBodyYaw(bodyYaw);c.player.prevBodyYaw=bodyYaw;c.player.setHeadYaw(headYaw);c.player.prevHeadYaw=headYaw;c.player.setVelocity(velocity);
                    c.player.capeX=cape[0];c.player.capeY=cape[1];c.player.capeZ=cape[2];
                    c.player.prevCapeX=cape[3];c.player.prevCapeY=cape[4];c.player.prevCapeZ=cape[5];
                    for(int i=0;i<movementKeys.size();i++)movementKeys.get(i).setPressed(movementDown[i]);
                    c.options.setPerspective(perspective);c.options.hudHidden=hidden;
                    c.getWindow().setWindowedSize(captureWidth,captureHeight);
                }
            });
        }
        return cosmetics.tick();
    }

    private boolean checkCrosshair(MinecraftClient c) {
        if(crosshair==null) {
            var perspective=c.options.getPerspective();boolean hidden=c.options.hudHidden;float pitch=c.player.getPitch();
            crosshair=new CrosshairCheck(new CrosshairCheck.Driver() {
                public void mode(int phase) {
                    c.options.setPerspective(phase==8?net.minecraft.client.option.Perspective.THIRD_PERSON_BACK:net.minecraft.client.option.Perspective.FIRST_PERSON);
                    c.options.hudHidden=phase==0 || phase==9;c.player.setPitch(-90);
                    c.setScreen(phase==10?new io.github.velowgaw.velow.ui.HubScreen(null):null);
                }
                public int guiWidth(){return c.getWindow().getScaledWidth();}
                public int guiHeight(){return c.getWindow().getScaledHeight();}
                public void capture(String name,Runnable verify){IntegrationCheck.capture(c,name);verify.run();}
                public void restore(){c.setScreen(null);c.options.setPerspective(perspective);c.options.hudHidden=hidden;c.player.setPitch(pitch);}
            });
        }
        return crosshair.tick();
    }

    private boolean checkZoom(MinecraftClient client) {
        if(zoom==null) {
            var renderer=client.gameRenderer;
            // Production intermediary name; the return is double on older engines and float on newer ones.
            var fov=ZoomCheck.method(renderer,"method_3196",net.minecraft.client.render.Camera.class,float.class,boolean.class);
            zoom=new ZoomCheck(new ZoomCheck.Driver() {
                public double fov(){return ZoomCheck.readFov(fov,renderer,renderer.getCamera(),1f,true);}
                public int savedFov(){return client.options.getFov().getValue();}
                public void key(int action){client.keyboard.onKey(client.getWindow().getHandle(),GLFW.GLFW_KEY_C,0,action,0);}
                public void menu(boolean open){client.setScreen(open?new io.github.velowgaw.velow.ui.HubScreen(null):null);}
            });
        }
        return zoom.tick();
    }

    private static void clickModuleControl(MinecraftClient client,String name) {
        var control=button(client.currentScreen,name);var view=viewport(client);
        double x=control.getX()+control.getWidth()/2.0,y=control.getY()+control.getHeight()/2.0;
        if(x<0 || x>=view.width() || y<0 || y>=view.height()
                || !client.currentScreen.mouseClicked(x*view.scaleX(),y*view.scaleY(),0))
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

    private static void checkHudDrag(MinecraftClient c) {
        var feature=io.github.velowgaw.velow.modules.Modules.Feature.FPS;
        var before=ClientTools.OPTIONS.position(feature);
        int w=c.getWindow().getScaledWidth(),h=c.getWindow().getScaledHeight();
        double x=before.pixelX(w,80)+6,y=before.pixelY(h,22)+6;
        if(!c.currentScreen.mouseClicked(x,y,0))throw new AssertionError("Default top-row HUD cannot be selected");
        if(!c.currentScreen.mouseDragged(w/3.0,h/2.0,0,20,20))throw new AssertionError("HUD drag not handled");
        c.currentScreen.mouseReleased(w/3.0,h/2.0,0);
        var after=ClientTools.OPTIONS.position(feature);
        if(before.equals(after))throw new AssertionError("HUD position did not change");
        try {
            if(!io.github.velowgaw.velow.modules.Modules.load(Path.of("config/velowclient-modules.properties")).position(feature).equals(after))
                throw new AssertionError("HUD drag did not persist");
        } catch(IOException e){throw new UncheckedIOException(e);}
        press(c.currentScreen,"Grid");press(c.currentScreen,"Snap");
        double rx=after.pixelX(w,80)+77,ry=after.pixelY(h,22)+19;
        if(!c.currentScreen.mouseClicked(rx,ry,0) || !c.currentScreen.mouseDragged(rx+16,ry+4,0,16,4))
            throw new AssertionError("FPS resize handle not reachable");
        c.currentScreen.mouseReleased(rx+16,ry+4,0);HudCheck.resized();
    }

    static void createWorld(CreateWorldScreen create) {
        var creator = create.getWorldCreator();
        creator.setWorldName("Velow CI");
        creator.setSeed("147");
        creator.setGenerateStructures(false);
        creator.setWorldType(creator.getNormalWorldTypes().stream()
                .filter(t -> t.preset() != null && t.preset().matchesKey(WorldPresets.FLAT)).findFirst().orElseThrow());
        // Superflat slimes can move or kill the stationary observer during an ABBA comparison.
        creator.setDifficulty(Difficulty.PEACEFUL);
        creator.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, null);
        press(create, Text.translatable("selectWorld.create").getString());
    }

    private static void capture(MinecraftClient client, String name) {
        GLFW.glfwSetCursorPos(client.getWindow().getHandle(), 2, 2);
        try (var image = ScreenshotRecorder.takeScreenshot(client.getFramebuffer())) {
            image.writeTo(Path.of(name));
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }

    private static void checkMenuTextures(String path) {
        try {
            var image = javax.imageio.ImageIO.read(Path.of(path).toFile());
            // Convert menu units straight to screenshot pixels, independent of Minecraft GUI scale.
            var pixels = MenuViewport.of(image.getWidth(),image.getHeight(),image.getWidth(),image.getHeight(),VelowClient.LOOK.uiScale());
            var layout = MenuLayout.of(pixels.width(),pixels.height());
            int navHeight = layout.navStride() - 2;
            int[][] regions = {{layout.left() + 12,layout.top() + 13,22},
                    {layout.left() + 16,layout.navY(1) + (navHeight - 11) / 2,11}};
            for (int i = 0; i < regions.length; i++) {
                int[] region = regions[i]; int visible = 0;
                for (int y = pixels.screenTop(region[1]); y < pixels.screenBottom(region[1] + region[2]); y++)
                    for (int x = pixels.screenLeft(region[0]); x < pixels.screenRight(region[0] + region[2]); x++) {
                        int rgb = image.getRGB(x,y), r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
                        if (i == 0 ? b > 130 && b - r > 60 && b - g > 25 : r > 180 && g > 180 && b > 180) visible++;
                    }
                if (visible < (i == 0 ? 20 : 8)) throw new AssertionError("Menu texture covered by queued fills: region=" + i + ", pixels=" + visible);
            }
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }

    // Check both rendered logo regions. A missing-glyph box would still pass a text-only test.
    private static void checkLogos(MinecraftClient client, String path, boolean tabLeft, boolean nameLeft) {
        capture(client, path);
        try {
            var image = javax.imageio.ImageIO.read(Path.of(path).toFile());
            int tab = 0, overhead = 0, wrongSide = 0;
            int sharedRows = 0;
            // Compare the logo with Player123's white glyphs, excluding the head and ping meter.
            for (int y = 17; y < 40; y++) {
                boolean logo = false, name = false;
                for (int x = 292; x < 420; x++) {
                    int rgb = image.getRGB(x, y);
                    int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
                    if (tabLeft ? x < 315 : x >= 399) logo |= b > 145 && b - r > 95 && b - g > 52;
                    else name |= r >= 235 && g >= 235 && b >= 235;
                }
                if (logo && name) sharedRows++;
            }
            if (sharedRows < 12) throw new AssertionError(path + ": TAB logo not inline, shared rows: " + sharedRows);
            for (int y = 17; y < 222; y++) for (int x = 285; x < 430; x++) {
                if (x >= 345 && x < 375) continue;
                int rgb = image.getRGB(x, y);
                int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
                if (b > 145 && b - r > 95 && b - g > 52) {
                    if (y < 40) { if ((x < 345) == tabLeft) tab++; else wrongSide++; }
                    if (y >= 175) { if ((x < 345) == nameLeft) overhead++; else wrongSide++; }
                }
            }
            if (tab < 40 || overhead < 40 || wrongSide >= 40)
                throw new AssertionError(path + " badge pixels: " + tab + "/" + overhead + ", wrong side: " + wrongSide);
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }

    private static void checkBadge(MinecraftClient client, boolean active) {
        var id = client.player.getUuid();
        var entry = client.getNetworkHandler().getPlayerListEntry(id);
        var name = client.inGameHud.getPlayerListHud().getPlayerName(entry);
        if (name.getString().endsWith(" \ue001") != active) throw new AssertionError("TAB badge: " + name + ", expected " + active);
        var text = Text.literal("Other");
        if (Badges.label(text, new java.util.UUID(1234, 5)) != text) throw new AssertionError("Unknown badge");
        System.out.println("Badge relay: " + name.getString());
    }

    // The Yarn name changed in 1.21.2. The production intermediary name is stable.
    static void openWorldCreator(MinecraftClient client) {
        try {
            CreateWorldScreen.class.getMethod("method_31130", MinecraftClient.class, Screen.class)
                    .invoke(null, client, client.currentScreen);
        } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
    }

    private void checkWorld(MinecraftClient client) {
        var eye = client.gameRenderer.getCamera().getPos();
        var frustum = new Frustum(new Matrix4f(), new Matrix4f().scaling(1f / 64));
        frustum.setPosition(eye.x, eye.y, eye.z);
        var dispatcher = client.getEntityRenderDispatcher();
        StringBuilder report = new StringBuilder("Java ").append(Runtime.version().feature()).append('\n');
        report.append("Engine ").append(System.getProperty("velow.expected")).append('\n');
        report.append("UI search, reset and tap access passed\n");
        if(!checkedModules || !checkedZoomSettings || !checkedCrosshairSettings)throw new AssertionError("Module workspace, zoom or crosshair settings not tested");
        for(var feature:io.github.velowgaw.velow.modules.Modules.Feature.values()) if(feature.hud() && ClientTools.lines(feature).length==0)
            throw new AssertionError("HUD sampler produced no lines: "+feature);
        capture(client,"hud.png");
        long originalTime=client.world.getTimeOfDay();
        ClientTools.OPTIONS.set(io.github.velowgaw.velow.modules.Modules.Feature.DAYLIGHT,true);
        if(Math.floorMod(client.world.getTimeOfDay(),24000)!=6000)throw new AssertionError("Client daylight did not affect the visual clock");
        ClientTools.OPTIONS.set(io.github.velowgaw.velow.modules.Modules.Feature.DAYLIGHT,false);
        if(client.world.getTimeOfDay()!=originalTime)throw new AssertionError("Disabling daylight did not restore the world clock");
        ClientTools.OPTIONS.disableAll();
        report.append("2.0 home, module defaults, profile isolation, HUD editor and gameplay HUD passed\n");
        report.append("All opt-in HUD samplers and client daylight passed\n");
        report.append(ZoomCheck.EVIDENCE).append('\n');
        report.append(CrosshairCheck.EVIDENCE).append('\n');
        report.append(HudCheck.EVIDENCE).append('\n');
        HudCheck.cape(()->ScenePlayer.cape(client));
        report.append(HudCheck.MENU).append('\n');
        report.append(CosmeticRenderCheck.EVIDENCE).append(System.lineSeparator());
        report.append(HudCheck.WARDROBE).append('\n');
        report.append("Independent UI size, persisted resize/reset and GUI-scale 1/3 click mapping passed\n");
        for (var profile : new Settings.Profile[]{Settings.Profile.VANILLA, Settings.Profile.BOOST}) {
            boolean boost = profile == Settings.Profile.BOOST;
            VelowClient.SETTINGS.apply(profile);
            VelowClient.BUDGET.reset();
            Optimizer.beginFrame();
            int draws = 0, spawned = 0;
            for (int i = 0; i < 128; i++) {
                var drop = new ItemEntity(client.world, eye.x + 6, eye.y, eye.z, new ItemStack(Items.STONE));
                drop.setOnGround(true);
                drop.setVelocity(0, 0, 0);
                if (dispatcher.shouldRender(drop, frustum, eye.x, eye.y, eye.z)) draws++;
                if (client.particleManager.addParticle(ParticleTypes.SMOKE, eye.x + 36, eye.y, eye.z, 0, 0, 0) != null) spawned++;
            }
            var named = new ItemEntity(client.world, eye.x + 6, eye.y, eye.z, new ItemStack(Items.STONE));
            named.setOnGround(true);
            named.setVelocity(0, 0, 0);
            named.setCustomName(Text.literal("Keep me"));
            if (!dispatcher.shouldRender(named, frustum, eye.x, eye.y, eye.z)) throw new AssertionError("Named item hidden");
            if (client.particleManager.addParticle(ParticleTypes.SMOKE, eye.x + 2, eye.y, eye.z, 0, 0, 0) == null)
                throw new AssertionError("Nearby smoke dropped");
            if (boost && client.options.getCloudRenderModeValue() != CloudRenderMode.OFF) throw new AssertionError("Clouds active");
            int orbs = 0, tnt = 0, stands = 0;
            for (int i = 0; i < 8; i++) {
                var orb = new ExperienceOrbEntity(client.world, eye.x + 6, eye.y, eye.z, 1);
                orb.setVelocity(0, 0, 0);
                orb.setOnGround(true);
                if (dispatcher.shouldRender(orb, frustum, eye.x, eye.y, eye.z)) orbs++;
                var block = new TntEntity(client.world, eye.x + 6, eye.y, eye.z, null);
                block.setVelocity(0, 0, 0);
                if (dispatcher.shouldRender(block, frustum, eye.x, eye.y, eye.z)) tnt++;
                var stand = new ArmorStandEntity(client.world, eye.x + 6, eye.y, eye.z);
                // Minecraft randomizes initial yaw. Exercise the wrap around north explicitly.
                stand.setYaw(switch (i % 4) { case 0 -> 0; case 1 -> -1; case 2 -> 1; default -> 359; });
                if (dispatcher.shouldRender(stand, frustum, eye.x, eye.y, eye.z)) stands++;
                stand.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
                if (!dispatcher.shouldRender(stand, frustum, eye.x, eye.y, eye.z)) throw new AssertionError("Equipped stand hidden");
            }
            var large = new ExperienceOrbEntity(client.world, eye.x + 6, eye.y, eye.z, 100);
            large.setVelocity(0, 0, 0);
            large.setOnGround(true);
            if (!dispatcher.shouldRender(large, frustum, eye.x, eye.y, eye.z)) throw new AssertionError("Different XP size");
            var turned = new ArmorStandEntity(client.world, eye.x + 6, eye.y, eye.z);
            turned.setYaw(90);
            if (!dispatcher.shouldRender(turned, frustum, eye.x, eye.y, eye.z)) throw new AssertionError("Turned stand");
            Optimizer.beginTick();
            var random = Random.create(12);
            for (int i = 0; i < 8; i++) client.getSoundManager().play(new PositionedSoundInstance(
                    SoundEvents.BLOCK_STONE_BREAK, SoundCategory.BLOCKS, 0.25f, 1, random, eye.x + 3, eye.y, eye.z));
            VelowClient.BUDGET.sample(60, 120);
            int sounds = VelowClient.BUDGET.lastSounds();
            report.append(profile).append(": items accepted ").append(draws).append("/128; distant smoke created ")
                    .append(spawned).append("/128; XP, TNT, empty stands accepted: ").append(orbs).append(", ")
                    .append(tnt).append(", ").append(stands).append(" of 8 each; sounds skipped: ").append(sounds)
                    .append("/8; named drop, nearby smoke, larger XP orb, turned and equipped stands preserved\n");
            int expected = boost ? 1 : 8;
            if (draws != (boost ? 1 : 128) || spawned != (boost ? 0 : 128) || orbs != expected || tnt != 8
                    || stands != expected || sounds != 8 - expected) throw new AssertionError(report.toString());
            if(boost){
                VelowClient.SETTINGS.step(Settings.Option.CARTS,1);Optimizer.beginFrame();int grouped=0;
                for(int i=0;i<8;i++){
                    var block=new TntEntity(client.world,eye.x+6,eye.y,eye.z,null);block.setVelocity(0,0,0);
                    if(dispatcher.shouldRender(block,frustum,eye.x,eye.y,eye.z))grouped++;
                }
                // beginFrame clears the spatial index, but Monitor aggregates skipped draws until sample().
                // Check this interval independently before measuring debris and the enchanting table.
                VelowClient.BUDGET.sample(60,120);
                if(grouped!=1 || VelowClient.BUDGET.lastDraws()!=7 || VelowClient.BUDGET.lastSkipped()!=0)
                    throw new AssertionError("Manual TNT: rendered="+grouped+", skipped="+VelowClient.BUDGET.lastDraws()
                            +", particles="+VelowClient.BUDGET.lastSkipped());
                VelowClient.SETTINGS.step(Settings.Option.CARTS,1);Optimizer.beginFrame();
                report.append("Boost kept 8 TNT, manual TNT grouping rendered 1 of 8\n");
            }
            var distant = client.player.getBlockPos().add(30, 0, 0);
            client.particleManager.addBlockBreakParticles(distant, Blocks.STONE.getDefaultState());
            var table = new EnchantingTableBlockEntity(distant, Blocks.ENCHANTING_TABLE.getDefaultState());
            table.setWorld(client.world);
            client.getBlockEntityRenderDispatcher().render(table, 0, new MatrixStack(),
                    client.getBufferBuilders().getEntityVertexConsumers());
            VelowClient.BUDGET.sample(60, 120);
            int filtered = boost ? 1 : 0;
            if (VelowClient.BUDGET.lastSkipped() != filtered || VelowClient.BUDGET.lastDraws() != filtered)
                throw new AssertionError("Debris / book: " + profile+" skipped="+VelowClient.BUDGET.lastSkipped()
                        +", draws="+VelowClient.BUDGET.lastDraws()+", expected="+filtered+" each");
            report.append("Distant debris and book filtered: ").append(filtered).append(" each\n");
        }
        checkAmbientDensity(client);
        report.append("Ambient particle density and close/combat safeguards passed\n");
        System.out.print(report);
        try { Files.writeString(Path.of("world-check.txt"), report); }
        catch (IOException e) { throw new UncheckedIOException(e); }
    }

    private static void checkAmbientDensity(MinecraftClient client) {
        var pos=client.gameRenderer.getCamera().getPos();
        for(var profile:new Settings.Profile[]{Settings.Profile.VANILLA,Settings.Profile.BOOST}) {
            VelowClient.SETTINGS.apply(profile); VelowClient.BUDGET.reset(); VelowClient.BUDGET.beginTick();
            int ambient=0,nearby=0,combat=0;
            for(int i=0;i<64;i++) {
                if(client.particleManager.addParticle(ParticleTypes.SMOKE,pos.x+6,pos.y,pos.z,0,0,0)!=null)ambient++;
                if(client.particleManager.addParticle(ParticleTypes.SMOKE,pos.x+2,pos.y,pos.z,0,0,0)!=null)nearby++;
                if(client.particleManager.addParticle(ParticleTypes.CRIT,pos.x+6,pos.y,pos.z,0,0,0)!=null)combat++;
            }
            if(ambient!=(profile==Settings.Profile.VANILLA?64:1) || nearby!=64 || combat!=64)
                throw new AssertionError("Ambient density "+profile+": "+ambient+"/"+nearby+"/"+combat);
        }
        ParticleBenchmark.run(VelowClient.gameVersion(),()->{
            int accepted=0;
            for(int i=0;i<64;i++)if(client.particleManager.addParticle(ParticleTypes.SMOKE,pos.x+6,pos.y,pos.z,0,0,0)!=null)accepted++;
            return accepted;
        });
    }

    private static void checkLauncher(Screen screen) {
        long count = screen.children().stream().filter(child -> child instanceof PressableWidget w
                && w.getMessage().getString().equals("VelowClient")).count();
        if (count != 1) throw new AssertionError("Expected one touch-accessible menu shortcut, found " + count);
    }

    private static void shift(MinecraftClient client) {
        long window = client.getWindow().getHandle();
        int key = GLFW.GLFW_KEY_RIGHT_SHIFT;
        client.keyboard.onKey(window, key, 0, GLFW.GLFW_PRESS, GLFW.GLFW_MOD_SHIFT);
        Screen after = client.currentScreen;
        client.keyboard.onKey(window, key, 0, GLFW.GLFW_REPEAT, GLFW.GLFW_MOD_SHIFT);
        client.keyboard.onKey(window, key, 0, GLFW.GLFW_RELEASE, 0);
        if (after != client.currentScreen) throw new AssertionError("Holding Shift toggled twice");
    }

    private static void tap(MinecraftClient client, int key) {
        long window = client.getWindow().getHandle();
        client.keyboard.onKey(window, key, 0, GLFW.GLFW_PRESS, 0);
        client.keyboard.onKey(window, key, 0, GLFW.GLFW_RELEASE, 0);
    }

    private static void press(Screen screen, String name) { button(screen, name).onPress(); }

    private static MenuViewport viewport(MinecraftClient client) {
        var window = client.getWindow();
        return MenuViewport.of(window.getFramebufferWidth(),window.getFramebufferHeight(),window.getScaledWidth(),window.getScaledHeight(),VelowClient.LOOK.uiScale());
    }
    private static void clickUi(MinecraftClient client,String name) {
        var control = button(client.currentScreen,name);
        var view = viewport(client);
        double x = control.getX() + control.getWidth() / 2.0, y = control.getY() + control.getHeight() / 2.0;
        int offset = menuShift(client.currentScreen,"lift");
        if (MenuLayout.of(view.width(),view.height()).containsRows(x,y)) offset += menuShift(client.currentScreen,"slide");
        if (!client.currentScreen.mouseClicked(x * view.scaleX(),
                 (y + offset) * view.scaleY(),GLFW.GLFW_MOUSE_BUTTON_LEFT))
            throw new AssertionError("Missed scaled control: " + name);
    }
    private static int menuShift(Screen screen,String name) {
        // Test-only reflection: tap the last painted position, including in-flight opening/page motion.
        try {
            var field = VelowScreen.class.getDeclaredField(name); field.setAccessible(true);
            return field.getInt(screen);
        } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
    }
    private static void checkUiSize(MinecraftClient client) {
        clickUi(client,"Smaller UI");
        if (VelowClient.LOOK.uiScale() != 90) throw new AssertionError("UI did not shrink");
        clickUi(client,"Larger UI"); clickUi(client,"Larger UI");
        if (VelowClient.LOOK.uiScale() != 110) throw new AssertionError("UI did not grow");
        try {
            if (Appearance.load(Path.of("config/velowclient-ui.properties")).uiScale() != 110)
                throw new AssertionError("UI size did not persist");
        } catch (IOException e) { throw new UncheckedIOException(e); }
        clickUi(client,"Reset UI size to 100% (independent of Minecraft GUI scale)");
        if (VelowClient.LOOK.uiScale() != 100) throw new AssertionError("UI size reset failed");
    }
    private static void checkGuiScale(MinecraftClient client,int scale) {
        var before = viewport(client);
        var layout = MenuLayout.of(before.width(),before.height());
        client.options.getGuiScale().setValue(scale); client.onResolutionChanged();
        var after = viewport(client);
        if (!layout.equals(MenuLayout.of(after.width(),after.height())) || VelowClient.LOOK.uiScale() != 100)
            throw new AssertionError("Minecraft GUI scale changed menu size");
        clickUi(client,"Ambient particles");
        if (!VelowClient.SETTINGS.enabled(Settings.Option.PARTICLES)) throw new AssertionError("Scaled row click missed");
        clickUi(client,"Ambient particles");
        if (VelowClient.SETTINGS.enabled(Settings.Option.PARTICLES)) throw new AssertionError("Scaled row click did not restore");
    }

    private static PressableWidget button(Screen screen, String name) {
        return screen.children().stream().filter(PressableWidget.class::isInstance).map(PressableWidget.class::cast)
                .filter(button -> button.getMessage().getString().equals(name)).findFirst()
                .orElseThrow(() -> new AssertionError("Missing button: " + name));
    }
}

