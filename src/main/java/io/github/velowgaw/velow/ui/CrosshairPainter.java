package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.modules.CrosshairSettings;
import net.minecraft.client.gui.DrawContext;

/** Cached rectangles only; no per-frame shape generation, strings, callbacks or post-processing. */
public final class CrosshairPainter {
    private CrosshairPainter() {}
    public static void draw(DrawContext g,CrosshairSettings options,int x,int y) {
        var geometry=options.geometry();int color=0xff000000|options.rgb();
        var matrices=g.getMatrices();matrices.push();float scale=.5f;matrices.scale(scale,scale,1);
        for(int i=0;i<geometry.count();i++) {
            int left=x*2+geometry.x(i),top=y*2+geometry.y(i);
            g.fill(left,top,left+geometry.width(i),top+geometry.height(i),color);
        }
        matrices.pop();
    }
}
