package io.github.velowgaw.velow.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

final class Textures {
    // Without this scope 1.20/1.21.1 flushes the GPU buffer after EACH fill and text call.
    // Vanilla flushes before immediate textures and scissor changes, preserving painter order.
    @SuppressWarnings("deprecation")
    static void batch(DrawContext g, Runnable paint) { g.draw(paint); }

    static void draw(DrawContext g, Identifier id, int x, int y, int size, int u, int crop, int width) {
        g.drawTexture(id, x, y, size, size, (float)u, 0f, crop, crop, width, crop);
    }
}
