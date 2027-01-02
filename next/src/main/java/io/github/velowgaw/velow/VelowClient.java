package io.github.velowgaw.velow;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Path;

public final class VelowClient implements ClientModInitializer {
    private static final Logger LOG = LoggerFactory.getLogger("VelowClient");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("velowclient.properties");
    private static final Path UI_FILE = FILE.resolveSibling("velowclient-ui.properties");
    public static final Settings SETTINGS = load();
    public static final RenderBudget BUDGET = new RenderBudget(SETTINGS);
    public static final Appearance LOOK = appearance();
    private static KeyMapping open;
    private long nextSample;
    private Object world;

    @Override public void onInitializeClient() {
        ClientTools.init();
        io.github.velowgaw.velow.ui.MenuAccess.init();
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("velowclient","menu"));
        open = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.velowclient.open",InputConstants.Type.KEYBOARD,InputConstants.KEY_RSHIFT,category));
        ClientTickEvents.START_CLIENT_TICK.register(client -> { BUDGET.beginTick(); Optimizer.beginTick(); });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }
    public static boolean menuKey(KeyEvent key) { return open != null && open.matches(key); }
    public static boolean supports(Settings.Option option) {
        return option != Settings.Option.CHUNKS;
    }
    public static String gameVersion() {
        return FabricLoader.getInstance().getModContainer("minecraft").orElseThrow().getMetadata().getVersion().getFriendlyString();
    }
    private void tick(Minecraft client) {
        ClientTools.tick(client);
        Badges.tick(client);
        Crowd.tick(client);
        if (world != client.level) { world = client.level; BUDGET.reset(); nextSample = 0; }
        if (client.level == null || !client.isWindowActive() || client.gui.screen() != null || client.gui.overlay() != null || client.isPaused()) {
            BUDGET.interrupt(); nextSample = 0; return;
        }
        long now = System.nanoTime();
        int cap = client.options.framerateLimit().get();
        if(BUDGET.capture().state()==FrameCapture.State.RECORDING)
            BUDGET.capture().check(client.getWindow().getWidth(),client.getWindow().getHeight(),cap,
                    client.options.enableVsync().get(),client.gui.hud.isHidden(),ClientTools.OPTIONS.hud());
        // The native window exposes no reliable refresh query: do not invent a refresh rate.
        if (nextSample == 0) { BUDGET.interrupt(); nextSample = now + 2_000_000_000L; }
        else if (now >= nextSample) { BUDGET.sample(client.getFps(),cap); nextSample = now + 1_000_000_000L; }
        BUDGET.prepare(cap);
    }
    private static Settings load() {
        try { return Settings.load(FILE); }
        catch (IOException e) { LOG.warn("Could not read settings",e); var s = new Settings(); s.step(Settings.Option.BADGES,1); return s; }
    }
    private static Appearance appearance() {
        try { return Appearance.load(UI_FILE); }
        catch (IOException e) { LOG.warn("Could not read appearance",e); return new Appearance(); }
    }
    public static boolean save() {
        try { SETTINGS.save(FILE); return true; }
        catch (IOException e) { LOG.warn("Could not save settings",e); return false; }
    }
    public static boolean saveAppearance() {
        try { LOOK.save(UI_FILE); return true; }
        catch (IOException e) { LOG.warn("Could not save appearance",e); return false; }
    }
}
