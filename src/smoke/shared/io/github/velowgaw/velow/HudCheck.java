package io.github.velowgaw.velow;

import io.github.velowgaw.velow.modules.CoordinateSettings;
import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import io.github.velowgaw.velow.modules.Modules;
import io.github.velowgaw.velow.modules.Modules.Feature;
import io.github.velowgaw.velow.modules.Modules.Cape;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.function.Supplier;
import java.util.function.IntUnaryOperator;
import java.util.function.Consumer;
import javax.imageio.ImageIO;

/** Drives production controls, checks the saved file, then inspects the real game framebuffer. */
public final class HudCheck {
    public static final String EVIDENCE="HUD settings, independent resize, Overworld conversion and graphical keys passed";
    public static final String MENU="Module, HUD, Preset, adaptive 240 FPS Boost, PvP exclusions and local cape restoration passed";
    public static final String WARDROBE="All 10 local capes previewed without saving at GUI scales 1/3 in 720p/1080p; cape equip/remove and failed-save rollback passed";
    private int ui,world,navigation,recordTick,gallery,moduleGallery,fpsCaptureWait;
    private int wardrobeTick,wardrobePass,wardrobeItem,wardrobePhase,wardrobeWait,wardrobeFrames,wardrobeScale;
    private String wardrobeCapture,wardrobePendingCapture;
    private Map<Path,byte[]> wardrobeFiles;
    private Properties wardrobeUnrelated;
    private final EnumMap<Slot,String> wardrobeEquipped=new EnumMap<>(Slot.class);
    private final Set<String> wardrobeVisited=new HashSet<>();
    private boolean coordinates,keys,fps;
    private static Modules saved(){
        try{return Modules.load(Path.of("config/velowclient-modules.properties"));}
        catch(IOException e){throw new UncheckedIOException(e);}
    }
    public boolean home(int ticks,Consumer<String> click,Consumer<String> capture,Supplier<Object> screen,
                        IntUnaryOperator guiScale,Runnable narrow,Runnable fullHD){
        switch(ticks){
            case 6 -> capture.accept("home.png");
            case 7 -> click.accept("Capes");
            case 8 -> {
                click.accept("Aurora");
                if(ClientTools.OPTIONS.cape()!=Cape.VANILLA)throw new AssertionError("Preview equipped a cape");
            }
            case 9 -> {
                click.accept("Equip");
                if(saved().cape()!=Cape.AURORA)throw new AssertionError("Cape preference missing");
            }
            case 14 -> capture.accept("cosmetics.png");
            case 15 -> {
                click.accept("Restore Minecraft cape");
                if(saved().cape()!=Cape.VANILLA)throw new AssertionError("Cape not restored");
                click.accept("Close");
            }
            case 16 -> click.accept("Mods");
            case 21 -> capture.accept("mods.png");
            case 22 -> click.accept("Close");
        }
        return ticks>=24 && wardrobe(click,capture,screen,guiScale,narrow,fullHD);
    }
    /** The host supplies real input, GUI-scale changes and framebuffer captures for each engine. */
    private boolean wardrobe(Consumer<String> click,Consumer<String> capture,Supplier<Object> screen,
                              IntUnaryOperator guiScale,Runnable narrow,Runnable fullHD){
        if(++wardrobeTick>600)throw new AssertionError("Wardrobe UI timed out at phase "+wardrobePhase+" pass "+wardrobePass);
        if(wardrobeWait>0){wardrobeWait--;return false;}
        if(wardrobePendingCapture!=null){
            var path=Path.of(wardrobePendingCapture);if(!Files.isRegularFile(path))return false;
            try{
                var image=ImageIO.read(path.toFile());if(image==null)throw new AssertionError("Unreadable wardrobe PNG "+path);
                boolean small=wardrobePendingCapture.contains("-720-");
                if(image.getWidth()!=(small?1280:1920) || image.getHeight()!=(small?720:1080))
                    throw new AssertionError("Wardrobe PNG size "+path+" "+image.getWidth()+"x"+image.getHeight());
            }catch(IOException e){throw new UncheckedIOException(e);}
            wardrobePendingCapture=null;return false;
        }
        if(wardrobeCapture!=null){
            if((int)field(screen.get(),"paintedFrames")<=wardrobeFrames)return false;
            checkPreview(screen.get());
            try{Files.deleteIfExists(Path.of(wardrobeCapture));}catch(IOException e){throw new UncheckedIOException(e);}
            capture.accept(wardrobeCapture);wardrobePendingCapture=wardrobeCapture;wardrobeCapture=null;return false;
        }
        if(wardrobePhase==0){
            if(CosmeticCatalog.all().size()!=10)throw new AssertionError("Wardrobe catalog size");
            wardrobeFiles=preferenceFiles();wardrobeUnrelated=unrelatedModules();
            checkEquipped();click.accept("Capes");wardrobeScale=guiScale.applyAsInt(1);
            fullHD.run();wardrobeFrames=(int)field(screen.get(),"paintedFrames");wardrobeWait=7;wardrobePhase=1;
            return false;
        }
        if(wardrobePhase==1){
            if((int)field(screen.get(),"paintedFrames")<=wardrobeFrames)return false;
            var item=CosmeticCatalog.all().get(wardrobeItem++);
            choose(item,click,screen);wardrobeVisited.add(item.id());
            if(!item.id().equals(((Item)field(screen.get(),"preview")).id()))throw new AssertionError("Wrong preview "+item.id());
            checkEquipped();checkFiles(wardrobeFiles,false);
            if(wardrobeItem==CosmeticCatalog.all().size() || CosmeticCatalog.all().get(wardrobeItem).slot()!=item.slot()){
                String category="capes";
                String size=wardrobePass==0 || wardrobePass==3?"1080":"720";
                wardrobeCapture="cosmetics-"+category+"-"+size+"-gui"+(wardrobePass<2?1:3)+".png";
                wardrobeFrames=(int)field(screen.get(),"paintedFrames");wardrobeWait=4;
            }
            if(wardrobeItem<CosmeticCatalog.all().size())return false;
            if(wardrobeVisited.size()!=CosmeticCatalog.all().size())throw new AssertionError("Unvisited wardrobe entries");
            wardrobeItem=0;wardrobeVisited.clear();wardrobePhase=2;return false;
        }
        if(wardrobePhase==2){
            if(++wardrobePass<4){
                if(wardrobePass==1)narrow.run();
                if(wardrobePass==2)guiScale.applyAsInt(3);
                if(wardrobePass==3)fullHD.run();
                wardrobeFrames=(int)field(screen.get(),"paintedFrames");wardrobeWait=7;wardrobePhase=1;
            }else{wardrobePass=0;wardrobePhase=3;}
            return false;
        }
        if(wardrobePhase==3){
            if(wardrobePass==0){checkPreviewControls(screen.get(),click);checkEquipped();checkFiles(wardrobeFiles,false);}
            var slot=Slot.values()[wardrobePass++];var items=CosmeticCatalog.items(slot);var item=items.get(items.size()-1);
            choose(item,click,screen);click.accept("Equip");wardrobeEquipped.put(slot,item.id());checkEquipped();checkUnrelated();
            if(wardrobePass==Slot.values().length){
                wardrobeCapture="cosmetics-equipped-1080-gui3.png";wardrobeFrames=(int)field(screen.get(),"paintedFrames");
                wardrobeWait=4;wardrobePass=0;wardrobePhase=4;
            }
            return false;
        }
        if(wardrobePhase==4){
            checkEquipped();checkUnrelated();
            choose(CosmeticCatalog.items(Slot.CAPE).get(0),click,screen);
            failSave(()->click.accept("Equip"));checkEquipped();checkUnrelated();
            if((boolean)field(screen.get(),"saved"))throw new AssertionError("Equip save failure was not shown");
            failSave(()->click.accept("Restore Minecraft cape"));checkEquipped();checkUnrelated();
            if((boolean)field(screen.get(),"saved"))throw new AssertionError("Remove save failure was not shown");
            wardrobeCapture="cosmetics-save-failed.png";wardrobeFrames=(int)field(screen.get(),"paintedFrames");
            wardrobeWait=4;wardrobePhase=5;return false;
        }
        if(wardrobePhase==5){
            var slot=Slot.values()[wardrobePass++];
            click.accept("Restore Minecraft cape");
            wardrobeEquipped.remove(slot);checkEquipped();checkUnrelated();
            if(wardrobePass==Slot.values().length){
                int previous=(int)call(screen.get(),"previewActorId");
                click.accept("Close");
                if(io.github.velowgaw.velow.modules.CosmeticPreviewState.matches(previous))
                    throw new AssertionError("Closed wardrobe retained its preview actor");
                click.accept("Capes");checkEquipped();
                if(previous==(int)call(screen.get(),"previewActorId"))throw new AssertionError("Reopened wardrobe reused detached actor");
                wardrobeFrames=(int)field(screen.get(),"paintedFrames");wardrobeWait=4;wardrobePhase=6;
            }
            return false;
        }
        if(wardrobePhase==6){
            if((int)field(screen.get(),"paintedFrames")<=wardrobeFrames)return false;
            guiScale.applyAsInt(wardrobeScale);fullHD.run();
            wardrobeFrames=(int)field(screen.get(),"paintedFrames");wardrobeWait=7;wardrobePhase=7;return false;
        }
        if(wardrobePhase==7){
            if((int)field(screen.get(),"paintedFrames")<=wardrobeFrames)return false;
            int previous=(int)call(screen.get(),"previewActorId");
            click.accept("Close");
            if(io.github.velowgaw.velow.modules.CosmeticPreviewState.matches(previous))
                throw new AssertionError("Preview state survived wardrobe removal");
            wardrobePhase=8;return false;
        }
        return true;
    }
    /** Check actual menu renderer submission after a framebuffer has been painted. */
    private static void checkPreview(Object screen){
        if((int)call(screen,"previewFrames")<=0 || (boolean)call(screen,"previewUsingWorld"))
            throw new AssertionError("Wardrobe did not submit a detached 3D preview");
        int actor=(int)call(screen,"previewActorId");
        if(actor>=0 || !io.github.velowgaw.velow.modules.CosmeticPreviewState.matches(actor))
            throw new AssertionError("Wardrobe preview actor was not registered");
        @SuppressWarnings("unchecked") var choices=(Map<Slot,String>)field(screen,"previewIds");
        for(var slot:Slot.values()){
            String wanted=choices.get(slot);
            var submitted=io.github.velowgaw.velow.modules.CosmeticPreviewState.selected(slot);
            if(!java.util.Objects.equals(wanted,submitted==null?null:submitted.id()))
                throw new AssertionError("3D preview submitted another selection for "+slot);
        }
        if((boolean)call(screen,"previewReducedMotion")!=ClientTools.OPTIONS.cosmetics().reducedMotion())
            throw new AssertionError("3D preview ignored reduced motion");
    }
    /** Drive the same menu-local hit handler used by real mouse/touch event adapters. */
    private static void checkPreviewControls(Object screen,Consumer<String> click){
        checkPreview(screen);click.accept("Front");
        if((float)call(screen,"previewYaw")!=0)throw new AssertionError("Front preview control");
        click.accept("Back");
        if((float)call(screen,"previewYaw")!=180)throw new AssertionError("Back preview control");
        double x=(int)field(screen,"previewLeft")+(int)field(screen,"previewWidth")/2.0;
        double y=(int)field(screen,"contentTop")+(int)field(screen,"previewHeight")/2.0;
        var types=new Class<?>[]{double.class,double.class,int.class};
        if((boolean)invoke(screen,"beginRotation",types,x,y,1)
                || (boolean)invoke(screen,"beginRotation",types,-1.0,-1.0,0)
                || (boolean)invoke(screen,"drag",types,x,y,0))
            throw new AssertionError("Preview rotation accepted an invalid pointer start");
        if(!(boolean)invoke(screen,"beginRotation",types,x,y,0))throw new AssertionError("Preview pointer start");
        var view=field(screen,"view");double sx=(double)call(view,"scaleX"),sy=(double)call(view,"scaleY");
        if(!(boolean)invoke(screen,"drag",types,(x+24)*sx,y*sy,0)
                || Math.abs((float)call(screen,"previewYaw")-208.8f)>.001f)
            throw new AssertionError("Preview drag did not respect menu scaling");
        if(!(boolean)invoke(screen,"release",types,(x+24)*sx,y*sy,0)
                || (boolean)invoke(screen,"drag",types,(x+48)*sx,y*sy,0))
            throw new AssertionError("Preview drag continued after release");
        click.accept("Back");
    }
    private static Object call(Object target,String name){return invoke(target,name,new Class<?>[0]);}
    private static Object invoke(Object target,String name,Class<?>[] types,Object... arguments){
        try{var method=target.getClass().getDeclaredMethod(name,types);method.setAccessible(true);return method.invoke(target,arguments);}
        catch(ReflectiveOperationException e){throw new AssertionError("Missing wardrobe control "+name,e);}
    }
    private static void choose(Item item,Consumer<String> click,Supplier<Object> screen){
        int rows=(int)field(screen.get(),"rows"),target=CosmeticCatalog.items(item.slot()).indexOf(item)/rows;
        int page=((int[])field(screen.get(),"wardrobePages"))[item.slot().ordinal()];
        while(page<target){click.accept(">");page++;}
        while(page>target){click.accept("<");page--;}
        click.accept(item.english());
    }
    private static Object field(Object target,String name){
        try{var field=target.getClass().getDeclaredField(name);field.setAccessible(true);return field.get(target);}
        catch(ReflectiveOperationException e){throw new AssertionError("Missing wardrobe state "+name,e);}
    }
    private void checkEquipped(){
        var stored=saved();
        for(var slot:Slot.values()){
            String expected=wardrobeEquipped.get(slot);var current=ClientTools.OPTIONS.cosmetics().selected(slot);var disk=stored.cosmetics().selected(slot);
            if(!java.util.Objects.equals(expected,current==null?null:current.id()) || !java.util.Objects.equals(expected,disk==null?null:disk.id()))
                throw new AssertionError("Independent wardrobe slot "+slot+" expected "+expected);
        }
    }
    private void checkUnrelated(){
        if(!wardrobeUnrelated.equals(unrelatedModules()))throw new AssertionError("Wardrobe changed unrelated module preferences");
        checkFiles(wardrobeFiles,true);
    }
    private static Properties unrelatedModules(){
        var values=new Properties();
        try(var input=Files.newInputStream(Path.of("config/velowclient-modules.properties"))){values.load(input);}
        catch(IOException e){throw new UncheckedIOException(e);}
        for(var key:new String[]{"LOCAL_CAPE","LOCAL_HEAD","LOCAL_BACK","LOCAL_WINGS","COSMETIC_REDUCED_MOTION"})values.remove(key);
        return values;
    }
    private static Map<Path,byte[]> preferenceFiles(){
        var result=new HashMap<Path,byte[]>();
        try(var paths=Files.list(Path.of("config"))){
            for(var path:paths.filter(Files::isRegularFile).filter(p->p.getFileName().toString().startsWith("velowclient")).toList())
                result.put(path,Files.readAllBytes(path));
        }catch(IOException e){throw new UncheckedIOException(e);}
        return result;
    }
    private static void checkFiles(Map<Path,byte[]> expected,boolean ignoreModules){
        var actual=preferenceFiles();var before=new HashMap<>(expected);
        if(ignoreModules){var modules=Path.of("config/velowclient-modules.properties");actual.remove(modules);before.remove(modules);}
        if(!actual.keySet().equals(before.keySet()))throw new AssertionError("Wardrobe created or removed another preferences file");
        for(var path:before.keySet())if(!Arrays.equals(before.get(path),actual.get(path)))
            throw new AssertionError("Preview or wardrobe changed preferences "+path);
    }
    /** A nonempty destination directory forces the same save API to fail, including when CI runs as root. */
    private static void failSave(Runnable action){
        var path=Path.of("config/velowclient-modules.properties");var backup=path.resolveSibling("velowclient-modules.wardrobe-backup");
        var blocker=path.resolve("keep");
        try{
            Files.move(path,backup);
            try{Files.createDirectory(path);Files.writeString(blocker,"wardrobe save failure fixture");action.run();}
            finally{Files.deleteIfExists(blocker);Files.deleteIfExists(path);Files.move(backup,path);}
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
    public boolean sidebar(Consumer<String> click,Consumer<String> press,Consumer<String> capture,java.util.function.ToIntFunction<String> y,Runnable small,Runnable fullHD){
        switch(++navigation){
            case 1 -> {
                if(!(y.applyAsInt("Frame rate")<y.applyAsInt("Module") && y.applyAsInt("Module")<y.applyAsInt("HUD")
                        && y.applyAsInt("HUD")<y.applyAsInt("Preset") && y.applyAsInt("Preset")<y.applyAsInt("Style")))
                    throw new AssertionError("Sidebar order");
                click.accept("HUD");press.accept("Done");click.accept("Preset");
            }
            case 7 -> {
                click.accept("FPS Boost");
                try{
                    var s=Settings.load(Path.of("config/velowclient.properties"));
                    if(!s.matches(Settings.Profile.BOOST) || s.get(Settings.Option.TARGET)!=240 || s.get(Settings.Option.GAME)!=0
                            || VelowClient.BUDGET.cap(260,true,false)!=260 || VelowClient.BUDGET.cap(60,true,false)!=60)
                        throw new AssertionError("Adaptive Boost or gameplay cap");
                    for(var o:new Settings.Option[]{Settings.Option.CARTS,Settings.Option.GEAR,Settings.Option.CHUNKS,Settings.Option.PROJECTILES,Settings.Option.BURSTS})
                        if(s.enabled(o))throw new AssertionError("PvP cue changed: "+o);
                }catch(IOException e){throw new UncheckedIOException(e);}
            }
            case 12 -> capture.accept("fps-boost.png");
            case 13 -> click.accept("Frame rate");
            case 20 -> capture.accept("adaptive-fps.png");
            case 21 -> click.accept("Optimizer");
            case 28 -> capture.accept("boost-optimizer.png");
            case 29 -> small.run();
            case 36 -> capture.accept("boost-optimizer-720.png");
            case 37 -> fullHD.run();
            case 44 -> {click.accept("Reset Defaults");click.accept("Module");}
        }
        return navigation>=44;
    }
    /** Keep the same menu and settings; wait seven ticks after each real window resize. */
    public boolean modulesGallery(Consumer<String> capture,Runnable small,Runnable fullHD){
        switch(++moduleGallery){
            case 1 -> capture.accept("modules.png");
            case 2 -> small.run();
            case 9 -> capture.accept("modules-720.png");
            case 10 -> fullHD.run();
        }
        return moduleGallery>=17;
    }
    public static void cape(java.util.function.Supplier<Object> texture){
        Object original=texture.get();
        for(var cape:Cape.values())if(cape!=Cape.VANILLA){
            ClientTools.OPTIONS.cape(cape);
            if(!("velowclient:"+cape.path).equals(String.valueOf(texture.get())))throw new AssertionError("Missing local cape "+cape);
        }
        ClientTools.OPTIONS.cape(Cape.VANILLA);
        if(!java.util.Objects.equals(original,texture.get()))throw new AssertionError("Original cape lost");
    }
    public void settings(Feature feature,Consumer<String> click,Consumer<String> type,Consumer<String> capture){
        if(feature==Feature.FPS){fpsSettings(click,type,capture);return;}
        boolean xyz=feature==Feature.COORDINATES;
        if(!xyz && feature!=Feature.KEYSTROKES)throw new AssertionError("Wrong HUD settings page");
        if(++ui==1){
            if(xyz){
                click.accept("Format · Compact");click.accept("Dimension");click.accept("Portal XZ");
                click.accept("Axis colors");click.accept("Decrease background opacity");
                var c=saved().coordinates();
                if(c.mode()!=CoordinateSettings.Mode.DETAILED || !c.dimension() || !c.portal() || !c.axes() || c.opacity()!=205)
                    throw new AssertionError("Coordinate settings did not persist");
                coordinates=true;
            }else{
                click.accept("Larger keys");click.accept("More key spacing");click.accept("Spacebar");
                click.accept("Reset this module");
                var defaults=saved().keys();
                if(defaults.size()!=22 || defaults.gap()!=2 || !defaults.space())throw new AssertionError("Key reset");
                click.accept("Larger keys");click.accept("Released");type.accept("304463");click.accept("Apply color · Released");
                var m=saved();var k=m.keys();
                if(k.size()!=24 || k.normal()!=0x304463 || !k.mouse() || !k.space() || m.enabled(feature) || !m.coordinates().portal())
                    throw new AssertionError("Key appearance, consent or coordinate preference changed");
                keys=true;
            }
        }
        if(ui==5)capture.accept(xyz?"coordinates-settings.png":"keys-settings.png");
        if(ui==6){
            ui=0;click.accept("Close");
            if(!xyz){
                click.accept("Keystrokes");
                ClientTools.OPTIONS.position(feature,new Modules.Position(0,750));
            }
        }
    }
    private void fpsSettings(Consumer<String> click,Consumer<String> type,Consumer<String> capture){
        if(++ui==1){
            try{Files.deleteIfExists(Path.of("fps-settings.png"));}catch(IOException e){throw new UncheckedIOException(e);}
            fpsCaptureWait=0;
            var before=saved();boolean enabled=before.enabled(Feature.FPS);
            var position=before.position(Feature.FPS);int scale=before.panelScale(Feature.FPS);
            var initial=before.readout(Feature.FPS);
            if(initial.average() || initial.minimum() || initial.dynamic() || !initial.theme()
                    || !initial.background() || initial.opacity()!=210 || initial.rgb()!=0xffffff)
                throw new AssertionError("Unexpected FPS appearance defaults");
            click.accept("Average (30 samples)");click.accept("Minimum (30 samples)");
            click.accept("Background");click.accept("Background");click.accept("Decrease FPS background opacity");
            click.accept("Color mode · Theme");click.accept("Text color");type.accept("18D25A");click.accept("Apply color · Text color");
            var custom=saved().readout(Feature.FPS);
            if(!custom.average() || !custom.minimum() || !custom.background() || custom.opacity()!=205
                    || custom.theme() || custom.dynamic() || custom.rgb()!=0x18d25a)
                throw new AssertionError("FPS appearance did not persist");
            click.accept("Color mode · Custom");
            if(!saved().readout(Feature.FPS).dynamic())throw new AssertionError("FPS dynamic color was not saved");
            click.accept("Color mode · Dynamic");
            var theme=saved().readout(Feature.FPS);
            if(!theme.theme() || theme.dynamic())throw new AssertionError("FPS theme color was not restored");
            click.accept("Reset this module");
            var reset=saved().readout(Feature.FPS);
            if(reset.average() || reset.minimum() || reset.dynamic() || !reset.theme() || !reset.background()
                    || reset.opacity()!=210 || reset.rgb()!=0xffffff)
                throw new AssertionError("FPS reset did not restore appearance defaults");
            click.accept("Average (30 samples)");click.accept("Minimum (30 samples)");
            click.accept("Decrease FPS background opacity");click.accept("Color mode · Theme");
            click.accept("Text color");type.accept("18D25A");click.accept("Apply color · Text color");
            var after=saved();
            if(after.enabled(Feature.FPS)!=enabled || !after.position(Feature.FPS).equals(position)
                    || after.panelScale(Feature.FPS)!=scale || after.enabled(Feature.AUTO_GG)
                    || after.coordinates().portal() || after.keys().size()!=22)
                throw new AssertionError("FPS settings changed module consent, layout or unrelated options");
            fps=true;
        }
        if(ui==5)capture.accept("fps-settings.png");
        if(ui==6){
            var imagePath=Path.of("fps-settings.png");
            if(!Files.isRegularFile(imagePath)){
                if(++fpsCaptureWait>100)throw new AssertionError("FPS settings framebuffer capture timed out");
                ui--;return;
            }
            try{
                var image=ImageIO.read(imagePath.toFile());
                if(image==null || image.getWidth()!=1920 || image.getHeight()!=1080)
                    throw new AssertionError("FPS settings capture must be 1920x1080");
                int customPixels=0;
                for(int y=0;y<image.getHeight() && customPixels<128;y+=2)
                    for(int x=0;x<image.getWidth() && customPixels<128;x+=2)
                        if((image.getRGB(x,y)&0xffffff)==0x18d25a)customPixels++;
                if(customPixels<128){
                    if(++fpsCaptureWait>100)throw new AssertionError("FPS settings custom color was never painted");
                    Files.delete(imagePath);capture.accept("fps-settings.png");ui--;return;
                }
            }catch(IOException e){throw new UncheckedIOException(e);}
            ui=0;click.accept("Close");
        }
    }
    public record Bounds(double x,double y,double width,double height) {}
    /** Ask the production layout for its measured panel, including optional FPS rows and fitted scale. */
    public static Bounds bounds(Feature feature,int screenWidth,int screenHeight){
        try{
            var overlay=Class.forName("io.github.velowgaw.velow.ui.HudOverlay");
            var width=overlay.getDeclaredMethod("itemWidth",Feature.class);
            var height=overlay.getDeclaredMethod("itemHeight",Feature.class);
            var extent=overlay.getDeclaredMethod("extent",int.class,float.class,int.class);
            width.setAccessible(true);height.setAccessible(true);extent.setAccessible(true);
            int w=(int)width.invoke(null,feature),h=(int)height.invoke(null,feature);
            float scale=ClientTools.OPTIONS.renderScale(feature,screenWidth,screenHeight,w,h);
            int sw=(int)extent.invoke(null,screenWidth,scale,w),sh=(int)extent.invoke(null,screenHeight,scale,h);
            var position=ClientTools.OPTIONS.position(feature);
            return new Bounds(position.pixelX(sw,w)*scale,position.pixelY(sh,h)*scale,w*scale,h*scale);
        }catch(ReflectiveOperationException e){throw new AssertionError("Missing production HUD layout",e);}
    }
    public static void resized(){
        var m=saved();
        if(m.panelScale(Feature.FPS)!=120 || m.panelScale(Feature.COORDINATES)!=100 || m.scale()!=100 || !m.grid() || !m.snap())
            throw new AssertionError("Editor resize, grid or snap did not persist independently");
    }
    public static void scaleControls(Consumer<String> press){
        var position=ClientTools.OPTIONS.position(Feature.FPS);
        for(int i=0;i<11;i++)press.accept("Smaller HUD");
        if(saved().scale()!=50)throw new AssertionError("Smallest HUD not saved");
        for(int i=0;i<5;i++)press.accept("Larger HUD");
        if(saved().scale()!=75)throw new AssertionError("HUD steps");
        press.accept("HUD size");
        if(!position.equals(saved().position(Feature.FPS)))throw new AssertionError("Global resize moved FPS");
        resized();
    }
    /** Compare real HUD renders with identical panel scales, FOV, camera, GUI scale and resolution. */
    public boolean gallery(Consumer<String> capture,Runnable fullHD,Runnable restore){
        if(gallery>=58)return true;
        var o=ClientTools.OPTIONS;
        switch(++gallery){
            case 1 -> {
                fullHD.run();o.disableAll();
                o.set(Feature.FPS,true);o.set(Feature.COORDINATES,true);o.set(Feature.KEYSTROKES,true);
                o.position(Feature.COORDINATES,new Modules.Position(22,40));
                o.position(Feature.KEYSTROKES,new Modules.Position(22,900));
                o.position(Feature.FPS,new Modules.Position(975,40));
                o.panelScale(Feature.FPS,100);o.scale(100);
            }
            case 16 -> capture.accept("hud-100.png");
            case 18 -> o.scale(75);
            case 30 -> capture.accept("hud-75.png");
            case 32 -> o.scale(50);
            case 44 -> capture.accept("hud-50.png");
            case 49 -> {o.scale(100);o.panelScale(Feature.FPS,120);restore.run();}
            case 57 -> {
                int previous=0;
                for(int size:new int[]{50,75,100}){
                    try{
                        var image=ImageIO.read(Path.of("hud-"+size+".png").toFile());
                        if(image.getWidth()!=1920 || image.getHeight()!=1080)throw new AssertionError("Wrong HUD resolution");
                        int count=0;
                        for(int x=0;x<420;x++)for(int y=540;y<1080;y++)if((image.getRGB(x,y)&0xffffff)==0x304463)count++;
                        if(count<1000 || count<=previous*1.45)throw new AssertionError("HUD key area at "+size+"%: "+count+" after "+previous);
                        System.out.println("Full HD HUD "+size+"%: "+count+" key pixels");previous=count;
                    }catch(IOException e){throw new UncheckedIOException(e);}
                }
            }
        }
        return false;
    }
    public boolean gameplay(Consumer<String> capture){
        var options=ClientTools.OPTIONS;
        if(!coordinates || !keys || !fps)throw new AssertionError("HUD settings not tested");
        if(++world==1){
            options.disableAll();
            options.set(Feature.FPS,true);options.set(Feature.COORDINATES,true);options.set(Feature.KEYSTROKES,true);
            options.position(Feature.COORDINATES,new Modules.Position(25,45));
            options.position(Feature.KEYSTROKES,new Modules.Position(25,825));
            options.position(Feature.FPS,new Modules.Position(970,850));
        }
        if(world==12){
            var rate=ClientTools.lines(Feature.FPS);
            if(rate.length!=3 || !rate[0].endsWith(" FPS") || !saved().readout(Feature.FPS).average()
                    || !saved().readout(Feature.FPS).minimum())
                throw new AssertionError("FPS current/average/minimum HUD lines missing: "+Arrays.toString(rate));
            var data=ClientTools.lines(Feature.COORDINATES);
            if(data.length!=5 || !data[3].equals("Overworld") || !data[4].startsWith("Nether  X "))
                throw new AssertionError("No Overworld coordinates or Nether target: "+java.util.Arrays.toString(data));
            capture.accept("hud-layout.png");
        }
        if(world==16)recordTick=1;
        if(world==17)for(var f:Feature.values())if(f.hud())options.set(f,true);
        if(world==25)verifyPixels();
        return world>=25;
    }
    public boolean recording(){return recordTick!=0;}
    /** Real gameplay only: do not inject timestamps, call the sampler, or write a substitute export. */
    public void record(Runnable open,Runnable back,Consumer<String> press,Consumer<String> click,Consumer<String> capture){
        var sample=VelowClient.BUDGET.capture();
        switch(recordTick++){
            case 1 -> {open.run();press.accept("Preset");press.accept("FPS Boost");press.accept("Monitor");}
            case 14 -> {
                click.accept("Record 60 s");
                if(sample.state()!=FrameCapture.State.RECORDING)throw new AssertionError("Recorder did not start");
                back.run();
            }
            case 15 -> {
                if(sample.state()==FrameCapture.State.RECORDING){recordTick=15;return;}
                if(sample.state()!=FrameCapture.State.COMPLETE || sample.seconds()!=60)
                    throw new AssertionError("Recorder stopped early: "+sample.state()+" after "+sample.seconds());
                open.run();press.accept("Monitor");
            }
            case 27 -> capture.accept("monitor-ready.png");
            case 29 -> {
                click.accept("Save FPS record");
                if(sample.state()!=FrameCapture.State.IDLE)throw new AssertionError("Monitor did not save the sample");
                press.accept("Preset");press.accept("Vanilla");back.run();recordTick=0;
            }
        }
    }
    private static void verifyPixels(){
        try{
            var image=ImageIO.read(Path.of("hud-layout.png").toFile());int keys=0,red=0,green=0,blue=0;
            for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth()/3;x++){
                int rgb=image.getRGB(x,y)&0xffffff;
                if(y>=image.getHeight()/2 && rgb==0x304463)keys++;
                if(y>=image.getHeight()/3)continue;
                // The 1.x text shader darkens solid glyphs slightly. Accept only the two
                // observed palettes (1.x and 26.3) and require all three distinct axes.
                if(rgb==0xff9393 || rgb==0xfc9191)red++;
                if(rgb==0x95e5ad || rgb==0x93e2ab)green++;
                if(rgb==0x91bcff || rgb==0x8fbafc)blue++;
            }
            if(keys<500 || red<8 || green<8 || blue<8)
                throw new AssertionError("Graphical keys/X/Y/Z missing: "+keys+"/"+red+"/"+green+"/"+blue);
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
}

