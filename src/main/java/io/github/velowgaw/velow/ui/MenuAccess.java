package io.github.velowgaw.velow.ui;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Click/tap entry point for launchers without a physical Right Shift key. */
public final class MenuAccess {
    private MenuAccess() {}
    public static void init() {
        ScreenEvents.AFTER_INIT.register((client,screen,width,height) -> {
            if (!(screen instanceof TitleScreen || screen instanceof GameMenuScreen)) return;
            Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("VelowClient"),
                    button -> client.setScreen(new VelowScreen(screen))).dimensions(Math.max(4,width - 108),8,100,20).build());
            if (screen instanceof TitleScreen && io.github.velowgaw.velow.ClientTools.OPTIONS.home())
                client.setScreen(new HomeScreen(screen));
        });
    }
}
