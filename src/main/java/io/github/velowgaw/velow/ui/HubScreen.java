package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Feature;
import io.github.velowgaw.velow.modules.Modules.Group;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.util.Language;
import java.util.ArrayList;
import java.util.List;
import static io.github.velowgaw.velow.ui.Panel.*;
import static io.github.velowgaw.velow.VelowClient.*;

/** One searchable workspace for HUD, movement, comfort and utilities, alongside the optimizer. */
public final class HubScreen extends ScreenBase {
    private static final int STRIDE=78;
    private final Screen parent;
    private final List<Action> header=new ArrayList<>(),cards=new ArrayList<>(),options=new ArrayList<>();
    private MenuViewport view;
    private Language language;
    private String savedLabel,errorLabel,titleLabel,emptyLabel;
    private Group group;
    private String query="";
    private int focus,scroll,top,bottom,left,content,columns,maxScroll;
    private boolean saved=true;
    public HubScreen(Screen parent) { super(Text.literal("VelowClient Modules"));this.parent=parent; }
    static HubScreen hud(Screen parent){var hub=new HubScreen(parent);hub.group=Group.HUD;return hub;}
    private String tr(String k) { return I18n.translate("velow."+k); }
    @Override protected void init() {
        clearText();header.clear();cards.clear();options.clear();
        language=Language.getInstance();
        savedLabel=tr("modules.local");errorLabel=tr("error");emptyLabel=tr("search.empty");
        titleLabel="VelowClient   /   "+tr("module");
        String onText=tr("enabled"),offText=tr("disabled"),settingsText=tr("module.configure");
        view=MenuViewport.of(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),width,height,LOOK.uiScale());
        int w=view.width(),h=view.height();content=Math.min(800,w-24);left=(w-content)/2;
        top=128;bottom=h-40;columns=Math.max(2,content/170);
        control(left+content-70,12,70,28,tr("close"),this::close);
        int bw=(content-20)/5;
        tab(left,bw,tr("all"),null);
        int i=1;for(var g:Group.values())tab(left+i++*(bw+5),bw,tr("group."+g.name().toLowerCase(java.util.Locale.ROOT)),g);
        field(left,group==Group.UTILITY?content/2-4:content,1,query.isEmpty()?tr("search"):query);
        if(group==Group.UTILITY)field(left+content/2+4,content/2-4,2,tr("quick.message")+" "+ClientTools.OPTIONS.quickText());
        int third=content/3;
        control(left,103,third-4,20,tr("optimizer"),()->client.setScreen(parent instanceof VelowScreen?parent:new VelowScreen(this)));
        control(left+content-220,12,144,28,tr("hud.editor"),()->client.setScreen(parent instanceof HudEditorScreen?parent:new HudEditorScreen(this)));
        control(left+third,103,third-4,20,tr("home.menu")+" · "+tr(ClientTools.OPTIONS.home()?"on":"off"),()->{
            ClientTools.OPTIONS.toggleHome();saved=ClientTools.save();clearAndInit();
        });
        control(left+third*2,103,content-third*2,20,tr("disable.modules"),()->{ClientTools.OPTIONS.disableAll();saved=ClientTools.save();});
        var features=new ArrayList<Feature>();
        for(var f:Feature.values()) if((group==null || f.group==group) && SettingsSearch.matches(query,ClientTools.displayName(f),tr("module."+f.key()+".desc"))) features.add(f);
        int cardW=(content-(columns-1)*6)/columns;
        maxScroll=Math.max(0,((features.size()+columns-1)/columns)*STRIDE-6-(bottom-top));scroll=Math.min(scroll,maxScroll);
        for(i=0;i<features.size();i++) {
            var f=features.get(i);int col=i%columns,row=i/columns;
            String title=ClientTools.displayName(f),description=tr("module."+f.key()+".desc");
            var lines=textRenderer.wrapLines(styled(description),cardW-20);
            var card=new Action(left+col*(cardW+6),top+row*STRIDE-scroll,cardW,STRIDE-6,title,
                    (g,x,y,b,a,over)-> {
                        boolean on=ClientTools.OPTIONS.enabled(f);var c=palette();
                        box(g,x,y,b,a,on||over?c.accent:c.border);box(g,x+1,y+1,b-2,a-2,on?blend(c.card,c.accent,over?.24f:.14f):over?c.hover:c.card);
                        icon(g,glyph(f),x+10,y+8,12);
                        fitHeading(g,title,x+28,y+10,b-34,c.text);
                        for(int line=0;line<Math.min(2,lines.size());line++)
                            g.drawText(textRenderer,lines.get(line),x+10,y+26+line*12,c.muted,false);
                        rounded(g,x+10,y+54,22,10,on?c.accent:c.border);
                        box(g,x+(on?23:12),y+56,7,6,on?c.text:c.muted);
                        fit(g,on?onText:offText,x+38,y+55,b-78,on?c.text:c.muted);
                    },()->{focus=0;ClientTools.OPTIONS.toggle(f);saved=ClientTools.save();});
            card.visible=card.getY()+card.getHeight()>top && card.getY()<bottom;
            card.active=card.visible;
            cards.add(card);addDrawableChild(card);
            if(ModuleSettingsScreen.supports(f)) {
                var settings=new Action(card.getX()+cardW-35,card.getY()+46,30,22,settingsText+" · "+title,
                        (g,x,y,b,a,over)->{
                            rounded(g,x,y,b,a,over?palette().accent:palette().background);
                            icon(g,0,x+9,y+5,12);
                        },()->{focus=0;client.setScreen(new ModuleSettingsScreen(this,f));});
                settings.visible=settings.getY()>=top && settings.getY()+settings.getHeight()<=bottom;
                settings.active=settings.visible;options.add(settings);addDrawableChild(settings);
            }
        }
        if(maxScroll>0) {
            control(left+content-94,bottom+8,44,22,"↑",()->scroll(-2*STRIDE));
            control(left+content-46,bottom+8,44,22,"↓",()->scroll(2*STRIDE));
        }
    }
    private static int glyph(Feature f){
        return switch(f){
            case FPS,SPEED,SPRINT -> 1;
            case COORDINATES,BIOME,SERVER -> 5;
            case DIRECTION,REACH,CROSSHAIR -> 8;
            case MEMORY,ARMOR,PACKS -> 2;
            case DAY,CLOCK,DAYLIGHT -> 11;
            case KEYSTROKES,QUICK_TEXT,ACTIVE_MODULES -> 10;
            case CPS,COMBO,SATURATION -> 14;
            default -> f.hud()?3:4;
        };
    }
    private void tab(int x,int w,String name,Group target) {
        var b=new Action(x,46,w,24,name,(g,px,py,pw,ph,over)->{
            var c=palette();boolean current=target==group;
            box(g,px,py,pw,ph,current?blend(c.sidebar,c.accent,.23f):over?c.hover:c.sidebar);
            if(current)box(g,px,py+ph-2,pw,2,c.accent);
            compactTitle(g,name,px+pw/2,py+ph/2,pw-8,current||over?c.text:c.muted);
        },()->select(target));header.add(b);addDrawableChild(b);
    }
    private void field(int x,int width,int id,String name) {
        var b=new Action(x,76,width,22,name,(g,px,py,pw,ph,over)->{
            var c=palette();boolean editing=focus==id;
            box(g,px,py,pw,ph,editing?c.accent:c.border);
            box(g,px+1,py+1,pw-2,ph-2,over?c.hover:c.background);
            fit(g,name,px+8,py+7,pw-16,editing || id==1 && !query.isEmpty()?c.text:c.muted);
        },()->focus=id);header.add(b);addDrawableChild(b);
    }
    private void control(int x,int y,int w,int h,String name,Runnable action) {
        var b=new Action(x,y,w,h,name,(g,px,py,pw,ph,over)->{
            var c=palette();
            box(g,px,py,pw,ph,over?c.hover:ph==28 && pw>70?blend(c.sidebar,c.accent,.36f):c.sidebar);
            compactTitle(g,name,px+pw/2,py+ph/2,pw-10,c.text);
        },action);header.add(b);addDrawableChild(b);
    }
    private void select(Group g) {group=g;scroll=0;focus=0;clearAndInit();}
    private void scroll(int amount) {
        int previous=scroll;scroll=Math.max(0,Math.min(maxScroll,scroll+amount));
        if(previous==scroll)return;
        // Move existing controls so scrolling doesn't rebuild labels, wrapped text or callbacks.
        for(var b:cards){b.setY(b.getY()+previous-scroll);b.active=b.visible=b.getY()+b.getHeight()>top && b.getY()<bottom;}
        for(var b:options){b.setY(b.getY()+previous-scroll);b.active=b.visible=b.getY()>=top && b.getY()+b.getHeight()<=bottom;}
    }
    @Override public void render(DrawContext g,int mx,int my,float delta) {
        if(language!=Language.getInstance())clearAndInit();
        Textures.batch(g,()->paint(g,mx,my));
    }
    private void paint(DrawContext g,int mx,int my) {
        g.fill(0,0,width,height,alpha(palette().background,242));
        mx=(int)view.localX(mx);my=(int)view.localY(my);
        var matrices=g.getMatrices();matrices.push();matrices.scale((float)view.scaleX(),(float)view.scaleY(),1);
        logo(g,left,13,24);fitHeading(g,content>=448?titleLabel:tr("module"),left+32,22,content-258,palette().text);
        if(cards.isEmpty())center(g,emptyLabel,left+content/2,(top+bottom)/2,palette().muted);
        for(var b:header)b.renderMenu(g,mx,my);
        fit(g,saved?savedLabel:errorLabel,left,bottom+15,content-100,palette().muted);
        matrices.pop();
        g.enableScissor(view.screenLeft(left),view.screenTop(top),view.screenRight(left+content),view.screenBottom(bottom));
        matrices.push();matrices.scale((float)view.scaleX(),(float)view.scaleY(),1);
        for(var b:cards) if(b.getY()+b.getHeight()>top && b.getY()<bottom)b.renderMenu(g,mx,my);
        for(var b:options)b.renderMenu(g,mx,my);
        matrices.pop();g.disableScissor();
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        x=view.localX(x);y=view.localY(y);
        for(var b:header)if(b.mouseClicked(x,y,button))return true;
        if(y>=top && y<bottom) {
            for(var b:options)if(b.mouseClicked(x,y,button))return true;
            for(var b:cards)if(b.mouseClicked(x,y,button))return true;
        }
        focus=0;return false;
    }
    @Override protected boolean wheel(double x,double y,double amount) {scroll(-(int)(amount*36));return true;}
    @Override protected boolean type(int codepoint) {
        if(focus==0 || Character.isISOControl(codepoint))return false;
        String s=new String(Character.toChars(codepoint));
        if(focus==1 && query.length()<80){query+=s;scroll=0;}
        if(focus==2)ClientTools.OPTIONS.quickText(ClientTools.OPTIONS.quickText()+s);
        clearAndInit();return true;
    }
    @Override protected boolean searchKey(int key) {
        if(focus==0)return false;
        if(key==259){
            String s=focus==1?query:ClientTools.OPTIONS.quickText();
            if(!s.isEmpty())s=s.substring(0,s.offsetByCodePoints(s.length(),-1));
            if(focus==1){query=s;scroll=0;}else ClientTools.OPTIONS.quickText(s);
            clearAndInit();return true;
        }
        if(key==257 || key==256){focus=0;saved=ClientTools.save();return true;}
        return false;
    }
    @Override public void close() {ClientTools.save();client.setScreen(parent);}
    @Override public boolean shouldPause(){return parent!=null && parent.shouldPause();}
}
