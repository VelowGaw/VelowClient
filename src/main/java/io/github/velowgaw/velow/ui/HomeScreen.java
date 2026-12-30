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
    private static final int QUIT=-1,CLIENT=-2,OPTIONS=-3,EDITOR=-4,VANILLA=-5;
    private int brandY,unit;
    private String version,account;
    public HomeScreen(Screen vanilla){super(Text.literal("VelowClient 2.0"));this.vanilla=vanilla;}
    private String tr(String key){return I18n.translate("velow."+key);}
    @Override protected void init(){
        clearText();buttons.clear();
        view=MenuViewport.of(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),width,height,LOOK.uiScale());
        int w=view.width(),h=view.height();
        unit=Math.min(43,Math.max(22,(h-36)/11));
        int bw=Math.max(186,unit*5),x=(w-bw)/2,step=unit-Math.max(3,unit/10);
        int y=Math.min(h-6*unit-unit/2-22,h*38/100);
        brandY=y-Math.round(unit*1.1f);
        version="VelowClient 2.0   ·   Minecraft "+gameVersion();
        account=client.getSession().getUsername();
        link(x,y,bw,step,5,I18n.translate("menu.singleplayer"),()->activate("menu.singleplayer"));
        link(x,y+unit,bw,step,2,I18n.translate("menu.multiplayer"),()->activate("menu.multiplayer"));
        link(x,y+unit*2,bw,step,4,tr("cosmetics"),()->client.setScreen(new LibraryScreen(this,true)));
        link(x,y+unit*3,bw,step,10,tr("mods"),()->client.setScreen(new LibraryScreen(this,false)));
        link(x,y+unit*4,bw,step,0,tr("modules"),()->client.setScreen(new HubScreen(this)));
        link((w-bw*3/4)/2,y+5*unit+unit/2,bw*3/4,step,QUIT,I18n.translate("menu.quit"),()->activate("menu.quit"));
        int edge=h<310?6:16,side=h<310?23:32;
        link(w-edge-side,edge,side,side,CLIENT,"VelowClient",()->client.setScreen(new VelowScreen(this)));
        link(w-edge-2*side-5,edge,side,side,OPTIONS,I18n.translate("menu.options"),()->activate("menu.options"));
        link(w-edge-3*side-10,edge,side,side,EDITOR,tr("hud.editor"),()->client.setScreen(new HudEditorScreen(this)));
        link(edge,edge,118,side,VANILLA,tr("vanilla.menu"),()->{ClientTools.OPTIONS.toggleHome();ClientTools.save();client.setScreen(vanilla);});
    }
    private void link(int x,int y,int w,int h,int glyph,String text,Runnable action){
        int tw=titleWidth(text);
        var b=new Action(x,y,w,h,text,(g,px,py,pw,ph,over)->{
            var c=palette();boolean accent=glyph==0 || glyph==CLIENT,quit=glyph==QUIT;
            int mid=py+ph/2;
            rounded(g,px,py,pw,ph,quit?0xffb84e55:accent||over?c.accent:0xff343b46);
            int fill=quit?(over?0xffa0393e:0xff772c33):accent?blend(0xff0c1426,c.accent,over?.58f:.40f):over?c.hover:0xff0e1218;
            rounded(g,px+1,py+1,pw-2,ph-2,fill);
            if(glyph==CLIENT)logo(g,px+(pw-19)/2,mid-9,19);
            else if(glyph==OPTIONS || glyph==EDITOR)icon(g,glyph==OPTIONS?0:9,px+(pw-15)/2,mid-7,15);
            else if(glyph>=0 && tw+34<=pw){
                int start=px+(pw-tw-20)/2;
                icon(g,glyph,start,mid-6,13);heading(g,text,start+20,mid-4);
            }else compactTitle(g,text,px+pw/2,mid,pw-12,c.text);
            if(over && glyph<=CLIENT && glyph>=EDITOR && view.height()>=350){
                int tx=Math.min(px+pw/2,view.width()-tw/2-12);
                rounded(g,tx-tw/2-6,py+ph+5,tw+12,19,0xff0e1218);
                titleCenter(g,text,tx,py+ph+14,c.text);
            }
        },action);buttons.add(b);addDrawableChild(b);
    }
    private void activate(String key){
        String title=I18n.translate(key);
        for(var child:vanilla.children())if(child instanceof PressableWidget b && b.getMessage().getString().equals(title) && b.active){b.onPress();return;}
    }
    @Override public void render(DrawContext g,int mx,int my,float delta){
        Textures.batch(g,()->paint(g,mx,my));
    }
    private void paint(DrawContext g,int mx,int my){
        int w=view.width(),h=view.height();
        var matrices=g.getMatrices();matrices.push();matrices.scale((float)view.scaleX(),(float)view.scaleY(),1);
        landscape(g,w,h);
        if(w>=440 && h>=310){
            int aw=Math.min(160,labelWidth(account)+26);
            rounded(g,w-127-aw,16,aw,32,0xff0e1218);
            fit(g,account,w-114-aw,28,aw-18,0xffe5ecf9);
        }
        brand(g,w/2,brandY,Math.min(1.88f,unit/23f));
        for(var b:buttons)b.renderMenu(g,(int)view.localX(mx),(int)view.localY(my));
        monoCenter(g,version,w/2,h-14,0xffc1cada);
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
