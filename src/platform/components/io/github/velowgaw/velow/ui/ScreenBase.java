package io.github.velowgaw.velow.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import java.time.Duration;

abstract class ScreenBase extends Screen {
    ScreenBase(Text title) { super(title); }
    protected void backdrop(DrawContext g, float delta) {
        if (client.world == null) renderPanoramaBackground(g, delta);
    }
    protected void delay(ClickableWidget widget) { widget.setTooltipDelay(Duration.ofMillis(550)); }
    protected boolean wheel(double x, double y, double amount) { return false; }
    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) { return wheel(x, y, vertical); }
}
