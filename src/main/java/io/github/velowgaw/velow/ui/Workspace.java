package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.Appearance;
import io.github.velowgaw.velow.Settings.Profile;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.util.Language;
import java.util.Locale;
import static io.github.velowgaw.velow.VelowClient.*;
import static io.github.velowgaw.velow.ui.Panel.*;

/** Shared navigation, header and scale controls for the Right Shift workspace. */
abstract class Workspace extends ScreenBase {
    enum Page {
        RENDER(0), OPTIMIZER(14), WORLD(5), PLAYERS(2), FRAMES(1), MODULE(10), HUD(9), PRESET(7), APPEARANCE(4), MONITOR(3);
        final int icon;
        Page(int icon) { this.icon=icon; }
    }
    final Screen parent;
    Page page;
    MenuViewport viewport;
    MenuLayout layout;
    Language language;
    boolean saved=true;
    Profile activeProfile;
    String version;
    private final BoundedCache<String,String> labels=new BoundedCache<>(256,k->I18n.translate("velow."+k));
    private String scaleText, preset, fpsText, performance, system;
    private int displayedFps=-1;

    Workspace(Screen parent,Page page){
        super(Text.literal("VelowClient"));
        this.parent=parent;this.page=page;
    }
    final String tr(String k){return labels.get(k);}
    static String key(Enum<?> value){return value.name().toLowerCase(Locale.ROOT);}
    final String title(Enum<?> value){return tr(key(value));}
    final void updatePreset(){
        activeProfile=null;
        for(Profile p:Profile.values())if(SETTINGS.matches(p))activeProfile=p;
        preset=activeProfile==null?tr("custom"):title(activeProfile);
    }
    abstract void navigate(Page target);
    boolean closing(){return false;}
    void dismiss(){close();}
    final void setupWorkspace(){
        clearText();labels.clear();language=Language.getInstance();updatePreset();
        version=VelowClient.gameVersion();scaleText=LOOK.uiScale()+"%";
        performance=tr("category.performance");system=tr("category.system");
        viewport=MenuViewport.of(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),width,height,LOOK.uiScale());
        layout=MenuLayout.of(viewport.width(),viewport.height());
        int l=layout.left(),t=layout.top(),rail=layout.rail(),nav=layout.navStride();
        for(Page p:Page.values()){
            String caption=p==Page.APPEARANCE?tr("appearance.short"):title(p);
            String accessible=p==Page.HUD && page==Page.MODULE?tr("hud.editor"):caption;
            addDrawableChild(new Action(l+8,layout.navY(p.ordinal()),rail-16,nav-2,accessible,(g,x,y,b,a,over)->{
                var c=palette();boolean active=p==page;
                if(active || over)capsule(g,x,y,b,a,active?blend(c.sidebar,c.accent,.18f):c.hover);
                boolean glyph=a>=19 && rail>100;
                if(glyph)icon(g,p.icon,x+8,y+(a-16)/2,16);
                fitHeading(g,caption,x+(glyph?30:8),y+(a-8)/2,b-(glyph?34:12),active?c.accent:over?c.text:c.muted);
            },()->{if(!closing())navigate(p);}));
        }
        addDrawableChild(new Action(l+layout.width()-31,t+10,20,20,tr("close"),(g,x,y,b,a,over)->{
            if(over)rounded(g,x,y,b,a,palette().hover);
            icon(g,12,x+2,y+2,16);
        },this::dismiss));
        int x0=l+8,w=rail-16,y0=layout.scaleY();
        var smaller=addDrawableChild(new Action(x0,y0,22,22,tr("scale.smaller"),
                (g,x,y,b,a,over)->center(g,"−",x+b/2,y+a/2,over?palette().text:palette().muted),()->resizeMenu(LOOK.uiScale()-10)));
        smaller.active=LOOK.uiScale()>Appearance.MIN_UI_SCALE;
        addDrawableChild(new Action(x0+22,y0,w-44,22,tr("scale.reset"),
                (g,x,y,b,a,over)->monoCenter(g,scaleText,x+b/2,y+a/2,over?palette().text:palette().muted),()->resizeMenu(Appearance.DEFAULT_UI_SCALE)));
        var larger=addDrawableChild(new Action(x0+w-22,y0,22,22,tr("scale.larger"),
                (g,x,y,b,a,over)->center(g,"+",x+b/2,y+a/2,over?palette().text:palette().muted),()->resizeMenu(LOOK.uiScale()+10)));
        larger.active=LOOK.uiScale()<Appearance.MAX_UI_SCALE;
    }
    private void resizeMenu(int size){
        if(closing())return;
        LOOK.uiScale(size);saved=VelowClient.saveAppearance();clearAndInit();
    }
    final void frame(DrawContext g,String heading,String summary){
        var c=palette();
        int l=layout.left(),t=layout.top(),w=layout.width(),h=layout.height(),rail=layout.rail();
        int surface=c==Appearance.Theme.SLATE?0xff0d1017:c.background;
        rounded(g,l,t,w,h,alpha(surface,224));
        logo(g,l+12,t+(layout.categories()?13:6),22);
        int brandY=t+(layout.categories()?17:11);
        fitHeading(g,"Velow",l+40,brandY,rail-(rail>100?78:44),c.text);
        if(rail>100){
            capsule(g,l+rail-33,brandY-3,26,16,c.card);
            monoCenter(g,"2.0",l+rail-20,brandY+5,c.muted);
        }
        if(layout.categories()){
            mono(g,performance,l+12,layout.navTop()-13,c.muted);
            mono(g,system,l+12,layout.navY(Page.APPEARANCE.ordinal())-13,c.muted);
        }
        pageHeading(g,heading,layout.body(),t+(layout.wideHeader()?11:7),layout.wideHeader()?layout.searchX()-layout.body()-10:layout.content()-30,c.text);
        if(summary!=null && layout.wideHeader())fit(g,summary,layout.body(),t+38,layout.content()-6,c.muted);
        rounded(g,layout.fpsX(),layout.searchY(),62,20,c.card);
        int fps=client.getCurrentFps();
        if(fpsText==null || displayedFps!=fps){displayedFps=fps;fpsText=fps+" FPS";}
        monoCenter(g,fpsText,layout.fpsX()+31,layout.searchY()+10,c.muted);
        if(page!=Page.MODULE || layout.wideHeader())box(g,l+rail+1,t+56,w-rail-1,1,c.border);
        box(g,l+rail+1,t+h-26,w-rail-1,1,c.border);
        capsule(g,l+8,layout.scaleY(),rail-16,22,alpha(c.card,220));
        mono(g,version,l+14,t+h-26,c.muted);
        fit(g,saved?preset:tr("error"),l+14,t+h-15,rail-24,saved?c.text:0xfffda4af);
    }
    @Override public boolean shouldPause(){return parent!=null && parent.shouldPause();}
}
