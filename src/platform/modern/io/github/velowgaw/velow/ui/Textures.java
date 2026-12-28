package io.github.velowgaw.velow.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;

final class Textures {
    static void draw(DrawContext g, Identifier id, int x, int y, int size, int u, int crop, int width) {
        g.drawTexture(RenderLayer::getGuiTextured, id, x, y, u, 0f, size, size, crop, crop, width, crop);
    }
}
