package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Feature;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import static io.github.velowgaw.velow.ui.Panel.*;

/** Small cached HUD surfaces; no blur, framebuffer, shader or full-screen rendering pass. */
public final class HudOverlay {
    private static final Feature[] FEATURES=Feature.values();
    private static final String[][] MEASURED=new String[FEATURES.length][];
    private static final int[] WIDTHS=new int[FEATURES.length];
    private HudOverlay() {}
    public static void render(DrawContext g) {
        var c=MinecraftClient.getInstance();
        if(c.world==null || c.player==null || c.options.hudHidden || c.currentScreen instanceof HudEditorScreen) return;
        if(ClientTools.OPTIONS.hud().isEmpty() && ClientTools.warning.isEmpty() && !ClientTools.OPTIONS.enabled(Feature.CROSSHAIR)) return;
        paint(g,c.getWindow().getScaledWidth(),c.getWindow().getScaledHeight(),false);
        if(ClientTools.OPTIONS.enabled(Feature.CROSSHAIR) && c.currentScreen==null
                && c.options.getPerspective()==net.minecraft.client.option.Perspective.FIRST_PERSON && !c.player.isSpectator()) {
            int x=c.getWindow().getScaledWidth()/2,y=c.getWindow().getScaledHeight()/2;
            box(g,x-4,y,3,1,palette().accent);box(g,x+2,y,3,1,palette().accent);
            box(g,x,y-4,1,3,palette().accent);box(g,x,y+2,1,3,palette().accent);
        }
    }
    static int itemWidth(Feature f) {
        String[] lines=ClientTools.lines(f);
        if(MEASURED[f.ordinal()]==lines && WIDTHS[f.ordinal()]>0)return WIDTHS[f.ordinal()];
        int w=80;
        var c=MinecraftClient.getInstance();
        for(String line:lines) w=Math.max(w,c.textRenderer.getWidth(styled(line))+16);
        MEASURED[f.ordinal()]=lines;WIDTHS[f.ordinal()]=Math.min(280,w);
        return WIDTHS[f.ordinal()];
    }
    static int itemHeight(Feature f) { return Math.max(1,ClientTools.lines(f).length)*12+10; }
    static void paint(DrawContext g,int sw,int sh,boolean editing) {
        Textures.batch(g,()-> {
            var options=ClientTools.OPTIONS;
            float scale=options.scale()/100f;
            int w=Math.max(1,(int)(sw/scale)),h=Math.max(1,(int)(sh/scale));
            var matrices=g.getMatrices(); matrices.push(); matrices.scale(scale,scale,1);
            for(var f:options.hud()) {
                int bw=Math.min(w,itemWidth(f)),bh=Math.min(h,itemHeight(f));
                var p=options.position(f); int x=p.pixelX(w,bw),y=p.pixelY(h,bh);
                box(g,x,y,bw,bh,alpha(palette().sidebar,210));
                box(g,x,y,2,bh,palette().accent);
                String[] lines=ClientTools.lines(f);
                int rows=Math.max(0,(bh-10)/12);
                if(lines.length==0 && rows>0) fit(g,ClientTools.displayName(f),x+8,y+6,bw-14,palette().text);
                else for(int i=0;i<Math.min(lines.length,rows);i++) fit(g,lines[i],x+8,y+6+i*12,bw-14,palette().text);
                if(editing) g.drawBorder(x,y,bw,bh,palette().accent);
            }
            if(!ClientTools.warning.isEmpty()) center(g,ClientTools.warning,w/2,h-56,0xffffc080);
            matrices.pop();
        });
    }
}
