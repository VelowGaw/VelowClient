package io.github.velowgaw.velow.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

final class Textures {
    // Native extraction already batches commands; never force a graphics submission here.
    static void batch(net.minecraft.client.gui.GuiGraphicsExtractor g, Runnable paint) { paint.run(); }

    static void draw(GuiGraphicsExtractor g,Identifier texture,int x,int y,int size,int u,int sourceSize,int textureWidth) {
        g.blit(RenderPipelines.GUI_TEXTURED,texture,x,y,u,0,size,size,sourceSize,sourceSize,textureWidth,sourceSize);
    }
}
