package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.Appearance;

/** Independent menu coordinates. Minecraft's GUI scale only affects the final conversion. */
public record MenuViewport(int width, int height, double scaleX, double scaleY) {
    public static MenuViewport of(int pixelWidth, int pixelHeight, int guiWidth, int guiHeight, int percent) {
        int pw = Math.max(1, pixelWidth), ph = Math.max(1, pixelHeight);
        double base = Math.max(1, Math.min(pw / 960.0, ph / 540.0));
        int size = Math.max(Appearance.MIN_UI_SCALE, Math.min(Appearance.MAX_UI_SCALE, percent));
        // Keep navigation and resize controls reachable even at the largest setting on small windows.
        double pixelsPerUnit = Math.min(base * size / 100.0, Math.min(pw / 360.0, ph / 240.0));
        int w = Math.max(1, (int)Math.ceil(pw / pixelsPerUnit));
        int h = Math.max(1, (int)Math.ceil(ph / pixelsPerUnit));
        return new MenuViewport(w, h, Math.max(1, guiWidth) / (double)w, Math.max(1, guiHeight) / (double)h);
    }

    public double localX(double x) { return x / scaleX; }
    public double localY(double y) { return y / scaleY; }
    public int screenLeft(double x) { return (int)Math.floor(x * scaleX); }
    public int screenTop(double y) { return (int)Math.floor(y * scaleY); }
    public int screenRight(double x) { return (int)Math.ceil(x * scaleX); }
    public int screenBottom(double y) { return (int)Math.ceil(y * scaleY); }
}
