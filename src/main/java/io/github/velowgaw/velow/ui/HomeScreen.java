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
    public HomeScreen(Screen vanilla){super(Text.literal("VelowClient 2.0"));this.vanilla=vanilla;}
    private String tr(String key){return I18n.translate("velow."+key);}
    @Override protected void init(){
        clearText();buttons.clear();
        view=MenuViewport.of(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),width,height,LOOK.uiScale());
        int w=view.width(),h=view.height(),bw=Math.min(252,w-32),x=(w-bw)/2;
        int y=Math.max(88,h/2-32),step=Math.min(40,Math.max(22,(h-y-44)/5));
        link(x,y,bw,step-5,I18n.translate("menu.singleplayer"),()->activate("menu.singleplayer"));
        link(x,y+step,bw,step-5,I18n.translate("menu.multiplayer"),()->activate("menu.multiplayer"));
        link(x,y+step*2,bw,step-5,tr("modules"),()->client.setScreen(new HubScreen(this)));
        // Keep the familiar menu shortcut name for keyboard navigation and existing integrations.
        link(x,y+step*3,bw,step-5,"VelowClient",()->client.setScreen(new VelowScreen(this)));
        link(x,y+step*4,bw,step-5,I18n.translate("menu.options"),()->activate("menu.options"));
        link(Math.max(8,w-132),12,120,24,tr("vanilla.menu"),()->{ClientTools.OPTIONS.toggleHome();ClientTools.save();client.setScreen(vanilla);});
        link(12,h-32,100,24,I18n.translate("menu.quit"),()->activate("menu.quit"));
    }
    private void link(int x,int y,int w,int h,String text,Runnable action){
        var b=new Action(x,y,w,h,text,(g,px,py,pw,ph,over)->{
            box(g,px,py,pw,ph,palette().border);box(g,px+1,py+1,pw-2,ph-2,over?palette().hover:palette().sidebar);
            if(over)box(g,px,py,2,ph,palette().accent);
            fitHeading(g,text,px+14,py+(ph-8)/2,pw-28,palette().text);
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
        // A static architectural background rather than an expensive panorama/post-process.
        box(g,0,0,Math.max(4,w/80),h,palette().accent);
        box(g,w*3/4,0,w/4,h,blend(palette().background,palette().sidebar,.45f));
        int first=Math.max(88,h/2-32);
        if(h<340){
            logo(g,w/2-72,first-36,22);heading(g,"VelowClient 2.0",w/2-42,first-29);
        }else{
            int titleY=first-112;
            logo(g,w/2-30,titleY,60);
            center(g,"VelowClient",w/2,titleY+74,palette().text);
            monoCenter(g,"2.0 / "+gameVersion(),w/2,titleY+91,palette().muted);
        }
        for(var b:buttons)b.renderMenu(g,(int)view.localX(mx),(int)view.localY(my));
        fit(g,tr("home.caption"),130,h-21,w-275,palette().muted);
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
