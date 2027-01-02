package io.github.velowgaw.velow.trace;

import com.google.gson.GsonBuilder;
import io.github.velowgaw.velow.RenderBudget;
import io.github.velowgaw.velow.Settings;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Test-mod-only ordering evidence. This instrumented run never supplies timing comparisons. */
public final class StackBudgetTrace {
    private static final boolean ACTIVE="profile".equals(System.getProperty("velow.stackDiagnostics",""));
    private static final int CAPACITY=512;
    private static final Entry[] RING=new Entry[CAPACITY];
    private static final Field COPIES=field("copies"),DROPS=field("duplicateDrops"),DRAWS=field("draws");
    private static long sequence,levelPass,budgetFrames;
    private static int itemCalls,fixtureItemCalls,fixtureMeshes,fixtureMin,fixtureMax,visible,hidden;
    private static boolean written;
    private record Entry(long sequence,String event,long nanoTime,String thread,long levelPass,long budgetFrame,
                         int copies,int duplicates,int draws,int tier,int fpsSamples,int extractedItems,
                         int fixtureItems,int fixtureMeshes,int fixtureMin,int fixtureMax,int fixtureVisible,
                         int fixtureHidden,String caller) {}
    private StackBudgetTrace() {}
    private static Field field(String name){
        try{var f=RenderBudget.class.getDeclaredField(name);f.setAccessible(true);return f;}
        catch(ReflectiveOperationException failure){throw new ExceptionInInitializerError(failure);}
    }
    private static int count(Field f,RenderBudget budget){
        if(budget==null)return -1;
        try{return f.getInt(budget);}catch(IllegalAccessException failure){throw new AssertionError(failure);}
    }
    public static void event(String stage){if(ACTIVE)event(stage,VelowClient.BUDGET);}
    public static synchronized void event(String stage,RenderBudget budget){
        if(!ACTIVE)return;
        if(stage.equals("BUDGET.frame.HEAD"))budgetFrames++;
        String caller="";
        if(stage.endsWith(".HEAD")&&(stage.contains("sample")||stage.contains("interrupt")||stage.contains("reset")))
            caller=StackWalker.getInstance().walk(frames->frames.skip(1).limit(8)
                    .map(frame->frame.getClassName()+"."+frame.getMethodName()+":"+frame.getLineNumber())
                    .reduce((a,b)->a+" <- "+b).orElse(""));
        long id=sequence++;
        RING[(int)(id%CAPACITY)]=new Entry(id,stage,System.nanoTime(),Thread.currentThread().getName(),
                levelPass,budgetFrames,count(COPIES,budget),count(DROPS,budget),count(DRAWS,budget),
                budget==null?-1:budget.tier(),budget==null?-1:budget.samples(),itemCalls,fixtureItemCalls,
                fixtureMeshes,fixtureMin==Integer.MAX_VALUE?-1:fixtureMin,fixtureMax,visible,hidden,caller);
    }
    public static synchronized void levelBegin(){
        if(!ACTIVE)return;
        levelPass++;itemCalls=fixtureItemCalls=fixtureMeshes=visible=hidden=0;
        fixtureMin=Integer.MAX_VALUE;fixtureMax=-1;event("LEVEL.extract.HEAD");
    }
    public static void levelEnd(){event("LEVEL.extract.RETURN");}
    public static synchronized void item(Entity entity,int meshes){
        if(!ACTIVE)return;
        itemCalls++;
        int id=entity.getId();
        if(id<=-2000&&id>-2256){fixtureItemCalls++;fixtureMeshes+=meshes;
            fixtureMin=Math.min(fixtureMin,meshes);fixtureMax=Math.max(fixtureMax,meshes);}
    }
    public static synchronized void visibility(Entity entity,boolean accepted){
        if(!ACTIVE)return;
        int id=entity.getId();
        if(id<=-2000&&id>-2256){if(accepted)visible++;else hidden++;}
    }
    private static Map<String,Object> scene(Minecraft game){
        var out=new LinkedHashMap<String,Object>();
        out.put("window_active",game.isWindowActive());out.put("paused",game.isPaused());
        out.put("screen",String.valueOf(game.gui.screen()));out.put("overlay",String.valueOf(game.gui.overlay()));
        out.put("limiter",game.getFramerateLimitTracker().getThrottleReason().name());
        out.put("limit",game.getFramerateLimitTracker().getFramerateLimit());
        out.put("hud_hidden",game.gui.hud.isHidden());out.put("camera_type",game.options.getCameraType().name());
        out.put("width",game.getWindow().getWidth());out.put("height",game.getWindow().getHeight());
        out.put("budget_tier",VelowClient.BUDGET.tier());out.put("budget_samples",VelowClient.BUDGET.samples());
        out.put("stacks_enabled",VelowClient.SETTINGS.enabled(Settings.Option.STACKS));
        out.put("drops_enabled",VelowClient.SETTINGS.enabled(Settings.Option.DROPS));
        out.put("items_enabled",VelowClient.SETTINGS.enabled(Settings.Option.ITEMS));
        var camera=game.gameRenderer.mainCamera();
        out.put("camera_initialized",camera.isInitialized());out.put("camera_position",camera.position().toString());
        if(game.player!=null){out.put("player_position",game.player.position().toString());
            out.put("player_velocity",game.player.getDeltaMovement().toString());
            out.put("player_yaw",game.player.getYRot());out.put("player_pitch",game.player.getXRot());
            out.put("player_age",game.player.tickCount);}
        var items=new ArrayList<Map<String,Object>>(256);
        if(game.level!=null)for(int i=0;i<256;i++){
            var row=new LinkedHashMap<String,Object>();var entity=game.level.getEntity(-2000-i);row.put("id",-2000-i);
            if(entity instanceof ItemEntity item){row.put("position",item.position().toString());
                row.put("distance_squared",item.distanceToSqr(camera.position()));row.put("on_ground",item.onGround());
                row.put("velocity",item.getDeltaMovement().toString());row.put("count",item.getItem().getCount());
                row.put("empty",item.getItem().isEmpty());row.put("custom_components",!item.getItem().getComponentsPatch().isEmpty());
                row.put("named",item.hasCustomName());row.put("invisible",item.isInvisible());row.put("on_fire",item.isOnFire());
                row.put("glowing",game.shouldEntityAppearGlowing(item));row.put("vehicle",item.isVehicle());
                row.put("passenger",item.isPassenger());row.put("tick_count",item.tickCount);
            }else row.put("missing",true);
            items.add(row);
        }
        out.put("fixture_items",items);return out;
    }
    public static void failed(Minecraft game,Throwable failure){write(game,failure);}
    public static void finished(Minecraft game){event("DIAGNOSTIC.finished");write(game,null);}
    private static synchronized void write(Minecraft game,Throwable failure){
        if(!ACTIVE||written)return;written=true;
        try{
            var report=new LinkedHashMap<String,Object>();report.put("schema",1);
            report.put("purpose","Bounded test-mod lifecycle trace; instrumentation invalidates throughput comparisons");
            report.put("source_sha",System.getProperty("velow.diagnosticSource",""));
            report.put("jar_sha256",System.getProperty("velow.diagnosticSha256",""));
            report.put("failure",failure==null?null:failure.toString());report.put("ring_capacity",CAPACITY);
            report.put("events_seen",sequence);report.put("level_passes",levelPass);report.put("budget_frames",budgetFrames);
            List<Entry> entries=new ArrayList<>((int)Math.min(sequence,CAPACITY));
            for(long i=Math.max(0,sequence-CAPACITY);i<sequence;i++)entries.add(RING[(int)(i%CAPACITY)]);
            report.put("events",entries);report.put("scene",scene(game));
            Files.writeString(Path.of("stack-order-trace.json"),new GsonBuilder().serializeNulls().setPrettyPrinting().create().toJson(report)+"\n");
        }catch(IOException|RuntimeException error){if(failure!=null)failure.addSuppressed(error);else throw new AssertionError(error);}
    }
}
