package io.github.velowgaw.velow;

import io.github.velowgaw.velow.modules.Modules;
import io.github.velowgaw.velow.modules.Modules.Feature;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.function.Consumer;
import javax.imageio.ImageIO;

/** Isolated test mod: validates production pixels and preferences, never renders a replacement outline. */
public final class BlockOverlayCheck {
    public static final String EVIDENCE="Block outline UI persistence, actual selected-block RGB/opacity, opt-out restoration and menu/HUD guards passed";
    private static final String[] NAMES={"vanilla","green","magenta","transparent","restored","menu","hidden"};
    public interface Driver {
        void mode(int phase);
        boolean target();
        void capture(String file,Runnable verify);
        void restore();
    }
    private final Driver driver;
    private final ArrayList<String> rows=new ArrayList<>();
    private final java.util.List<Feature> active=ClientTools.OPTIONS.active();
    private final int savedRgb=ClientTools.OPTIONS.blockOverlay().rgb(),savedOpacity=ClientTools.OPTIONS.blockOverlay().opacity();
    private int phase,wait;
    private boolean configured,pending,done;
    private volatile boolean captured;
    private BufferedImage vanilla,transparent;
    public BlockOverlayCheck(Driver driver){this.driver=driver;ClientTools.OPTIONS.disableAll();}
    public boolean tick(){
        if(done)return true;
        if(captured){captured=false;phase++;configured=false;wait=0;
            if(phase==NAMES.length){
                driver.restore();var b=ClientTools.OPTIONS.blockOverlay();b.rgb(savedRgb);b.opacity(savedOpacity);
                ClientTools.OPTIONS.disableAll();for(var f:active)ClientTools.OPTIONS.set(f,true);
                if(!ClientTools.save())throw new AssertionError("Restored preferences did not save");
                write();done=true;return true;
            }
        }
        if(!configured){
            var b=ClientTools.OPTIONS.blockOverlay();b.rgb(phase==1?0x00ff00:0xff00ff);b.opacity(phase==3?0:255);
            ClientTools.OPTIONS.set(Feature.BLOCK_OVERLAY,phase!=0 && phase!=4);driver.mode(phase);
            boolean eligible=phase!=0 && phase!=4 && phase<5;
            if(ClientTools.customBlockOutline()!=eligible)throw new AssertionError("Wrong outline context: "+NAMES[phase]);
            configured=true;return false;
        }
        if(++wait<(phase==0?200:15) || pending)return false;
        if(phase<5 && !driver.target())throw new AssertionError("Vanilla raycast did not select the fixture block: "+NAMES[phase]);
        pending=true;String file="block-outline-"+NAMES[phase]+".png";
        driver.capture(file,()->{verify(file);pending=false;captured=true;});return false;
    }
    private void verify(String file){
        try{
            var image=ImageIO.read(Path.of(file).toFile());
            if(image==null || image.getWidth()!=1920 || image.getHeight()!=1080)throw new AssertionError("Expected original 1920x1080 PNG: "+file);
            int green=color(image,true),magenta=color(image,false),changed=0;
            if(phase==0){vanilla=image;if(green!=0 || magenta!=0)throw new AssertionError("Colored fixture background");}
            if(phase==1 && (green<40 || magenta!=0))throw new AssertionError("Green outline missing: "+green+"/"+magenta);
            if(phase==2 && (magenta<40 || green!=0))throw new AssertionError("Magenta outline missing: "+green+"/"+magenta);
            if(phase==3){transparent=image;changed=different(image,vanilla);if(changed<40 || green!=0 || magenta!=0)throw new AssertionError("Opacity zero did not remove the selected outline: "+changed);}
            if(phase==4){changed=different(image,vanilla);if(changed>96 || green!=0 || magenta!=0)throw new AssertionError("Vanilla outline not restored after opt-out: "+changed);}
            if(phase==6 && magenta!=0)throw new AssertionError("Custom outline survived hidden HUD");
            rows.add("{\"phase\":\""+NAMES[phase]+"\",\"png\":\""+file+"\",\"sha256\":\""+sha(Path.of(file))+"\",\"greenPixels\":"+green+",\"magentaPixels\":"+magenta+",\"changedPixels\":"+changed+",\"passed\":true}");
            System.out.println("Block outline "+NAMES[phase]+" green="+green+" magenta="+magenta+" changed="+changed);
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
    private static int color(BufferedImage image,boolean green){
        int n=0;for(int y=290;y<790;y++)for(int x=560;x<1360;x++){
            int c=image.getRGB(x,y),r=c>>16&255,g=c>>8&255,b=c&255;
            if(green?g>180 && g>r+80 && g>b+80:r>180 && b>180 && g<100)n++;
        }return n;
    }
    private static int different(BufferedImage a,BufferedImage b){
        int n=0;for(int y=290;y<790;y++)for(int x=560;x<1360;x++){
            if(Math.abs(x-960)<20 && Math.abs(y-540)<20)continue;
            int u=a.getRGB(x,y),v=b.getRGB(x,y);
            if(Math.abs((u>>16&255)-(v>>16&255))>28 || Math.abs((u>>8&255)-(v>>8&255))>28 || Math.abs((u&255)-(v&255))>28)n++;
        }return n;
    }
    private void write(){try{
        var jar=Path.of(System.getProperty("velow.testJar"));
        Files.writeString(Path.of("block-outline-check.json"),"{\"schema\":1,\"engine\":\""+System.getProperty("velow.expected")+"\",\"java\":"+Runtime.version().feature()+",\"source\":\""+System.getProperty("velow.checkSource","")+"\",\"jarSha256\":\""+sha(jar)+"\",\"uiPersistence\":true,\"rows\":["+String.join(",",rows)+"]}\n");
        Files.writeString(Path.of("block-outline-check.txt"),"Java "+Runtime.version().feature()+"\nEngine "+System.getProperty("velow.expected")+"\n"+EVIDENCE+"\n");
    }catch(IOException e){throw new UncheckedIOException(e);}}
    private static String sha(Path file){try{return java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));}catch(Exception e){throw new AssertionError(e);}}
    public static void edit(Consumer<String> click,Consumer<String> type){
        var active=ClientTools.OPTIONS.active();click.accept("Reset this module");settings(0xffffff,102);
        click.accept("Outline RGB / hex");type.accept("18d25a");click.accept("Apply color · Outline RGB / hex");
        click.accept("Increase outline opacity");click.accept("Increase outline opacity");click.accept("Decrease outline opacity");
        settings(0x18d25a,107);
        if(active!=ClientTools.OPTIONS.active())throw new AssertionError("Editing outline settings changed module consent");
    }
    public static void reset(Consumer<String> click){var active=ClientTools.OPTIONS.active();click.accept("Reset this module");settings(0xffffff,102);if(active!=ClientTools.OPTIONS.active())throw new AssertionError("Outline reset changed consent");}
    public static void settings(int rgb,int opacity){try{
        for(var m:new Modules[]{ClientTools.OPTIONS,Modules.load(Path.of("config/velowclient-modules.properties"))})
            if(m.enabled(Feature.BLOCK_OVERLAY) || m.blockOverlay().rgb()!=rgb || m.blockOverlay().opacity()!=opacity)
                throw new AssertionError("Outline RGB/opacity/consent did not persist");
    }catch(IOException e){throw new UncheckedIOException(e);}}
}
