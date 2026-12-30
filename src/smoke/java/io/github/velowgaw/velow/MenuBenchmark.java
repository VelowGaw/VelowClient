package io.github.velowgaw.velow;

import io.github.velowgaw.velow.ui.VelowScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.text.Text;

/** Runs unchanged against the authorized published 1.6 JAR and the exact 2.0 candidate. */
final class MenuBenchmark extends Screen {
    private final Screen panel = new VelowScreen(null);
    private final MenuMetrics metrics = new MenuMetrics();
    private MenuBenchmark() { super(Text.literal("Velow menu benchmark")); }
    static void start() {
        ClientTickEvents.END_CLIENT_TICK.register(game -> {
            if (game.getOverlay() == null && (game.currentScreen instanceof TitleScreen
                    || (game.currentScreen != null && game.currentScreen.getClass().getSimpleName().equals("HomeScreen")))) {
                game.getWindow().setWindowedSize(720,480);
                game.options.getEnableVsync().setValue(false); game.options.getMaxFps().setValue(260);
                VelowClient.SETTINGS.apply(Settings.Profile.VANILLA);
                VelowClient.LOOK.reset();
                game.setScreen(new MenuBenchmark());
            }
        });
    }
    @Override protected void init() { panel.init(client,width,height); }
    @Override public void render(DrawContext g,int x,int y,float delta) {
        long bytes = metrics.allocated(),start = System.nanoTime();
        if (metrics.menu()) panel.render(g,0,0,delta);
        else g.fill(0,0,width,height,0xff121417);
        long end = System.nanoTime(),allocated = metrics.allocated() - bytes;
        if (metrics.record(start,end,allocated)) {
            String version = FabricLoader.getInstance().getModContainer("velowclient").orElseThrow().getMetadata().getVersion().getFriendlyString();
            metrics.write(version,VelowClient.gameVersion(),client.getWindow().getFramebufferWidth(),
                    client.getWindow().getFramebufferHeight(),client.options.getMaxFps().getValue(),client.options.getEnableVsync().getValue());
            client.scheduleStop();
        }
    }
}
