package io.github.velowgaw.velow.ui;

/** Shared GUI-unit layout and scrolling; no game dependencies. */
public record MenuLayout(int left, int top, int width, int height, int rail) {
    public static MenuLayout of(int screenWidth, int screenHeight) {
        int w = Math.max(1, Math.min(600, screenWidth - 16));
        int h = Math.max(1, Math.min(336, screenHeight - 16));
        return new MenuLayout((screenWidth - w) / 2, (screenHeight - h) / 2, w, h, w >= 480 ? 122 : 88);
    }
    public int body() { return left + rail + 12; }
    public int content() { return width - rail - 24; }
    public int rowTop() { return top + 54; }
    public int rowBottom() { return top + height - 26; }
    public int viewport() { return Math.max(1, rowBottom() - rowTop()); }
    public boolean containsRows(double x, double y) {
        return x >= body() && x < body() + content() && y >= rowTop() && y < rowBottom();
    }
    public int stride(int count) { return Math.max(24, Math.min(43, viewport() / Math.max(1, count))); }
    public int scroll(int requested, int count, int stride) {
        return Math.max(0, Math.min(Math.max(0, count * stride - viewport()), requested));
    }
}
