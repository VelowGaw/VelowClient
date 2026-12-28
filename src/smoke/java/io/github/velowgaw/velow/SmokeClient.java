package io.github.velowgaw.velow;

import io.github.velowgaw.velow.ui.VelowScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.util.ScreenshotRecorder;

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
                client.setScreen(new VelowScreen(title));
            } else if (client.currentScreen instanceof VelowScreen screen && ++shown == 35) {
                if (screen.children().size() < 10) throw new AssertionError("Missing rendering controls");
                try (var image = ScreenshotRecorder.takeScreenshot(client.getFramebuffer())) {
                    image.writeTo(Path.of("velow-ui.png"));
                } catch (IOException e) { throw new UncheckedIOException(e); }
                client.scheduleStop();
            }
        });
    }
}
