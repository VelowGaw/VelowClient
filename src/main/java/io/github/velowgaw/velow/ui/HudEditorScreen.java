package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules;
import io.github.velowgaw.velow.modules.Modules.Feature;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import static io.github.velowgaw.velow.ui.Panel.*;

/** Drag/touch positioning in normalized coordinates, saved once on release rather than per frame. */
public final class HudEditorScreen extends ScreenBase {
    private final Screen parent;
    private Feature selected;
    private String hint,scaleText;
    private double dx,dy;
    public HudEditorScreen(Screen parent) { super(Text.literal("VelowClient HUD")); this.parent=parent; }
    private String tr(String key) { return I18n.translate("velow.hud."+key); }
    @Override protected void init() {
        clearText();hint=tr("hint");scaleText=ClientTools.OPTIONS.scale()+"%";
        int bw=Math.min(60,Math.max(1,(width-12)/4)),start=(width-4*bw-6)/2;
        toolbar(start,bw,tr("done"),false,this::close);
        toolbar(start+bw+3,2*bw,tr("reset"),false,()->{ClientTools.OPTIONS.resetPositions();ClientTools.save();});
        toolbar(start+3*bw+6,bw,tr("size"),true,()->{
            int n=ClientTools.OPTIONS.scale()+25;ClientTools.OPTIONS.scale(n>150?75:n);
            scaleText=ClientTools.OPTIONS.scale()+"%";ClientTools.save();
        });
    }
    private void toolbar(int left,int width,String name,boolean scale,Runnable action) {
        addDrawableChild(new Action(left,4,width,19,name,(g,x,y,w,h,over)->{
            box(g,x,y,w,h,over?palette().accent:palette().border);
            box(g,x+1,y+1,w-2,h-2,over?palette().hover:palette().sidebar);
            if(scale)monoCenter(g,scaleText,x+w/2,y+h/2,palette().text);
            else titleCenter(g,name,x+w/2,y+h/2,palette().text);
        },action));
    }
    @Override public void render(DrawContext g,int mx,int my,float delta) {
        g.fill(0,0,width,height,0x880d1018);
        HudOverlay.paint(g,width,height,true);
        super.render(g,mx,my,delta);
        box(g,0,height-21,width,21,alpha(palette().background,220));
        fit(g,hint,8,height-15,width-16,palette().text);
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        if(button!=0) return super.mouseClicked(x,y,button);
        // Only the toolbar's actual hitboxes take priority. A blanket top-row
        // exclusion makes default top-left HUD panels impossible to drag.
        if(super.mouseClicked(x,y,button)) return true;
        float s=ClientTools.OPTIONS.scale()/100f; x/=s;y/=s;
        int sw=(int)(width/s),sh=(int)(height/s);
        for(var f:ClientTools.OPTIONS.hud()) {
            int w=Math.min(sw,HudOverlay.itemWidth(f)),h=Math.min(sh,HudOverlay.itemHeight(f));
            var p=ClientTools.OPTIONS.position(f);int px=p.pixelX(sw,w),py=p.pixelY(sh,h);
            if(x>=px && x<px+w && y>=py && y<py+h) {selected=f;dx=x-px;dy=y-py;return true;}
        }
        return false;
    }
    @Override protected boolean drag(double x,double y,int button) {
        if(selected==null || button!=0) return false;
        float s=ClientTools.OPTIONS.scale()/100f; int sw=(int)(width/s),sh=(int)(height/s);
        ClientTools.OPTIONS.position(selected,Modules.Position.fromPixels((int)(x/s-dx),(int)(y/s-dy),Math.min(sw,HudOverlay.itemWidth(selected)),Math.min(sh,HudOverlay.itemHeight(selected)),sw,sh));
        return true;
    }
    @Override protected boolean release(double x,double y,int button) {
        if(selected==null) return false;selected=null;ClientTools.save();return true;
    }
    @Override public void close() { ClientTools.save();client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
