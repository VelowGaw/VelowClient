package io.github.velowgaw.velow.ui;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Native 26.3 click/tap entry point. */
public final class MenuAccess {
    private MenuAccess() {}
    public static void init() {
        ScreenEvents.AFTER_INIT.register((client,screen,width,height) -> {
            if (!(screen instanceof TitleScreen || screen instanceof PauseScreen)) return;
            Screens.getWidgets(screen).add(Button.builder(Component.literal("VelowClient"),
                    button -> client.gui.setScreen(new VelowScreen(screen))).bounds(Math.max(4,width - 108),8,100,20).build());
            if (screen instanceof TitleScreen && io.github.velowgaw.velow.ClientTools.OPTIONS.home())
                client.gui.setScreen(new HomeScreen(screen));
        });
    }
}
