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
    public int footerWidth() { return Math.max(0, content()-132); }
    public boolean categories() { return height>=300; }
    public int navTop() { return top + (categories()?60:34); }
    public int navStride() { return Math.max(12,(scaleY()-4-navTop()-(categories()?16:0))/10); }
    public int navY(int page) { return navTop() + page * navStride() + (categories() && page>=8?16:0); }
    public int scaleY() { return top + height - 60; }
    public boolean containsRows(double x, double y) {
        return x >= body() && x < body() + content() && y >= rowTop() && y < rowBottom();
    }
    public int stride(int count) { return Math.max(24, Math.min(54, viewport() / Math.max(1, count))); }
    public int rowHeight(int stride) { return stride-Math.max(3,Math.min(10,stride-31)); }
    public static final int GAP=10, PAD=12;
    public int filterY(){return top+(wideHeader()?33:55);}
    public int gridTop(){return filterY()+30;}
    public int gridColumns(){return Math.min(3,Math.max(1,(content()+GAP)/161));}
    public int cardWidth(){return (content()+GAP)/gridColumns()-GAP;}
    public int cardStride(){return Math.max(94, Math.min(104,(rowBottom()-gridTop()+GAP)/3));}
    public int scroll(int requested, int count, int stride) {
        return Math.max(0, Math.min(Math.max(0, count * stride - viewport()), requested));
    }
}
