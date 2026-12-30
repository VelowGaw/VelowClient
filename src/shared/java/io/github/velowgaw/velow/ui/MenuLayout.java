package io.github.velowgaw.velow.ui;

/** Shared menu-unit layout and scrolling; no game dependencies. */
public record MenuLayout(int left, int top, int width, int height, int rail) {
    public static MenuLayout of(int screenWidth, int screenHeight) {
        int w = Math.max(1, Math.min(640, screenWidth - 16));
        int h = Math.max(1, Math.min(380, screenHeight - 8));
        return new MenuLayout((screenWidth - w) / 2, (screenHeight - h) / 2, w, h, w >= 480 ? 124 : 100);
    }
    public int body() { return left + rail + 12; }
    public int content() { return width - rail - 24; }
    public int rowTop() { return top + 62; }
    public int rowBottom() { return top + height - 26; }
    public int viewport() { return Math.max(1, rowBottom() - rowTop()); }
    public boolean wideHeader() { return content() >= 380; }
    public int searchWidth() { return wideHeader() ? 138 : Math.max(24, content() - 72); }
    public int searchX() { return wideHeader() ? body() + content() - 240 : body(); }
    public int searchY() { return top + (wideHeader() ? 10 : 32); }
    public int fpsX() { return wideHeader() ? body() + content() - 92 : body() + content() - 62; }
    public int modulesWidth() { return Math.min(104,Math.max(1,content()-130)); }
    public int modulesX() { return left+width-140-modulesWidth(); }
    public int footerWidth() { return Math.max(0,modulesX()-body()-6); }
    public int navTop() { return top + (height >= 280 ? 66 : 51); }
    public int navStride() { return Math.max(12, Math.min(27, (scaleY() - 6 - navTop() - 14) / 8)); }
    public int navY(int page) { return navTop() + page * navStride() + (page >= 6 ? 14 : 0); }
    public int scaleY() { return top + height - 60; }
    public boolean containsRows(double x, double y) {
        return x >= body() && x < body() + content() && y >= rowTop() && y < rowBottom();
    }
    public int stride(int count) { return Math.max(24, Math.min(40, viewport() / Math.max(1, count))); }
    public int scroll(int requested, int count, int stride) {
        return Math.max(0, Math.min(Math.max(0, count * stride - viewport()), requested));
    }
}
