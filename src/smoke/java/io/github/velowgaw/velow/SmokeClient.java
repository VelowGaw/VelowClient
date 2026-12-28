package io.github.velowgaw.velow;

import io.github.velowgaw.velow.ui.VelowScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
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
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (done) return;
            if (++ticks > 3000) throw new IllegalStateException("Smoke timeout: " + client.currentScreen);
            if (client.getOverlay() != null) return;
            if (client.world != null && client.player != null && client.currentScreen == null
                    && client.gameRenderer.getCamera().isReady() && ++worldTicks == 30) {
                checkWorld(client);
                done = true;
                client.scheduleStop();
            } else if (!creating && client.currentScreen instanceof TitleScreen title) {
                client.getWindow().setWindowedSize(1280, 720);
                GLFW.glfwSetCursorPos(client.getWindow().getHandle(), 2, 2);
                press(title, "VelowClient");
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
                press(screen, "Close");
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
        StringBuilder report = new StringBuilder();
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
            report.append(profile).append(": items accepted ").append(draws).append("/128; distant smoke created ")
                    .append(spawned).append("/128; named drop and nearby smoke preserved\n");
            if (draws != (boost ? 1 : 128) || spawned != (boost ? 0 : 128)) throw new AssertionError(report.toString());
        }
        System.out.print(report);
        try { Files.writeString(Path.of("world-check.txt"), report); }
        catch (IOException e) { throw new UncheckedIOException(e); }
    }

    private static void press(Screen screen, String name) {
        screen.children().stream().filter(PressableWidget.class::isInstance).map(PressableWidget.class::cast)
                .filter(button -> button.getMessage().getString().equals(name)).findFirst()
                .orElseThrow(() -> new AssertionError("Missing button: " + name)).onPress();
    }
}
