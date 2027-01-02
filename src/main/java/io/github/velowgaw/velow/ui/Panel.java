package io.github.velowgaw.velow.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import net.minecraft.text.OrderedText;
import net.minecraft.util.Identifier;
import net.minecraft.util.Language;
import io.github.velowgaw.velow.Appearance;
import io.github.velowgaw.velow.VelowClient;

/** Shared painting primitives; positions use the independently scaled menu canvas. */
final class Panel {
    private static final Identifier FONT = Identifier.of("velowclient", "ui");
    private static final Identifier HEADING = Identifier.of("velowclient", "heading");
    private static final Identifier PAGE = Identifier.of("velowclient", "page");
    private static final Identifier MONO = Identifier.of("velowclient", "mono");
    private static final Identifier ICONS = Identifier.of("velowclient", "icons.png");
    private static final Identifier MODULES = Identifier.of("velowclient", "modules.png");
    private static final Identifier SWITCHES = Identifier.of("velowclient", "switches.png");
    private static final Identifier LOGO = Identifier.of("velowclient", "icon.png");
    private static final Identifier LANDSCAPE = Identifier.of("minecraft","textures/gui/title/background/panorama_0.png");
    private static final BoundedCache<String,Label> BODY_TEXT = new BoundedCache<>(192,s -> new Label(styled(s)));
    private static final BoundedCache<String,Label> TITLES = new BoundedCache<>(128,s -> new Label(titled(s)));
    private static final BoundedCache<String,Label> NUMBERS = new BoundedCache<>(64,s -> new Label(numbered(s)));
    private static final BoundedCache<String,Label> PAGES = new BoundedCache<>(32,s -> new Label(paged(s)));
    private static final BoundedCache<Integer,int[]> CORNERS = new BoundedCache<>(16,Panel::corners);

    private static final class Label {
        final Text text;
        final int width;
        int clippedAt = -1, shortenedWidth;
        OrderedText clipped;
        Label(Text text) { this.text = text; width = MinecraftClient.getInstance().textRenderer.getWidth(text); }
    }

    static void clearText() { BODY_TEXT.clear(); TITLES.clear(); NUMBERS.clear(); PAGES.clear(); }
    static int labelWidth(String s) { return BODY_TEXT.get(s).width; }
    static int titleWidth(String s) { return TITLES.get(s).width; }

    private Panel() {}
    static Appearance.Theme palette() { return VelowClient.LOOK.theme(); }
    static int alpha(int color, int alpha) { return color & 0xffffff | Math.max(0, Math.min(255, alpha)) << 24; }
    static int blend(int a, int b, float amount) {
        float t = Math.max(0, Math.min(1, amount));
        int r = (int)((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t);
        int g = (int)((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t);
        int blue = (int)((a & 255) * (1 - t) + (b & 255) * t);
        return 0xff000000 | r << 16 | g << 8 | blue;
    }

    static void box(DrawContext g, int x, int y, int w, int h, int color) {
        if (w < 1 || h < 1) return;
        g.fill(x, y, x + w, y + h, color);
    }

    private static int[] corners(int radius){
        int[] rows=new int[radius];
        for(int row=0;row<radius;row++){
            int dy=2*(radius-row)-1,inset=0;
            while(inset<radius){
                int dx=2*(radius-inset)-1;
                if(dx*dx+dy*dy<=4*radius*radius)break;
                inset++;
            }
            rows[row]=inset;
        }
        return rows;
    }
    private static void roundRect(DrawContext g,int x,int y,int w,int h,int radius,int color){
        radius=Math.max(0,Math.min(radius,Math.min(w,h)/2));
        if(radius==0){box(g,x,y,w,h,color);return;}
        int[] rows=CORNERS.get(radius);
        for(int row=0;row<radius;){
            int inset=rows[row],end=row+1;
            while(end<radius && rows[end]==inset)end++;
            box(g,x+inset,y+row,w-2*inset,end-row,color);
            box(g,x+inset,y+h-end,w-2*inset,end-row,color);
            row=end;
        }
        box(g,x,y+radius,w,h-2*radius,color);
    }
    static void rounded(DrawContext g,int x,int y,int w,int h,int color){
        roundRect(g,x,y,w,h,8,color);
    }
    static void capsule(DrawContext g,int x,int y,int w,int h,int color){
        roundRect(g,x,y,w,h,h/2,color);
    }
    static void landscape(DrawContext g,int w,int h){
        // One face of the game's skybox, without a blur pass or animated cube.
        int side=Math.max(w,h);
        Textures.draw(g,LANDSCAPE,(w-side)/2,(h-side)/2,side,0,1,1);
        box(g,0,0,w,h,0xd0090e17);
    }

    static void icon(DrawContext g, int index, int x, int y, int size) {
        Textures.draw(g, ICONS, x, y, size, index * 32, 32, 768);
    }

    static void moduleIcon(DrawContext g,io.github.velowgaw.velow.modules.Modules.Feature feature,int x,int y){
        int index=feature==io.github.velowgaw.velow.modules.Modules.Feature.BLOCK_OVERLAY?
                io.github.velowgaw.velow.modules.Modules.Feature.CROSSHAIR.ordinal():feature.ordinal();
        Textures.draw(g,MODULES,x,y,16,index*32,32,2048);
    }

    /** Pre-rasterized at the same size in every view: a single quad, including the knob. */
    static void pill(DrawContext g,int x,int centerY,boolean on){
        int u=(palette().ordinal()*2+(on?1:0))*34;
        Textures.draw(g,SWITCHES,x,centerY-17,34,u,34,544);
    }

    static void card(DrawContext g,int x,int y,int w,int h,boolean hover,boolean selected){
        var c=palette();
        rounded(g,x,y,w,h,selected?blend(c.border,c.accent,.55f):c.border);
        roundRect(g,x+1,y+1,w-2,h-2,7,selected?blend(c.card,c.accent,.09f):hover?c.hover:c.card);
    }

    static void logo(DrawContext g, int x, int y, int size) {
        Textures.draw(g, LOGO, x, y, size, 0, 128, 128);
    }

    static Text styled(String s) { return Text.literal(s).styled(style -> style.withFont(FONT)); }
    static Text titled(String s) { return Text.literal(s).styled(style -> style.withFont(HEADING)); }
    static Text paged(String s) { return Text.literal(s).styled(style -> style.withFont(PAGE)); }
    static Text numbered(String s) { return Text.literal(s).styled(style -> style.withFont(MONO)); }

    static void heading(DrawContext g, String s, int x, int y) {
        g.drawText(MinecraftClient.getInstance().textRenderer,
                TITLES.get(s).text, x, y, palette().text, false);
    }

    static void titleCenter(DrawContext g,String s,int x,int y,int color) {
        var title=TITLES.get(s);
        g.drawText(MinecraftClient.getInstance().textRenderer,title.text,x-title.width/2,y-4,color,false);
    }

    static void compactTitle(DrawContext g,String text,int x,int y,int available,int color){
        int width=titleWidth(text);
        if(width<=available){titleCenter(g,text,x,y,color);return;}
        float scale=(float)available/width;
        var matrices=g.getMatrices();matrices.push();matrices.scale(scale,scale,1);
        titleCenter(g,text,Math.round(x/scale),Math.round(y/scale),color);
        matrices.pop();
    }
    static void brand(DrawContext g,int x,int y,float scale) {
        int size=Math.round(28*scale),gap=Math.round(5*scale);
        int left=x-(size+gap+Math.round(titleWidth("VelowClient")*scale))/2;
        logo(g,left,y-size/2,size);
        var matrices=g.getMatrices();matrices.push();matrices.scale(scale,scale,1);
        heading(g,"VelowClient",Math.round((left+size+gap)/scale),Math.round(y/scale)-4);
        matrices.pop();
    }

    static void label(DrawContext g, String s, int x, int y, int color) {
        g.drawText(MinecraftClient.getInstance().textRenderer, BODY_TEXT.get(s).text, x, y, color, false);
    }
    static void mono(DrawContext g, String s, int x, int y, int color) {
        g.drawText(MinecraftClient.getInstance().textRenderer, NUMBERS.get(s).text, x, y, color, false);
    }
    static void monoCenter(DrawContext g, String s, int x, int y, int color) {
        var font = MinecraftClient.getInstance().textRenderer;
        var label = NUMBERS.get(s);
        g.drawText(font, label.text, x - label.width / 2, y - 4, color, false);
    }

    static void center(DrawContext g, String s, int x, int y, int color) {
        var font = MinecraftClient.getInstance().textRenderer;
        var label = BODY_TEXT.get(s);
        g.drawText(font, label.text, x - label.width / 2, y - 4, color, false);
    }

    static void fit(DrawContext g, String s, int x, int y, int w, int color) {
        fitText(g,BODY_TEXT.get(s),x,y,w,color);
    }
    static void fitHeading(DrawContext g, String s, int x, int y, int w, int color) {
        fitText(g,TITLES.get(s),x,y,w,color);
    }
    static void pageHeading(DrawContext g, String s, int x, int y, int w, int color) {
        fitText(g,PAGES.get(s),x,y,w,color);
    }
    private static void fitText(DrawContext g, Label label, int x, int y, int w, int color) {
        if (w < 10) return;
        var font = MinecraftClient.getInstance().textRenderer;
        if (label.width <= w) g.drawText(font, label.text, x, y, color, false);
        else {
            if (label.clippedAt != w) {
                var shortened = font.trimToWidth(label.text, Math.max(0,w - BODY_TEXT.get("...").width));
                label.clipped = Language.getInstance().reorder(shortened);
                label.shortenedWidth = font.getWidth(shortened); label.clippedAt = w;
            }
            g.drawText(font, label.clipped, x, y, color, false);
            label(g, "...", x + label.shortenedWidth, y, color);
        }
    }

    @FunctionalInterface interface Painter {
        void draw(DrawContext g, int x, int y, int w, int h, boolean hover);
    }

    static final class Action extends PressableWidget {
        private final Painter painter;
        private final Runnable action;
        private java.util.function.Supplier<String> narration;

        Action(int x, int y, int w, int h, String name, Painter painter, Runnable action) {
            super(x, y, w, h, Text.literal(name));
            this.painter = painter;
            this.action = action;
        }
        Action narration(java.util.function.Supplier<String> value) { narration=value;return this; }
        @Override public void onPress() { action.run(); }

        // Newer vanilla widget renderers compare local mouse input with GUI-space scissors.
        // The menu owns clipping and input conversion, so update hover in menu coordinates here.
        void renderMenu(DrawContext g, int mx, int my) {
            if (!visible) return;
            hovered = isMouseOver(mx,my);
            paint(g);
        }

        // Yarn calls this renderButton in 1.20.1 and 1.20.2, renderWidget thereafter.
        protected void renderButton(DrawContext g, int mx, int my, float delta) {
            paint(g);
        }
        protected void renderWidget(DrawContext g, int mx, int my, float delta) {
            paint(g);
        }
        private void paint(DrawContext g) {
            painter.draw(g, getX(), getY(), getWidth(), getHeight(), isSelected());
            if (isFocused() && !isHovered()) g.drawBorder(getX(), getY(), getWidth(), getHeight(), palette().accent);
        }

        @Override protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            if(narration==null){appendDefaultNarrations(builder);return;}
            var message=getMessage();
            setMessage(Text.literal(narration.get()));
            try{appendDefaultNarrations(builder);}
            finally{setMessage(message);}
        }
    }
}
