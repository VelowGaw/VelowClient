package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Feature;
import io.github.velowgaw.velow.modules.Modules.Group;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Language;
import java.util.ArrayList;
import java.util.List;
import static io.github.velowgaw.velow.ui.MenuLayout.*;
import static io.github.velowgaw.velow.ui.Panel.*;

/** Module is a workspace page. Only the catalog scrolls; the rail and filters stay fixed. */
public final class HubScreen extends Workspace {
    private final List<Action> header=new ArrayList<>(),cards=new ArrayList<>(),options=new ArrayList<>();
    private Group group;
    private String query="",heading,empty;
    private int focus,scroll,top,bottom,left,content,stride,maxScroll;
    public HubScreen(Screen parent){super(parent,Page.MODULE);}
    static HubScreen hud(Screen parent){var hub=new HubScreen(parent);hub.group=Group.HUD;return hub;}
    @Override void navigate(Page target){
        if(target==Page.MODULE){query="";filter(null);return;}
        if(!ClientTools.save()){saved=false;return;}
        if(target==Page.HUD){client.setScreen(parent instanceof HudEditorScreen?parent:new HudEditorScreen(this));return;}
        var workspace=parent instanceof VelowScreen active?active:new VelowScreen(parent);
        client.setScreen(workspace.select(target));
    }
    @Override public void dismiss(){
        ClientTools.save();client.setScreen(parent instanceof VelowScreen workspace?workspace.parent:parent);
    }
    @Override protected void init(){
        header.clear();cards.clear();options.clear();setupWorkspace();
        for(var child:children())if(child instanceof Action a)header.add(a);
        left=layout.body();content=layout.content();top=layout.gridTop();bottom=layout.rowBottom();stride=layout.cardStride();
        heading=title(Page.MODULE);empty=tr("search.empty");
        field(layout.searchX(),layout.searchY(),layout.searchWidth(),1,tr("module.search"),query);
        var groups=Group.values();int count=groups.length+1;
        // Give longer translated filters more room while keeping all five on one line.
        String[] names=new String[count];names[0]=tr("all");int total=titleWidth(names[0])+12;
        for(int i=1;i<count;i++){names[i]=tr("group."+key(groups[i-1]));total+=titleWidth(names[i])+12;}
        int x=left;
        for(int i=0;i<count;i++){
            int need=titleWidth(names[i])+12;
            int width=i==count-1?left+content-x:total>content?need*content/total:need+(content-total)/count;
            tab(x,width,names[i],i==0?null:groups[i-1]);x+=width;
        }
        if(group==Group.UTILITY){field(left,top,content,2,tr("quick.message"),ClientTools.OPTIONS.quickText());top+=26;}
        int index=0,columns=layout.gridColumns(),w=layout.cardWidth();
        for(var f:Feature.values()){
            if(group!=null && f.group!=group)continue;
            String name=ClientTools.displayName(f),description=tr("module."+f.key()+".desc");
            if(!SettingsSearch.matches(query,name,description))continue;
            tile(f,name,description,left+index%columns*(w+GAP),top+index/columns*stride,w);index++;
        }
        maxScroll=Math.max(0,((index+columns-1)/columns)*stride-GAP-(bottom-top));
        int requested=scroll;scroll=0;scroll(requested);
        int bar=bottom+3,space=content-58;
        boolean compact=content<350,home=ClientTools.OPTIONS.home();
        String homeName=tr(compact?"home.short":"home.menu"),state=tr(home?"on":"off");
        int hw=compact?space/2:Math.min(space/2,titleWidth(homeName)+81);
        add(new Action(left,bar,hw,20,tr("home.menu")+" · "+state,(g,px,py,b,h,over)->{
            var c=palette();if(over)rounded(g,px,py,b,h,c.hover);
            fit(g,homeName,px+3,py+6,b-48,c.muted);pill(g,px+b-38,py+10,home);
        },()->{ClientTools.OPTIONS.toggleHome();saved=ClientTools.save();clearAndInit();}));
        String disable=tr(compact?"disable.short":"disable.modules");
        control(left+hw+3,bar,space-hw-3,disable,()->{ClientTools.OPTIONS.disableAll();saved=ClientTools.save();});
        if(maxScroll>0){
            control(left+content-52,bar,24,"↑",()->scroll(-pageStep()));
            control(left+content-24,bar,24,"↓",()->scroll(pageStep()));
        }
    }
    private int pageStep(){return Math.max(1,(bottom-top+GAP)/stride)*stride;}
    private void tile(Feature f,String name,String description,int x,int y,int width){
        var lines=textRenderer.wrapLines(styled(description),width-2*PAD);
        String enabled=tr("enabled"),disabled=tr("disabled");
        var tile=new Action(x,y,width,stride-GAP,name,(g,px,py,b,h,over)->{
            boolean on=ClientTools.OPTIONS.enabled(f);var c=palette();
            card(g,px,py,b,h,over,false);
            moduleIcon(g,f,px+PAD,py+10);
            fitHeading(g,name,px+PAD+22,py+14,b-2*PAD-22,c.text);
            for(int i=0;i<Math.min(2,lines.size());i++)g.drawText(textRenderer,lines.get(i),px+PAD,py+32+i*12,c.muted,false);
            int cy=py+h-18;
            pill(g,px+PAD,cy,on);
        },()->{focus=0;ClientTools.OPTIONS.toggle(f);saved=ClientTools.save();});
        tile.narration(()->name+" · "+(ClientTools.OPTIONS.enabled(f)?enabled:disabled));
        cards.add(tile);addDrawableChild(tile);
        if(ModuleSettingsScreen.supports(f)){
            var settings=new Action(x+width-30,y+stride-GAP-26,22,20,tr("module.configure")+" · "+name,
                    (g,px,py,b,h,over)->{
                        if(over)rounded(g,px,py,b,h,palette().background);
                        icon(g,0,px+4,py+3,14);
                    },()->{focus=0;client.setScreen(new ModuleSettingsScreen(this,f));});
            options.add(settings);addDrawableChild(settings);
        }
    }
    private void add(Action a){header.add(a);addDrawableChild(a);}
    private void tab(int x,int width,String name,Group target){
        add(new Action(x,layout.filterY(),width,23,name,(g,px,py,b,h,over)->{
            var c=palette();boolean current=target==group;
            if(over)rounded(g,px,py,b,h,c.hover);
            compactTitle(g,name,px+b/2,py+10,b-4,current?c.accent:over?c.text:c.muted);
            if(current)box(g,px+3,py+h-2,b-6,2,c.accent);
        },()->filter(target)));
    }
    private void field(int x,int y,int width,int id,String hint,String value){
        String prefix=id==2?hint+" ":"";
        String normal=id==1 && value.isEmpty()?hint:prefix+value,typing=prefix+value+"|";
        add(new Action(x,y,width,20,hint,(g,px,py,b,h,over)->{
            var c=palette();boolean editing=focus==id;
            rounded(g,px,py,b,h,editing?c.accent:c.border);
            rounded(g,px+1,py+1,b-2,h-2,over?c.hover:c.card);
            fit(g,editing?typing:normal,px+7,py+6,b-14,editing || !value.isEmpty()?c.text:c.muted);
        },()->focus=id));
    }
    private void control(int x,int y,int w,String name,Runnable action){
        add(new Action(x,y,w,20,name,(g,px,py,b,h,over)->{
            var c=palette();if(over)rounded(g,px,py,b,h,c.hover);
            compactTitle(g,name,px+b/2,py+10,b-5,over?c.text:c.muted);
        },action));
    }
    private void filter(Group g){group=g;scroll=0;focus=0;clearAndInit();}
    private void scroll(int delta){
        int old=scroll;scroll=Math.max(0,Math.min(maxScroll,scroll+delta));
        for(var b:cards){b.setY(b.getY()+old-scroll);b.active=b.visible=b.getY()+b.getHeight()>top && b.getY()<bottom;}
        for(var b:options){b.setY(b.getY()+old-scroll);b.active=b.visible=b.getY()>=top && b.getY()+b.getHeight()<=bottom;}
    }
    @Override public void render(DrawContext g,int mx,int my,float delta){
        if(language!=Language.getInstance())clearAndInit();
        Textures.batch(g,()->paint(g,mx,my));
    }
    private void paint(DrawContext g,int mx,int my){
        var c=palette();g.fill(0,0,width,height,alpha(c.background,150));
        mx=(int)Math.floor(viewport.localX(mx));my=(int)Math.floor(viewport.localY(my));
        var matrices=g.getMatrices();matrices.push();matrices.scale((float)viewport.scaleX(),(float)viewport.scaleY(),1);
        frame(g,heading,null);
        if(cards.isEmpty())center(g,empty,left+content/2,(top+bottom)/2,c.muted);
        for(var button:header)button.renderMenu(g,mx,my);
        if(maxScroll>0){
            int h=bottom-top,thumb=Math.max(12,h*h/(maxScroll+h));
            box(g,left+content+5,top+(h-thumb)*scroll/maxScroll,2,thumb,c.inactive());
        }
        matrices.pop();
        g.enableScissor(viewport.screenLeft(left),viewport.screenTop(top),viewport.screenRight(left+content),viewport.screenBottom(bottom));
        matrices.push();matrices.scale((float)viewport.scaleX(),(float)viewport.scaleY(),1);
        if(my<top || my>=bottom)mx=Integer.MIN_VALUE;
        for(var b:cards)if(b.visible)b.renderMenu(g,mx,my);
        for(var b:options)if(b.visible)b.renderMenu(g,mx,my);
        matrices.pop();g.disableScissor();
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        x=viewport.localX(x);y=viewport.localY(y);
        for(var b:header)if(b.mouseClicked(x,y,button))return true;
        if(y>=top && y<bottom){
            for(var b:options)if(b.mouseClicked(x,y,button))return true;
            for(var b:cards)if(b.mouseClicked(x,y,button))return true;
        }
        focus=0;return false;
    }
    @Override protected boolean wheel(double x,double y,double amount){
        x=viewport.localX(x);y=viewport.localY(y);
        if(x<left || x>=left+content || y<top || y>=bottom)return false;
        scroll(-(int)Math.round(amount*36));return true;
    }
    @Override protected boolean type(int codepoint){
        if(focus==0 || Character.isISOControl(codepoint))return false;
        String s=new String(Character.toChars(codepoint));
        if(focus==1 && query.length()<80){query+=s;scroll=0;}
        if(focus==2)ClientTools.OPTIONS.quickText(ClientTools.OPTIONS.quickText()+s);
        clearAndInit();return true;
    }
    @Override protected boolean searchKey(int key){
        if(focus==0)return false;
        if(key==259){
            String s=focus==1?query:ClientTools.OPTIONS.quickText();
            if(!s.isEmpty())s=s.substring(0,s.offsetByCodePoints(s.length(),-1));
            if(focus==1){query=s;scroll=0;}else ClientTools.OPTIONS.quickText(s);
            clearAndInit();return true;
        }
        if(key==257 || key==256 || key==335){
            if(key==256 && focus==1){query="";scroll=0;}
            focus=0;saved=ClientTools.save();clearAndInit();return true;
        }
        return false;
    }
    @Override public void close(){ClientTools.save();client.setScreen(parent);}
}
