package io.github.velowgaw.velow;

import io.github.velowgaw.velow.ui.VelowScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.util.ScreenshotRecorder;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

/** Development only: exercise the real widget tree and capture the rendered result. */
public final class SmokeClient implements ClientModInitializer {
    private int ticks, shown;

    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (++ticks > 1800) throw new IllegalStateException("Settings did not open");
            if (client.getOverlay() != null) return;
            if (client.currentScreen instanceof TitleScreen title) {
                client.getWindow().setWindowedSize(1280, 720);
                GLFW.glfwSetCursorPos(client.getWindow().getHandle(), 2, 2);
                press(title, "VelowClient");
            } else if (client.currentScreen instanceof VelowScreen screen && ++shown == 35) {
                if (screen.children().size() < 10) throw new AssertionError("Missing rendering controls");
                try (var image = ScreenshotRecorder.takeScreenshot(client.getFramebuffer())) {
                    image.writeTo(Path.of("velow-ui.png"));
                } catch (IOException e) { throw new UncheckedIOException(e); }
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
                press(screen, "Balanced");
                press(screen, "Monitor");
                press(screen, "Close");
                if (!(client.currentScreen instanceof TitleScreen)) throw new AssertionError("Menu did not return");
                client.scheduleStop();
            }
        });
    }

    private static void press(Screen screen, String name) {
        screen.children().stream().filter(PressableWidget.class::isInstance).map(PressableWidget.class::cast)
                .filter(button -> button.getMessage().getString().equals(name)).findFirst()
                .orElseThrow(() -> new AssertionError("Missing button: " + name)).onPress();
    }
}
