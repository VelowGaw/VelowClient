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
    private final Screen parent;
    private final List<Action> header=new ArrayList<>(),cards=new ArrayList<>(),options=new ArrayList<>();
    private MenuViewport view;
    private Language language;
    private String savedLabel,errorLabel;
    private Group group;
    private String query="";
    private int focus,scroll,top,bottom,left,content,columns,maxScroll;
    private boolean saved=true;
    public HubScreen(Screen parent) { super(Text.literal("VelowClient Modules"));this.parent=parent; }
    private String tr(String k) { return I18n.translate("velow."+k); }
    @Override protected void init() {
        clearText();header.clear();cards.clear();options.clear();
        language=Language.getInstance();
        savedLabel=tr("modules.local"); errorLabel=tr("error");
        String onText=tr("on"),offText=tr("off"),settingsText=tr("module.settings");
        view=MenuViewport.of(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),width,height,LOOK.uiScale());
        int w=view.width(),h=view.height();content=Math.min(800,w-24);left=(w-content)/2;
        top=128;bottom=h-40;columns=Math.max(2,content/165);
        control(left,12,content-76,28,"VelowClient 2.0 · "+tr("modules"),()->{});
        control(left+content-70,12,70,28,tr("close"),this::close);
        int bw=(content-20)/5;
        control(left,46,bw,24,tr("all"),()->select(null));
        int i=1;for(var g:Group.values()) {var selected=g;control(left+i++*(bw+5),46,bw,24,tr("group."+g.name().toLowerCase(java.util.Locale.ROOT)),()->select(selected));}
        control(left,76,content/2-4,22,tr("search")+" "+query,()->{focus=1;});
        control(left+content/2+4,76,content/2-4,22,tr("quick.message")+" "+ClientTools.OPTIONS.quickText(),()->{focus=2;});
        int quarter=content/4;
        control(left,103,quarter-4,20,tr("optimizer"),()->client.setScreen(new VelowScreen(this)));
        control(left+quarter,103,quarter-4,20,tr("hud.editor"),()->client.setScreen(new HudEditorScreen(this)));
        control(left+quarter*2,103,quarter-4,20,tr("home.menu")+" · "+tr(ClientTools.OPTIONS.home()?"on":"off"),()->{
            ClientTools.OPTIONS.toggleHome();saved=ClientTools.save();clearAndInit();
        });
        control(left+quarter*3,103,content-quarter*3,20,tr("disable.modules"),()->{ClientTools.OPTIONS.disableAll();saved=ClientTools.save();});
        var features=new ArrayList<Feature>();
        for(var f:Feature.values()) if((group==null || f.group==group) && SettingsSearch.matches(query,ClientTools.displayName(f),tr("module."+f.key()+".desc"))) features.add(f);
        int cardW=(content-(columns-1)*6)/columns;
        maxScroll=Math.max(0,((features.size()+columns-1)/columns)*66-(bottom-top));scroll=Math.min(scroll,maxScroll);
        for(i=0;i<features.size();i++) {
            var f=features.get(i);int col=i%columns,row=i/columns;
            String title=ClientTools.displayName(f),description=tr("module."+f.key()+".desc");
            var card=new Action(left+col*(cardW+6),top+row*66-scroll,cardW,60,title,
                    (g,x,y,b,a,over)-> {
                        boolean on=ClientTools.OPTIONS.enabled(f);var c=palette();
                        box(g,x,y,b,a,c.border);box(g,x+1,y+1,b-2,a-2,on?blend(c.card,c.accent,.10f):over?c.hover:c.card);
                        icon(g,f.hud()?3:f.group==Group.MOVEMENT?1:f.group==Group.UTILITY?2:4,x+10,y+9,12);
                        fitHeading(g,title,x+28,y+11,b-66,c.text);
                        box(g,x+b-25,y+10,15,10,on?c.accent:c.border);
                        fit(g,description,x+10,y+29,b-20,c.muted);
                        label(g,on?onText:offText,x+10,y+45,on?c.accent:c.muted);
                    },()->{focus=0;ClientTools.OPTIONS.toggle(f);saved=ClientTools.save();});
            card.visible=card.getY()+card.getHeight()>top && card.getY()<bottom;
            card.active=card.visible;
            cards.add(card);addDrawableChild(card);
            if(ModuleSettingsScreen.supports(f)) {
                var settings=new Action(card.getX()+cardW-66,card.getY()+40,56,16,settingsText+" · "+title,
                        (g,x,y,b,a,over)->{
                            box(g,x,y,b,a,over?palette().hover:palette().sidebar);
                            fit(g,settingsText,x+5,y+4,b-10,palette().text);
                        },()->{focus=0;client.setScreen(new ModuleSettingsScreen(this,f));});
                settings.visible=settings.getY()>=top && settings.getY()+settings.getHeight()<=bottom;
                settings.active=settings.visible;options.add(settings);addDrawableChild(settings);
            }
        }
        if(maxScroll>0) {
            control(left+content-94,bottom+8,44,22,"↑",()->scroll(-132));
            control(left+content-46,bottom+8,44,22,"↓",()->scroll(132));
        }
    }
    private void control(int x,int y,int w,int h,String name,Runnable action) {
        var b=new Action(x,y,w,h,name,(g,px,py,pw,ph,over)->{
            box(g,px,py,pw,ph,over?palette().hover:palette().sidebar);
            fitHeading(g,name,px+8,py+(ph-8)/2,pw-16,palette().text);
        },action);header.add(b);addDrawableChild(b);
    }
    private void select(Group g) {group=g;scroll=0;focus=0;clearAndInit();}
    private void scroll(int amount) {scroll=Math.max(0,Math.min(maxScroll,scroll+amount));clearAndInit();}
    @Override public void render(DrawContext g,int mx,int my,float delta) {
        if(language!=Language.getInstance())clearAndInit();
        Textures.batch(g,()->paint(g,mx,my));
    }
    private void paint(DrawContext g,int mx,int my) {
        g.fill(0,0,width,height,alpha(palette().background,242));
        mx=(int)view.localX(mx);my=(int)view.localY(my);
        var matrices=g.getMatrices();matrices.push();matrices.scale((float)view.scaleX(),(float)view.scaleY(),1);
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
            if(focus==1)query=s;else ClientTools.OPTIONS.quickText(s);
            clearAndInit();return true;
        }
        if(key==257 || key==256){focus=0;saved=ClientTools.save();return true;}
        return false;
    }
    @Override public void close() {ClientTools.save();client.setScreen(parent);}
    @Override public boolean shouldPause(){return parent!=null && parent.shouldPause();}
}
