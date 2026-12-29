package io.github.velowgaw.velow;

import io.github.velowgaw.velow.ui.VelowScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

final class MenuBenchmark extends Screen {
    private final Minecraft game = Minecraft.getInstance();
    private final Screen panel = new VelowScreen(null);
    private final MenuMetrics metrics = new MenuMetrics();
    private MenuBenchmark() { super(Component.literal("Velow menu benchmark")); }
    static void start() {
        ClientTickEvents.END_CLIENT_TICK.register(game -> {
            if (game.gui.overlay() == null && (game.gui.screen() instanceof TitleScreen
                    || (game.gui.screen() != null && game.gui.screen().getClass().getSimpleName().equals("HomeScreen")))) {
                game.getWindow().setWindowed(720,480);
                game.options.enableVsync().set(false); game.options.framerateLimit().set(260);
                VelowClient.SETTINGS.apply(Settings.Profile.VANILLA);
                VelowClient.LOOK.reset();
                game.gui.setScreen(new MenuBenchmark());
            }
        });
    }
    @Override protected void init() { panel.init(width,height); }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int x,int y,float delta) {
        long bytes = metrics.allocated(),start = System.nanoTime();
        if (metrics.menu()) panel.extractRenderState(g,0,0,delta);
        else g.fill(0,0,width,height,0xff121417);
        long end = System.nanoTime(),allocated = metrics.allocated() - bytes;
        if (metrics.record(start,end,allocated)) {
            String version = FabricLoader.getInstance().getModContainer("velowclient").orElseThrow().getMetadata().getVersion().getFriendlyString();
            metrics.write(version,VelowClient.gameVersion(),game.getWindow().getWidth(),game.getWindow().getHeight(),
                    game.options.framerateLimit().get(),game.options.enableVsync().get()); game.stop();
        }
    }
}
