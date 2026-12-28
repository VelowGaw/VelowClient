package io.github.velowgaw.velow;

import io.github.velowgaw.velow.ui.VelowScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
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
import net.minecraft.world.gen.WorldPresets;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.nio.file.Files;

/** Development only: exercise the real widget tree and capture the rendered result. */
public final class SmokeClient implements ClientModInitializer {
    private int ticks, shown, worldTicks;
    private boolean creating, started, done;

    @Override public void onInitializeClient() {
        var scene = new RenderScene();
        scene.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (++ticks > 3000) throw new IllegalStateException("Smoke timeout: " + client.currentScreen);
            if (done) return;
            if (client.getOverlay() != null) return;
            if (client.world != null && client.player != null && client.currentScreen == null
                    && client.gameRenderer.getCamera().isReady() && ++worldTicks == 30) {
                checkWorld(client);
                shift(client);
                if (!(client.currentScreen instanceof VelowScreen)) throw new AssertionError("In-game toggle failed");
                shift(client);
                if (client.currentScreen != null) throw new AssertionError("Did not return to gameplay");
                var pause = new GameMenuScreen(true);
                client.setScreen(pause);
                checkNoLauncher(pause);
                shift(client);
                press(client.currentScreen, "Profiles");
                press(client.currentScreen, "Mobile");
                var close = button(client.currentScreen, "Close");
                close.mouseClicked(close.getX() + 5, close.getY() + 5, GLFW.GLFW_MOUSE_BUTTON_LEFT);
                if (client.currentScreen != pause) throw new AssertionError("Pause screen did not return");
                shift(client);
                shift(client);
                if (client.currentScreen != pause) throw new AssertionError("Pause toggle failed");
                client.setScreen(null);
                client.options.getEnableVsync().setValue(false);
                client.options.getMaxFps().setValue(260);
            } else if (worldTicks == 80 && client.world != null && client.currentScreen == null) {
                done = true;
                scene.start(client);
            } else if (!creating && client.currentScreen instanceof TitleScreen title) {
                client.getWindow().setWindowedSize(1280, 720);
                GLFW.glfwSetCursorPos(client.getWindow().getHandle(), 2, 2);
                checkNoLauncher(title);
                tap(client, GLFW.GLFW_KEY_LEFT_SHIFT);
                if (client.currentScreen != title) throw new AssertionError("Left Shift toggled the panel");
                shift(client);
                if (!(client.currentScreen instanceof VelowScreen)) throw new AssertionError("Title toggle failed");
            } else if (client.currentScreen instanceof VelowScreen screen) {
                if (++shown == 15) press(screen, "Optimizer");
                if (shown != 35) return;
                if (screen.children().size() < 12) throw new AssertionError("Missing optimizer controls");
                try (var image = ScreenshotRecorder.takeScreenshot(client.getFramebuffer())) {
                    image.writeTo(Path.of("velow-ui.png"));
                } catch (IOException e) { throw new UncheckedIOException(e); }
                press(screen, "Item & XP optimizer");
                press(screen, "World");
                press(screen, "Skip clouds");
                press(screen, "Frame rate");
                press(screen, "Gameplay limit");
                press(screen, "Profiles");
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
                tap(client, GLFW.GLFW_KEY_ESCAPE);
                if (client.currentScreen != screen) throw new AssertionError("Unexpected Escape close");
                shift(client);
                if (!(client.currentScreen instanceof TitleScreen)) throw new AssertionError("Menu did not return");
                creating = true;
                client.getWindow().setWindowedSize(720, 480);
                client.options.getViewDistance().setValue(3);
                client.options.getSimulationDistance().setValue(5);
                openWorldCreator(client);
            } else if (!started && client.currentScreen instanceof CreateWorldScreen create) {
                started = true;
                var creator = create.getWorldCreator();
                creator.setWorldName("Velow CI");
                creator.setSeed("147");
                creator.setGenerateStructures(false);
                creator.setWorldType(creator.getNormalWorldTypes().stream()
                        .filter(t -> t.preset() != null && t.preset().matchesKey(WorldPresets.FLAT)).findFirst().orElseThrow());
                press(create, Text.translatable("selectWorld.create").getString());
            }
        });
    }

    // The development-only Yarn method was renamed in 1.21.2.
    private static void openWorldCreator(MinecraftClient client) {
        for (String name : new String[]{"show", "create"}) {
            try {
                CreateWorldScreen.class.getMethod(name, MinecraftClient.class, Screen.class).invoke(null, client, client.currentScreen);
                return;
            } catch (NoSuchMethodException oldApi) { /* Try the other Yarn name. */ }
            catch (ReflectiveOperationException e) { throw new AssertionError(e); }
        }
        throw new AssertionError("Missing world creation screen");
    }

    private static void checkWorld(MinecraftClient client) {
        var eye = client.gameRenderer.getCamera().getPos();
        var frustum = new Frustum(new Matrix4f(), new Matrix4f().scaling(1f / 64));
        frustum.setPosition(eye.x, eye.y, eye.z);
        var dispatcher = client.getEntityRenderDispatcher();
        StringBuilder report = new StringBuilder("Java ").append(Runtime.version().feature()).append('\n');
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
                if (dispatcher.shouldRender(stand, frustum, eye.x, eye.y, eye.z)) stands++;
                stand.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
                if (!dispatcher.shouldRender(stand, frustum, eye.x, eye.y, eye.z)) throw new AssertionError("Equipped stand hidden");
            }
            Optimizer.beginTick();
            var random = Random.create(12);
            for (int i = 0; i < 8; i++) client.getSoundManager().play(new PositionedSoundInstance(
                    SoundEvents.BLOCK_STONE_BREAK, SoundCategory.BLOCKS, 0.25f, 1, random, eye.x + 3, eye.y, eye.z));
            VelowClient.BUDGET.sample(60, 120);
            int sounds = VelowClient.BUDGET.lastSounds();
            report.append(profile).append(": items accepted ").append(draws).append("/128; distant smoke created ")
                    .append(spawned).append("/128; XP, TNT, empty stands accepted: ").append(orbs).append(", ")
                    .append(tnt).append(", ").append(stands).append(" of 8 each; sounds skipped: ").append(sounds)
                    .append("/8; named drop, nearby smoke and equipped stands preserved\n");
            int expected = boost ? 1 : 8;
            if (draws != (boost ? 1 : 128) || spawned != (boost ? 0 : 128) || orbs != expected || tnt != expected
                    || stands != expected || sounds != 8 - expected) throw new AssertionError(report.toString());
        }
        System.out.print(report);
        try { Files.writeString(Path.of("world-check.txt"), report); }
        catch (IOException e) { throw new UncheckedIOException(e); }
    }

    private static void checkNoLauncher(Screen screen) {
        if (screen.children().stream().anyMatch(child -> child instanceof PressableWidget w
                && w.getMessage().getString().equals("VelowClient"))) throw new AssertionError("Unexpected menu shortcut");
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

    private static PressableWidget button(Screen screen, String name) {
        return screen.children().stream().filter(PressableWidget.class::isInstance).map(PressableWidget.class::cast)
                .filter(button -> button.getMessage().getString().equals(name)).findFirst()
                .orElseThrow(() -> new AssertionError("Missing button: " + name));
    }
}
