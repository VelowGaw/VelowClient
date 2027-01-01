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
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/** Test mod only: actual production player frames, including queued native renderer paths. */
public final class CosmeticRenderCheck {
    public static final String EVIDENCE="All 32 local cosmetics rendered in third person; independent slots, poses, equipment/visibility guards and Vanilla restoration passed";
    public enum View { FRONT,BACK }
    public enum Guard { NORMAL,HELMET,CHEST,ELYTRA,INVISIBLE,SPECTATOR,FIRST_PERSON,CROUCH,LOOK }
    public interface Driver {
        void scene(View view,Guard guard);
        void hold();
        void capture(String file,Runnable verify);
        void restore();
        String engine();
    }
    private enum Expect { BASELINE,VISIBLE,HIDDEN }
    private record Scenario(String name,View view,Guard guard,List<Item> items,String reference,Expect expect) {}
    private final Driver driver;
    private final List<Scenario> scenarios=new ArrayList<>();
    private final Map<String,BufferedImage> baselines=new HashMap<>();
    private final Map<String,Integer> noise=new HashMap<>();
    private final List<Map<String,Object>> records=new ArrayList<>();
    private final EnumMap<Slot,String> saved=new EnumMap<>(Slot.class);
    private final List<io.github.velowgaw.velow.modules.Modules.Feature> active=ClientTools.OPTIONS.active();
    private final String sourceJarSha256;
    private final boolean clouds=VelowClient.SETTINGS.enabled(Settings.Option.CLOUDS);
    private int phase,settled;
    private boolean configured,capturing,done;
    private volatile boolean captured;

    public CosmeticRenderCheck(Driver driver) {
        this.driver=driver;
        if(CosmeticCatalog.all().size()!=32)throw new AssertionError("Expected exactly 32 original catalog items");
        for(Slot slot:Slot.values()) {
            Item item=ClientTools.OPTIONS.cosmetics().selected(slot);
            saved.put(slot,item==null?"":item.id());
        }
        ClientTools.OPTIONS.disableAll();
        ClientTools.OPTIONS.set(io.github.velowgaw.velow.modules.Modules.Feature.DAYLIGHT,true);
        if(!clouds)VelowClient.SETTINGS.step(Settings.Option.CLOUDS,1);
        checkIndependentSlots();
        for(View view:View.values()) {
            add("vanilla-"+view+"-a",view,Guard.NORMAL,List.of(),null,Expect.BASELINE);
            add("vanilla-"+view,view,Guard.NORMAL,List.of(),"vanilla-"+view+"-a",Expect.BASELINE);
        }
        for(Item item:CosmeticCatalog.all()) {
            View view=item.slot()==Slot.HEAD?View.FRONT:View.BACK;
            add("item-"+item.id(),view,Guard.NORMAL,List.of(item),"vanilla-"+view,Expect.VISIBLE);
        }
        List<Item> all=List.of(first(Slot.CAPE),first(Slot.HEAD),first(Slot.BACK),first(Slot.WINGS));
        add("independent-all-slots",View.BACK,Guard.NORMAL,all,"vanilla-BACK",Expect.VISIBLE);
        for(Guard guard:new Guard[]{Guard.CROUCH,Guard.LOOK}) {
            View view=guard==Guard.LOOK?View.FRONT:View.BACK;
            String reference="pose-"+guard+"-baseline";
            add(reference,view,guard,List.of(),null,Expect.BASELINE);
            add("pose-"+guard,view,guard,all,reference,Expect.VISIBLE);
        }
        for(Guard guard:new Guard[]{Guard.HELMET,Guard.CHEST,Guard.ELYTRA,Guard.INVISIBLE,Guard.SPECTATOR,Guard.FIRST_PERSON}) {
            View view=guard==Guard.HELMET?View.FRONT:View.BACK;
            List<Item> items=switch(guard) {
                case HELMET -> List.of(first(Slot.HEAD));
                case CHEST -> List.of(first(Slot.BACK),first(Slot.WINGS));
                case ELYTRA -> List.of(first(Slot.CAPE),first(Slot.BACK),first(Slot.WINGS));
                default -> List.of(first(Slot.HEAD),first(Slot.BACK),first(Slot.WINGS));
            };
            String reference="guard-"+guard+"-baseline";
            add(reference,view,guard,List.of(),null,Expect.BASELINE);
            add("guard-"+guard,view,guard,items,reference,Expect.HIDDEN);
        }
        for(View view:View.values())add("restored-"+view,view,Guard.NORMAL,List.of(),"vanilla-"+view,Expect.HIDDEN);
        sourceJarSha256=sha256(Path.of(System.getProperty("velow.testJar")));
    }
    private static Item first(Slot slot) { return CosmeticCatalog.items(slot).get(0); }
    private void add(String name,View view,Guard guard,List<Item> items,String reference,Expect expect) {
        scenarios.add(new Scenario(name,view,guard,items,reference,expect));
    }
    private static void clear() { for(Slot slot:Slot.values())ClientTools.OPTIONS.cosmetics().clear(slot); }
    private static void checkIndependentSlots() {
        var wardrobe=ClientTools.OPTIONS.cosmetics();
        clear();
        for(Slot slot:Slot.values())wardrobe.select(first(slot));
        for(Slot cleared:Slot.values()) {
            wardrobe.clear(cleared);
            for(Slot slot:Slot.values())if(wardrobe.selected(slot)!=(slot==cleared?null:first(slot)))
                throw new AssertionError("Clearing "+cleared+" changed independent slot "+slot);
            wardrobe.select(first(cleared));
        }
        clear();
    }
    public boolean done() { return done; }
    public boolean tick() {
        if(done)return true;
        if(captured) {
            captured=false;configured=false;capturing=false;settled=0;phase++;
            if(phase==scenarios.size()) {
                clear();
                for(Slot slot:Slot.values())if(!saved.get(slot).isEmpty())ClientTools.OPTIONS.cosmetics().select(slot,saved.get(slot));
                ClientTools.OPTIONS.disableAll();
                for(var feature:active)ClientTools.OPTIONS.set(feature,true);
                driver.restore();
                if(VelowClient.SETTINGS.enabled(Settings.Option.CLOUDS)!=clouds)VelowClient.SETTINGS.step(Settings.Option.CLOUDS,1);
                writeEvidence();
                done=true;
                return true;
            }
        }
        Scenario scenario=scenarios.get(phase);
        if(!configured) {
            clear();
            for(Item item:scenario.items)ClientTools.OPTIONS.cosmetics().select(item);
            for(Slot slot:Slot.values()) {
                Item expected=scenario.items.stream().filter(item->item.slot()==slot).findFirst().orElse(null);
                if(ClientTools.OPTIONS.cosmetics().selected(slot)!=expected)throw new AssertionError("Wrong fixture selection: "+scenario.name);
            }
            driver.scene(scenario.view,scenario.guard);
            configured=true;
        }
        driver.hold();
        if(!capturing && ++settled>=10) {
            capturing=true;
            String file="cosmetic-render-"+scenario.name.toLowerCase(java.util.Locale.ROOT)+".png";
            driver.capture(file,()->{verify(scenario,file);captured=true;});
        }
        return false;
    }
    private void verify(Scenario scenario,String file) {
        try {
            BufferedImage image=ImageIO.read(Path.of(file).toFile());
            if(image==null || image.getWidth()!=1920 || image.getHeight()!=1080)throw new AssertionError("Missing or incorrectly sized actual cosmetic frame: "+file);
            int difference=0,threshold=0;
            if(scenario.reference!=null) {
                BufferedImage baseline=baselines.get(scenario.reference);
                if(baseline==null)throw new AssertionError("Missing cosmetic baseline: "+scenario.reference);
                difference=different(image,baseline);
                threshold=Math.max(12,noise.getOrDefault(scenario.reference,0)*3);
                if(scenario.expect==Expect.VISIBLE && difference<=threshold)
                    throw new AssertionError("No visible production cosmetic: "+scenario.name+", changed="+difference+", required>"+threshold);
                if(scenario.expect==Expect.HIDDEN && difference>Math.max(64,threshold))
                    throw new AssertionError("Cosmetic guard or Vanilla restoration failed: "+scenario.name+", changed="+difference);
            }
            if(scenario.expect==Expect.BASELINE) {
                baselines.put(scenario.name,image);
                noise.put(scenario.name,difference);
                if(difference>96)throw new AssertionError("Cosmetic fixture is moving: "+scenario.name+", changed="+difference);
            }
            var result=new LinkedHashMap<String,Object>();
            result.put("name",scenario.name);result.put("view",scenario.view.name());result.put("guard",scenario.guard.name());
            result.put("itemIds",scenario.items.stream().map(Item::id).toList());
            if(scenario.name.startsWith("item-"))result.put("slot",scenario.items.get(0).slot().name());
            result.put("file",file);result.put("sha256",sha256(Path.of(file)));
            result.put("width",image.getWidth());result.put("height",image.getHeight());
            result.put("reference",scenario.reference);result.put("changedPixels",difference);result.put("noiseThreshold",threshold);
            result.put("expect",scenario.expect.name());result.put("passed",true);records.add(result);
        } catch(IOException failure) { throw new UncheckedIOException(failure); }
    }
    private static int different(BufferedImage a,BufferedImage b) {
        if(a.getWidth()!=b.getWidth() || a.getHeight()!=b.getHeight())throw new AssertionError("Cosmetic fixture changed resolution");
        int changed=0;
        // Fixed third-person player region. Excludes hotbar/toasts and most sky/terrain.
        for(int y=a.getHeight()/5;y<a.getHeight()*9/10;y++)for(int x=a.getWidth()*3/10;x<a.getWidth()*7/10;x++) {
            int p=a.getRGB(x,y),q=b.getRGB(x,y);
            if(Math.abs((p>>16&255)-(q>>16&255))>20 || Math.abs((p>>8&255)-(q>>8&255))>20 || Math.abs((p&255)-(q&255))>20)changed++;
        }
        return changed;
    }
    private void writeEvidence() {
        long rendered=records.stream().filter(record->record.get("name").toString().startsWith("item-")).count();
        if(rendered!=32)throw new AssertionError("Incomplete actual cosmetic catalog evidence: "+rendered);
        var report=new LinkedHashMap<String,Object>();
        report.put("schema",1);report.put("engine",driver.engine());report.put("sourceJarSha256",sourceJarSha256);
        report.put("java",Runtime.version().feature());report.put("catalogCount",32);report.put("renderedItemCount",rendered);
        report.put("independentSlots",true);report.put("restoredVanilla",true);report.put("passed",true);
        report.put("measurement","Real production-JAR third-person PNGs and player-region pixel differences; CI software rendering, not physical-device or GPU performance evidence");
        report.put("peerCosmetics","Local-player render only; peer synchronization is not implemented or claimed");
        report.put("frames",records);
        try { Files.writeString(Path.of("cosmetics-render-check.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report)+System.lineSeparator()); }
        catch(IOException failure) { throw new UncheckedIOException(failure); }
    }
    private static String sha256(Path file) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))); }
        catch(IOException failure) { throw new UncheckedIOException(failure); }
        catch(NoSuchAlgorithmException failure) { throw new AssertionError(failure); }
    }
}
