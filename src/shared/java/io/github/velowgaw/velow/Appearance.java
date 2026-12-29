package io.github.velowgaw.velow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.Properties;

/** Shared menu preferences, independent of performance profiles and badge sharing. */
public final class Appearance {
    public enum Theme {
        SLATE(0x121417, 0x181b20, 0x181b20, 0x20252c, 0x262b33, 0xf1f5f9, 0x94a3b8, 0x5e81ac, 0x86b89a),
        OCEAN(0x22313e, 0x283c4b, 0x304756, 0x395262, 0x4c6678, 0xe5eff5, 0xb5ccd8, 0x8ec8df, 0xa3d9cf),
        SAGE(0x29332f, 0x303d37, 0x3a493f, 0x46574a, 0x576c5c, 0xeaf0e8, 0xc0cebd, 0xb2cda6, 0xb6dace),
        IRIS(0x302c3d, 0x393447, 0x443e53, 0x504962, 0x655a79, 0xefebf5, 0xc9bfd9, 0xc1afe4, 0xaed9d1),
        CLAY(0x39302f, 0x433936, 0x4e423d, 0x5a4d45, 0x726154, 0xf3ece4, 0xd7c6b7, 0xdcb89b, 0xbbd1b8),
        MIST(0x35404c, 0x3d4a58, 0x475565, 0x536276, 0x667b91, 0xf1f4f8, 0xd0dbe6, 0xb8d4ee, 0xb7e0d3),
        ROSE(0x362e39, 0x403744, 0x4b4050, 0x584b5e, 0x705e76, 0xf3ecf2, 0xd7c2d2, 0xddafcb, 0xb2d6cd),
        GRAPHITE(0x2d3035, 0x35393f, 0x40454c, 0x4b515a, 0x606976, 0xedefF2, 0xc3c9d1, 0xb8c9df, 0xb4d3c8);

        public final int background, sidebar, card, hover, border, text, muted, accent, positive;
        Theme(int background, int sidebar, int card, int hover, int border, int text, int muted, int accent, int positive) {
            this.background = opaque(background); this.sidebar = opaque(sidebar); this.card = opaque(card);
            this.hover = opaque(hover); this.border = opaque(border); this.text = opaque(text);
            this.muted = opaque(muted); this.accent = opaque(accent); this.positive = opaque(positive);
        }
        private static int opaque(int value) { return value | 0xff000000; }
    }
    public enum Effects { OFF, SOFT, ATMOSPHERE }
    public static final int MIN_UI_SCALE = 60, MAX_UI_SCALE = 160, DEFAULT_UI_SCALE = 100;
    private Theme theme = Theme.SLATE;
    private Effects effects = Effects.SOFT;
    private boolean reducedMotion;
    private int uiScale = DEFAULT_UI_SCALE;

    public Theme theme() { return theme; }
    public Effects effects() { return effects; }
    public boolean reducedMotion() { return reducedMotion; }
    public int uiScale() { return uiScale; }
    public void uiScale(int value) { uiScale = Math.max(MIN_UI_SCALE, Math.min(MAX_UI_SCALE, value)); }
    public void theme(Theme value) { theme = java.util.Objects.requireNonNull(value); }
    public void effects(Effects value) { effects = java.util.Objects.requireNonNull(value); }
    public void toggleMotion() { reducedMotion = !reducedMotion; }
    public void reset() { theme = Theme.SLATE; effects = Effects.SOFT; reducedMotion = false; uiScale = DEFAULT_UI_SCALE; }

    public static Appearance load(Path path) throws IOException {
        var result = new Appearance();
        if (Files.notExists(path)) return result;
        var props = new Properties();
        try (var in = Files.newBufferedReader(path)) { props.load(in); }
        catch (IllegalArgumentException e) { return result; }
        try { result.theme = Theme.valueOf(props.getProperty("THEME", "SLATE")); }
        catch (IllegalArgumentException ignored) { }
        try { result.effects = Effects.valueOf(props.getProperty("EFFECTS", "SOFT")); }
        catch (IllegalArgumentException ignored) { }
        result.reducedMotion = Boolean.parseBoolean(props.getProperty("REDUCED_MOTION", "false"));
        try { result.uiScale(Integer.parseInt(props.getProperty("UI_SCALE", "100").trim())); }
        catch (NumberFormatException ignored) { }
        return result;
    }

    public void save(Path path) throws IOException {
        var props = new Properties();
        props.setProperty("THEME", theme.name()); props.setProperty("EFFECTS", effects.name());
        props.setProperty("REDUCED_MOTION", Boolean.toString(reducedMotion));
        props.setProperty("UI_SCALE", Integer.toString(uiScale));
        var parent = path.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        var temp = Files.createTempFile(parent, "velow-ui-", ".tmp");
        try {
            try (var out = Files.newBufferedWriter(temp)) { props.store(out, "VelowClient appearance only"); }
            try { Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException e) { Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temp); }
    }
}
