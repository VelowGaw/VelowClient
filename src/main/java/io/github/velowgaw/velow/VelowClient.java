package io.github.velowgaw.velow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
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
    private static final Path UI_FILE = FILE.resolveSibling("velowclient-ui.properties");
    public static final Appearance LOOK = appearance();
    private static KeyBinding open;
    private Object lastWorld;
    private long nextSample;

    @Override public void onInitializeClient() {
        Badges.init();
        ClientTools.init();
        io.github.velowgaw.velow.ui.MenuAccess.init();
        open = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.velowclient.open",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.velowclient"));
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            BUDGET.beginTick();
            Optimizer.beginTick();
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient client) {
        ClientTools.tick(client);
        Badges.tick(client);
        Crowd.tick(client);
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
        int cap = client.options.getMaxFps().getValue();
        if(BUDGET.capture().state()==FrameCapture.State.RECORDING)
            BUDGET.capture().check(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),cap,
                    client.options.getEnableVsync().getValue(),client.options.hudHidden,ClientTools.OPTIONS.hud());
        if (client.options.getEnableVsync().getValue()) {
            int refresh = client.getWindow().getRefreshRate();
            if (refresh > 0) cap = Math.min(cap,refresh);
        }
        // Give Minecraft's one-second FPS counter a full sample after returning to the game.
        if (nextSample == 0) {
            BUDGET.interrupt();
            nextSample = now + 2_000_000_000L;
        } else if (now >= nextSample) {
            BUDGET.sample(client.getCurrentFps(), cap);
            nextSample = now + 1_000_000_000L;
        }
        BUDGET.prepare(cap);
    }

    public static boolean isMenuKey(int key, int scanCode) { return open != null && open.matchesKey(key, scanCode); }
    public static boolean supports(Settings.Option option) { return true; }
    public static String gameVersion() {
        return FabricLoader.getInstance().getModContainer("minecraft").orElseThrow().getMetadata().getVersion().getFriendlyString();
    }

    private static Settings load() {
        try { return Settings.load(FILE); }
        catch (IOException e) {
            LOG.warn("Could not read {}. Using Vanilla.", FILE, e);
            var fallback = new Settings();
            fallback.step(Settings.Option.BADGES, 1);
            return fallback;
        }
    }

    public static boolean save() {
        try { SETTINGS.save(FILE); return true; }
        catch (IOException e) { LOG.warn("Could not save {}", FILE, e); return false; }
    }

    private static Appearance appearance() {
        try { return Appearance.load(UI_FILE); }
        catch (IOException e) { LOG.warn("Could not read appearance settings", e); return new Appearance(); }
    }

    public static boolean saveAppearance() {
        try { LOOK.save(UI_FILE); return true; }
        catch (IOException e) { LOG.warn("Could not save appearance settings", e); return false; }
    }
}
