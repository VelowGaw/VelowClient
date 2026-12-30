package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Feature;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;
import static io.github.velowgaw.velow.ui.Panel.*;
import static io.github.velowgaw.velow.VelowClient.*;

/** Module-local options; opening or editing this page never enables gameplay. */
public final class ModuleSettingsScreen extends ScreenBase {
    private final Screen parent;
    private final Feature feature;
    private final List<Action> controls=new ArrayList<>();
    private MenuViewport view;
    private int left,top,content;
    private String title,factor,hint,status;
    private boolean saved=true;

    public static boolean supports(Feature feature) { return feature==Feature.ZOOM; }
    public ModuleSettingsScreen(Screen parent,Feature feature) {
        super(Text.literal("VelowClient Module Settings"));
        if(!supports(feature))throw new IllegalArgumentException("No options page for "+feature);
        this.parent=parent;this.feature=feature;
    }
    private String tr(String key) { return I18n.translate("velow."+key); }
    @Override protected void init() {
        clearText();controls.clear();
        view=MenuViewport.of(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),width,height,LOOK.uiScale());
        content=Math.min(440,view.width()-24);left=(view.width()-content)/2;top=(view.height()-214)/2;
        title=ClientTools.displayName(feature)+" · "+tr("module.settings");
        factor=tr("zoom.factor")+" · "+ClientTools.OPTIONS.zoomFactor()+"×";
        hint=tr("zoom.hint");status=tr(saved?"modules.local":"error");
        control(left+content-82,top+10,70,24,tr("close"),true,this::close);
        control(left+content-78,top+44,28,28,"−",tr("zoom.less"),ClientTools.OPTIONS.zoomFactor()>1.5,
                ()->change(()->ClientTools.OPTIONS.zoomFactor(ClientTools.OPTIONS.zoomFactor()-.5)));
        control(left+content-40,top+44,28,28,"+",tr("zoom.more"),ClientTools.OPTIONS.zoomFactor()<10,
                ()->change(()->ClientTools.OPTIONS.zoomFactor(ClientTools.OPTIONS.zoomFactor()+.5)));
        control(left+12,top+82,content-24,28,tr("zoom.mode")+" · "+tr(ClientTools.OPTIONS.zoomHold()?"zoom.hold":"zoom.toggle"),true,
                ()->change(ClientTools.OPTIONS::toggleZoomHold));
        control(left+12,top+116,content-24,28,tr("zoom.smooth")+" · "+tr(ClientTools.OPTIONS.zoomSmooth()?"on":"off"),true,
                ()->change(ClientTools.OPTIONS::toggleZoomSmooth));
        control(left+12,top+150,content-24,26,tr("zoom.reset"),true,()->change(ClientTools.OPTIONS::resetZoom));
    }
    private void change(Runnable action) { action.run();saved=ClientTools.save();clearAndInit(); }
    private void control(int x,int y,int w,int h,String label,boolean active,Runnable action) {
        control(x,y,w,h,label,label,active,action);
    }
    private void control(int x,int y,int w,int h,String label,String accessible,boolean active,Runnable action) {
        var b=new Action(x,y,w,h,accessible,(g,px,py,pw,ph,over)->{
            box(g,px,py,pw,ph,active && over?palette().hover:palette().sidebar);
            fitHeading(g,label,px+8,py+(ph-8)/2,pw-16,active?palette().text:palette().muted);
        },action);
        b.active=active;controls.add(b);addDrawableChild(b);
    }
    @Override public void render(DrawContext g,int mx,int my,float delta) {
        g.fill(0,0,width,height,alpha(palette().background,242));
        Textures.batch(g,()->paint(g,mx,my));
    }
    private void paint(DrawContext g,int mx,int my) {
        var matrices=g.getMatrices();matrices.push();matrices.scale((float)view.scaleX(),(float)view.scaleY(),1);
        box(g,left,top,content,214,palette().border);box(g,left+1,top+1,content-2,212,palette().card);
        fitHeading(g,title,left+12,top+18,content-104,palette().text);
        fit(g,factor,left+16,top+54,content-112,palette().text);
        fit(g,hint,left+12,top+185,content-24,palette().muted);
        fit(g,status,left+12,top+200,content-24,palette().muted);
        for(var b:controls)b.renderMenu(g,(int)view.localX(mx),(int)view.localY(my));
        matrices.pop();
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        x=view.localX(x);y=view.localY(y);
        for(var b:controls)if(b.mouseClicked(x,y,button))return true;
        return false;
    }
    @Override public void close() {ClientTools.save();client.setScreen(parent);}
    @Override public boolean shouldPause(){return parent!=null && parent.shouldPause();}
}
