package io.github.velowgaw.velow.ui;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
final class Textures {
    static void batch(DrawContext g,Runnable paint){paint.run();}
    static void draw(DrawContext g,Identifier id,int x,int y,int size,int u,int crop,int width){
        g.drawTexture(RenderPipelines.GUI_TEXTURED,id,x,y,u,0f,size,size,crop,crop,width,crop);
    }
}
