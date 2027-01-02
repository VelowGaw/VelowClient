package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Feature;
import io.github.velowgaw.velow.modules.KeySettings;
import io.github.velowgaw.velow.modules.CoordinateSettings;
import static io.github.velowgaw.velow.modules.KeySettings.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import static io.github.velowgaw.velow.ui.Panel.*;

/** Small cached HUD surfaces; no blur, framebuffer, shader or full-screen rendering pass. */
public final class HudOverlay {
    private static final Feature[] FEATURES=Feature.values();
    private static final String[][] MEASURED=new String[FEATURES.length][];
    private static final int[] WIDTHS=new int[FEATURES.length];
    private static final String[] EMPTY_LABELS=new String[FEATURES.length];
    private HudOverlay() {}
    public static void render(DrawContext g) {
        var c=MinecraftClient.getInstance();
        if(c.world==null || c.player==null || c.options.hudHidden || c.currentScreen instanceof HudEditorScreen) return;
        // Crosshair-only users must not pay for the HUD batching lambda/matrix/text path.
        if(!ClientTools.OPTIONS.hud().isEmpty() || !ClientTools.warning.isEmpty())
            paint(g,c.getWindow().getScaledWidth(),c.getWindow().getScaledHeight(),false);
        if(ClientTools.customCrosshair())CrosshairPainter.draw(g,ClientTools.OPTIONS.crosshair(),
                c.getWindow().getScaledWidth()/2,c.getWindow().getScaledHeight()/2);
    }
    static int itemWidth(Feature f) {
        if(f==Feature.KEYSTROKES)return ClientTools.OPTIONS.keys().width();
        String[] lines=ClientTools.lines(f);
        if(MEASURED[f.ordinal()]==lines && WIDTHS[f.ordinal()]>0)return WIDTHS[f.ordinal()];
        int w=80;
        if(lines.length==0){
            EMPTY_LABELS[f.ordinal()]=ClientTools.displayName(f);
            w=Math.max(w,labelWidth(EMPTY_LABELS[f.ordinal()])+16);
        }
        for(String line:lines)w=Math.max(w,labelWidth(line)+16);
        MEASURED[f.ordinal()]=lines;WIDTHS[f.ordinal()]=Math.min(280,w);
        return WIDTHS[f.ordinal()];
    }
    static void resetMeasurements(){java.util.Arrays.fill(MEASURED,null);}
    static int itemHeight(Feature f) {
        if(f==Feature.KEYSTROKES)return ClientTools.OPTIONS.keys().height();
        return Math.max(1,ClientTools.lines(f).length)*14+8;
    }
    static int extent(int screen,float scale,int item){return Math.max(item,(int)(screen/scale));}
    private static void key(DrawContext g,KeySettings keys,int x,int y,int w,int h,String name,boolean down){
        box(g,x,y,w,h,keys.fill(down));
        if(name==null)box(g,x+w/4,y+h/2-1,w/2,2,keys.ink(down));
        else titleCenter(g,name,x+w/2,y+h/2,keys.ink(down));
    }
    private static void keyboard(DrawContext g,int x,int y,boolean editing){
        var keys=ClientTools.OPTIONS.keys();int n=keys.size(),step=n+keys.gap(),w=keys.width();
        int mask=editing?FORWARD|RIGHT:ClientTools.keyMask();
        key(g,keys,x+step,y,n,n,"W",(mask&FORWARD)!=0);
        if((mask&SPRINT)!=0)box(g,x+step+2,y+n-3,n-4,2,keys.ink((mask&FORWARD)!=0));
        y+=step;
        key(g,keys,x,y,n,n,"A",(mask&LEFT)!=0);
        key(g,keys,x+step,y,n,n,"S",(mask&BACK)!=0);
        key(g,keys,x+2*step,y,n,n,"D",(mask&RIGHT)!=0);
        y+=step;
        if(keys.mouse()){
            int half=(w-keys.gap())/2;
            key(g,keys,x,y,half,n,"L",(mask&ATTACK)!=0);
            key(g,keys,x+half+keys.gap(),y,w-half-keys.gap(),n,"R",(mask&USE)!=0);
            y+=step;
        }
        if(keys.space())key(g,keys,x,y,w,n/2,null,(mask&JUMP)!=0);
    }
    private static void textPanel(DrawContext g,Feature f,int x,int y,int bw,int bh){
        var coords=f==Feature.COORDINATES?ClientTools.OPTIONS.coordinates():null;
        var fps=f==Feature.FPS?ClientTools.OPTIONS.readout(f):null;
        int opacity=coords!=null?(coords.background()?coords.opacity():0):fps!=null?(fps.background()?fps.opacity():0):210;
        if(opacity>0){
            box(g,x,y,bw,bh,alpha(palette().sidebar,opacity));
            box(g,x,y,2,bh,alpha(palette().accent,opacity));
        }
        String[] lines=ClientTools.lines(f);
        if(lines.length==0)fit(g,EMPTY_LABELS[f.ordinal()],x+8,y+7,bw-14,palette().text);
        for(int i=0;i<lines.length;i++) {
            int dy=y+7+i*14;
            if(i==0 && coords!=null && coords.split(lines) && labelWidth(lines[i])<=bw-16){
                int dx=x+8;
                for(int axis=0;axis<3;axis++){
                    String part=coords.part(axis);label(g,part,dx,dy,coords.color(axis));dx+=labelWidth(part);
                }
            }else{
                int color=fps!=null?fps.ink(palette().text,ClientTools.currentFps()):
                        coords==null?palette().text:coords.color(coords.mode()==CoordinateSettings.Mode.DETAILED?i:-1);
                fit(g,lines[i],x+8,dy,bw-14,color);
            }
        }
    }
    static void paint(DrawContext g,int sw,int sh,boolean editing) {
        Textures.batch(g,()-> {
            var options=ClientTools.OPTIONS;
            var matrices=g.getMatrices();var panels=options.hud();
            for(int index=0;index<panels.size();index++) {
                var f=panels.get(index);
                int bw=itemWidth(f),bh=itemHeight(f);
                float scale=options.renderScale(f,sw,sh,bw,bh);
                int w=extent(sw,scale,bw),h=extent(sh,scale,bh);
                if(scale!=1f){matrices.push();matrices.scale(scale,scale,1);}
                var p=options.position(f); int x=p.pixelX(w,bw),y=p.pixelY(h,bh);
                if(f==Feature.KEYSTROKES)keyboard(g,x,y,editing);
                else textPanel(g,f,x,y,bw,bh);
                if(editing){
                    g.drawBorder(x,y,bw,bh,palette().accent);
                    box(g,x+bw-6,y+bh-6,6,6,palette().text);
                }
                if(scale!=1f)matrices.pop();
            }
            if(!ClientTools.warning.isEmpty())center(g,ClientTools.warning,sw/2,sh-56,0xffffc080);
        });
    }
}
