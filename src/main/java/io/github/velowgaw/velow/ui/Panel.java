package io.github.velowgaw.velow.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Language;

/** Shared painting primitives; all positions in Minecraft GUI units. */
final class Panel {
    static final int TEXT = 0xfff1f5ff, MUTED = 0xffacb8cc, BLUE = 0xff3259f5, LINE = 0xff303b50;
    static final int CARD = 0xff1a2230, OVER = 0xff253249, TEAL = 0xff66e4c2;
    private static final Identifier FONT = Identifier.of("velowclient", "ui");
    private static final Identifier ICONS = Identifier.of("velowclient", "icons.png");
    private static final Identifier LOGO = Identifier.of("velowclient", "icon.png");

    private Panel() {}

    static void box(DrawContext g, int x, int y, int w, int h, int color) {
        g.fill(x + 3, y, x + w - 3, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        g.fill(x, y + 3, x + w, y + h - 3, color);
        g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        g.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }

    static void icon(DrawContext g, int index, int x, int y, int size) {
        Textures.draw(g, ICONS, x, y, size, index * 32, 32, 512);
    }

    static void logo(DrawContext g, int x, int y, int size) {
        Textures.draw(g, LOGO, x, y, size, 0, 128, 128);
    }

    static Text styled(String s) { return Text.literal(s).styled(style -> style.withFont(FONT)); }

    static void label(DrawContext g, String s, int x, int y, int color) {
        g.drawText(MinecraftClient.getInstance().textRenderer, styled(s), x, y, color, false);
    }

    static void center(DrawContext g, String s, int x, int y, int color) {
        var font = MinecraftClient.getInstance().textRenderer;
        Text text = styled(s);
        g.drawText(font, text, x - font.getWidth(text) / 2, y - 4, color, false);
    }

    static void fit(DrawContext g, String s, int x, int y, int w, int color) {
        var font = MinecraftClient.getInstance().textRenderer;
        Text text = styled(s);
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

        // Yarn calls this renderButton in 1.20.1 and 1.20.2, renderWidget thereafter.
        protected void renderButton(DrawContext g, int mx, int my, float delta) {
            paint(g);
        }
        protected void renderWidget(DrawContext g, int mx, int my, float delta) {
            paint(g);
        }
        private void paint(DrawContext g) {
            painter.draw(g, getX(), getY(), getWidth(), getHeight(), isSelected());
            if (isFocused() && !isHovered()) g.drawBorder(getX(), getY(), getWidth(), getHeight(), TEAL);
        }

        @Override protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            appendDefaultNarrations(builder);
        }
    }
}
