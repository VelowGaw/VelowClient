package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.Waypoints;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import static io.github.velowgaw.velow.ui.Panel.*;
import static io.github.velowgaw.velow.VelowClient.*;

/** Local world/dimension manager; editing never enables the opt-in HUD. */
public final class WaypointScreen extends ScreenBase {
    private final Screen parent;
    private final List<Action> controls=new ArrayList<>();
    private final String[] draft={"","","",""};
    private MenuViewport view;
    private Waypoints.Context context,editContext;
    private List<Waypoints.Point> points=List.of();
    private UUID editing,confirmDelete;
    private int left,top,content,panelHeight,page,rows,focus=-1;
    private boolean form;
    private String message="",title,partition,privacy;
    public WaypointScreen(Screen parent){super(Text.literal("VelowClient Waypoints"));this.parent=parent;}
    private String tr(String key){return I18n.translate("velow."+key);}
    @Override protected void init(){
        clearText();controls.clear();
        view=MenuViewport.of(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),width,height,LOOK.uiScale());
        content=Math.min(560,view.width()-20);panelHeight=Math.min(336,view.height()-16);
        left=(view.width()-content)/2;top=(view.height()-panelHeight)/2;
        context=ClientTools.waypointContext();points=ClientTools.WAYPOINTS.points(context);
        title=tr(form?(editing==null?"waypoints.add":"waypoints.rename"):"module.waypoints");
        partition=context==null?tr("waypoints.in_world"):context.dimension()+" · "+points.size()+" / "+Waypoints.MAX_PER_CONTEXT;
        privacy=tr("waypoints.local");
        control(left+content-92,top+10,80,24,tr(form?"waypoints.cancel":"close"),true,()->{
            if(form){form=false;focus=-1;editing=null;message="";clearAndInit();}else dismiss();
        });
        if(form){form();return;}
        boolean ready=context!=null && ClientTools.waypointsWritable() && ClientTools.WAYPOINTS.canAdd(context);
        int half=(content-28)/2;
        control(left+12,top+40,half,24,tr("waypoints.current"),ready,()->begin(null,true));
        control(left+16+half,top+40,half,24,tr("waypoints.custom"),ready,()->begin(null,false));
        rows=Math.max(1,Math.min(5,(panelHeight-146)/28));page=Math.max(0,Math.min(page,Math.max(0,(points.size()-1)/rows)));
        for(int i=page*rows;i<Math.min(points.size(),(page+1)*rows);i++){
            Waypoints.Point point=points.get(i);int y=top+80+(i-page*rows)*28;
            control(left+12,y,content-170,24,point.name(),ClientTools.waypointsWritable(),()->begin(point,false));
            control(left+content-154,y,68,24,tr(point.visible()?"waypoints.hide":"waypoints.show"),ClientTools.waypointsWritable(),
                    ()->change(()->ClientTools.WAYPOINTS.visible(context,point.id(),!point.visible())));
            control(left+content-82,y,70,24,tr(point.id().equals(confirmDelete)?"waypoints.confirm":"waypoints.delete"),ClientTools.waypointsWritable(),()->{
                if(point.id().equals(confirmDelete)){change(()->ClientTools.WAYPOINTS.remove(context,point.id()));confirmDelete=null;}
                else{confirmDelete=point.id();clearAndInit();}
            });
        }
        int footer=top+panelHeight-58;
        control(left+12,footer,32,22,"<",page>0,()->{page--;confirmDelete=null;clearAndInit();});
        control(left+content-44,footer,32,22,">",(page+1)*rows<points.size(),()->{page++;confirmDelete=null;clearAndInit();});
        if(!ClientTools.waypointsWritable())message=tr("waypoints.unavailable");
        else if(context==null)message=tr("waypoints.in_world");
        else if(!ready && message.isEmpty())message=tr("waypoints.limit");
    }
    private void begin(Waypoints.Point point,boolean current){
        if(!sameContext())return;
        editContext=context;form=true;editing=point==null?null:point.id();confirmDelete=null;focus=0;message="";
        draft[0]=point==null?tr("waypoints.default")+" "+(points.size()+1):point.name();
        if(point!=null){draft[1]=""+point.x();draft[2]=""+point.y();draft[3]=""+point.z();}
        else if(current){var p=client.player;draft[1]=""+p.getX();draft[2]=""+p.getY();draft[3]=""+p.getZ();}
        else{draft[1]="";draft[2]="";draft[3]="";}
        clearAndInit();
    }
    private void form(){
        String[] names={tr("waypoints.name"),"X","Y","Z"};
        for(int i=0;i<4;i++){
            final int field=i;boolean active=i==0 || editing==null;
            control(left+12,top+42+i*28,content-24,24,names[i]+" · "+draft[i]+(focus==i?"|":""),active,()->{focus=field;clearAndInit();});
        }
        control(left+12,top+panelHeight-64,content-24,24,tr("waypoints.save"),ClientTools.waypointsWritable(),this::commit);
        if(message.isEmpty())message=tr(editing==null?"waypoints.bounds":"waypoints.rename_hint");
    }
    private boolean sameContext(){
        Waypoints.Context expected=form?editContext:context;
        if(expected!=null && expected.equals(ClientTools.waypointContext()))return true;
        form=false;editing=null;focus=-1;message=tr("waypoints.changed");clearAndInit();return false;
    }
    private void commit(){
        if(!sameContext())return;
        try{
            if(Waypoints.cleanName(draft[0]).isEmpty())throw new IllegalArgumentException("Empty name");
            if(editing==null)ClientTools.WAYPOINTS.add(context,draft[0],Waypoints.parseCoordinate(draft[1]),Waypoints.parseCoordinate(draft[2]),Waypoints.parseCoordinate(draft[3]));
            else if(!ClientTools.WAYPOINTS.rename(context,editing,draft[0]))throw new IllegalArgumentException("Missing point");
            form=false;editing=null;focus=-1;message=tr(ClientTools.saveWaypoints()?"waypoints.saved":"waypoints.save_error");
        }catch(IllegalArgumentException invalid){message=tr("waypoints.invalid");}
        catch(IllegalStateException full){message=tr("waypoints.limit");}
        clearAndInit();
    }
    private void change(Runnable action){
        if(!sameContext())return;
        action.run();message=tr(ClientTools.saveWaypoints()?"waypoints.saved":"waypoints.save_error");clearAndInit();
    }
    private void control(int x,int y,int w,int h,String label,boolean enabled,Runnable action){
        Action button=new Action(x,y,w,h,label,(g,px,py,pw,ph,over)->{
            var c=palette();box(g,px,py,pw,ph,enabled && over?c.hover:c.background);
            fitHeading(g,label,px+7,py+(ph-8)/2,pw-14,enabled?c.text:c.muted);
        },action);
        button.active=enabled;controls.add(button);addDrawableChild(button);
    }
    @Override public void render(DrawContext g,int mx,int my,float delta){
        g.fill(0,0,width,height,alpha(palette().background,242));Textures.batch(g,()->paint(g,mx,my));
    }
    private void paint(DrawContext g,int mx,int my){
        var matrices=g.getMatrices();matrices.push();matrices.scale((float)view.scaleX(),(float)view.scaleY(),1);
        box(g,left,top,content,panelHeight,palette().border);box(g,left+1,top+1,content-2,panelHeight-2,palette().card);
        fitHeading(g,title,left+12,top+18,content-116,palette().text);
        if(!form){
            fit(g,partition,left+12,top+68,content-24,palette().muted);
            if(points.isEmpty())center(g,tr("waypoints.empty"),left+content/2,top+104,palette().muted);
            center(g,(page+1)+" / "+Math.max(1,(points.size()+rows-1)/rows),left+content/2,top+panelHeight-47,palette().muted);
        }
        fit(g,message,left+12,top+panelHeight-32,content-24,palette().muted);
        fit(g,privacy,left+12,top+panelHeight-17,content-24,palette().muted);
        for(Action button:controls)button.renderMenu(g,(int)view.localX(mx),(int)view.localY(my));matrices.pop();
    }
    @Override protected boolean type(int codepoint){
        if(!form || focus<0 || Character.isISOControl(codepoint))return false;
        if(focus==0){
            if(Character.getType(codepoint)!=Character.FORMAT && codepoint!=0x00a7 && codepoint!=0x2028 && codepoint!=0x2029
                    && draft[0].codePointCount(0,draft[0].length())<Waypoints.MAX_NAME)draft[0]+=new String(Character.toChars(codepoint));
        }else if(draft[focus].length()<32 && codepoint<128 && "0123456789.eE+-".indexOf(codepoint)>=0)draft[focus]+=(char)codepoint;
        message="";clearAndInit();return true;
    }
    @Override protected boolean searchKey(int key){
        if(!form)return false;
        if(key==259 && focus>=0 && !draft[focus].isEmpty())draft[focus]=draft[focus].substring(0,draft[focus].offsetByCodePoints(draft[focus].length(),-1));
        else if(key==258)focus=editing==null?(focus+1)%4:0;
        else if(key==257 || key==335){commit();return true;}
        else if(key==256){form=false;focus=-1;editing=null;message="";}
        else return false;
        clearAndInit();return true;
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        x=view.localX(x);y=view.localY(y);for(Action control:controls)if(control.mouseClicked(x,y,button))return true;
        focus=-1;return false;
    }
    private void dismiss(){close();}
    @Override public void close(){ClientTools.saveWaypoints();client.setScreen(parent);}
    @Override public boolean shouldPause(){return parent!=null && parent.shouldPause();}
}
