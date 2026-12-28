package io.github.velowgaw.velow.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

final class Textures {
    static void draw(DrawContext g, Identifier id, int x, int y, int size, int u, int crop, int width) {
        g.drawTexture(id, x, y, size, size, (float)u, 0f, crop, crop, width, crop);
    }
}
