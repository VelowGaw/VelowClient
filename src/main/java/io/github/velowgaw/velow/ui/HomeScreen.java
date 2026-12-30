package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.ClientTools;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;
import static io.github.velowgaw.velow.ui.Panel.*;
import static io.github.velowgaw.velow.VelowClient.*;

/** Reference-inspired composition, entirely Velow artwork/fonts. No ads, store, blur or online account service. */
public final class HomeScreen extends ScreenBase {
    private final Screen vanilla;
    private final List<Action> buttons=new ArrayList<>();
    private MenuViewport view;
    private boolean split;
    private int first,step,centerX;
    private String version,caption;
    public HomeScreen(Screen vanilla){super(Text.literal("VelowClient 2.0"));this.vanilla=vanilla;}
    private String tr(String key){return I18n.translate("velow."+key);}
    @Override protected void init(){
        clearText();buttons.clear();
        view=MenuViewport.of(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),width,height,LOOK.uiScale());
        int w=view.width(),h=view.height(),bw=Math.min(252,w-32);
        split=w>=600 && h>=320;
        centerX=split?w/2-144:w/2;
        step=split?Math.min(46,(h-96)/5):Math.min(40,(h-Math.max(84,h/2-32)-42)/5);
        first=split?(h-5*step+6)/2:Math.max(84,h/2-32);
        int y=first,x=split?w/2+18:(w-bw)/2;
        version="2.0   /   Minecraft "+gameVersion();caption=tr("home.caption");
        link(x,y,bw,step-5,5,I18n.translate("menu.singleplayer"),()->activate("menu.singleplayer"));
        link(x,y+step,bw,step-5,2,I18n.translate("menu.multiplayer"),()->activate("menu.multiplayer"));
        link(x,y+step*2,bw,step-5,3,tr("modules"),()->client.setScreen(new HubScreen(this)));
        // Keep the familiar menu shortcut name for keyboard navigation and existing integrations.
        link(x,y+step*3,bw,step-5,14,"VelowClient",()->client.setScreen(new VelowScreen(this)));
        link(x,y+step*4,bw,step-5,0,I18n.translate("menu.options"),()->activate("menu.options"));
        link(w-140,12,128,24,-1,tr("vanilla.menu"),()->{ClientTools.OPTIONS.toggleHome();ClientTools.save();client.setScreen(vanilla);});
        link(12,h-34,108,24,-1,I18n.translate("menu.quit"),()->activate("menu.quit"));
    }
    private void link(int x,int y,int w,int h,int glyph,String text,Runnable action){
        String caption=glyph==14?text+"  ·  "+tr("optimizer"):text;
        var b=new Action(x,y,w,h,text,(g,px,py,pw,ph,over)->{
            var c=palette();boolean primary=glyph==5;
            box(g,px,py,pw,ph,over?c.accent:primary?blend(c.border,c.accent,.7f):c.border);
            box(g,px+1,py+1,pw-2,ph-2,primary?blend(c.sidebar,c.accent,over?.68f:.45f):over?c.hover:c.sidebar);
            if(glyph>=0)icon(g,glyph,px+13,py+(ph-13)/2,13);
            int inset=glyph>=0?36:12;
            fitHeading(g,caption,px+inset,py+(ph-8)/2,pw-inset-10,c.text);
        },action);buttons.add(b);addDrawableChild(b);
    }
    private void activate(String key){
        String title=I18n.translate(key);
        for(var child:vanilla.children())if(child instanceof PressableWidget b && b.getMessage().getString().equals(title) && b.active){b.onPress();return;}
    }
    @Override public void render(DrawContext g,int mx,int my,float delta){
        g.fill(0,0,width,height,palette().background);
        Textures.batch(g,()->paint(g,mx,my));
    }
    private void paint(DrawContext g,int mx,int my){
        int w=view.width(),h=view.height();
        var matrices=g.getMatrices();matrices.push();matrices.scale((float)view.scaleX(),(float)view.scaleY(),1);
        var c=palette();
        if(split){
            box(g,0,0,w/2-6,h,blend(c.background,c.accent,.08f));
            box(g,w/2-7,first,2,step*5-5,c.border);
            box(g,w/2-7,first,2,step-5,c.accent);
            logo(g,centerX-52,h/2-87,104);
            brand(g,centerX,h/2+40,2f);
            monoCenter(g,version,centerX,h/2+68,c.muted);
        }else if(h<340){
            logo(g,w/2-66,first-36,24);heading(g,"VelowClient 2.0",w/2-34,first-28);
        }else{
            int titleY=first-112;
            logo(g,w/2-30,titleY,60);
            brand(g,w/2,titleY+73,1.5f);
            monoCenter(g,version,w/2,titleY+94,c.muted);
        }
        for(var b:buttons)b.renderMenu(g,(int)view.localX(mx),(int)view.localY(my));
        fit(g,caption,134,h-26,w-148,c.muted);
        matrices.pop();
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        x=view.localX(x);y=view.localY(y);
        for(var b:buttons)if(b.mouseClicked(x,y,button))return true;
        return false;
    }
    @Override public boolean shouldCloseOnEsc(){return false;}
    @Override public void close(){}
    @Override public boolean shouldPause(){return false;}
}
