package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticPreviewState;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Locale;
import java.util.List;
import static io.github.velowgaw.velow.ui.Panel.*;
import static io.github.velowgaw.velow.VelowClient.LOOK;

/** Offline, four-slot wardrobe and read-only Fabric browser. Previewing never changes a preference. */
public final class LibraryScreen extends ScreenBase {
    private static final Identifier PREVIEWS=Identifier.of("velowclient","textures/cosmetics/preview.png");
    private record Mod(String name,String id,String version) {}
    private final Screen parent;
    private final boolean wardrobe;
    private final List<Action> controls=new ArrayList<>();
    private final List<Mod> mods=new ArrayList<>();
    private List<Mod> matches;
    private MenuViewport view;
    private final EnumMap<Slot,String> previewIds=new EnumMap<>(Slot.class);
    private final int[] wardrobePages=new int[Slot.values().length];
    private Slot slot=Slot.CAPE;
    private Item preview;
    private final WardrobePreview modelPreview=new WardrobePreview();
    private final long previewStarted=System.nanoTime();
    private float previewYaw=180;
    private boolean rotating;
    private double dragX;
    private int modelFrames;
    private String title,note,query="",pageLabel,selected,previewLabel,previewState,applicability;
    private boolean editing,saved=true;
    private int left,top,w,h,page,rows,pages,paintedFrames;
    private int listWidth,contentTop,previewLeft,previewWidth,previewHeight,actionTop;

    public LibraryScreen(Screen parent,boolean wardrobe){
        super(Text.literal(wardrobe?"VelowClient Cosmetics":"VelowClient Mods"));
        this.parent=parent;this.wardrobe=wardrobe;
        for(var category:Slot.values()){
            var current=ClientTools.OPTIONS.cosmetics().selected(category);
            var items=CosmeticCatalog.items(category);
            if(current!=null)previewIds.put(category,current.id());

        }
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
    private String name(Item item){return tr("cosmetic."+item.id());}
    private static boolean same(Item a,Item b){return a!=null && b!=null && a.id().equals(b.id());}
    @Override protected void init(){
        clearText();controls.clear();
        view=MenuViewport.of(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),width,height,LOOK.uiScale());
        w=Math.min(wardrobe?600:532,view.width()-16);h=Math.min(wardrobe?380:344,view.height()-10);
        left=(view.width()-w)/2;top=(view.height()-h)/2;
        title=wardrobe?tr("cosmetics")+"   /   "+CosmeticCatalog.all().size()+" "+tr("cosmetics.local"):tr("mods")+"   /   "+tr("mods.loaded");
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
    /** One cached atlas cell derived from the actual cape face or accessory geometry and texture. */
    private static void cosmetic(DrawContext g,Item item,int x,int y,int size){
        Textures.draw(g,PREVIEWS,x,y,size,item.previewIndex()*16,16,512);
    }
    private void wardrobe(){
        var items=CosmeticCatalog.items(slot);
        preview=CosmeticCatalog.find(slot,previewIds.get(slot));
        if(preview==null && !items.isEmpty()){
            preview=items.get(0);previewIds.put(slot,preview.id());
        }
        var equipped=ClientTools.OPTIONS.cosmetics().selected(slot);
        note=tr(saved?"cosmetics.hint":"error");
        applicability=tr(slot==Slot.CAPE?"cosmetics.cape.hint":slot==Slot.HEAD?"cosmetics.head.hint":"cosmetics.body.hint");
        selected=preview==null?"":name(preview);
        previewLabel=tr("cosmetics.preview");
        previewState=tr(same(equipped,preview)?"cape.equipped":"cosmetics.not_equipped");
        int tabWidth=(w-36)/Slot.values().length;
        for(var category:Slot.values()){
            int x=left+12+category.ordinal()*(tabWidth+4);
            int tabSize=category.ordinal()+1==Slot.values().length?left+w-12-x:tabWidth;
            String text=tr("cosmetics.slot."+category.name().toLowerCase(Locale.ROOT))+" · "+CosmeticCatalog.items(category).size();
            button(x,top+42,tabSize,26,text,slot==category,true,()->{slot=category;previewYaw=category==Slot.HEAD?0:180;rotating=false;clearAndInit();});
        }
        listWidth=(w-36)/2;contentTop=top+76;actionTop=top+h-55;
        previewLeft=left+24+listWidth;previewWidth=w-36-listWidth;previewHeight=actionTop-contentTop-7;
        int rotationTop=contentTop+24;
        int half=(previewWidth-12)/2;
        button(previewLeft+4,rotationTop,half,20,tr("cosmetics.front"),false,true,()->{previewYaw=0;rotating=false;});
        button(previewLeft+8+half,rotationTop,half,20,tr("cosmetics.back"),false,true,()->{previewYaw=180;rotating=false;});
        button(previewLeft+4,contentTop+previewHeight-50,previewWidth-8,18,
                tr("cosmetics.reduced_motion")+": "+tr(ClientTools.OPTIONS.cosmetics().reducedMotion()?"on":"off"),
                false,true,this::reducedMotion);
        int pagerTop=actionTop-29,listHeight=pagerTop-contentTop-6;
        rows=Math.max(1,(listHeight+4)/34);pages=Math.max(1,(items.size()+rows-1)/rows);
        int currentPage=Math.min(wardrobePages[slot.ordinal()],pages-1);wardrobePages[slot.ordinal()]=currentPage;
        pageLabel=(currentPage+1)+" / "+pages;
        for(int row=0;row<rows && currentPage*rows+row<items.size();row++){
            var item=items.get(currentPage*rows+row);String name=name(item);
            var choice=new Action(left+12,contentTop+row*34,listWidth,30,name,(g,x,y,b,a,over)->{
                var c=palette();card(g,x,y,b,a,over,same(preview,item));
                cosmetic(g,item,x+4,y+3,24);
                fitHeading(g,name,x+34,y+11,b-55,c.text);
                if(same(equipped,item))icon(g,13,x+b-17,y+9,12);
            },()->{previewIds.put(slot,item.id());clearAndInit();});
            String status=(same(equipped,item)?" · "+tr("cape.equipped"):"")+(same(preview,item)?" · "+previewLabel:"");
            choice.narration(()->name+status);controls.add(choice);addDrawableChild(choice);
        }
        button(left+12,pagerTop,28,22,"<",false,currentPage>0,()->turn(-1));
        button(left+listWidth-16,pagerTop,28,22,">",false,currentPage+1<pages,()->turn(1));
        String remove=slot==Slot.CAPE?tr(equipped==null?"cape.default":"cape.restore"):tr("cosmetics.remove");
        button(left+12,actionTop,listWidth,26,remove,false,equipped!=null,()->equip(null));
        button(previewLeft,actionTop,previewWidth,26,tr(same(equipped,preview)?"cape.equipped":"cape.equip"),true,preview!=null && !same(equipped,preview),()->equip(preview));
    }
    /** A failed atomic save restores this slot without touching the other three choices. */
    private void equip(Item value){
        var cosmetics=ClientTools.OPTIONS.cosmetics();var old=cosmetics.selected(slot);
        if(value==null)cosmetics.clear(slot);else cosmetics.select(value);
        saved=ClientTools.save();
        if(!saved){if(old==null)cosmetics.clear(slot);else cosmetics.select(old);}
        clearAndInit();
    }
    private void reducedMotion(){
        var cosmetics=ClientTools.OPTIONS.cosmetics();boolean previous=cosmetics.reducedMotion();
        cosmetics.reducedMotion(!previous);saved=ClientTools.save();
        if(!saved)cosmetics.reducedMotion(previous);
        clearAndInit();
    }
    public float previewYaw(){return previewYaw;}
    public int previewFrames(){return modelFrames;}
    public int previewActorId(){return modelPreview.actorId();}
    public String previewSelection(Slot wanted){return previewIds.get(wanted);}
    public boolean previewReducedMotion(){return ClientTools.OPTIONS.cosmetics().reducedMotion();}
    public boolean previewUsingWorld(){return false;}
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
    private void turn(int delta){
        int current=wardrobe?wardrobePages[slot.ordinal()]:page;
        int next=Math.max(0,Math.min(pages-1,current+delta));
        if(next==current)return;
        if(wardrobe)wardrobePages[slot.ordinal()]=next;else page=next;
        clearAndInit();
    }
    @Override protected boolean wheel(double x,double y,double amount){
        if(amount==0)return false;turn(amount>0?-1:1);return true;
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
            rounded(g,previewLeft,contentTop,previewWidth,previewHeight,blend(c.sidebar,c.accent,.08f));
            compactTitle(g,previewLabel,previewLeft+previewWidth/2,contentTop+11,previewWidth-12,c.muted);
            if(preview!=null){
                float age=(System.nanoTime()-previewStarted)/50_000_000f;
                modelPreview.render(g,previewLeft+4,contentTop+48,previewWidth-8,Math.max(24,previewHeight-104),
                        previewYaw,previewIds,ClientTools.OPTIONS.cosmetics().reducedMotion(),age);
                modelFrames++;
                compactTitle(g,selected,previewLeft+previewWidth/2,contentTop+previewHeight-23,previewWidth-12,c.text);
                center(g,previewState,previewLeft+previewWidth/2,contentTop+previewHeight-10,c.muted);
            }
            monoCenter(g,pageLabel,left+12+listWidth/2,actionTop-18,c.text);
            compactTitle(g,note,left+w/2,top+h-18,w-24,saved?c.muted:0xffff9393);
            compactTitle(g,applicability,left+w/2,top+h-7,w-24,c.muted);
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
        matrices.pop();paintedFrames++;
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        x=view.localX(x);y=view.localY(y);
        for(var b:controls)if(b.mouseClicked(x,y,button))return true;
        return beginRotation(x,y,button);
    }
    /** Menu-local input shared by the engine event adapters. */
    private boolean beginRotation(double x,double y,int button){
        if(wardrobe && button==0 && x>=previewLeft && x<previewLeft+previewWidth
                && y>=contentTop+46 && y<contentTop+previewHeight-52){rotating=true;dragX=x;return true;}
        return false;
    }
    @Override protected boolean drag(double x,double y,int button){
        if(!rotating || button!=0)return false;
        double local=view.localX(x);previewYaw=(float)((previewYaw+(local-dragX)*1.2)%360);
        if(previewYaw<0)previewYaw+=360;dragX=local;return true;
    }
    @Override protected boolean release(double x,double y,int button){
        if(button!=0 || !rotating)return false;rotating=false;return true;
    }
    @Override public void removed(){rotating=false;modelPreview.close();super.removed();}
    @Override public void close(){client.setScreen(parent);}
    @Override public boolean shouldPause(){return false;}
}

