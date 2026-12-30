package io.github.velowgaw.velow.modules;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Locale;
import java.util.List;
import java.util.Properties;

/** Independent, opt-in client utilities. Performance profiles never change these preferences. */
public final class Modules {
    public enum Group { HUD, MOVEMENT, COMFORT, UTILITY }
    public enum Feature {
        FPS, COORDINATES, DIRECTION, SPEED, PING, MEMORY, CLOCK, DAY, BIOME, SERVER,
        ARMOR, EFFECTS, SATURATION, KEYSTROKES, CPS, REACH, COMBO, PACKS, ACTIVE_MODULES,
        SPRINT(Group.MOVEMENT), TOGGLE_SNEAK(Group.MOVEMENT),
        ZOOM(Group.COMFORT), NO_HURT_CAM(Group.COMFORT), NO_BOSS_BAR(Group.COMFORT),
        CROSSHAIR(Group.COMFORT), NO_SCOREBOARD(Group.COMFORT), DAYLIGHT(Group.COMFORT),
        AUTO_GG(Group.UTILITY), QUICK_TEXT(Group.UTILITY), TOOL_WARNING(Group.UTILITY),
        CHAT_TIMESTAMPS(Group.UTILITY);

        public final Group group;
        Feature() { this(Group.HUD); }
        Feature(Group group) { this.group = group; }
        public String key() { return name().toLowerCase(Locale.ROOT); }
        public boolean hud() { return group == Group.HUD; }
    }

    public record Position(int x, int y) {
        public Position { x = clamp(x, 0, 1000); y = clamp(y, 0, 1000); }
        public int pixelX(int screen, int size) { return (int)(Math.max(0L,(long)screen - size) * x / 1000); }
        public int pixelY(int screen, int size) { return (int)(Math.max(0L,(long)screen - size) * y / 1000); }
        public static Position fromPixels(int x, int y, int w, int h, int sw, int sh) {
            long dx=Math.max(0L,(long)sw-w),dy=Math.max(0L,(long)sh-h);
            return new Position(dx==0?0:(int)(Math.max(0L,Math.min(dx,x))*1000/dx),
                    dy==0?0:(int)(Math.max(0L,Math.min(dy,y))*1000/dy));
        }
    }

    private final EnumSet<Feature> enabled = EnumSet.noneOf(Feature.class);
    private List<Feature> active = List.of(), hud = List.of();
    private static final Position ZERO = new Position(0,0);
    private final EnumMap<Feature,Position> positions = new EnumMap<>(Feature.class);
    private int scale = 100;
    private String quickText = "gg";
    private boolean home = true;
    private int zoomHalfSteps = 6;
    private boolean zoomHold = true, zoomSmooth;
    private final CrosshairSettings crosshair = new CrosshairSettings();

    public Modules() { resetPositions(); }
    public boolean enabled(Feature feature) { return enabled.contains(feature); }
    public boolean anyEnabled() { return !active.isEmpty(); }
    /** Immutable snapshots rebuilt only on a toggle, never on the render/tick hot path. */
    public List<Feature> active() { return active; }
    public List<Feature> hud() { return hud; }
    public void toggle(Feature feature) { set(feature,!enabled(feature)); }
    public void set(Feature feature, boolean value) {
        boolean changed = value ? enabled.add(feature) : enabled.remove(feature);
        if (changed) refresh();
    }
    private void refresh() {
        active = List.copyOf(enabled);
        hud = active.stream().filter(Feature::hud).toList();
    }
    public Position position(Feature feature) { return positions.getOrDefault(feature,ZERO); }
    public void position(Feature feature, Position position) { if (feature.hud()) positions.put(feature,position); }
    public int scale() { return scale; }
    public void scale(int percent) { scale = clamp(percent,75,150); }
    public String quickText() { return quickText; }
    public void quickText(String text) { quickText = editableMessage(text); }
    public boolean home() { return home; }
    public void toggleHome() { home = !home; }
    public double zoomFactor() { return zoomHalfSteps / 2.0; }
    public void zoomFactor(double factor) {
        zoomHalfSteps = Double.isFinite(factor) ? (int)Math.round(Math.max(1.5,Math.min(10,factor))*2) : 6;
    }
    public boolean zoomHold() { return zoomHold; }
    public void toggleZoomHold() { zoomHold = !zoomHold; }
    public boolean zoomSmooth() { return zoomSmooth; }
    public void toggleZoomSmooth() { zoomSmooth = !zoomSmooth; }
    /** Reset only this module's preferences, never opt the user into the module. */
    public void resetZoom() { zoomHalfSteps = 6; zoomHold = true; zoomSmooth = false; }
    public CrosshairSettings crosshair() { return crosshair; }
    public void resetPositions() {
        int count=0;for(var f:Feature.values()) if(f.hud()) count++;
        int columns=Math.max(1,(count+8)/9),i=0;
        for (var f : Feature.values()) if (f.hud()) {
            positions.put(f,new Position(columns==1?0:i/9*1000/(columns-1),15+i%9*96)); i++;
        }
    }
    public void disableAll() { if (!enabled.isEmpty()) { enabled.clear(); refresh(); } }

    public static String safeMessage(String text) {
        return editableMessage(text).strip();
    }
    private static String editableMessage(String text) {
        if (text == null) return "";
        // A quick-chat action cannot silently become a server command or contain packet separators.
        if (text.stripLeading().startsWith("/")) return "";
        StringBuilder clean = new StringBuilder();
        text.codePoints().filter(c -> !Character.isISOControl(c) && c != 0x00a7).limit(120).forEach(clean::appendCodePoint);
        return clean.toString();
    }
    private static int clamp(int n,int min,int max) { return Math.max(min,Math.min(max,n)); }
    private static int integer(Properties p,String key,int fallback) {
        try { return Integer.parseInt(p.getProperty(key,"")); } catch (NumberFormatException ignored) { return fallback; }
    }
    public static Modules load(Path path) throws IOException {
        Modules result = new Modules();
        if (!Files.exists(path)) return result;
        Properties p = new Properties();
        try (var reader = Files.newBufferedReader(path)) { p.load(reader); }
        catch (IllegalArgumentException invalid) { throw new IOException("Malformed module preferences",invalid); }
        for (var f : Feature.values()) {
            result.set(f,"true".equals(p.getProperty(f.name())));
            if (f.hud()) {
                Position pos = result.position(f);
                result.position(f,new Position(integer(p,f.name()+".x",pos.x),integer(p,f.name()+".y",pos.y)));
            }
        }
        result.scale(integer(p,"HUD_SCALE",100));
        result.quickText(p.getProperty("QUICK_MESSAGE","gg"));
        result.home = !"false".equals(p.getProperty("HOME"));
        try { result.zoomFactor(Double.parseDouble(p.getProperty("ZOOM_FACTOR","3"))); }
        catch (NumberFormatException ignored) { /* Preserve the previous 3x behavior. */ }
        result.zoomHold = !"false".equals(p.getProperty("ZOOM_HOLD"));
        result.zoomSmooth = "true".equals(p.getProperty("ZOOM_SMOOTH"));
        result.crosshair.load(p);
        return result;
    }
    public void save(Path path) throws IOException {
        Properties p = new Properties();
        for (var f : Feature.values()) {
            p.setProperty(f.name(),Boolean.toString(enabled(f)));
            if (f.hud()) { p.setProperty(f.name()+".x",""+position(f).x); p.setProperty(f.name()+".y",""+position(f).y); }
        }
        p.setProperty("HUD_SCALE",""+scale); p.setProperty("QUICK_MESSAGE",quickText); p.setProperty("HOME",""+home);
        p.setProperty("ZOOM_FACTOR",""+zoomFactor()); p.setProperty("ZOOM_HOLD",""+zoomHold); p.setProperty("ZOOM_SMOOTH",""+zoomSmooth);
        crosshair.store(p);
        Path parent = path.toAbsolutePath().getParent(); Files.createDirectories(parent);
        Path tmp = Files.createTempFile(parent,"velow-modules-",".tmp");
        try {
            try (var writer = Files.newBufferedWriter(tmp)) { p.store(writer,"VelowClient 2.0 | opt-in client modules"); }
            try { Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException e) { Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(tmp); }
    }
}
