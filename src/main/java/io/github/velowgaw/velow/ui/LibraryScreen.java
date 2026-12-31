package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Modules.Cape;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import static io.github.velowgaw.velow.ui.Panel.*;
import static io.github.velowgaw.velow.VelowClient.LOOK;

/** Offline cape wardrobe and read-only Fabric browser. Only the Equip action changes a preference. */
public final class LibraryScreen extends ScreenBase {
    private static final Identifier PREVIEWS=Identifier.of("velowclient","textures/capes/preview.png");
    private record Mod(String name,String id,String version) {}
    private final Screen parent;
    private final boolean wardrobe;
    private final List<Action> controls=new ArrayList<>();
    private final List<Mod> mods=new ArrayList<>();
    private List<Mod> matches;
    private MenuViewport view;
    private Cape preview;
    private String title,note,query="",pageLabel,selected;
    private boolean editing,saved=true;
    private int left,top,w,h,page,rows,pages;

    public LibraryScreen(Screen parent,boolean wardrobe){
        super(Text.literal(wardrobe?"VelowClient Cosmetics":"VelowClient Mods"));
        this.parent=parent;this.wardrobe=wardrobe;
        var current=ClientTools.OPTIONS.cape();
        preview=current==Cape.VANILLA?Cape.VELOCITY:current;
        if(!wardrobe){
            for(var container:FabricLoader.getInstance().getAllMods()){
                if(container.getContainingMod().isPresent())continue;
                var metadata=container.getMetadata();
                mods.add(new Mod(metadata.getName(),metadata.getId(),metadata.getVersion().getFriendlyString()));
            }
            mods.sort(Comparator.comparing(Mod::name,String.CASE_INSENSITIVE_ORDER).thenComparing(Mod::id));
        }
    }
    private String tr(String key){return I18n.translate("velow."+key);}
    private static String name(Cape cape){return cape.name().substring(0,1)+cape.name().substring(1).toLowerCase(java.util.Locale.ROOT);}
    @Override protected void init(){
        clearText();controls.clear();
        view=MenuViewport.of(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),width,height,LOOK.uiScale());
        w=Math.min(532,view.width()-16);h=Math.min(344,view.height()-10);
        left=(view.width()-w)/2;top=(view.height()-h)/2;
        title=wardrobe?tr("cosmetics")+"   /   "+tr("cape.title"):tr("mods")+"   /   "+tr("mods.loaded");
        button(left+w-82,top+9,70,24,tr("close"),false,true,this::close);
        if(wardrobe)wardrobe();else browser();
    }
    private void button(int x,int y,int width,int height,String text,boolean primary,boolean active,Runnable run){
        var button=new Action(x,y,width,height,text,(g,px,py,pw,ph,over)->{
            var c=palette();
            rounded(g,px,py,pw,ph,primary?blend(c.card,c.accent,over?.72f:.48f):over && active?c.hover:c.card);
            compactTitle(g,text,px+pw/2,py+ph/2,pw-10,active?c.text:c.muted);
        },run);
        button.active=active;controls.add(button);addDrawableChild(button);
    }
    private static void cape(DrawContext g,Cape cape,int x,int y,int size){
        Textures.draw(g,PREVIEWS,x-size/2,y,size,(cape.ordinal()-1)*16,16,64);
    }
    private void wardrobe(){
        var equipped=ClientTools.OPTIONS.cape();
        note=tr(saved?"cape.hint":"error");selected=name(preview);
        int step=(h-103)/4,cell=w/2-18;
        for(var cape:Cape.values()){
            if(cape==Cape.VANILLA)continue;
            String name=name(cape);
            var choice=new Action(left+12,top+42+step*(cape.ordinal()-1),cell,step-4,name,(g,x,y,b,a,over)->{
                var c=palette();boolean current=preview==cape;
                rounded(g,x,y,b,a,current?c.accent:over?c.hover:c.border);
                rounded(g,x+1,y+1,b-2,a-2,current?blend(c.card,c.accent,.22f):over?c.hover:c.card);
                int size=Math.min(40,a-6);
                cape(g,cape,x+24,y+(a-size)/2,size);
                fitHeading(g,name,x+46,y+a/2-4,b-72,c.text);
                if(equipped==cape)icon(g,13,x+b-20,y+a/2-6,12);
            },()->{preview=cape;clearAndInit();});
            controls.add(choice);addDrawableChild(choice);
        }
        int y=top+h-56;
        button(left+12,y,cell,26,tr(equipped==Cape.VANILLA?"cape.default":"cape.restore"),false,equipped!=Cape.VANILLA,()->equip(Cape.VANILLA));
        button(left+w/2+6,y,cell,26,tr(equipped==preview?"cape.equipped":"cape.equip"),true,equipped!=preview,()->equip(preview));
    }
    private void equip(Cape value){
        var old=ClientTools.OPTIONS.cape();ClientTools.OPTIONS.cape(value);saved=ClientTools.save();
        if(!saved)ClientTools.OPTIONS.cape(old);
        clearAndInit();
    }
    private void browser(){
        matches=query.isBlank()?mods:mods.stream().filter(m->SettingsSearch.matches(query,m.name(),m.id())).toList();
        rows=(h-114)/32;pages=Math.max(1,(matches.size()+rows-1)/rows);page=Math.min(page,pages-1);
        pageLabel=(page+1)+" / "+pages;note=matches.isEmpty()?tr("search.empty"):matches.size()+" "+tr("mods");
        String text=editing?query+"|":query.isEmpty()?tr("mods.search"):query;
        var search=new Action(left+12,top+40,w-24,24,tr("mods.search"),(g,x,y,b,a,over)->{
            var c=palette();box(g,x,y,b,a,editing?c.accent:c.border);box(g,x+1,y+1,b-2,a-2,c.sidebar);
            fit(g,text,x+8,y+8,b-16,editing?c.text:c.muted);
        },()->{editing=true;clearAndInit();});
        controls.add(search);addDrawableChild(search);
        button(left+w-148,top+h-34,36,24,"<",false,page>0,()->turn(-1));
        button(left+w-48,top+h-34,36,24,">",false,page+1<pages,()->turn(1));
    }
    private void turn(int delta){int next=Math.max(0,Math.min(pages-1,page+delta));if(next!=page){page=next;clearAndInit();}}
    @Override protected boolean wheel(double x,double y,double amount){
        if(wardrobe || amount==0)return false;turn(amount>0?-1:1);return true;
    }
    @Override protected boolean type(int codepoint){
        if(!editing || Character.isISOControl(codepoint) || query.length()>=72)return false;
        query+=new String(Character.toChars(codepoint));page=0;clearAndInit();return true;
    }
    @Override protected boolean searchKey(int key){
        if(!editing)return false;
        if(key==259 && !query.isEmpty()){query=query.substring(0,query.offsetByCodePoints(query.length(),-1));page=0;}
        else if(key==256 || key==257)editing=false;else return false;
        clearAndInit();return true;
    }
    @Override public void render(DrawContext g,int mx,int my,float delta){Textures.batch(g,()->paint(g,mx,my));}
    private void paint(DrawContext g,int mx,int my){
        var matrices=g.getMatrices();matrices.push();matrices.scale((float)view.scaleX(),(float)view.scaleY(),1);
        var c=palette();landscape(g,view.width(),view.height());
        rounded(g,left,top,w,h,c.border);rounded(g,left+1,top+1,w-2,h-2,c.background);
        logo(g,left+12,top+9,22);fitHeading(g,title,left+44,top+17,w-134,c.text);
        if(wardrobe){
            int cx=left+w*3/4-3,size=(h-142)/16*16,y=top+47;
            rounded(g,left+w/2+6,top+42,w/2-18,h-107,blend(c.sidebar,c.accent,.08f));
            cape(g,preview,cx,y,size);
            titleCenter(g,selected,cx,top+h-81,c.text);
            compactTitle(g,note,left+w/2,top+h-15,w-24,saved?c.muted:0xffff9393);
        }else{
            for(int i=0;i<rows && page*rows+i<matches.size();i++){
                var m=matches.get(page*rows+i);int y=top+70+i*32;
                box(g,left+12,y,w-24,30,c.card);
                fitHeading(g,m.name(),left+22,y+4,w*2/3-24,c.text);
                fit(g,m.id(),left+22,y+17,w*2/3-24,c.muted);
                fit(g,m.version(),left+w*2/3+4,y+10,w/3-22,c.muted);
            }
            fit(g,note,left+14,top+h-26,w-174,c.muted);monoCenter(g,pageLabel,left+w-80,top+h-22,c.text);
        }
        for(var b:controls)b.renderMenu(g,(int)view.localX(mx),(int)view.localY(my));
        matrices.pop();
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        x=view.localX(x);y=view.localY(y);
        for(var b:controls)if(b.mouseClicked(x,y,button))return true;
        return false;
    }
    @Override public void close(){client.setScreen(parent);}
    @Override public boolean shouldPause(){return false;}
}
