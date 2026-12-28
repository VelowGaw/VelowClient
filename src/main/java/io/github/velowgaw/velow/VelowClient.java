package io.github.velowgaw.velow;

import io.github.velowgaw.velow.ui.VelowScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;

public final class VelowClient implements ClientModInitializer {
    private static final Logger LOG = LoggerFactory.getLogger("VelowClient");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("velowclient.properties");
    public static final Settings SETTINGS = load();
    public static final RenderBudget BUDGET = new RenderBudget(SETTINGS);
    private static KeyBinding open;
    private Object lastWorld;
    private long nextSample;

    @Override public void onInitializeClient() {
        open = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.velowclient.open",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.velowclient"));
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen || screen instanceof GameMenuScreen && !Screens.getButtons(screen).isEmpty()) {
                Screens.getButtons(screen).add(VelowScreen.launcher(client, screen));
            }
        });
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            BUDGET.beginTick();
            Optimizer.beginTick();
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient client) {
        while (open.wasPressed()) {
            if (client.currentScreen == null && client.world != null) client.setScreen(new VelowScreen(null));
        }
        if (lastWorld != client.world) {
            lastWorld = client.world;
            BUDGET.reset();
            nextSample = 0;
        }
        if (client.world == null || !client.isWindowFocused() || client.currentScreen != null
                || client.getOverlay() != null || client.isPaused()) {
            BUDGET.interrupt();
            nextSample = 0;
            return;
        }
        long now = System.nanoTime();
        // Give Minecraft's one-second FPS counter a full sample after returning to the game.
        if (nextSample == 0 || now - nextSample > 2_000_000_000L) {
            BUDGET.interrupt();
            nextSample = now + 2_000_000_000L;
        } else if (now >= nextSample) {
            int cap = client.options.getMaxFps().getValue();
            if (client.options.getEnableVsync().getValue()) {
                int refresh = client.getWindow().getRefreshRate();
                if (refresh > 0) cap = Math.min(cap, refresh);
            }
            BUDGET.sample(client.getCurrentFps(), cap);
            nextSample = now + 1_000_000_000L;
        }
    }

    public static boolean isMenuKey(int key, int scanCode) { return open.matchesKey(key, scanCode); }

    private static Settings load() {
        try { return Settings.load(FILE); }
        catch (IOException e) {
            LOG.warn("Could not read {}. Using Balanced.", FILE, e);
            return new Settings();
        }
    }

    public static boolean save() {
        try { SETTINGS.save(FILE); return true; }
        catch (IOException e) { LOG.warn("Could not save {}", FILE, e); return false; }
    }
}
