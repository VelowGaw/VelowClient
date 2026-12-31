package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.Appearance;
import io.github.velowgaw.velow.Badges;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.FrameCapture;
import io.github.velowgaw.velow.RenderBudget;
import io.github.velowgaw.velow.Settings.Option;
import io.github.velowgaw.velow.Settings.Profile;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.util.Language;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static io.github.velowgaw.velow.VelowClient.*;
import static io.github.velowgaw.velow.ui.Panel.*;

/** Shared lightweight workspace. No decorative VFX, background blur or menu shaders. */
public final class VelowScreen extends ScreenBase {
    private enum Page {
        RENDER(0), OPTIMIZER(14), WORLD(5), PLAYERS(2), FRAMES(1), MODULE(10), HUD(3), PRESET(9), APPEARANCE(4), MONITOR(8);
        final int icon;
        Page(int icon) { this.icon = icon; }
    }
    private final Screen parent;
    private final Motion motion = new Motion(System.nanoTime());
    private final List<Action> rows = new ArrayList<>();
    private final List<String> descriptions = new ArrayList<>();
    private final List<Action> controls = new ArrayList<>();
    private final BoundedCache<String,String> labels = new BoundedCache<>(256,k -> I18n.translate("velow." + k));
    private Page page = Page.RENDER;
    private MenuViewport viewport;
    private MenuLayout layout;
    private int scroll, rowCount, stride, lift, slide;
    private boolean saved = true;
    private String preset, widePreset, wideError;
    private Profile activeProfile;
    private String scaleText, pageTitle, pageSummary, fpsText;
    private int displayedFps = -1;
    private String captureStatus;
    private String peerStatus,peerFooter;
    private int lastDetected=-1;
    private String[] monitorLines;
    private String query = "";
    private boolean searchFocused;
    private Action searchControl;
    private Action tooltipRow;
    private long tooltipSince;
    private boolean rendered;
    private String version;
    private int versionWidth;
    private boolean singleLinePreset;
    private Language language;
    private List<net.minecraft.text.OrderedText> tooltipLines;

    public VelowScreen(Screen parent) {
        super(Text.literal("VelowClient"));
        this.parent = parent;
        updatePreset();
    }
    private String tr(String key) { return labels.get(key); }
    private static String key(Enum<?> item) { return item.name().toLowerCase(Locale.ROOT); }
    private String title(Enum<?> item) { return tr(key(item)); }
    private String detail(int tier) { return tr("tier." + tier); }

    @Override protected void init() {
        clearText(); labels.clear();
        peerStatus=null;
        language = Language.getInstance(); updatePreset();
        scaleText = LOOK.uiScale() + "%";
        pageTitle = query.isBlank() ? title(page) : tr("search.results");
        pageSummary = tr(key(page) + ".summary");
        version = VelowClient.gameVersion();
        versionWidth = textRenderer.getWidth(numbered(version));
        viewport = MenuViewport.of(client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),width,height,LOOK.uiScale());
        layout = MenuLayout.of(viewport.width(),viewport.height());
        measurePreset();
        rows.clear();
        controls.clear();
        descriptions.clear();
        tooltipRow = null;
        int l = layout.left(), t = layout.top(), w = layout.width(), h = layout.height(), rail = layout.rail();
        int nav = layout.navStride();
        for (Page p : Page.values()) {
            String name = title(p);
            String caption=p==Page.APPEARANCE && titleWidth(name)>rail-(nav>=21?44:28)?tr("appearance.short"):name;
            addDrawableChild(new Action(l + 8, layout.navY(p.ordinal()), rail - 16, nav - 2, name,
                    (g,x,y,b,a,over) -> {
                        var c = palette();
                        if (p == page || over) box(g,x,y,b,a,p == page ? blend(c.sidebar,c.accent,.16f) : c.hover);
                        if (p == page) g.fill(x,y + 4,x + 2,y + a - 4,c.accent);
                        if (a >= 19) icon(g,p.icon,x + 8,y + (a - 11) / 2,11);
                        fitHeading(g,caption,x + (a >= 19 ? 25 : 8),y + (a - 8) / 2,b - (a >= 19 ? 28 : 12),p == page ? c.text : c.muted);
                    }, () -> {
                        if(motion.closing())return;
                        if(p==Page.MODULE){client.setScreen(new HubScreen(this));return;}
                        if(p==Page.HUD){client.setScreen(new HudEditorScreen(this));return;}
                        if (p != page || !query.isEmpty()) {
                            motion.select(p.ordinal(),System.nanoTime()); page = p; scroll = 0;
                            query = ""; searchFocused = false; clearAndInit();
                        }
                    }));
        }
        addDrawableChild(new Action(l + w - 31,t + 12,20,20,tr("close"),
                (g,x,y,b,a,over) -> {
                    if (over) box(g,x,y,b,a,palette().hover);
                    icon(g,12,x + 5,y + 5,10);
                },this::close));
        String searchHint = tr("search"), focusedQuery = query + "|";
        searchControl = addDrawableChild(new Action(layout.searchX(),layout.searchY(),layout.searchWidth(),20,searchHint,
                (g,x,y,b,a,over) -> {
                    var c = palette();
                    box(g,x,y,b,a,searchFocused ? c.accent : c.border);
                    box(g,x + 1,y + 1,b - 2,a - 2,c.card);
                    fit(g,searchFocused ? focusedQuery : query.isEmpty() ? searchHint : query,x + 7,y + 6,b - 14,query.isEmpty() ? c.muted : c.text);
                },() -> { searchFocused = true; setFocused(searchControl); }));
        if (searchFocused) { setFocused(searchControl); searchControl.setFocused(true); }
        int scaleX = l + 8, scaleWidth = rail - 16, scaleY = layout.scaleY();
        var smaller = addDrawableChild(new Action(scaleX,scaleY,22,22,tr("scale.smaller"),
                (g,x,y,b,a,over) -> center(g,"−",x + b / 2,y + a / 2,
                        LOOK.uiScale() == Appearance.MIN_UI_SCALE ? palette().border : over ? palette().text : palette().muted),
                () -> resizeMenu(LOOK.uiScale() - 10)));
        smaller.active = LOOK.uiScale() > Appearance.MIN_UI_SCALE;
        addDrawableChild(new Action(scaleX + 22,scaleY,scaleWidth - 44,22,tr("scale.reset"),
                (g,x,y,b,a,over) -> monoCenter(g,scaleText,x + b / 2,y + a / 2,over ? palette().text : palette().muted),
                () -> resizeMenu(Appearance.DEFAULT_UI_SCALE)));
        var larger = addDrawableChild(new Action(scaleX + scaleWidth - 22,scaleY,22,22,tr("scale.larger"),
                (g,x,y,b,a,over) -> center(g,"+",x + b / 2,y + a / 2,
                        LOOK.uiScale() == Appearance.MAX_UI_SCALE ? palette().border : over ? palette().text : palette().muted),
                () -> resizeMenu(LOOK.uiScale() + 10)));
        larger.active = LOOK.uiScale() < Appearance.MAX_UI_SCALE;
        String reset=labelWidth(tr("reset"))>78?tr("reset.short"):tr("reset");
        addDrawableChild(new Action(l + w - 96,t + h - 23,84,20,tr("reset"),
                (g,x,y,b,a,over) -> center(g,reset,x+b/2,y+a/2,over ? palette().text : palette().muted),
                () -> {
                    // Reset never silently opts a player back into badge sharing.
                    SETTINGS.apply(Profile.VANILLA); LOOK.reset();
                    BUDGET.reset(); saved = VelowClient.save() & VelowClient.saveAppearance(); updatePreset();
                    clearAndInit();
                }));
        if (!query.isBlank()) options(Option.values());
        else switch (page) {
            case RENDER -> options(Option.DETAIL,Option.PARTICLES,Option.BURSTS,Option.DEBRIS,Option.ITEMS,Option.WEATHER,Option.SHADOWS);
            case OPTIMIZER -> options(Option.CHUNKS,Option.DROPS,Option.STACKS,Option.CARTS,Option.STANDS,Option.PROJECTILES,Option.SOUNDS);
            case WORLD -> options(Option.CLOUDS,Option.SIGNS,Option.SPAWNERS,Option.BLOCKS,Option.DECOR,Option.BEHIND);
            case PLAYERS -> options(Option.CROWD,Option.GEAR,Option.MARKS,Option.BADGES,Option.NAMETAG_SIDE,Option.TAB_SIDE);
            case FRAMES -> options(Option.TARGET,Option.GAME,Option.MENU,Option.BACKGROUND);
            case PRESET -> profiles();
            case APPEARANCE -> appearance();
            case MONITOR -> {rowCount=0;stride=1;prepareMonitor();}
        }
        scroll = layout.scroll(scroll,rowCount,stride);
        if (rowCount * stride > layout.viewport()) {
            addDrawableChild(new Action(l + w - 138,t + h - 23,18,20,tr("scroll.up"),
                    (g,x,y,b,a,over) -> center(g,"^",x + b / 2,y + a / 2,over ? palette().text : palette().muted),
                    () -> scrollBy(-stride * 2)));
            addDrawableChild(new Action(l + w - 118,t + h - 23,18,20,tr("scroll.down"),
                    (g,x,y,b,a,over) -> center(g,"v",x + b / 2,y + a / 2,over ? palette().text : palette().muted),
                    () -> scrollBy(stride * 2)));
        }
        for (var child : children()) if (child instanceof Action action && !rows.contains(action)) controls.add(action);
        placeRows();
    }

    private void placeRows() {
        for (int i = 0; i < rows.size(); i++) rows.get(i).setY(layout.rowTop() + i * stride - scroll);
    }

    private void scrollBy(int pixels) {
        scroll = layout.scroll(scroll + pixels,rowCount,stride); placeRows();
    }

    private void beginRows(int count) { rowCount = count; stride = layout.stride(count); }

    private void options(Option... options) {
        options = Arrays.stream(options).filter(o -> SettingsSearch.matches(query,title(o),tr(key(o) + ".desc"))).toArray(Option[]::new);
        beginRows(options.length);
        for (int i = 0; i < options.length; i++) {
            Option option = options[i];
            boolean available = VelowClient.supports(option);
            String name = title(option), desc = available ? tr(key(option) + ".desc") : tr("unavailable");
            String enabled = tr("on"), disabled = available ? tr("off") : "N/A";
            row(name,desc,i,(g,x,y,b,a,over) -> {
                var c = palette();
                boolean on = available && option.toggle() && SETTINGS.enabled(option);
                surface(g,x,y,b,a,over,on);
                int end = x + b - 10;
                if (option.toggle()) {
                    int cy = y + a / 2;
                    box(g,end - 27,cy - 7,27,14,on ? c.accent : c.border);
                    box(g,end - (on ? 11 : 24),cy - 4,8,8,on ? c.sidebar : c.muted);
                    end -= 36;
                    center(g,on ? enabled : disabled,end - 12,cy,on ? c.accent : c.muted);
                    end -= 31;
                } else {
                    box(g,end - 59,y + (a - 18) / 2,59,18,c.hover);
                    if (option.position()) {
                        boolean left = SETTINGS.get(option) == 1;
                        logo(g,left ? end - 55 : end - 14,y + (a - 10) / 2,10);
                        center(g,tr(left ? "left" : "right"),left ? end - 24 : end - 36,y + a / 2,c.text);
                    } else if (option == Option.DETAIL) center(g,value(option),end - 29,y + a / 2,c.text);
                    else monoCenter(g,value(option),end - 29,y + a / 2,c.text);
                    end -= 66;
                }
                texts(g,name,desc,x,y,end - x,a);
            },() -> { if (available) { SETTINGS.step(option,hasShiftDown() ? -1 : 1); changed(); } });
        }
    }

    private void profiles() {
        beginRows(Profile.values().length);
        int i = 0;
        for (Profile p : Profile.values()) {
            String name = title(p), description = tr(key(p) + ".desc");
            row(name,description,i++,(g,x,y,b,a,over) -> {
                boolean selected = activeProfile == p;
                surface(g,x,y,b,a,over,selected);
                texts(g,name,description,x,y,b - 34,a);
                if (selected) icon(g,13,x + b - 24,y + (a - 12) / 2,12);
            },() -> { SETTINGS.apply(p); changed(); });
        }
    }

    private void appearance() {
        beginRows(Appearance.Theme.values().length + 1);
        int i = 0;
        for (var theme : Appearance.Theme.values()) {
            String name = tr("theme." + key(theme));
            row(name,tr("appearance.preview"),i++,(g,x,y,b,a,over) -> {
                boolean selected = LOOK.theme() == theme;
                surface(g,x,y,b,a,over,selected);
                box(g,x + 10,y + (a - 15) / 2,24,15,theme.sidebar);
                box(g,x + 14,y + (a - 7) / 2,7,7,theme.accent);
                fitHeading(g,name,x + 42,y + (a - 8) / 2,b - 68,palette().text);
                if (selected) icon(g,13,x + b - 24,y + (a - 12) / 2,12);
            },() -> { LOOK.theme(theme); saved = VelowClient.saveAppearance(); });
        }
        row(tr("animations"),tr("animations.desc"),i,(g,x,y,b,a,over) -> {
            surface(g,x,y,b,a,over,false);
            texts(g,tr("animations"),tr("animations.desc"),x,y,b - 52,a);
            center(g,tr(LOOK.reducedMotion() ? "off" : "on"),x + b - 28,y + a / 2,palette().accent);
        },() -> { LOOK.toggleMotion(); saved = VelowClient.saveAppearance(); });
    }

    private void row(String name,String desc,int i,Painter painter,Runnable click) {
        var action = new Action(layout.body(),layout.rowTop() + i * stride,layout.content(),stride - 3,name,painter,
                () -> { if (!motion.closing()) click.run(); });
        descriptions.add(desc);
        rows.add(action); addDrawableChild(action);
    }
    private void texts(DrawContext g,String name,String desc,int x,int y,int available,int h) {
        int pad = 12;
        if (h >= 32) {
            fitHeading(g,name,x + pad,y + 7,available - pad - 6,palette().text);
            fit(g,desc,x + pad,y + 20,available - pad - 6,palette().muted);
        } else fitHeading(g,name,x + pad,y + (h - 8) / 2,available - pad - 5,palette().text);
    }
    private void surface(DrawContext g,int x,int y,int w,int h,boolean over,boolean selected) {
        var c = palette();
        box(g,x,y,w,h,c.border);
        box(g,x + 1,y + 1,w - 2,h - 2,selected ? blend(c.card,c.accent,.07f) : over ? c.hover : c.card);
    }
    private String value(Option option) {
        int value = SETTINGS.get(option);
        return option == Option.DETAIL ? detail(value) : value == 0 ? tr("off") : value + " FPS";
    }
    private void changed() { BUDGET.reset(); saved = VelowClient.save(); updatePreset(); }
    private void resizeMenu(int size) {
        if (motion.closing()) return;
        LOOK.uiScale(size); saved = VelowClient.saveAppearance(); clearAndInit();
    }
    private void updatePreset() {
        activeProfile = null;
        for (Profile p : Profile.values()) if (SETTINGS.matches(p)) activeProfile = p;
        preset = activeProfile == null ? tr("custom") : title(activeProfile);
        widePreset = " • " + preset;
        wideError = " • " + tr("error");
        if(layout!=null)measurePreset();
    }
    private void measurePreset(){singleLinePreset=layout.rail()>100 && labelWidth(saved?widePreset:wideError)<=layout.rail()-27-versionWidth;}

    @Override public void render(DrawContext g,int mx,int my,float delta) {
        if (language != Language.getInstance()) clearAndInit();
        Textures.batch(g,() -> paintMenu(g,mx,my,delta));
    }

    private void paintMenu(DrawContext g,int mx,int my,float delta) {
        mx = (int)Math.floor(viewport.localX(mx)); my = (int)Math.floor(viewport.localY(my));
        var c = palette();
        long now = System.nanoTime();
        // Start on the first visible frame, not before cold font loading/init consumes the animation.
        if (!rendered) { if (!motion.closing()) motion.open(now); rendered = true; }
        double visibility = LOOK.reducedMotion() ? 1 : motion.visibility(now);
        lift = LOOK.reducedMotion() ? 0 : (int)Math.round(24 * (1 - visibility));
        slide = LOOK.reducedMotion() ? 0 : motion.slide(now);
        g.fill(0,0,width,height,alpha(c.background,(int)(150 * visibility)));
        var matrices = g.getMatrices(); canvas(g,lift);
        int l = layout.left(),t = layout.top(),w = layout.width(),h = layout.height(),rail = layout.rail();
        box(g,l - 1,t - 1,w + 2,h + 2,c.border);
        box(g,l,t,w,h,c.background);
        box(g,l,t,rail,h,c.sidebar);
        g.fill(l + rail,t,l + rail + 1,t + h,c.border);
        logo(g,l+12,t+(layout.categories()?13:6),22);
        heading(g,rail>100?"VelowClient":"Velow",l+40,t+(layout.categories()?15:13));
        if(layout.categories()){
            mono(g,"2.0",l+40,t+30,c.muted);
            label(g,tr("category.performance"),l+12,layout.navTop()-13,c.muted);
            label(g,tr("category.system"),l+12,layout.navY(Page.APPEARANCE.ordinal())-13,c.muted);
        }
        fitHeading(g,pageTitle,layout.body() + 1,t + 13,
                layout.wideHeader() ? layout.searchX() - layout.body() - 10 : layout.content() - 30,c.text);
        if (layout.wideHeader()) fit(g,pageSummary,layout.body() + 1,t + 38,layout.content() - 8,c.muted);
        box(g,layout.fpsX(),layout.searchY(),62,20,c.border);
        box(g,layout.fpsX() + 1,layout.searchY() + 1,60,18,c.card);
        int fps = client.getCurrentFps();
        if (fpsText == null || displayedFps != fps) { displayedFps = fps; fpsText = fps + " FPS"; }
        monoCenter(g,fpsText,layout.fpsX() + 31,layout.searchY() + 10,c.muted);
        g.fill(l + rail,t + 56,l + w,t + 57,c.border);
        g.fill(l + rail,t + h - 26,l + w,t + h - 25,c.border);
        box(g,l + 7,t + h - 32,rail - 14,26,c.border);
        box(g,l + 8,t + h - 31,rail - 16,24,c.background);
        box(g,l + 7,layout.scaleY() - 1,rail - 14,24,c.border);
        box(g,l + 8,layout.scaleY(),rail - 16,22,c.background);
        g.fill(l + 13,t + h - 22,l + 16,t + h - 19,saved ? c.positive : 0xffedb4a9);
        if (singleLinePreset) {
            mono(g,version,l + 21,t + h - 22,c.text);
            fit(g,saved ? widePreset : wideError,l + 21 + versionWidth,t + h - 22,rail - 27 - versionWidth,c.muted);
        } else {
            mono(g,version,l + 21,t + h - 26,c.text);
            fit(g,saved ? preset : tr("error"),l + 21,t + h - 15,rail - 27,c.muted);
        }
        for (var button : controls)
            button.renderMenu(g,mx,my - lift);

        matrices.pop();
        // Clip in untransformed GUI coordinates: older and newer engines differ in matrix-aware scissors.
        g.enableScissor(viewport.screenLeft(layout.body()),viewport.screenTop(layout.rowTop() + lift),
                viewport.screenRight(layout.body() + layout.content()),viewport.screenBottom(layout.rowBottom() + lift));
        canvas(g,lift + slide);
        int rowMouseX = layout.containsRows(mx,my - lift) ? mx : Integer.MIN_VALUE;
        for (var row : rows) {
            if (row.getY() + row.getHeight() > layout.rowTop() && row.getY() < layout.rowBottom())
                row.renderMenu(g,rowMouseX,my - lift - slide);
        }
        if (page == Page.MONITOR && query.isBlank()) monitor(g);
        if (!query.isBlank() && rowCount == 0) fit(g,tr("search.empty"),layout.body() + 8,layout.rowTop() + 12,layout.content() - 16,c.muted);
        matrices.pop(); g.disableScissor();
        canvas(g,lift);
        if (rowCount * stride > layout.viewport()) {
            int thumb = Math.max(12,layout.viewport() * layout.viewport() / (rowCount * stride));
            int y = layout.rowTop() + (layout.viewport() - thumb) * scroll / Math.max(1,rowCount * stride - layout.viewport());
            g.fill(l + w - 7,y,l + w - 5,y + thumb,c.border);
        }
        if(page!=Page.MONITOR || !query.isBlank()){
            String footer = page == Page.PLAYERS ? peerFooter() : tr("workspace.local");
            fit(g,footer,layout.body() + 1,t + h - 16,layout.footerWidth(),c.muted);
        }
        matrices.pop();
        Action pointed = null;
        int pointedIndex = -1;
        if (!motion.closing() && layout.containsRows(mx,my - lift)) {
            // Clipped rows are not rendered, so their cached hover flag can be stale after scrolling.
            for (int i = 0; i < rows.size(); i++) if (rows.get(i).isMouseOver(mx,my - lift - slide)) {
                pointed = rows.get(i); pointedIndex = i;
                break;
            }
        }
        if (pointed != tooltipRow) { tooltipRow = pointed; tooltipSince = now; tooltipLines = null; }
        if (pointed != null && now - tooltipSince >= 600_000_000L) {
            canvas(g,0);
            if (tooltipLines == null) tooltipLines = textRenderer.wrapLines(styled(descriptions.get(pointedIndex)),Math.min(230,Math.max(80,viewport.width() - 32)));
            var lines = tooltipLines;
            int tw = Math.min(246,viewport.width() - 16),th = lines.size() * 11 + 14;
            int tx = Math.max(8,Math.min(mx + 12,viewport.width() - tw - 8));
            int ty = my + 17 + th < viewport.height() ? my + 17 : Math.max(8,my - th - 8);
            box(g,tx - 1,ty - 1,tw + 2,th + 2,c.border);
            box(g,tx,ty,tw,th,c.sidebar);
            for (int line = 0; line < lines.size(); line++)
                g.drawText(textRenderer,lines.get(line),tx + 8,ty + 7 + line * 11,c.text,false);
            matrices.pop();
        }
    }

    private void canvas(DrawContext g,int offset) {
        var matrices = g.getMatrices(); matrices.push();
        matrices.scale((float)viewport.scaleX(),(float)viewport.scaleY(),1);
        matrices.translate(0,offset,0);
    }

    @Override public boolean mouseClicked(double x,double y,int button) {
        if (motion.closing()) return true;
        x = viewport.localX(x);
        double localY = viewport.localY(y) - lift;
        searchFocused = searchControl.isMouseOver(x,localY);
        if (x >= layout.body()) {
            if (localY < layout.rowTop() || localY >= layout.rowBottom()) {
                // Header controls remain available, but clipped rows must never receive invisible clicks.
                for (var a : controls) if (a.mouseClicked(x,localY,button)) return true;
                return false;
            }
            localY -= slide;
            for (var row : rows) if (row.mouseClicked(x,localY,button)) return true;
            return false;
        }
        return super.mouseClicked(x,localY,button);
    }
    protected boolean wheel(double x,double y,double amount) {
        x = viewport.localX(x);
        double localY = viewport.localY(y) - lift;
        if (motion.closing() || !layout.containsRows(x,localY)) return false;
        scrollBy(-(int)Math.round(amount * 26));
        return true;
    }
    @Override protected boolean type(int codepoint) {
        if (!searchFocused || !searchControl.isFocused() || motion.closing()) return false;
        if (!Character.isISOControl(codepoint) && query.length() < 80) {
            query += new String(Character.toChars(codepoint)); scroll = 0; clearAndInit();
        }
        return true;
    }
    @Override protected boolean searchKey(int key) {
        if (!searchFocused || !searchControl.isFocused() || motion.closing()) return false;
        if (key == 259) { // Logical Backspace; ScreenBase adapts native SDL input.
            if (!query.isEmpty()) query = query.substring(0,query.offsetByCodePoints(query.length(),-1));
            scroll = 0; clearAndInit(); return true;
        }
        if (key == 256 || key == 257 || key == 335) {
            if (key == 256) { query = ""; scroll = 0; }
            searchFocused = false; clearAndInit(); return true;
        }
        return false;
    }

    private String peerFooter(){
        String status=Badges.status();int n=Badges.detected();
        if(n!=lastDetected || !status.equals(peerStatus)){
            lastDetected=n;peerStatus=status;
            peerFooter=switch(status){
                case "badges.nearby"->n==0?tr("badges.none"):n+" "+tr(status);
                case "badges.active"->n+" "+tr(status);
                default->tr(status);
            };
        }
        return peerFooter;
    }
    private void prepareMonitor(){
        // Menu frames pause the gameplay sampler. Format once, including on returning from a child screen.
        var timings=BUDGET.timings();
        String frameTime=timings.sampledFrames()==0?"-- / -- / --":milliseconds(timings.medianNanos())+" / "+
                milliseconds(timings.p95Nanos())+" / "+milliseconds(timings.p99Nanos());
        monitorLines=new String[]{tr("last")+": "+BUDGET.fps(0)+" FPS",tr("tier")+": "+detail(BUDGET.tier()),
                tr("skipped")+": "+BUDGET.lastSkipped(),tr("filtered")+": "+BUDGET.lastDraws()+" / "+BUDGET.lastSounds(),
                tr("paced")+": "+BUDGET.lastPaced()+" / "+BUDGET.lastSimplified(),tr("frame_time")+": "+frameTime+" ms"};
        var capture=BUDGET.capture();
        boolean available=client.player!=null || capture.state()!=FrameCapture.State.IDLE;
        String action=switch(capture.state()){
            case IDLE -> tr(available?"capture.start":"capture.world");
            case RECORDING -> tr("capture.cancel")+" · "+capture.seconds()+"/60 s";
            case FULL -> tr("capture.full");
            case CHANGED -> tr("capture.changed");
            case COMPLETE -> tr("capture.save");
        };
        int w=Math.min(156,layout.content()-90);
        var control=new Action(layout.body(),layout.top()+layout.height()-23,w,20,action,(g,x,y,b,a,over)->{
            var c=palette();
            box(g,x,y,b,a,available?blend(c.card,c.accent,over?.48f:.22f):c.card);
            compactTitle(g,action,x+b/2,y+10,b-10,available?c.text:c.muted);
            if(captureStatus!=null)fit(g,captureStatus,x+b+7,y+6,layout.content()-b-100,c.muted);
        },this::captureAction);
        control.active=available;addDrawableChild(control);
    }
    private void captureAction(){
        var capture=BUDGET.capture();captureStatus=null;
        switch(capture.state()){
            case IDLE -> {
                if(client.player==null)return;
                try{
                    capture.start(SETTINGS,version,client.getWindow().getFramebufferWidth(),client.getWindow().getFramebufferHeight(),
                            client.options.getMaxFps().getValue(),client.options.getEnableVsync().getValue(),client.options.hudHidden,ClientTools.OPTIONS.hud());
                }catch(IllegalArgumentException badMetadata){captureStatus=tr("error");break;}
                captureStatus=tr("capture.play");
            }
            case RECORDING,FULL,CHANGED -> capture.discard();
            case COMPLETE -> {
                try{
                    capture.save(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("velow-frames"));
                    captureStatus=tr("capture.saved");
                }catch(java.io.IOException | SecurityException failure){captureStatus=tr("error");}
            }
        }
        clearAndInit();
    }
    private void monitor(DrawContext g) {
        var c = palette();
        int x = layout.body(),y = layout.rowTop(),w = layout.content(),h = layout.viewport();
        box(g,x,y,w,h,c.card);
        int chartHeight = Math.max(22,h - 114),base = y + 12 + chartHeight;
        int count = BUDGET.samples(),peak = 1;
        for (int i = 0; i < count; i++) peak = Math.max(peak,BUDGET.fps(i));
        for (int i = 0; i < 4; i++) g.fill(x + 12,base - i * chartHeight / 3,x + w - 12,base - i * chartHeight / 3 + 1,c.hover);
        for (int i = 0; i < count; i++) {
            int x2 = x + w - 12 - i * (w - 24) / RenderBudget.HISTORY;
            int x1 = x + w - 12 - (i + 1) * (w - 24) / RenderBudget.HISTORY;
            int bar = Math.max(1,BUDGET.fps(i) * chartHeight / peak);
            g.fill(x1 + 1,base - bar,x2,base,i == 0 ? c.positive : alpha(c.accent,170));
        }
        if (count == 0) fit(g,tr("empty"),x + 12,y + 14,w - 24,c.muted);
        for(int i=0;i<monitorLines.length;i++)fit(g,monitorLines[i],x+12,base+10+14*i,w-24,i==0 || i==5?c.text:c.muted);
    }
    private static String milliseconds(long nanos) {
        long tenths = nanos / 100_000;
        return tenths / 10 + "." + tenths % 10;
    }
    @Override public boolean shouldCloseOnEsc() { return false; }
    public void toggle() {
        if (LOOK.reducedMotion()) { client.setScreen(parent); return; }
        motion.toggle(System.nanoTime());
    }
    @Override public void close() { if (!motion.closing()) toggle(); }
    @Override public void tick() {
        if (motion.finished(System.nanoTime()) && client.currentScreen == this) client.setScreen(parent);
    }
    @Override public boolean shouldPause() { return parent != null && parent.shouldPause(); }
}
