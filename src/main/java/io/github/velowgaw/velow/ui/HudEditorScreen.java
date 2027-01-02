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
    private int startScale,painted;
    public int paintedFrames(){return painted;}
    public HudEditorScreen(Screen parent) { super(Text.literal("VelowClient HUD")); this.parent=parent; }
    private String tr(String key) { return I18n.translate("velow.hud."+key); }
    @Override protected void init() {
        clearText();controls.clear();HudOverlay.resetMeasurements();selected=null;
        hint=tr("hint");scaleText=ClientTools.OPTIONS.scale()+"%";
        int action=Math.max(1,Math.min((width-128)/2,
                Math.max(44,Math.min(80,Math.max(titleWidth(tr("done")),titleWidth(tr("reset")))+16))));
        int bar=2*action+104,start=(width-bar)/2,scale=start+2*action+8;
        toolbar(start,action,tr("done"),tr("done"),this::close);
        toolbar(start+action+4,action,tr("reset"),tr("reset"),()->{ClientTools.OPTIONS.resetPositions();ClientTools.save();});
        toolbar(scale,24,"−",tr("smaller"),()->setScale(ClientTools.OPTIONS.scale()-Modules.SCALE_STEP));
        toolbar(scale+26,44,null,tr("size"),()->setScale(100));
        toolbar(scale+72,24,"+",tr("larger"),()->setScale(ClientTools.OPTIONS.scale()+Modules.SCALE_STEP));
        var options=ClientTools.OPTIONS;
        if(options.hud().isEmpty()){
            String choose=tr("empty");
            controls.add(addDrawableChild(new Action(width/2-92,height/2-14,184,28,choose,(g,x,y,w,h,over)->{
                rounded(g,x,y,w,h,over?palette().hover:palette().sidebar);
                compactTitle(g,choose,x+w/2,y+h/2,w-12,palette().text);
            },()->client.setScreen(HubScreen.hud(this)))));
        }
        int button=90;
        for(String key:new String[]{"grid","snap","guides"})
            button=Math.max(button,titleWidth(tr(key))+48);
        button=Math.min(button,(width-12)/3);
        int x=(width-3*button-6)/2;
        toggle(x,button,"grid",options::grid,options::toggleGrid);
        toggle(x+button+3,button,"snap",options::snap,options::toggleSnap);
        toggle(x+2*(button+3),button,"guides",options::guides,options::toggleGuides);
    }
    private void toggle(int left,int w,String key,java.util.function.BooleanSupplier state,Runnable change){
        String name=tr(key),enabled=I18n.translate("velow.on"),disabled=I18n.translate("velow.off");
        controls.add(addDrawableChild(new Action(left,height-43,w,20,name,(g,x,y,b,h,over)->{
            var c=palette();boolean on=state.getAsBoolean();
            rounded(g,x,y,b,h,over?c.hover:c.sidebar);
            int available=Math.max(1,b-48);
            compactTitle(g,name,x+6+Math.min(titleWidth(name),available)/2,
                    y+h/2,available,on?c.text:c.muted);
            pill(g,x+b-38,y+h/2,on);
        },()->{change.run();ClientTools.save();}).narration(()->name+" · "+(state.getAsBoolean()?enabled:disabled))));
    }
    private void setScale(int target){
        var options=ClientTools.OPTIONS;int previous=options.scale();options.scale(target);
        if(previous!=options.scale() && !ClientTools.save())options.scale(previous);
        scaleText=options.scale()+"%";
    }
    private void toolbar(int left,int width,String name,String accessible,Runnable action) {
        controls.add(addDrawableChild(new Action(left,4,width,20,accessible,(g,x,y,w,h,over)->{
            rounded(g,x,y,w,h,over?palette().hover:palette().sidebar);
            if(name==null)monoCenter(g,scaleText,x+w/2,y+h/2,palette().accent);
            else compactTitle(g,name,x+w/2,y+h/2,w-4,palette().text);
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
        painted++;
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
                resizing=dx>=w*s-Math.min(w*s*.45,Math.max(12,8*s)) && dy>=h*s-Math.min(h*s*.6,Math.max(12,8*s));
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
