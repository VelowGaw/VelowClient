package io.github.velowgaw.velow;

import io.github.velowgaw.velow.modules.CrosshairSettings;
import io.github.velowgaw.velow.modules.CrosshairSettings.Style;
import io.github.velowgaw.velow.modules.Modules;
import io.github.velowgaw.velow.modules.Modules.Feature;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import javax.imageio.ImageIO;

/** Isolated production pixel/UI driver. Uses real HUD frames, not a substitute render implementation. */
public final class CrosshairCheck {
    public static final String EVIDENCE="Configurable crosshair UI, four rendered shapes, RGB and Vanilla restoration passed";
    private static final String[] NAMES={"background","vanilla","cross","dot","circle","square","color","restored","third","hidden","menu"};
    public interface Driver {
        void mode(int phase);
        int guiWidth();
        int guiHeight();
        void capture(String name,Runnable verify);
        void restore();
    }
    private final Driver driver;
    private final List<Feature> active=ClientTools.OPTIONS.active();
    private int phase;
    private long started;
    private boolean configured,capturing,done;
    private volatile boolean captured;
    private BufferedImage background,vanilla;

    public CrosshairCheck(Driver driver) { this.driver=driver;ClientTools.OPTIONS.disableAll(); }
    public boolean done() { return done; }
    public boolean tick() {
        if(done)return true;
        if(captured) {
            captured=false;configured=false;phase++;
            if(phase==NAMES.length) {
                driver.restore();ClientTools.OPTIONS.crosshair().reset();ClientTools.OPTIONS.disableAll();
                for(var feature:active)ClientTools.OPTIONS.set(feature,true);
                done=true;return true;
            }
        }
        if(!configured) {
            var options=ClientTools.OPTIONS;var c=options.crosshair();
            c.reset();c.rgb(0xff00ff);c.gap(3);c.thickness(1.5);
            if(phase>=2 && phase<=5)c.style(Style.values()[phase-2]);
            if(phase==6){c.size(9);c.thickness(2);c.gap(4);c.rgb(0x18d25a);}
            options.set(Feature.CROSSHAIR,phase>=2 && phase<=6 || phase>=8);driver.mode(phase);
            boolean expected=phase>=2 && phase<=6;
            if(ClientTools.customCrosshair()!=expected)throw new AssertionError("Crosshair replacement eligibility: "+NAMES[phase]);
            started=System.nanoTime();configured=true;return false;
        }
        if(!capturing && System.nanoTime()-started>=250_000_000L) {
            capturing=true;String name="crosshair-"+NAMES[phase]+".png";
            driver.capture(name,()->{verify(name);capturing=false;captured=true;});
        }
        return false;
    }
    private void verify(String file) {
        try {
            BufferedImage image=ImageIO.read(Path.of(file).toFile());
            if(image==null)throw new AssertionError("Missing screenshot: "+file);
            if(phase==0){background=image;return;}
            if(phase==1){vanilla=image;if(different(image,background,10)<8)throw new AssertionError("Vanilla crosshair fixture not visible");return;}
            if(phase==7){if(different(image,vanilla,18)>8)throw new AssertionError("Vanilla crosshair not restored after opt-out");return;}
            var c=ClientTools.OPTIONS.crosshair();
            if(phase>=8){if(colored(image,c.rgb())!=0)throw new AssertionError("Custom crosshair in "+file);return;}
            var g=c.geometry();double sx=image.getWidth()/(double)driver.guiWidth(),sy=image.getHeight()/(double)driver.guiHeight();
            int cx=driver.guiWidth()/2,cy=driver.guiHeight()/2,expected=0,seen=0;
            int centerX=(int)Math.round(cx*sx),centerY=(int)Math.round(cy*sy);
            for(int y=centerY-100;y<centerY+100;y++)for(int x=centerX-100;x<centerX+100;x++) {
                if(x<0 || y<0 || x>=image.getWidth() || y>=image.getHeight())continue;
                double localX=((x+.5)/sx-cx)*2,localY=((y+.5)/sy-cy)*2;
                boolean inside=false;
                for(int i=0;i<g.count();i++)if(localX>=g.x(i) && localX<g.x(i)+g.width(i)
                        && localY>=g.y(i) && localY<g.y(i)+g.height(i)){inside=true;break;}
                boolean ink=close(image.getRGB(x,y),c.rgb(),12);
                if(inside)expected++;if(ink)seen++;
                if(inside!=ink)throw new AssertionError(file+": wrong shape/RGB pixel at "+x+","+y);
                // An uncancelled Vanilla crosshair would survive in an outline's center hole.
                if(!inside && Math.abs(x-centerX)<10*sx && Math.abs(y-centerY)<10*sy
                        && !close(image.getRGB(x,y),background.getRGB(x,y),28))
                    throw new AssertionError(file+": unexpected Vanilla pixels behind custom shape");
            }
            if(expected<8 || seen!=expected)throw new AssertionError(file+": missing custom pixels");
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
    private int different(BufferedImage a,BufferedImage b,int radius) {
        double sx=a.getWidth()/(double)driver.guiWidth(),sy=a.getHeight()/(double)driver.guiHeight();
        int cx=(int)Math.round(driver.guiWidth()/2*sx),cy=(int)Math.round(driver.guiHeight()/2*sy),n=0;
        for(int y=cy-(int)(radius*sy);y<cy+radius*sy;y++)for(int x=cx-(int)(radius*sx);x<cx+radius*sx;x++)
            if(!close(a.getRGB(x,y),b.getRGB(x,y),28))n++;
        return n;
    }
    private int colored(BufferedImage image,int rgb) {
        int cx=image.getWidth()/2,cy=image.getHeight()/2,n=0;
        for(int y=Math.max(0,cy-100);y<Math.min(image.getHeight(),cy+100);y++)for(int x=Math.max(0,cx-100);x<Math.min(image.getWidth(),cx+100);x++)
            if(close(image.getRGB(x,y),rgb,12))n++;
        return n;
    }
    private static boolean close(int a,int b,int tolerance) {
        return Math.abs((a>>16&255)-(b>>16&255))<=tolerance && Math.abs((a>>8&255)-(b>>8&255))<=tolerance
                && Math.abs((a&255)-(b&255))<=tolerance;
    }

    public static void editSettings(Consumer<String> click,Consumer<String> type) {
        var options=ClientTools.OPTIONS;var active=options.active();
        settings(Style.CROSS,6,1,2,0xffffff);
        click.accept("Increase crosshair size");click.accept("Increase crosshair thickness");click.accept("Increase crosshair gap");
        click.accept("Style · Cross");click.accept("Style · Dot");click.accept("Style · Circle");
        click.accept("Color");click.accept("Decrease red");click.accept("Decrease green");click.accept("Decrease blue");
        settings(Style.SQUARE,7,1.5,3,0xfefefe);
        click.accept("Hex RGB · #FEFEFE");type.accept("18d25a");click.accept("Apply color");
        settings(Style.SQUARE,7,1.5,3,0x18d25a);
        if(active!=options.active())throw new AssertionError("Crosshair settings changed module consent");
    }
    public static void settings(Style style,int size,double thickness,int gap,int rgb) {
        try {
            for(var options:new Modules[]{ClientTools.OPTIONS,Modules.load(Path.of("config/velowclient-modules.properties"))}) {
                var c=options.crosshair();
                if(c.style()!=style || c.size()!=size || c.thickness()!=thickness || c.gap()!=gap || c.rgb()!=rgb || options.enabled(Feature.CROSSHAIR))
                    throw new AssertionError("Crosshair settings or opt-out did not persist");
            }
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
    public static void resetSettings(Consumer<String> click) {
        var active=ClientTools.OPTIONS.active();click.accept("Reset crosshair settings");
        if(active!=ClientTools.OPTIONS.active())throw new AssertionError("Crosshair reset changed consent");
        settings(Style.CROSS,6,1,2,0xffffff);
    }
    /** Test-only fixture control; native 26.3 exposes a HUD getter but no hidden-state setter. */
    public static void nativeHidden(Object hud,boolean hidden) {
        try {var field=hud.getClass().getDeclaredField("isHidden");field.setAccessible(true);field.setBoolean(hud,hidden);}
        catch(ReflectiveOperationException e){throw new AssertionError("Native HUD fixture",e);}
    }
}
