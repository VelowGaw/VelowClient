package io.github.velowgaw.velow;

import com.google.gson.GsonBuilder;
import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;

/** Isolated test driver: three actual player views supplement, never replace, the 131 render/motion frames. */
public final class CosmeticVolumeCheck {
    public static final int TICK_BUDGET=75*24;
    public enum Angle { FRONT,SIDE,BACK }
    private enum Expect { BASELINE,VISIBLE,SAMPLE,HIDDEN }
    private record Scenario(String name,Angle angle,Item item,String reference,Expect expect) {}
    private static final String MEASUREMENT="Fixed-time front, side and back production-JAR PNGs show accessory silhouettes and depth; occluded views retain raw differences. CI software rendering does not establish FPS, GPU cost or physical-device performance";
    private final CosmeticRenderCheck.Driver driver;
    private final String sourceJarSha256;
    private final Runnable restoreOnFailure;
    private final List<Scenario> scenarios=new ArrayList<>();
    private final List<Map<String,Object>> records=new ArrayList<>();
    private BufferedImage firstControl,baseline;
    private int baselineNoise,phase,settled;
    private boolean configured,capturing,done;
    private volatile boolean captured;

    public CosmeticVolumeCheck(CosmeticRenderCheck.Driver driver,String sourceJarSha256,Runnable restoreOnFailure) {
        this.driver=driver;this.sourceJarSha256=sourceJarSha256;this.restoreOnFailure=restoreOnFailure;
        var items=CosmeticCatalog.all().stream().filter(item->item.slot()!=Slot.CAPE).toList();
        if(items.size()!=22)throw new AssertionError("Expected exactly 22 volumetric accessories");
        for(Angle angle:Angle.values()) {
            String prefix=angle.name().toLowerCase(Locale.ROOT);
            scenarios.add(new Scenario(prefix+"-vanilla-a",angle,null,null,Expect.BASELINE));
            scenarios.add(new Scenario(prefix+"-vanilla-b",angle,null,prefix+"-vanilla-a",Expect.BASELINE));
            for(Item item:items) {
                boolean required=angle==Angle.SIDE || angle==Angle.FRONT&&item.slot()==Slot.HEAD
                        || angle==Angle.BACK&&item.slot()!=Slot.HEAD;
                scenarios.add(new Scenario(prefix+"-item-"+item.id(),angle,item,prefix+"-vanilla-b",required?Expect.VISIBLE:Expect.SAMPLE));
            }
            scenarios.add(new Scenario(prefix+"-restored",angle,null,prefix+"-vanilla-b",Expect.HIDDEN));
        }
        if(scenarios.size()!=75)throw new AssertionError("Volume capture contract changed");
    }
    public boolean tick() {
        if(done)return true;
        if(captured) {
            captured=false;configured=false;capturing=false;settled=0;phase++;
            if(phase==scenarios.size()) { writeEvidence();done=true;return true; }
        }
        Scenario scenario=scenarios.get(phase);
        if(!configured) {
            var wardrobe=ClientTools.OPTIONS.cosmetics();
            for(Slot slot:Slot.values())wardrobe.clear(slot);
            if(scenario.item!=null&&!wardrobe.select(scenario.item))throw new AssertionError("Volume fixture selection failed: "+scenario.name);
            wardrobe.reducedMotion(false);
            for(Slot slot:Slot.values())if(wardrobe.selected(slot)!=(scenario.item!=null&&scenario.item.slot()==slot?scenario.item:null))
                throw new AssertionError("Unexpected volume fixture selection: "+scenario.name+" / "+slot);
            driver.volumeScene(scenario.angle);
            configured=true;
        }
        if(!driver.ready())return false;
        driver.hold();
        if(!capturing&&++settled>=20) {
            capturing=true;
            String file="cosmetic-volume-"+scenario.name+".png";
            driver.capture(file,()->{
                try { verify(scenario,file);captured=true; }
                catch(RuntimeException|Error failure) { restoreOnFailure.run();throw failure; }
            });
        }
        return false;
    }
    private void verify(Scenario scenario,String file) {
        try {
            BufferedImage image=ImageIO.read(Path.of(file).toFile());
            if(image==null||image.getWidth()!=1920||image.getHeight()!=1080)
                throw new AssertionError("Missing original volume frame: "+file);
            int changed=0,threshold=0;
            if(scenario.expect==Expect.BASELINE) {
                if(scenario.reference==null) { firstControl=image;baseline=null;baselineNoise=0; }
                else {
                    if(firstControl==null)throw new AssertionError("Volume control A missing");
                    changed=different(image,firstControl);threshold=96;
                    if(changed>96)throw new AssertionError("Volume control is moving: "+scenario.name+", changed="+changed);
                    baselineNoise=changed;baseline=image;firstControl=null;
                }
            } else {
                if(baseline==null)throw new AssertionError("Volume reference missing: "+scenario.name);
                changed=different(image,baseline);threshold=Math.max(12,baselineNoise*3);
                if(scenario.expect==Expect.VISIBLE&&changed<=threshold)
                    throw new AssertionError("Accessory missing in required volume view: "+scenario.name+", changed="+changed+", required>"+threshold);
                if(scenario.expect==Expect.HIDDEN&&changed>Math.max(64,threshold))
                    throw new AssertionError("Volume view did not restore Vanilla: "+scenario.name+", changed="+changed);
            }
            var frame=new LinkedHashMap<String,Object>();
            frame.put("name",scenario.name);frame.put("view",scenario.angle.name());
            frame.put("itemId",scenario.item==null?null:scenario.item.id());frame.put("slot",scenario.item==null?null:scenario.item.slot().name());
            frame.put("reference",scenario.reference);frame.put("file",file);frame.put("sha256",sha256(Path.of(file)));
            frame.put("width",image.getWidth());frame.put("height",image.getHeight());
            frame.put("changedPixels",changed);frame.put("noiseThreshold",threshold);frame.put("expect",scenario.expect.name());frame.put("passed",true);
            records.add(frame);
        } catch(IOException failure) { throw new UncheckedIOException(failure); }
    }
    private static int different(BufferedImage a,BufferedImage b) {
        if(a.getWidth()!=b.getWidth()||a.getHeight()!=b.getHeight())throw new AssertionError("Volume resolution changed");
        int changed=0;
        for(int y=a.getHeight()/5;y<a.getHeight()*9/10;y++)for(int x=a.getWidth()*3/10;x<a.getWidth()*7/10;x++) {
            int p=a.getRGB(x,y),q=b.getRGB(x,y);
            if(Math.abs((p>>16&255)-(q>>16&255))>20||Math.abs((p>>8&255)-(q>>8&255))>20||Math.abs((p&255)-(q&255))>20)changed++;
        }
        return changed;
    }
    private void writeEvidence() {
        if(records.size()!=75)throw new AssertionError("Incomplete volume frames");
        var report=new LinkedHashMap<String,Object>();
        report.put("schema",1);report.put("engine",driver.engine());report.put("java",Runtime.version().feature());
        report.put("sourceJarSha256",sourceJarSha256);report.put("accessoryCount",22);
        report.put("views",new String[]{"FRONT","SIDE","BACK"});report.put("seconds",0);report.put("reducedMotion",false);
        report.put("measurement",MEASUREMENT);report.put("frames",records);report.put("passed",true);
        try { Files.writeString(Path.of("cosmetics-volume-check.json"),new GsonBuilder().serializeNulls().setPrettyPrinting().create().toJson(report)+System.lineSeparator()); }
        catch(IOException failure) { throw new UncheckedIOException(failure); }
        baseline=null;firstControl=null;
    }
    private static String sha256(Path file) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))); }
        catch(IOException failure) { throw new UncheckedIOException(failure); }
        catch(NoSuchAlgorithmException failure) { throw new AssertionError(failure); }
    }
}
