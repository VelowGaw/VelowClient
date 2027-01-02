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
    public static final String EVIDENCE=CosmeticFrameCost.requested()?"Isolated cosmetic frame-cost diagnostic only; visual checks not run in this process":"All 32 local cosmetics rendered in third person; independent slots, poses, equipment/visibility guards and Vanilla restoration passed";
    /** Added temporal frames retain 20 settle ticks and four ticks of readback allowance each. */
    public static final int ANIMATION_TICK_BUDGET=76*24;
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
        boolean frameActive();
        void prepareCostFrame();
        int costFrameLimit();
        String costFrameReason();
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
    private record AnimationScenario(String name,View view,Item item,double seconds,boolean reduced,String reference,String expect) {}
    private static final double[] PHASE_SECONDS={0,.55,1.65,2.5};
    private static final String[] ANIMATED_IDS={"halo","antennae","crystal","jetpack","clockwork","banner","feather","dragon","butterfly","mechanical","crystal_wings","phoenix"};
    private static final String ANIMATION_MEASUREMENT="Fixed-time production-JAR PNGs establish visible model motion and stable reduced-motion poses; they do not measure continuous smoothness, FPS, GPU time or physical-device performance";
    private record Scenario(String name,View view,Guard guard,List<Item> items,String reference,Expect expect) {}
    private final Driver driver;
    private CosmeticVolumeCheck volume;
    private final StageConvergence stageConvergence;
    private final List<Map<String,Object>> stageRecords=new ArrayList<>();
    private BufferedImage stagePrevious;
    private String stagePreviousFile;
    private boolean stageFailureRecorded;
    private CosmeticFrameCost frameCost;
    private final List<Scenario> scenarios=new ArrayList<>();
    private final List<AnimationScenario> animationScenarios=new ArrayList<>();
    private final List<Map<String,Object>> animationRecords=new ArrayList<>();
    private final Map<String,BufferedImage> animationReferences=new HashMap<>();
    private final Map<View,Integer> animationNoise=new EnumMap<>(View.class);
    private final Map<View,BufferedImage> animationControls=new EnumMap<>(View.class);
    private final Map<String,Integer> maximumMotion=new HashMap<>();
    private final boolean savedReducedMotion=ClientTools.OPTIONS.cosmetics().reducedMotion();
    private boolean fixtureRestored;
    private final Map<String,BufferedImage> baselines=new HashMap<>();
    private final Map<String,Integer> noise=new HashMap<>();
    private final List<Map<String,Object>> records=new ArrayList<>();
    private final EnumMap<Slot,String> saved=new EnumMap<>(Slot.class);
    private final List<io.github.velowgaw.velow.modules.Modules.Feature> active=ClientTools.OPTIONS.active();
    private final String sourceJarSha256;
    private final double savedAnimationTime;
    private final boolean clouds=VelowClient.SETTINGS.enabled(Settings.Option.CLOUDS);
    private int phase,settled,stageSettled;
    private boolean stagePrepared;
    private boolean configured,capturing,restoring,done;
    private volatile boolean captured;

    public CosmeticRenderCheck(Driver driver) {
        this.driver=driver;
        stageConvergence="26.3".equals(driver.engine())?new StageConvergence():null;
        savedAnimationTime=animationTime(0);
        ClientTools.OPTIONS.cosmetics().reducedMotion(false);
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
        for(View view:View.values()) {
            String base="control-"+view.toString().toLowerCase(java.util.Locale.ROOT);
            animationScenarios.add(new AnimationScenario(base+"-a",view,null,0,false,null,"CONTROL"));
            animationScenarios.add(new AnimationScenario(base+"-b",view,null,2.5,false,base+"-a","CONTROL"));
        }
        for(String id:ANIMATED_IDS) {
            Item item=CosmeticCatalog.find(id);
            if(item==null)throw new AssertionError("Missing animated catalog item: "+id);
            View view=item.slot()==Slot.HEAD?View.FRONT:View.BACK;
            String base="item-"+id;
            for(int i=0;i<PHASE_SECONDS.length;i++)
                animationScenarios.add(new AnimationScenario(base+"-full-"+i,view,item,PHASE_SECONDS[i],false,i==0?null:base+"-full-0","SAMPLE"));
            for(int i=0;i<2;i++)
                animationScenarios.add(new AnimationScenario(base+"-reduced-"+i,view,item,i==0?0:2.5,true,i==0?null:base+"-reduced-0","REDUCED"));
        }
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
        if(restoring) { if(!CosmeticFrameCost.requested())writeEvidence();done=true;return true; }
        if(CosmeticFrameCost.requested()) {
            if(frameCost==null)frameCost=new CosmeticFrameCost(driver,sourceJarSha256,this::restoreFixture);
            if(!frameCost.done()){frameCost.hold();return false;}
            restoreFixture();restoring=true;return false;
        }
        if(captured) {
            captured=false;configured=false;capturing=false;settled=0;phase++;
        }
        if(phase==scenarios.size()+animationScenarios.size()) {
            try {
                if(volume==null) { animationTime(0);volume=new CosmeticVolumeCheck(driver,sourceJarSha256,this::restoreFixture); }
                if(!volume.tick())return false;
            } catch(RuntimeException|Error failure) { fixtureFailure(failure);throw failure; }
            restoreFixture();restoring=true;return false;
        }
        if(phase>=scenarios.size())return tickAnimation(animationScenarios.get(phase-scenarios.size()));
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
        report.put("measurement","Bare-player native staging convergence and diagnostic state only; original render, animation, volume and restoration assertions remain mandatory");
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
        fixtureRestored=true;
        try {
            clear();
            for(Slot slot:Slot.values())if(!saved.get(slot).isEmpty())ClientTools.OPTIONS.cosmetics().select(slot,saved.get(slot));
            ClientTools.OPTIONS.cosmetics().reducedMotion(savedReducedMotion);
            ClientTools.OPTIONS.disableAll();
            for(var feature:active)ClientTools.OPTIONS.set(feature,true);
            driver.restore();
            if(VelowClient.SETTINGS.enabled(Settings.Option.CLOUDS)!=clouds)VelowClient.SETTINGS.step(Settings.Option.CLOUDS,1);
        } finally { animationTime(savedAnimationTime); }
    }
    private boolean tickAnimation(AnimationScenario scenario) {
        if(!configured) {
            clear();
            if(scenario.item!=null)ClientTools.OPTIONS.cosmetics().select(scenario.item);
            ClientTools.OPTIONS.cosmetics().reducedMotion(scenario.reduced);
            animationTime(scenario.seconds);
            driver.scene(scenario.view,Guard.NORMAL);
            configured=true;
        }
        if(!driver.ready())return false;
        driver.hold();
        if(!capturing && ++settled>=20) {
            capturing=true;
            String file="cosmetic-animation-"+scenario.name+".png";
            driver.capture(file,()->{
                try { verifyAnimation(scenario,file);captured=true; }
                catch(RuntimeException|Error failure) { fixtureFailure(failure);throw failure; }
            });
        }
        return false;
    }
    private void verifyAnimation(AnimationScenario scenario,String file) {
        try {
            BufferedImage image=ImageIO.read(Path.of(file).toFile());
            if(image==null || image.getWidth()!=1920 || image.getHeight()!=1080)
                throw new AssertionError("Missing original animation frame: "+file);
            int difference=0,threshold=0;
            int visible=scenario.item==null?0:different(image,animationControls.get(scenario.view));
            int visibilityThreshold=Math.max(12,animationNoise.getOrDefault(scenario.view,0)*3);
            if(scenario.item!=null && visible<=visibilityThreshold)throw new AssertionError("Animated or reduced model disappeared: "+scenario.name);
            if(scenario.reference!=null) {
                BufferedImage reference=animationReferences.get(scenario.reference);
                if(reference==null)throw new AssertionError("Missing animation reference: "+scenario.reference);
                difference=different(image,reference);
                threshold=Math.max(12,animationNoise.getOrDefault(scenario.view,0)*3);
            }
            if(scenario.expect.equals("CONTROL")) {
                if(difference>96)throw new AssertionError("Animation control is moving: "+scenario.name+", changed="+difference);
                if(scenario.reference==null) { animationReferences.put(scenario.name,image);animationControls.put(scenario.view,image); }
                else { animationNoise.put(scenario.view,difference);animationReferences.remove(scenario.reference); }
            } else {
                if(scenario.reference==null)animationReferences.put(scenario.name,image);
                if(scenario.expect.equals("REDUCED") && difference>Math.max(64,threshold))
                    throw new AssertionError("Reduced-motion pose moved: "+scenario.name+", changed="+difference);
                if(!scenario.reduced)maximumMotion.merge(scenario.item.id(),difference,Math::max);
                if(scenario.name.endsWith("-full-3")) {
                    if(maximumMotion.getOrDefault(scenario.item.id(),0)<=threshold)
                        throw new AssertionError("No visible temporal model motion: "+scenario.item.id());
                    animationReferences.remove("item-"+scenario.item.id()+"-full-0");
                }
                if(scenario.name.endsWith("-reduced-1"))animationReferences.remove(scenario.reference);
            }
            var result=new LinkedHashMap<String,Object>();
            result.put("name",scenario.name);result.put("view",scenario.view.name());
            result.put("itemId",scenario.item==null?null:scenario.item.id());
            result.put("visiblePixels",visible);result.put("seconds",scenario.seconds);result.put("reducedMotion",scenario.reduced);result.put("expect",scenario.expect);
            result.put("reference",scenario.reference);result.put("file",file);result.put("sha256",sha256(Path.of(file)));
            result.put("width",image.getWidth());result.put("height",image.getHeight());
            result.put("changedPixels",difference);result.put("noiseThreshold",threshold);result.put("passed",true);
            animationRecords.add(result);
        } catch(IOException failure) { throw new UncheckedIOException(failure); }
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
        writeAnimationCost();
        long rendered=records.stream().filter(record->record.get("name").toString().startsWith("item-")).count();
        if(rendered!=32)throw new AssertionError("Incomplete actual cosmetic catalog evidence: "+rendered);
        var report=new LinkedHashMap<String,Object>();
        report.put("schema",1);report.put("engine",driver.engine());report.put("sourceJarSha256",sourceJarSha256);
        report.put("java",Runtime.version().feature());report.put("catalogCount",32);report.put("renderedItemCount",rendered);
        report.put("independentSlots",true);report.put("restoredVanilla",true);report.put("passed",true);
        report.put("measurement","Real production-JAR third-person PNGs and player-region pixel differences; CI software rendering, not physical-device or GPU performance evidence");
        report.put("peerCosmetics","Local-player render only; peer synchronization is not implemented or claimed");
        report.put("frames",records);
        if(animationRecords.size()!=76)throw new AssertionError("Incomplete temporal animation evidence");
        var animations=new LinkedHashMap<String,Object>();
        animations.put("schema",1);animations.put("sourceJarSha256",sourceJarSha256);
        animations.put("phaseSeconds",PHASE_SECONDS);animations.put("reducedPhaseSeconds",new double[]{0,2.5});
        animations.put("itemIds",ANIMATED_IDS);animations.put("measurement",ANIMATION_MEASUREMENT);
        animations.put("frames",animationRecords);animations.put("passed",true);report.put("animations",animations);
        try { Files.writeString(Path.of("cosmetics-render-check.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report)+System.lineSeparator()); }
        catch(IOException failure) { throw new UncheckedIOException(failure); }
    }

    private static final int COST_ROUNDS=4,COST_SAMPLES=8,COST_WARMUP=4,COST_FRAMES=128;
    private static final String COST_SCOPE="Cached cosmetic pose-policy batches on the render thread; excludes geometry transforms, draw submission, GPU time, FPS and physical-device performance";
    private static volatile double policySink;
    private static final io.github.velowgaw.velow.modules.CosmeticAnimation.Profile[] COST_PROFILES=
            io.github.velowgaw.velow.modules.CosmeticAnimation.Profile.values();
    private static final String[] COST_MODES={"baseline","disabled","full","reduced"};
    private static final float[] COST_MOVEMENT={0,.65f,1};
    private static final String[] COST_EXCLUDES={"geometry transforms","draw submission","GPU time","FPS","physical-device performance"};

    /** Isolated policy microbenchmark: raw unfavorable results are retained, never treated as frame times. */
    private void writeAnimationCost() {
        if(!com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread())
            throw new AssertionError("Cosmetic policy benchmark must run on the render thread");
        var bean=java.lang.management.ManagementFactory.getThreadMXBean();
        boolean cpu=bean.isCurrentThreadCpuTimeSupported();
        if(cpu&&!bean.isThreadCpuTimeEnabled()) {
            try { bean.setThreadCpuTimeEnabled(true); }
            catch(UnsupportedOperationException|SecurityException unsupported) { cpu=false; }
        }
        cpu=cpu&&bean.isThreadCpuTimeEnabled();
        com.sun.management.ThreadMXBean allocations=bean instanceof com.sun.management.ThreadMXBean b
                &&b.isThreadAllocatedMemorySupported()?b:null;
        if(allocations!=null&&!allocations.isThreadAllocatedMemoryEnabled()) {
            try { allocations.setThreadAllocatedMemoryEnabled(true); }
            catch(UnsupportedOperationException|SecurityException unsupported) { allocations=null; }
        }
        if(allocations!=null&&!allocations.isThreadAllocatedMemoryEnabled())allocations=null;
        long thread=Thread.currentThread().getId();
        if(cpu&&bean.getCurrentThreadCpuTime()<0)cpu=false;
        if(allocations!=null&&allocations.getThreadAllocatedBytes(thread)<0)allocations=null;
        var poses=new io.github.velowgaw.velow.modules.CosmeticAnimation.Pose[COST_PROFILES.length];
        for(int i=0;i<poses.length;i++) {
            poses[i]=new io.github.velowgaw.velow.modules.CosmeticAnimation.Pose();poses[i].reset();
        }
        var samples=new ArrayList<Map<String,Object>>();
        for(int round=0;round<COST_ROUNDS;round++)for(int comparison=0;comparison<3;comparison++) {
            int compared=1+(comparison+round)%3;
            for(int phase=0;phase<4;phase++) {
                boolean middle=phase==1||phase==2;
                int mode=(middle==(round%2==0))?compared:0;
                for(int warmup=0;warmup<COST_WARMUP;warmup++)policySink=costBatch(mode,poses);
                for(int sample=0;sample<COST_SAMPLES;sample++) {
                    long beforeBytes=allocations==null?0:allocations.getThreadAllocatedBytes(thread);
                    long beforeCpu=cpu?bean.getCurrentThreadCpuTime():0;
                    long start=System.nanoTime();
                    double checksum=costBatch(mode,poses);
                    long elapsed=System.nanoTime()-start;
                    long usedCpu=cpu?bean.getCurrentThreadCpuTime()-beforeCpu:0;
                    long usedBytes=allocations==null?0:allocations.getThreadAllocatedBytes(thread)-beforeBytes;
                    policySink=checksum;
                    if(!Double.isFinite(checksum)||elapsed<=0||usedCpu<0||usedBytes<0)
                        throw new AssertionError("Invalid cosmetic policy benchmark counter");
                    var row=new LinkedHashMap<String,Object>();
                    row.put("round",round);row.put("comparison",COST_MODES[compared]);
                    row.put("phase",phase);row.put("mode",COST_MODES[mode]);row.put("sample",sample);
                    row.put("elapsed_ns",elapsed);row.put("cpu_ns",cpu?Long.valueOf(usedCpu):null);
                    row.put("allocated_bytes",allocations==null?null:Long.valueOf(usedBytes));
                    row.put("checksum",checksum);samples.add(row);
                }
            }
        }
        var report=new LinkedHashMap<String,Object>();
        report.put("schema",1);report.put("engine",driver.engine());report.put("sourceJarSha256",sourceJarSha256);
        report.put("java",Runtime.version().feature());report.put("javaRuntimeVersion",System.getProperty("java.runtime.version"));
        report.put("vmName",System.getProperty("java.vm.name"));report.put("scope",COST_SCOPE);report.put("excludes",COST_EXCLUDES);
        report.put("thread",Map.of("id",thread,"name",Thread.currentThread().getName(),"renderThread",true));
        report.put("rounds",COST_ROUNDS);report.put("samplesPerPhase",COST_SAMPLES);report.put("warmupPerPhase",COST_WARMUP);
        report.put("logicalFramesPerSample",COST_FRAMES);report.put("policyVisitsPerSample",COST_FRAMES*COST_PROFILES.length*3);
        report.put("profiles",java.util.Arrays.stream(COST_PROFILES).map(Enum::name).toList());
        report.put("locomotionCases",List.of(Map.of("movement",0,"flying",false),Map.of("movement",.65,"flying",false),Map.of("movement",1,"flying",true)));
        report.put("capabilities",Map.of("threadCpuTime",cpu,"threadAllocatedBytes",allocations!=null));
        report.put("samples",samples);
        try { Files.writeString(Path.of("cosmetics-animation-cost.json"),new GsonBuilder().serializeNulls().setPrettyPrinting().create().toJson(report)+System.lineSeparator()); }
        catch(IOException failure) { throw new UncheckedIOException(failure); }
    }
    /** Cached poses and all allocation bookkeeping are outside this timed loop. */
    private static double costBatch(int mode,io.github.velowgaw.velow.modules.CosmeticAnimation.Pose[] poses) {
        double checksum=0;
        for(int frame=0;frame<COST_FRAMES;frame++) {
            double seconds=frame/60.0;
            for(int profile=0;profile<COST_PROFILES.length;profile++)for(int motion=0;motion<3;motion++) {
                checksum+=seconds+profile*.007+COST_MOVEMENT[motion];
                if(mode==2||mode==3) {
                    var pose=poses[profile];
                    io.github.velowgaw.velow.modules.CosmeticAnimation.sample(COST_PROFILES[profile],seconds,
                            COST_MOVEMENT[motion],motion==2,mode==3,pose);
                    checksum+=pose.rootY+pose.rootPitch+pose.rootYaw+pose.rootRoll
                            +pose.wingPitch+pose.wingYaw+pose.wingRoll+pose.tipPitch+pose.tipYaw+pose.tipRoll
                            +pose.movingPitch+pose.movingYaw+pose.movingRoll+pose.movingScaleY+pose.movingTipPitch+pose.movingTipRoll;
                }
            }
        }
        return checksum;
    }

    /** Reflective fixture control stays in the isolated test mod, outside the public JAR. */
    static double animationTime(double seconds) {
        try {
            var field=Class.forName("io.github.velowgaw.velow.modules.CosmeticAnimation").getDeclaredField("captureTime");
            field.setAccessible(true);
            double previous=field.getDouble(null);field.setDouble(null,seconds);return previous;
        } catch(ReflectiveOperationException failure) { throw new AssertionError("Missing cosmetic animation fixture clock",failure); }
    }
    private static String sha256(Path file) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))); }
        catch(IOException failure) { throw new UncheckedIOException(failure); }
        catch(NoSuchAlgorithmException failure) { throw new AssertionError(failure); }
    }
}

