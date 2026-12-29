package io.github.velowgaw.velow.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Language;
import io.github.velowgaw.velow.Appearance;
import io.github.velowgaw.velow.VelowClient;

/** Shared painting primitives; positions use the independently scaled menu canvas. */
final class Panel {
    private static final Identifier FONT = Identifier.of("velowclient", "ui");
    private static final Identifier HEADING = Identifier.of("velowclient", "heading");
    private static final Identifier MONO = Identifier.of("velowclient", "mono");
    private static final Identifier ICONS = Identifier.of("velowclient", "icons.png");
    private static final Identifier LOGO = Identifier.of("velowclient", "icon.png");

    private Panel() {}
    static Appearance.Theme palette() { return VelowClient.LOOK.theme(); }
    static int alpha(int color, int alpha) { return color & 0xffffff | Math.max(0, Math.min(255, alpha)) << 24; }
    static int blend(int a, int b, float amount) {
        float t = Math.max(0, Math.min(1, amount));
        int r = (int)((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t);
        int g = (int)((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t);
        int blue = (int)((a & 255) * (1 - t) + (b & 255) * t);
        return 0xff000000 | r << 16 | g << 8 | blue;
    }

    static void box(DrawContext g, int x, int y, int w, int h, int color) {
        if (w < 1 || h < 1) return;
        if (w < 12 || h < 12) { g.fill(x, y, x + w, y + h, color); return; }
        g.fill(x + 5, y, x + w - 5, y + 1, color);
        g.fill(x + 3, y + 1, x + w - 3, y + 2, color);
        g.fill(x + 2, y + 2, x + w - 2, y + 3, color);
        g.fill(x + 1, y + 3, x + w - 1, y + 5, color);
        g.fill(x, y + 5, x + w, y + h - 5, color);
        g.fill(x + 1, y + h - 5, x + w - 1, y + h - 3, color);
        g.fill(x + 2, y + h - 3, x + w - 2, y + h - 2, color);
        g.fill(x + 3, y + h - 2, x + w - 3, y + h - 1, color);
        g.fill(x + 5, y + h - 1, x + w - 5, y + h, color);
    }

    static void icon(DrawContext g, int index, int x, int y, int size) {
        Textures.draw(g, ICONS, x, y, size, index * 32, 32, 512);
    }

    static void logo(DrawContext g, int x, int y, int size) {
        Textures.draw(g, LOGO, x, y, size, 0, 128, 128);
    }

    static Text styled(String s) { return Text.literal(s).styled(style -> style.withFont(FONT)); }
    static Text titled(String s) { return Text.literal(s).styled(style -> style.withFont(HEADING)); }
    static Text numbered(String s) { return Text.literal(s).styled(style -> style.withFont(MONO)); }

    static void heading(DrawContext g, String s, int x, int y) {
        g.drawText(MinecraftClient.getInstance().textRenderer,
                titled(s), x, y, palette().text, false);
    }

    static void label(DrawContext g, String s, int x, int y, int color) {
        g.drawText(MinecraftClient.getInstance().textRenderer, styled(s), x, y, color, false);
    }
    static void mono(DrawContext g, String s, int x, int y, int color) {
        g.drawText(MinecraftClient.getInstance().textRenderer, numbered(s), x, y, color, false);
    }
    static void monoCenter(DrawContext g, String s, int x, int y, int color) {
        var font = MinecraftClient.getInstance().textRenderer;
        Text text = numbered(s);
        g.drawText(font, text, x - font.getWidth(text) / 2, y - 4, color, false);
    }

    static void center(DrawContext g, String s, int x, int y, int color) {
        var font = MinecraftClient.getInstance().textRenderer;
        Text text = styled(s);
        g.drawText(font, text, x - font.getWidth(text) / 2, y - 4, color, false);
    }

    static void fit(DrawContext g, String s, int x, int y, int w, int color) {
        fitText(g,styled(s),x,y,w,color);
    }
    static void fitHeading(DrawContext g, String s, int x, int y, int w, int color) {
        fitText(g,titled(s),x,y,w,color);
    }
    private static void fitText(DrawContext g, Text text, int x, int y, int w, int color) {
        if (w < 10) return;
        var font = MinecraftClient.getInstance().textRenderer;
        if (font.getWidth(text) <= w) g.drawText(font, text, x, y, color, false);
        else {
            var shortened = font.trimToWidth(text, w - 10);
            g.drawText(font, Language.getInstance().reorder(shortened), x, y, color, false);
            label(g, "...", x + font.getWidth(shortened), y, color);
        }
    }

    @FunctionalInterface interface Painter {
        void draw(DrawContext g, int x, int y, int w, int h, boolean hover);
    }

    static final class Action extends PressableWidget {
        private final Painter painter;
        private final Runnable action;

        Action(int x, int y, int w, int h, String name, Painter painter, Runnable action) {
            super(x, y, w, h, Text.literal(name));
            this.painter = painter;
            this.action = action;
        }
        @Override public void onPress() { action.run(); }

        // Newer vanilla widget renderers compare local mouse input with GUI-space scissors.
        // The menu owns clipping and input conversion, so update hover in menu coordinates here.
        void renderMenu(DrawContext g, int mx, int my) {
            if (!visible) return;
            hovered = isMouseOver(mx,my);
            paint(g);
        }

        // Yarn calls this renderButton in 1.20.1 and 1.20.2, renderWidget thereafter.
        protected void renderButton(DrawContext g, int mx, int my, float delta) {
            paint(g);
        }
        protected void renderWidget(DrawContext g, int mx, int my, float delta) {
            paint(g);
        }
        private void paint(DrawContext g) {
            painter.draw(g, getX(), getY(), getWidth(), getHeight(), isSelected());
            if (isFocused() && !isHovered()) g.drawBorder(getX(), getY(), getWidth(), getHeight(), palette().accent);
        }

        @Override protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            appendDefaultNarrations(builder);
        }
    }
}
