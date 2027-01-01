package io.github.velowgaw.velow;

import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/** Isolated diagnostic: export consecutive logical poses from real production-JAR renders. */
public final class CosmeticAnimationClipCheck {
    public static final String SCOPE="Real Minecraft production-JAR renders of 120 consecutive logical poses sampled at 60 poses per second; exported 60 fps presentation is not measured game FPS, real-time smoothness, GPU time or physical-device performance";
    public static final String[] IDS={"halo","antennae","crystal","jetpack","clockwork","banner","feather","dragon","butterfly","mechanical","crystal_wings","phoenix"};
    public static final int FRAMES=120,RATE=60;
    private static CosmeticAnimationClipCheck active;
    private static long renderCounter;
    private record Clip(String id,CosmeticRenderCheck.View view,Item item,boolean reduced) {}
    private final CosmeticRenderCheck.Driver driver;
    private final Runnable restore;
    private final String jarHash,source;
    private final Field clock;
    private final List<Clip> clips=new ArrayList<>();
    private final List<Map<String,Object>> records=new ArrayList<>();
    private final List<Map<String,Object>> clipFrames=new ArrayList<>();
    private int clipIndex,sample,settled;
    private long pendingFrame;
    private boolean configured,recording,finished;

    public static boolean requested() { return Boolean.getBoolean("velow.cosmeticAnimationClips"); }
    public CosmeticAnimationClipCheck(CosmeticRenderCheck.Driver driver,String jarHash,Runnable restore) {
        if(!requested() || !"1.21.4".equals(driver.engine()))throw new AssertionError("Isolated animation clips require 1.21.4 opt-in");
        this.driver=driver;this.jarHash=jarHash;this.restore=restore;
        source=System.getProperty("velow.clipSource","");
        if(!source.matches("[0-9a-f]{40}"))throw new AssertionError("Missing exact clip source SHA");
        try { clock=Class.forName("io.github.velowgaw.velow.modules.CosmeticAnimation").getDeclaredField("captureTime");clock.setAccessible(true); }
        catch(ReflectiveOperationException failure) { throw new AssertionError("Missing production fixture clock",failure); }
        for(var view:CosmeticRenderCheck.View.values())clips.add(new Clip("control-"+view.name().toLowerCase(java.util.Locale.ROOT),view,null,false));
        for(boolean reduced:new boolean[]{false,true})for(String id:IDS) {
            Item item=CosmeticCatalog.find(id);
            if(item==null)throw new AssertionError("Missing animated model "+id);
            clips.add(new Clip(id+(reduced?"-reduced":"-full"),item.slot()==Slot.HEAD?CosmeticRenderCheck.View.FRONT:CosmeticRenderCheck.View.BACK,item,reduced));
        }
        active=this;
    }
    public boolean tick() {
        if(finished)return true;
        if(clipIndex==clips.size()) { active=null;finished=true;return true; }
        if(!driver.ready())return false;
        Clip clip=clips.get(clipIndex);
        if(!configured) {
            for(Slot slot:Slot.values())ClientTools.OPTIONS.cosmetics().clear(slot);
            if(clip.item!=null)ClientTools.OPTIONS.cosmetics().select(clip.item);
            ClientTools.OPTIONS.cosmetics().reducedMotion(clip.reduced);
            setTime(0);driver.scene(clip.view,CosmeticRenderCheck.Guard.NORMAL);
            try { Files.createDirectories(Path.of("cosmetic-clips",clip.id,"frames")); }
            catch(IOException failure) { throw new UncheckedIOException(failure); }
            configured=true;settled=sample=0;pendingFrame=0;clipFrames.clear();
        }
        if(!driver.ready())return false;
        driver.hold();
        if(!recording && ++settled>=20)recording=true;
        return false;
    }
    /** HEAD runs before the actual game frame; ticks may occur within this call. */
    public static void frameHead() {
        if(!requested())return;
        if(!RenderSystem.isOnRenderThread())throw new AssertionError("Clip frame is not on render thread");
        renderCounter++;
        if(active==null || !active.recording)return;
        active.pendingFrame=renderCounter;
        active.setTime(active.sample/(double)RATE);
        active.driver.hold();
    }
    /** Capture only after this real game frame has completed. No interpolation is generated. */
    public static void frameReturn() {
        if(!requested() || active==null || !active.recording || active.pendingFrame==0)return;
        var fixture=active;
        try { fixture.captureFrame(); }
        catch(RuntimeException|Error failure) { active=null;fixture.restore.run();throw failure; }
    }
    private void captureFrame() {
        if(pendingFrame!=renderCounter)throw new AssertionError("Lost clip render boundary");
        Clip clip=clips.get(clipIndex);
        double seconds=sample/(double)RATE;
        if(Double.doubleToLongBits(readTime())!=Double.doubleToLongBits(seconds))throw new AssertionError("Clock changed during actual render");
        if(ClientTools.OPTIONS.cosmetics().selected(clip.item==null?Slot.HEAD:clip.item.slot())!=clip.item
                || ClientTools.OPTIONS.cosmetics().reducedMotion()!=clip.reduced)
            throw new AssertionError("Clip wardrobe changed during render");
        String file=String.format(java.util.Locale.ROOT,"cosmetic-clips/%s/frames/frame-%04d.png",clip.id,sample);
        driver.capture(file,()->{
            try {
                var image=ImageIO.read(Path.of(file).toFile());
                if(image==null || image.getWidth()!=1920 || image.getHeight()!=1080)throw new AssertionError("Wrong original clip framebuffer size");
                var row=new LinkedHashMap<String,Object>();
                row.put("index",sample);row.put("seconds",seconds);row.put("clockSeconds",readTime());row.put("renderFrame",pendingFrame);
                row.put("file",file);row.put("sha256",sha256(Path.of(file)));row.put("width",image.getWidth());row.put("height",image.getHeight());
                clipFrames.add(row);
                pendingFrame=0;
                if(++sample==FRAMES) {
                    var record=new LinkedHashMap<String,Object>();
                    record.put("id",clip.id);record.put("view",clip.view.name());record.put("itemId",clip.item==null?null:clip.item.id());
                    record.put("reducedMotion",clip.reduced);record.put("frames",List.copyOf(clipFrames));records.add(record);
                    System.out.println("Original animation clip captured: "+clip.id+", frames="+FRAMES+", logical poses/sec="+RATE+"; not measured FPS");
                    recording=false;configured=false;clipIndex++;
                }
            } catch(IOException failure) { throw new UncheckedIOException(failure); }
        });
    }
    public void writeEvidence() {
        if(!finished || records.size()!=26)throw new AssertionError("Incomplete animation clip set");
        var report=new LinkedHashMap<String,Object>();
        report.put("schema",1);report.put("engine",driver.engine());report.put("java",Runtime.version().feature());
        report.put("sourceSha",source);report.put("sourceJarSha256",jarHash);report.put("measurement",SCOPE);
        report.put("logicalPoseRate",RATE);report.put("framesPerClip",FRAMES);report.put("restoredFixture",true);report.put("clips",records);
        try { Files.writeString(Path.of("cosmetic-animation-clips.json"),new GsonBuilder().serializeNulls().setPrettyPrinting().create().toJson(report)+System.lineSeparator()); }
        catch(IOException failure) { throw new UncheckedIOException(failure); }
    }
    private void setTime(double value) { try { clock.setDouble(null,value); }catch(IllegalAccessException failure) { throw new AssertionError(failure); } }
    private double readTime() { try { return clock.getDouble(null); }catch(IllegalAccessException failure) { throw new AssertionError(failure); } }
    private static String sha256(Path file) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))); }
        catch(IOException failure) { throw new UncheckedIOException(failure); }
        catch(NoSuchAlgorithmException failure) { throw new AssertionError(failure); }
    }
}
