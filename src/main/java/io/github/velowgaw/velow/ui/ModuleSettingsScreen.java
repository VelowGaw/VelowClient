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
    private record Line(String text,int y,int width) {}
    private final List<Line> lines=new ArrayList<>();
    private MenuViewport view;
    private int left,top,content,panelHeight;
    private String title,factor,hint,status;
    private String hex="";
    private boolean saved=true,colors,editingHex;

    public static boolean supports(Feature feature) { return feature==Feature.ZOOM || feature==Feature.CROSSHAIR; }
    public Feature feature() { return feature; }
    public ModuleSettingsScreen(Screen parent,Feature feature) {
        super(Text.literal("VelowClient Module Settings"));
        if(!supports(feature))throw new IllegalArgumentException("No options page for "+feature);
        this.parent=parent;this.feature=feature;
    }
    private String tr(String key) { return I18n.translate("velow."+key); }
    @Override protected void init() {
        clearText();controls.clear();lines.clear();
        view=MenuViewport.of(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),width,height,LOOK.uiScale());
        panelHeight=feature==Feature.ZOOM?214:236;
        content=Math.min(440,view.width()-24);left=(view.width()-content)/2;top=(view.height()-panelHeight)/2;
        title=ClientTools.displayName(feature)+" · "+tr("module.settings");
        hint=tr(feature==Feature.ZOOM?"zoom.hint":"crosshair.hint");status=tr(saved?"modules.local":"error");
        control(left+content-82,top+10,70,24,tr("close"),true,this::close);
        if(feature==Feature.CROSSHAIR){crosshair();return;}
        factor=tr("zoom.factor")+" · "+ClientTools.OPTIONS.zoomFactor()+"×";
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
    private void crosshair() {
        var options=ClientTools.OPTIONS.crosshair();int row=content-132;
        if(!editingHex)hex=String.format(java.util.Locale.ROOT,"%06X",options.rgb());
        control(left+12,top+36,(content-28)/2,20,tr("crosshair.shape"),true,()->{colors=false;editingHex=false;clearAndInit();});
        control(left+16+(content-28)/2,top+36,(content-28)/2,20,tr("crosshair.color"),true,()->{colors=true;editingHex=false;clearAndInit();});
        if(!colors) {
            control(left+12,top+62,row,24,tr("crosshair.style")+" · "+tr("crosshair.style."+options.style().key()),true,
                    ()->change(options::nextStyle));
            number("crosshair.size",""+options.size(),90,row,options.size()>1,options.size()<30,
                    ()->options.size(options.size()-1),()->options.size(options.size()+1));
            boolean outlined=options.style()!=io.github.velowgaw.velow.modules.CrosshairSettings.Style.DOT;
            number("crosshair.thickness",""+options.thickness(),118,row,outlined && options.thickness()>.5,outlined && options.thickness()<10,
                    ()->options.thickness(options.thickness()-.5),()->options.thickness(options.thickness()+.5));
            boolean cross=options.style()==io.github.velowgaw.velow.modules.CrosshairSettings.Style.CROSS;
            number("crosshair.gap",""+options.gap(),146,row,cross && options.gap()>0,cross && options.gap()<15,
                    ()->options.gap(options.gap()-1),()->options.gap(options.gap()+1));
        } else {
            for(int i=0;i<3;i++) {
                int shift=16-i*8;String key="crosshair."+(i==0?"red":i==1?"green":"blue");
                number(key,""+options.channel(shift),62+i*28,row,options.channel(shift)>0,options.channel(shift)<255,
                        ()->options.channel(shift,options.channel(shift)-1),()->options.channel(shift,options.channel(shift)+1));
            }
            control(left+12,top+146,row,24,tr("crosshair.hex")+" · #"+hex,true,()->{editingHex=true;hex="";clearAndInit();});
            control(left+content-116,top+156,104,18,tr("crosshair.apply"),editingHex && hex.length()==6,
                    ()->{options.rgb(Integer.parseInt(hex,16));editingHex=false;change(()->{});});
        }
        control(left+12,top+178,content-24,22,tr("crosshair.reset"),true,()->{editingHex=false;change(options::reset);});
    }
    private void number(String key,String value,int y,int w,boolean less,boolean more,Runnable lower,Runnable raise) {
        lines.add(new Line(tr(key)+" · "+value,y+8,w-72));
        control(left+12+w-64,top+y,28,24,"−",tr(key+".less"),less,()->change(lower));
        control(left+12+w-28,top+y,28,24,"+",tr(key+".more"),more,()->change(raise));
    }
    private void change(Runnable action) { action.run();saved=ClientTools.save();clearAndInit(); }
    private void control(int x,int y,int w,int h,String label,boolean active,Runnable action) {
        control(x,y,w,h,label,label,active,action);
    }
    private void control(int x,int y,int w,int h,String label,String accessible,boolean active,Runnable action) {
        var b=new Action(x,y,w,h,accessible,(g,px,py,pw,ph,over)->{
            var c=palette();boolean selected=feature==Feature.CROSSHAIR && py==top+36 && (px==left+12)!=colors;
            box(g,px,py,pw,ph,selected?blend(c.sidebar,c.accent,.22f):active && over?c.hover:c.background);
            if(selected)box(g,px,py+ph-2,pw,2,c.accent);
            if(pw==28)titleCenter(g,label,px+pw/2,py+ph/2,active?c.text:c.muted);
            else fitHeading(g,label,px+8,py+(ph-8)/2,pw-16,active?c.text:c.muted);
        },action);
        b.active=active;controls.add(b);addDrawableChild(b);
    }
    @Override public void render(DrawContext g,int mx,int my,float delta) {
        g.fill(0,0,width,height,alpha(palette().background,242));
        Textures.batch(g,()->paint(g,mx,my));
    }
    private void paint(DrawContext g,int mx,int my) {
        var matrices=g.getMatrices();matrices.push();matrices.scale((float)view.scaleX(),(float)view.scaleY(),1);
        box(g,left,top,content,panelHeight,palette().border);box(g,left+1,top+1,content-2,panelHeight-2,palette().card);
        logo(g,left+12,top+11,20);
        fitHeading(g,title,left+40,top+18,content-132,palette().text);
        if(feature==Feature.ZOOM)fit(g,factor,left+16,top+54,content-112,palette().text);
        else {
            box(g,left+content-120,top+62,108,92,palette().background);
            CrosshairPainter.draw(g,ClientTools.OPTIONS.crosshair(),left+content-66,top+108);
            for(var line:lines)fit(g,line.text(),left+16,top+line.y(),line.width(),palette().text);
        }
        fit(g,hint,left+12,top+panelHeight-29,content-24,palette().muted);
        fit(g,status,left+12,top+panelHeight-14,content-24,palette().muted);
        for(var b:controls)b.renderMenu(g,(int)view.localX(mx),(int)view.localY(my));
        matrices.pop();
    }
    @Override protected boolean type(int codepoint) {
        if(!editingHex)return false;
        if(hex.length()<6 && codepoint<128 && Character.digit(codepoint,16)>=0) {
            hex+=(char)Character.toUpperCase(codepoint);clearAndInit();
        }
        return true;
    }
    @Override protected boolean searchKey(int key) {
        if(!editingHex)return false;
        if(key==259 && !hex.isEmpty()){hex=hex.substring(0,hex.length()-1);clearAndInit();}
        if(key==256){editingHex=false;clearAndInit();}
        if(key==257 && hex.length()==6){ClientTools.OPTIONS.crosshair().rgb(Integer.parseInt(hex,16));editingHex=false;change(()->{});}
        return true;
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        x=view.localX(x);y=view.localY(y);
        for(var b:controls)if(b.mouseClicked(x,y,button))return true;
        return false;
    }
    @Override public void close() {ClientTools.save();client.setScreen(parent);}
    @Override public boolean shouldPause(){return parent!=null && parent.shouldPause();}
}
