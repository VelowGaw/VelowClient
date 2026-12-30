package io.github.velowgaw.velow;

import io.github.velowgaw.velow.modules.Modules;
import io.github.velowgaw.velow.modules.Modules.Feature;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.function.Consumer;

/** Separate production-driver checks. No sleeping, game-option writes or replacement FOV logic. */
public final class ZoomCheck {
    public static final String EVIDENCE = "Configurable zoom UI, raw keyboard, render FOV and smooth release passed";
    public interface Driver {
        double fov();
        int savedFov();
        /** Logical release / press / OS repeat: 0 / 1 / 2. */
        void key(int action);
        void menu(boolean open);
    }
    private final Driver driver;
    private int phase, savedFov;
    private double baseline, previous;
    private long started;

    public ZoomCheck(Driver driver) { this.driver=driver; }

    /** Called by the real game tick; Minecraft continues rendering between samples. */
    public boolean tick() {
        if(phase==3)return true;
        var options=ClientTools.OPTIONS;
        if(phase==0) {
            options.resetZoom();options.set(Feature.ZOOM,false);driver.key(0);
            baseline=driver.fov();savedFov=driver.savedFov();
            if(!Double.isFinite(baseline) || baseline<=0)throw new AssertionError("Invalid original FOV: "+baseline);
            tap();near(baseline,driver.fov(),"Disabled zoom consumed a press");
            options.zoomFactor(4.5);options.set(Feature.ZOOM,true);
            driver.key(1);near(baseline/4.5,driver.fov(),"Raw hold did not reach the renderer");
            driver.key(2);near(baseline/4.5,driver.fov(),"Hold repeat changed the factor");
            driver.key(0);near(baseline,driver.fov(),"Hold release did not restore FOV");
            driver.key(1);near(baseline/4.5,driver.fov(),"Hold did not reactivate");
            driver.menu(true);near(baseline,driver.fov(),"Menu retained held zoom");
            driver.menu(false);near(baseline,driver.fov(),"Menu restored stale held input");driver.key(0);
            options.toggleZoomHold();
            tap();near(baseline/4.5,driver.fov(),"Released toggle press was lost");
            driver.key(2);near(baseline/4.5,driver.fov(),"OS repeat toggled zoom");driver.key(0);
            near(baseline/4.5,driver.fov(),"Repeated render query toggled zoom");
            tap();near(baseline,driver.fov(),"Second toggle press did not restore FOV");
            tap();near(baseline/4.5,driver.fov(),"Toggle did not reactivate");
            driver.menu(true);near(baseline,driver.fov(),"Menu retained zoom");
            tap();driver.menu(false);near(baseline,driver.fov(),"Menu press replayed in the world");
            tap();near(baseline/4.5,driver.fov(),"Toggle after menu failed");
            options.set(Feature.ZOOM,false);near(baseline,driver.fov(),"Opt-out retained zoom");
            options.set(Feature.ZOOM,true);near(baseline,driver.fov(),"Opt-in restored a stale toggle");
            options.resetZoom();options.zoomFactor(4.5);options.toggleZoomSmooth();
            near(baseline,driver.fov(),"Mode reset retained zoom");
            driver.key(1);near(baseline,driver.fov(),"Smooth hold snapped immediately");
            previous=baseline;started=System.nanoTime();phase=1;return false;
        }
        double current=driver.fov(),target=baseline/4.5;
        if(!Double.isFinite(current) || current<target-.001 || current>baseline+.001)
            throw new AssertionError("Smooth FOV outside bounds: "+current);
        if(phase==1 ? current>previous+.001 : current<previous-.001)
            throw new AssertionError("Smooth FOV reversed without input");
        previous=current;
        if(System.nanoTime()-started<250_000_000L)return false;
        if(phase==1) {
            near(target,current,"Smooth hold did not finish");driver.key(0);
            near(target,driver.fov(),"Smooth release snapped immediately");
            started=System.nanoTime();phase=2;return false;
        }
        near(baseline,current,"Smooth release did not finish");
        options.set(Feature.ZOOM,false);options.resetZoom();driver.key(0);
        near(baseline,driver.fov(),"Final opt-out changed FOV");
        if(savedFov!=driver.savedFov())throw new AssertionError("Zoom modified the saved Minecraft FOV");
        phase=3;return true;
    }
    private void tap() { driver.key(1);driver.key(0); }
    private static void near(double expected,double actual,String message) {
        if(!Double.isFinite(actual) || Math.abs(expected-actual)>.001)
            throw new AssertionError(message+": "+actual+" != "+expected);
    }

    /** Test-only access to actual private Minecraft methods after mixin application. */
    public static Method method(Object owner,String name,Class<?>... parameters) {
        try { var method=owner.getClass().getDeclaredMethod(name,parameters);method.setAccessible(true);return method; }
        catch(ReflectiveOperationException e) { throw new AssertionError("Missing game method: "+name,e); }
    }
    public static Object invoke(Method method,Object owner,Object... parameters) {
        try { return method.invoke(owner,parameters); }
        catch(ReflectiveOperationException e) { throw new AssertionError("Game method invocation failed: "+method.getName(),e); }
    }
    public static double readFov(Method method,Object owner,Object... parameters) {
        return ((Number)invoke(method,owner,parameters)).doubleValue();
    }

    /** The caller clicks real scaled widgets, not direct preference setters. */
    public static void editSettings(Consumer<String> click) {
        var options=ClientTools.OPTIONS;var active=options.active();
        near(3,options.zoomFactor(),"Old zoom factor default changed");
        if(!options.zoomHold() || options.zoomSmooth() || options.enabled(Feature.ZOOM))
            throw new AssertionError("Zoom defaults or consent changed");
        click.accept("Increase zoom factor");click.accept("Activation · Hold");click.accept("Smooth transition · Off");
        if(options.active()!=active)throw new AssertionError("Editing zoom changed module consent");
        settings(3.5,false,true);
    }
    public static void resetSettings(Consumer<String> click) {
        var active=ClientTools.OPTIONS.active();click.accept("Reset zoom settings");
        if(ClientTools.OPTIONS.active()!=active)throw new AssertionError("Zoom reset changed module consent");
        settings(3,true,false);
    }
    public static void settings(double factor,boolean hold,boolean smooth) {
        try {
            for(var options:new Modules[]{ClientTools.OPTIONS,Modules.load(Path.of("config/velowclient-modules.properties"))}) {
                near(factor,options.zoomFactor(),"Zoom factor did not persist");
                if(options.zoomHold()!=hold || options.zoomSmooth()!=smooth || options.enabled(Feature.ZOOM))
                    throw new AssertionError("Zoom mode, smoothing or opt-out did not persist");
            }
        } catch(IOException e) { throw new UncheckedIOException(e); }
    }
}
