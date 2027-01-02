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
    private record Line(String text,int x,int y,int width) {}
    private record Swatch(int y,int color) {}
    private final List<Line> lines=new ArrayList<>();
    private final List<Swatch> swatches=new ArrayList<>();
    private MenuViewport view;
    private int left,top,content,panelHeight;
    private String title,factor,hint,status;
    private String hex="";
    private String colorKey="";
    private java.util.function.IntConsumer writeColor;
    private boolean saved=true,colors,editingHex;

    public static boolean supports(Feature feature) {
        return feature==Feature.ZOOM || feature==Feature.CROSSHAIR || feature==Feature.COORDINATES || feature==Feature.KEYSTROKES || feature==Feature.FPS || feature==Feature.WAYPOINTS;
    }
    public Feature feature() { return feature; }
    public ModuleSettingsScreen(Screen parent,Feature feature) {
        super(Text.literal("VelowClient Module Settings"));
        if(!supports(feature))throw new IllegalArgumentException("No options page for "+feature);
        this.parent=parent;this.feature=feature;
    }
    private String tr(String key) { return I18n.translate("velow."+key); }
    @Override protected void init() {
        clearText();controls.clear();lines.clear();swatches.clear();
        view=MenuViewport.of(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),width,height,LOOK.uiScale());
        panelHeight=feature==Feature.ZOOM?214:236;
        content=Math.min(440,view.width()-24);left=(view.width()-content)/2;top=(view.height()-panelHeight)/2;
        title=ClientTools.displayName(feature)+" · "+tr("module.settings");
        hint=tr(feature.key()+".hint");status=tr(saved?"modules.local":"error");
        control(left+content-82,top+10,70,24,tr("close"),true,this::close);
        if(feature==Feature.CROSSHAIR){crosshair();return;}
        if(feature==Feature.COORDINATES){coordinates();return;}
        if(feature==Feature.KEYSTROKES){keys();return;}
        if(feature==Feature.FPS){fps();return;}
        if(feature==Feature.WAYPOINTS){waypoints();return;}
        factor=tr("zoom.factor")+" · "+ClientTools.OPTIONS.zoomFactor()+"×";
        control(left+content-78,top+44,28,28,"−",tr("zoom.less"),ClientTools.OPTIONS.zoomFactor()>1.5,
                ()->change(()->ClientTools.OPTIONS.zoomFactor(ClientTools.OPTIONS.zoomFactor()-.5)));
        control(left+content-40,top+44,28,28,"+",tr("zoom.more"),ClientTools.OPTIONS.zoomFactor()<10,
                ()->change(()->ClientTools.OPTIONS.zoomFactor(ClientTools.OPTIONS.zoomFactor()+.5)));
        control(left+12,top+82,content-24,28,tr("zoom.mode")+" · "+tr(ClientTools.OPTIONS.zoomHold()?"zoom.hold":"zoom.toggle"),true,
                ()->change(ClientTools.OPTIONS::toggleZoomHold));
        boolean smooth=ClientTools.OPTIONS.zoomSmooth();
        switchControl(left+12,top+116,content-24,28,tr("zoom.smooth"),tr("zoom.smooth")+" · "+tr(smooth?"on":"off"),smooth,ClientTools.OPTIONS::toggleZoomSmooth);
        control(left+12,top+150,content-24,26,tr("zoom.reset"),true,()->change(ClientTools.OPTIONS::resetZoom));
    }
    private void waypoints(){
        var context=ClientTools.waypointContext();
        lines.add(new Line(tr("waypoints.summary"),16,52,content-32));
        lines.add(new Line(context==null?tr("waypoints.in_world"):context.dimension()+" · "+ClientTools.WAYPOINTS.points(context).size()+" / "+io.github.velowgaw.velow.modules.Waypoints.MAX_PER_CONTEXT,16,78,content-32));
        control(left+12,top+104,content-24,28,tr("waypoints.manage"),true,()->client.setScreen(new WaypointScreen(this)));
        lines.add(new Line(tr("waypoints.local"),16,150,content-32));
        lines.add(new Line(tr("waypoints.relative"),16,174,content-32));
    }
    private void fps(){
        var f=ClientTools.OPTIONS.readout(Feature.FPS);int cell=(content-28)/2;
        flag("fps.average",0,38,f.average(),f::toggleAverage);
        flag("fps.minimum",1,38,f.minimum(),f::toggleMinimum);
        flag("fps.background",0,66,f.background(),f::toggleBackground);
        number("fps.opacity",""+f.opacity(),cell+4,66,cell,f.background() && f.opacity()>0,f.background() && f.opacity()<255,
                ()->f.opacity(f.opacity()-5),()->f.opacity(f.opacity()+5));
        control(left+12,top+94,content-24,23,tr("fps.color.mode")+" · "+tr(f.dynamic()?"fps.color.dynamic":f.theme()?"fps.color.theme":"fps.color.custom"),true,
                ()->change(f::nextColorMode));
        tint("fps.text",122,f.rgb(),f::rgb);
        lines.add(new Line(tr("fps.current"),16,158,content-32));
        resetHud(f::reset);
    }
    private void coordinates(){
        var c=ClientTools.OPTIONS.coordinates();int cell=(content-28)/2;
        control(left+12,top+38,cell,23,tr("coordinates.format")+" · "+tr("coordinates."+c.mode().name().toLowerCase(java.util.Locale.ROOT)),true,()->change(c::nextMode));
        flag("coordinates.axes",1,38,c.axes(),c::toggleAxes);
        flag("coordinates.dimension",0,66,c.dimension(),c::toggleDimension);
        flag("coordinates.portal",1,66,c.portal(),c::togglePortal);
        flag("coordinates.direction",0,94,c.direction(),c::toggleDirection);
        flag("coordinates.biome",1,94,c.biome(),c::toggleBiome);
        flag("coordinates.background",0,122,c.background(),c::toggleBackground);
        number("coordinates.opacity",""+c.opacity(),cell+4,122,cell,c.background() && c.opacity()>0,c.background() && c.opacity()<255,
                ()->c.opacity(c.opacity()-5),()->c.opacity(c.opacity()+5));
        tint("coordinates.text",150,c.rgb(),c::rgb);
        resetHud(c::reset);
    }
    private void keys(){
        var k=ClientTools.OPTIONS.keys();int cell=(content-28)/2;
        number("keystrokes.size",""+k.size(),38,cell,k.size()>16,k.size()<40,()->k.size(k.size()-2),()->k.size(k.size()+2));
        number("keystrokes.gap",""+k.gap(),cell+4,38,cell,k.gap()>0,k.gap()<10,()->k.gap(k.gap()-1),()->k.gap(k.gap()+1));
        flag("keystrokes.mouse",0,66,k.mouse(),k::toggleMouse);
        flag("keystrokes.space",1,66,k.space(),k::toggleSpace);
        tint("keystrokes.pressed",94,k.pressed(),k::pressed);
        tint("keystrokes.normal",122,k.normal(),k::normal);
        resetHud(k::reset);
    }
    private void flag(String key,int column,int y,boolean enabled,Runnable action){
        int cell=(content-28)/2;
        switchControl(left+12+column*(cell+4),top+y,cell,23,tr(key),tr(key),enabled,action);
    }
    private void switchControl(int x,int y,int width,int height,String name,String accessible,boolean enabled,Runnable change){
        String state=tr(enabled?"on":"off");
        var toggle=new Action(x,y,width,height,accessible,(g,px,py,b,h,over)->{
            var c=palette();int cy=py+h/2;
            rounded(g,px,py,b,h,over?c.hover:c.background);
            fitHeading(g,name,px+8,cy-4,b-52,c.text);
            pill(g,px+b-40,cy,enabled);
        },()->change(change)).narration(()->name+" · "+state);
        controls.add(toggle);addDrawableChild(toggle);
    }
    private void resetHud(Runnable action){
        control(left+12,top+178,content-24,22,tr("hud.reset.module"),true,()->{editingHex=false;change(action);});
    }
    private void tint(String key,int y,int rgb,java.util.function.IntConsumer write){
        boolean focused=editingHex && key.equals(colorKey);
        String value=focused?hex:String.format(java.util.Locale.ROOT,"%06X",rgb);
        swatches.add(new Swatch(y,0xff000000|rgb));
        control(left+40,top+y,content-160,23,tr(key)+" · #"+value,tr(key),true,()->{
            writeColor=write;colorKey=key;editingHex=true;hex="";clearAndInit();
        });
        control(left+content-116,top+y,104,23,tr("crosshair.apply"),tr("crosshair.apply")+" · "+tr(key),focused && hex.length()==6,this::applyHex);
    }
    private void applyHex(){
        if(!editingHex || hex.length()!=6)return;
        int value=Integer.parseInt(hex,16);
        if(feature==Feature.CROSSHAIR)ClientTools.OPTIONS.crosshair().rgb(value);
        else writeColor.accept(value);
        editingHex=false;change(()->{});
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
                    this::applyHex);
        }
        control(left+12,top+178,content-24,22,tr("crosshair.reset"),true,()->{editingHex=false;change(options::reset);});
    }
    private void number(String key,String value,int y,int w,boolean less,boolean more,Runnable lower,Runnable raise) {
        number(key,value,0,y,w,less,more,lower,raise);
    }
    private void number(String key,String value,int offset,int y,int w,boolean less,boolean more,Runnable lower,Runnable raise) {
        lines.add(new Line(tr(key)+" · "+value,16+offset,y+8,w-72));
        control(left+12+offset+w-64,top+y,28,24,"−",tr(key+".less"),less,()->change(lower));
        control(left+12+offset+w-28,top+y,28,24,"+",tr(key+".more"),more,()->change(raise));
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
        else if(feature==Feature.CROSSHAIR){
            box(g,left+content-120,top+62,108,92,palette().background);
            CrosshairPainter.draw(g,ClientTools.OPTIONS.crosshair(),left+content-66,top+108);
        }else if(feature==Feature.KEYSTROKES){
            var k=ClientTools.OPTIONS.keys();
            for(int i=0;i<4;i++){
                int x=left+content/2-51+i*26;
                box(g,x,top+150,23,22,k.fill(i==0));
                titleCenter(g,switch(i){case 0->"W";case 1->"A";case 2->"S";default->"D";},x+11,top+161,k.ink(i==0));
            }
        }
        for(var line:lines)fit(g,line.text(),left+line.x(),top+line.y(),line.width(),palette().text);
        for(var swatch:swatches)box(g,left+12,top+swatch.y(),23,23,swatch.color());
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
        if(key==257 || key==335)applyHex();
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
