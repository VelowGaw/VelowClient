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
    public static final String EVIDENCE="All 10 local capes rendered in third person; cape selection, poses, equipment/visibility guards and Vanilla restoration passed";
    /** Cape captures retain settle ticks and readback allowance, plus two elytra convergence waits. */
    public static final int RENDER_TICK_BUDGET=32*24+2*60;
    /** Allow the newly loaded staging environment to converge before the first PNG baseline. */
    public static final int STAGE_WARMUP_TICKS=200;
    /** Native-only preflight wall-tick allowance; original render comparisons remain unchanged. */
    public static final int STAGE_CONVERGENCE_TICK_BUDGET=1200;
    public enum View { FRONT,BACK }
    public enum Guard { NORMAL,HELMET,CHEST,ELYTRA,INVISIBLE,SPECTATOR,FIRST_PERSON,CROUCH,LOOK }
    public interface Driver {
        /** Await the integrated-server placement or restoration before advancing evidence. */
        default boolean ready() { return true; }
        void scene(View view,Guard guard);
        void volumeScene(CosmeticVolumeCheck.Angle angle);
        void hold();
        void capture(String file,Runnable verify);
        void restore();
        String engine();
        /** Test-only diagnostic state, sampled before/after native control readback and on failure. */
        default Map<String,Object> snapshot() { return Map.of(); }
    }
    // BEGIN independently compiled stage convergence policy (test mod only).
    static final class StageConvergence {
        static final int INTERVAL=100,LIMIT=1200,REQUIRED=3,MAX_CHANGED=96;
        private int ticks,samples,stable;
        private boolean pending;
        boolean tick() {
            if(done())return false;
            // Readback waiting also consumes this finite allowance; never extend it on a moving scene.
            if(++ticks>=LIMIT)throw new AssertionError("Native cosmetic stage did not converge within "+LIMIT+" ticks");
            if(!pending && ticks%INTERVAL==0) { pending=true;return true; }
            return false;
        }
        void sample(int changed) {
            if(!pending || done())throw new AssertionError("Unexpected native convergence readback");
            if((samples==0 && changed!=-1) || (samples>0 && changed<0))throw new AssertionError("Invalid native convergence comparison");
            pending=false;
            if(samples++>0)stable=changed<=MAX_CHANGED?stable+1:0;
        }
        boolean done() { return stable>=REQUIRED; }
        int ticks() { return ticks; }
        int samples() { return samples; }
        int stable() { return stable; }
    }
    // END independently compiled stage convergence policy.
    private enum Expect { BASELINE,VISIBLE,HIDDEN }
    private record Scenario(String name,View view,Guard guard,List<Item> items,String reference,Expect expect) {}
    private final Driver driver;
    private CosmeticVolumeCheck volume;
    private final StageConvergence stageConvergence;
    private final List<Map<String,Object>> stageRecords=new ArrayList<>();
    private BufferedImage stagePrevious;
    private String stagePreviousFile;
    private boolean stageFailureRecorded;
    private final List<Scenario> scenarios=new ArrayList<>();
    private boolean fixtureRestored;
    private final Map<String,BufferedImage> baselines=new HashMap<>();
    private final Map<String,Integer> noise=new HashMap<>();
    private final List<Map<String,Object>> records=new ArrayList<>();
    private final EnumMap<Slot,String> saved=new EnumMap<>(Slot.class);
    private final List<io.github.velowgaw.velow.modules.Modules.Feature> active=ClientTools.OPTIONS.active();
    private final String sourceJarSha256;
    private final boolean clouds=VelowClient.SETTINGS.enabled(Settings.Option.CLOUDS);
    private int phase,settled,stageSettled;
    private boolean stagePrepared;
    private boolean configured,capturing,restoring,done;
    private volatile boolean captured;

    public CosmeticRenderCheck(Driver driver) {
        this.driver=driver;
        stageConvergence="26.3".equals(driver.engine())?new StageConvergence():null;
        if(CosmeticCatalog.all().size()!=10 || Slot.values().length!=1)throw new AssertionError("Expected exactly ten capes and one slot");
        for(Slot slot:Slot.values()) {
            Item item=ClientTools.OPTIONS.cosmetics().selected(slot);
            saved.put(slot,item==null?"":item.id());
        }
        ClientTools.OPTIONS.disableAll();
        ClientTools.OPTIONS.set(io.github.velowgaw.velow.modules.Modules.Feature.DAYLIGHT,true);
        if(!clouds)VelowClient.SETTINGS.step(Settings.Option.CLOUDS,1);
        checkCapeSelection();
        for(View view:View.values()) {
            add("vanilla-"+view+"-a",view,Guard.NORMAL,List.of(),null,Expect.BASELINE);
            add("vanilla-"+view,view,Guard.NORMAL,List.of(),"vanilla-"+view+"-a",Expect.BASELINE);
        }
        for(Item item:CosmeticCatalog.all())
            add("item-"+item.id(),View.BACK,Guard.NORMAL,List.of(item),"vanilla-BACK",Expect.VISIBLE);
        List<Item> cape=List.of(first(Slot.CAPE));
        for(Guard guard:new Guard[]{Guard.CROUCH,Guard.LOOK}) {
            String reference="pose-"+guard+"-baseline";
            add(reference,View.BACK,guard,List.of(),null,Expect.BASELINE);
            add("pose-"+guard,View.BACK,guard,cape,reference,Expect.VISIBLE);
        }
        for(Guard guard:new Guard[]{Guard.HELMET,Guard.CHEST,Guard.ELYTRA,Guard.INVISIBLE,Guard.SPECTATOR,Guard.FIRST_PERSON}) {
            String reference="guard-"+guard+"-baseline";
            add(reference,View.BACK,guard,List.of(),null,Expect.BASELINE);
            boolean armor=guard==Guard.HELMET || guard==Guard.CHEST;
            add("guard-"+guard,View.BACK,guard,cape,reference,armor?Expect.VISIBLE:Expect.HIDDEN);
        }
        for(View view:View.values())add("restored-"+view,view,Guard.NORMAL,List.of(),"vanilla-"+view,Expect.HIDDEN);
        if(scenarios.size()!=32)throw new AssertionError("Cape render capture contract changed");
        sourceJarSha256=sha256(Path.of(System.getProperty("velow.testJar")));
    }
    private static Item first(Slot slot) { return CosmeticCatalog.items(slot).get(0); }
    private void add(String name,View view,Guard guard,List<Item> items,String reference,Expect expect) {
        scenarios.add(new Scenario(name,view,guard,items,reference,expect));
    }
    private static void clear() { for(Slot slot:Slot.values())ClientTools.OPTIONS.cosmetics().clear(slot); }
    private static void checkCapeSelection() {
        var wardrobe=ClientTools.OPTIONS.cosmetics();clear();
        for(Item cape:CosmeticCatalog.all()) {
            if(cape.slot()!=Slot.CAPE || !wardrobe.select(cape) || wardrobe.selected(Slot.CAPE)!=cape)
                throw new AssertionError("Cape selection failed: "+cape.id());
        }
        if(wardrobe.select(Slot.CAPE,"crown") || wardrobe.select(Slot.CAPE,"dragon"))
            throw new AssertionError("Removed accessory entered cape selection");
        clear();
        if(wardrobe.anySelected())throw new AssertionError("Cape removal did not restore Vanilla");
    }
    public boolean done() { return done; }
    public boolean tick() {
        try { return tickFixture(); }
        catch(RuntimeException|Error failure) { fixtureFailure(failure);throw failure; }
    }
    private boolean tickFixture() {
        if(done)return true;
        if(!driver.ready())return false;
        if(stageSettled<STAGE_WARMUP_TICKS) {
            if(!stagePrepared) { driver.scene(View.FRONT,Guard.NORMAL);stagePrepared=true; }
            if(!driver.ready())return false;
            driver.hold();
            if(++stageSettled==STAGE_WARMUP_TICKS)
                System.out.println("Cosmetic stage warmup complete: engine="+driver.engine()+", ticks="+stageSettled+", before all PNG baselines");
            return false;
        }
        if(stageConvergence!=null && !stageConvergence.done())return tickStageConvergence();
        if(restoring) { writeEvidence();done=true;return true; }
        if(captured) {
            captured=false;configured=false;capturing=false;settled=0;phase++;
        }
        if(phase==scenarios.size()) {
            try {
                if(volume==null)volume=new CosmeticVolumeCheck(driver,sourceJarSha256,this::restoreFixture);
                if(!volume.tick())return false;
            } catch(RuntimeException|Error failure) { fixtureFailure(failure);throw failure; }
            restoreFixture();restoring=true;return false;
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
        if(!driver.ready())return false;
        driver.hold();
        // Vanilla elytra angles converge over ticks; compare both frames only after convergence.
        int settleTicks=scenario.guard==Guard.ELYTRA?80:20;
        if(!capturing && ++settled>=settleTicks) {
            capturing=true;
            String file="cosmetic-render-"+scenario.name.toLowerCase(java.util.Locale.ROOT)+".png";
            driver.capture(file,()->{
                try { verify(scenario,file);captured=true; }
                catch(RuntimeException|Error failure) { fixtureFailure(failure);throw failure; }
            });
        }
        return false;
    }
    private boolean tickStageConvergence() {
        driver.hold();
        if(stageConvergence.tick()) {
            String file=String.format(java.util.Locale.ROOT,"cosmetic-stage-%02d.png",stageConvergence.samples()+1);
            Map<String,Object> requested=safeSnapshot();
            driver.capture(file,()->{
                try {
                    BufferedImage image=ImageIO.read(Path.of(file).toFile());
                    if(image==null || image.getWidth()!=1920 || image.getHeight()!=1080)
                        throw new AssertionError("Missing or incorrectly sized native stage control: "+file);
                    int changed=stagePrevious==null?-1:different(image,stagePrevious);
                    stageConvergence.sample(changed);
                    var row=new LinkedHashMap<String,Object>();
                    row.put("file",file);row.put("sha256",sha256(Path.of(file)));
                    row.put("width",image.getWidth());row.put("height",image.getHeight());
                    row.put("reference",stagePreviousFile);row.put("changedPixels",changed<0?null:changed);
                    row.put("ticks",stageConvergence.ticks());row.put("stableComparisons",stageConvergence.stable());
                    row.put("requestedSnapshot",requested);row.put("capturedSnapshot",safeSnapshot());
                    stageRecords.add(row);stagePrevious=image;stagePreviousFile=file;
                    writeStageEvidence(stageConvergence.done()?"CONVERGED":"CONVERGING",null);
                    System.out.println("Native cosmetic stage control: ticks="+stageConvergence.ticks()+", samples="+stageConvergence.samples()+", changed="+changed+", stable="+stageConvergence.stable());
                } catch(IOException failure) { var wrapped=new UncheckedIOException(failure);fixtureFailure(wrapped);throw wrapped; }
                catch(RuntimeException|Error failure) { fixtureFailure(failure);throw failure; }
            });
        }
        return false;
    }
    private Map<String,Object> safeSnapshot() {
        try { return driver.snapshot(); }
        catch(RuntimeException|Error failure) { return Map.of("snapshotError",failure.toString()); }
    }
    private void writeStageEvidence(String state,Throwable failure) {
        if(stageConvergence==null)return;
        var report=new LinkedHashMap<String,Object>();
        report.put("schema",1);report.put("engine",driver.engine());report.put("sourceJarSha256",sourceJarSha256);
        report.put("state",state);report.put("java",Runtime.version().feature());
        report.put("measurement","Bare-player native staging convergence and diagnostic state only; cape rendering, three-angle capture and restoration assertions remain mandatory");
        report.put("intervalTicks",StageConvergence.INTERVAL);report.put("maximumTicks",StageConvergence.LIMIT);
        report.put("requiredComparisons",StageConvergence.REQUIRED);report.put("maximumChangedPixels",StageConvergence.MAX_CHANGED);
        report.put("ticks",stageConvergence.ticks());report.put("stableComparisons",stageConvergence.stable());
        report.put("frames",stageRecords);report.put("snapshot",safeSnapshot());
        report.put("failure",failure==null?null:failure.toString());
        try { Files.writeString(Path.of("cosmetics-stage-check.json"),new GsonBuilder().serializeNulls().setPrettyPrinting().create().toJson(report)+System.lineSeparator()); }
        catch(IOException writeFailure) { throw new UncheckedIOException(writeFailure); }
    }
    private void fixtureFailure(Throwable failure) {
        if(stageConvergence!=null && !stageFailureRecorded) {
            stageFailureRecorded=true;
            try { writeStageEvidence("FAILED",failure); }
            catch(RuntimeException|Error evidenceFailure) { failure.addSuppressed(evidenceFailure); }
        }
        try { restoreFixture(); }
        catch(RuntimeException|Error restoreFailure) { failure.addSuppressed(restoreFailure); }
    }
    private void restoreFixture() {
        if(fixtureRestored)return;
        fixtureRestored=true;clear();
        for(Slot slot:Slot.values())if(!saved.get(slot).isEmpty())ClientTools.OPTIONS.cosmetics().select(slot,saved.get(slot));
        ClientTools.OPTIONS.disableAll();
        for(var feature:active)ClientTools.OPTIONS.set(feature,true);
        driver.restore();
        if(VelowClient.SETTINGS.enabled(Settings.Option.CLOUDS)!=clouds)VelowClient.SETTINGS.step(Settings.Option.CLOUDS,1);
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
        if(rendered!=10 || records.size()!=32)throw new AssertionError("Incomplete actual cape catalog evidence: "+rendered);
        var report=new LinkedHashMap<String,Object>();
        report.put("schema",1);report.put("engine",driver.engine());report.put("sourceJarSha256",sourceJarSha256);
        report.put("java",Runtime.version().feature());report.put("catalogCount",10);report.put("renderedItemCount",rendered);
        report.put("capeSelection",true);report.put("restoredVanilla",true);report.put("passed",true);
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

