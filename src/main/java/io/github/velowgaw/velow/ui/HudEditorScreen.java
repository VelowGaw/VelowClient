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
    private final java.util.List<Action> controls=new java.util.ArrayList<>();
    private Feature selected;
    private String hint,scaleText,selection;
    private double dx,dy,startX,startY,anchorX,anchorY;
    private boolean resizing;
    private int startScale;
    public HudEditorScreen(Screen parent) { super(Text.literal("VelowClient HUD")); this.parent=parent; }
    private String tr(String key) { return I18n.translate("velow.hud."+key); }
    @Override protected void init() {
        clearText();controls.clear();HudOverlay.resetMeasurements();selected=null;
        hint=tr("hint");scaleText=ClientTools.OPTIONS.scale()+"%";
        int bw=Math.min(60,Math.max(1,(width-12)/4)),start=(width-4*bw-6)/2;
        toolbar(start,bw,tr("done"),false,this::close);
        toolbar(start+bw+3,2*bw,tr("reset"),false,()->{ClientTools.OPTIONS.resetPositions();ClientTools.save();});
        toolbar(start+3*bw+6,bw,tr("size"),true,()->{
            int n=ClientTools.OPTIONS.scale()+25;ClientTools.OPTIONS.scale(n>150?75:n);
            scaleText=ClientTools.OPTIONS.scale()+"%";ClientTools.save();
        });
        var options=ClientTools.OPTIONS;
        if(options.hud().isEmpty()){
            String choose=tr("empty");
            controls.add(addDrawableChild(new Action(width/2-92,height/2-14,184,28,choose,(g,x,y,w,h,over)->{
                rounded(g,x,y,w,h,over?palette().hover:palette().sidebar);
                compactTitle(g,choose,x+w/2,y+h/2,w-12,palette().text);
            },()->client.setScreen(HubScreen.hud(this)))));
        }
        int button=Math.min(90,(width-12)/3),x=(width-3*button-6)/2;
        toggle(x,button,"grid",options::grid,options::toggleGrid);
        toggle(x+button+3,button,"snap",options::snap,options::toggleSnap);
        toggle(x+2*(button+3),button,"guides",options::guides,options::toggleGuides);
    }
    private void toggle(int left,int w,String key,java.util.function.BooleanSupplier state,Runnable change){
        String name=tr(key);
        controls.add(addDrawableChild(new Action(left,height-43,w,20,name,(g,x,y,b,h,over)->{
            var c=palette();boolean on=state.getAsBoolean();
            box(g,x,y,b,h,over?c.hover:c.sidebar);
            if(on)box(g,x,y+h-2,b,2,c.accent);
            titleCenter(g,name,x+b/2,y+h/2,on?c.text:c.muted);
        },()->{change.run();ClientTools.save();})));
    }
    private void toolbar(int left,int width,String name,boolean scale,Runnable action) {
        controls.add(addDrawableChild(new Action(left,4,width,19,name,(g,x,y,w,h,over)->{
            box(g,x,y,w,h,over?palette().accent:palette().border);
            box(g,x+1,y+1,w-2,h-2,over?palette().hover:palette().sidebar);
            if(scale)monoCenter(g,scaleText,x+w/2,y+h/2,palette().text);
            else titleCenter(g,name,x+w/2,y+h/2,palette().text);
        },action)));
    }
    @Override public void render(DrawContext g,int mx,int my,float delta) {
        g.fill(0,0,width,height,0x880d1018);
        var options=ClientTools.OPTIONS;var c=palette();
        if(options.grid()){
            int color=alpha(c.muted,42);
            for(int x=Modules.GRID;x<width;x+=Modules.GRID)box(g,x,0,1,height,color);
            for(int y=Modules.GRID;y<height;y+=Modules.GRID)box(g,0,y,width,1,color);
        }
        if(options.guides()){
            int color=alpha(c.accent,selected==null?80:190);
            box(g,width/2,0,1,height,color);box(g,0,height/2,width,1,color);
        }
        HudOverlay.paint(g,width,height,true);
        // Screen.render can apply the Vanilla blur after the editable panels on 1.21.x.
        if(selected==null)for(var b:controls)b.renderMenu(g,mx,my);
        box(g,0,height-21,width,21,alpha(palette().background,220));
        fit(g,selected==null?hint:selection,8,height-15,width-16,palette().text);
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        if(button!=0) return super.mouseClicked(x,y,button);
        // Only the toolbar's actual hitboxes take priority. A blanket top-row
        // exclusion makes default top-left HUD panels impossible to drag.
        if(super.mouseClicked(x,y,button)) return true;
        var options=ClientTools.OPTIONS;var panels=options.hud();
        for(int i=panels.size()-1;i>=0;i--) {
            var f=panels.get(i);int w=HudOverlay.itemWidth(f),h=HudOverlay.itemHeight(f);
            float s=options.renderScale(f,width,height,w,h);
            var p=options.position(f);
            double px=p.pixelX(HudOverlay.extent(width,s,w),w)*s,py=p.pixelY(HudOverlay.extent(height,s,h),h)*s;
            if(x>=px && x<px+w*s && y>=py && y<py+h*s) {
                selected=f;dx=x-px;dy=y-py;anchorX=px;anchorY=py;startX=x;startY=y;
                resizing=dx>=w*s-Math.max(8,7*s) && dy>=h*s-Math.max(8,7*s);
                startScale=options.panelScale(f);selection=ClientTools.displayName(f)+"  ·  "+startScale+"%";
                return true;
            }
        }
        return false;
    }
    @Override protected boolean drag(double x,double y,int button) {
        if(selected==null || button!=0) return false;
        var options=ClientTools.OPTIONS;int w=HudOverlay.itemWidth(selected),h=HudOverlay.itemHeight(selected);
        if(resizing){
            double movement=((x-startX)*w+(y-startY)*h)/(w*w+h*h);
            options.panelScale(selected,startScale+(int)Math.round(movement*10000/options.scale()));
            selection=ClientTools.displayName(selected)+"  ·  "+options.panelScale(selected)+"%";
        }
        float s=options.renderScale(selected,width,height,w,h);
        int sw=HudOverlay.extent(width,s,w),sh=HudOverlay.extent(height,s,h);
        double px=resizing?anchorX:options.align(x-dx,w*s,width),py=resizing?anchorY:options.align(y-dy,h*s,height);
        options.position(selected,Modules.Position.fromPixels((int)Math.round(px/s),(int)Math.round(py/s),w,h,sw,sh));
        return true;
    }
    @Override protected boolean release(double x,double y,int button) {
        if(selected==null || button!=0)return false;selected=null;ClientTools.save();return true;
    }
    @Override public void close() { ClientTools.save();client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
