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
import net.minecraft.util.Language;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static io.github.velowgaw.velow.VelowClient.*;
import static io.github.velowgaw.velow.ui.Panel.*;

/** Shared lightweight workspace. No decorative VFX, background blur or menu shaders. */
public final class VelowScreen extends Workspace {
    private final Motion motion = new Motion(System.nanoTime());
    private final List<Action> rows = new ArrayList<>();
    private final List<String> descriptions = new ArrayList<>();
    private final List<Action> controls = new ArrayList<>();
    private int scroll, rowCount, stride, lift, slide;
    private String pageTitle, pageSummary;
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
    private List<net.minecraft.text.OrderedText> tooltipLines;

    public VelowScreen(Screen parent) {super(parent,Page.RENDER);}
    @Override boolean closing(){return motion.closing();}
    @Override void navigate(Page target){
        if(target==Page.MODULE){client.setScreen(new HubScreen(this));return;}
        if(target==Page.HUD){client.setScreen(new HudEditorScreen(this));return;}
        if(page!=target || !query.isEmpty()){
            motion.select(target.ordinal(),System.nanoTime());
            select(target);clearAndInit();
        }
    }
    VelowScreen select(Page target){
        page=target;query="";scroll=0;searchFocused=false;return this;
    }
    private String detail(int tier) { return tr("tier." + tier); }

    @Override protected void init() {
        setupWorkspace();
        peerStatus=null;
        pageTitle = !query.isBlank() ? tr("search.results") : page==Page.APPEARANCE?tr("appearance.short"):title(page);
        pageSummary = tr(key(page) + ".summary");
        rows.clear();
        controls.clear();
        descriptions.clear();
        tooltipRow = null;
        int l = layout.left(), t = layout.top(), w = layout.width(), h = layout.height();
        String searchHint = tr("search"), focusedQuery = query + "|";
        searchControl = addDrawableChild(new Action(layout.searchX(),layout.searchY(),layout.searchWidth(),20,searchHint,
                (g,x,y,b,a,over) -> {
                    var c = palette();
                    rounded(g,x,y,b,a,searchFocused ? c.accent : c.border);
                    rounded(g,x + 1,y + 1,b - 2,a - 2,c.card);
                    fit(g,searchFocused ? focusedQuery : query.isEmpty() ? searchHint : query,x + 7,y + 6,b - 14,query.isEmpty() ? c.muted : c.text);
                },() -> { searchFocused = true; setFocused(searchControl); }));
        if (searchFocused) { setFocused(searchControl); searchControl.setFocused(true); }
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
            var action=row(name,desc,i,(g,x,y,b,a,over) -> {
                var c = palette();
                boolean on = available && option.toggle() && SETTINGS.enabled(option);
                surface(g,x,y,b,a,over,false);
                int end = x + b - 12;
                if (option.toggle()) {
                    int cy = y + a / 2;
                    if(available){
                        pill(g,end-34,cy,on);
                        end-=42;
                    }else{
                        center(g,disabled,end-12,cy,c.muted);
                        end-=30;
                    }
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
            if(option.toggle())action.narration(()->name+" · "+(available && SETTINGS.enabled(option)?enabled:disabled));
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
        String animations=tr("animations"),animationHint=tr("animations.desc"),enabled=tr("on"),disabled=tr("off");
        row(animations,animationHint,i,(g,x,y,b,a,over) -> {
            surface(g,x,y,b,a,over,false);
            texts(g,animations,animationHint,x,y,b-48,a);
            pill(g,x+b-40,y+a/2,!LOOK.reducedMotion());
        },() -> { LOOK.toggleMotion(); saved = VelowClient.saveAppearance(); })
                .narration(()->animations+" · "+(LOOK.reducedMotion()?disabled:enabled));
    }

    private Action row(String name,String desc,int i,Painter painter,Runnable click) {
        var action = new Action(layout.body(),layout.rowTop() + i * stride,layout.content(),layout.rowHeight(stride),name,painter,
                () -> { if (!motion.closing()) click.run(); });
        descriptions.add(desc);
        rows.add(action); addDrawableChild(action);
        return action;
    }
    private void texts(DrawContext g,String name,String desc,int x,int y,int available,int h) {
        int pad = 12;
        if (h >= 31) {
            fitHeading(g,name,x + pad,y + h/2 - 11,available - pad - 6,palette().text);
            fit(g,desc,x + pad,y + h/2 + 2,available - pad - 6,palette().muted);
        } else fitHeading(g,name,x + pad,y + (h - 8) / 2,available - pad - 5,palette().text);
    }
    private void surface(DrawContext g,int x,int y,int w,int h,boolean over,boolean selected) {
        card(g,x,y,w,h,over,selected);
    }
    private String value(Option option) {
        int value = SETTINGS.get(option);
        return option == Option.DETAIL ? detail(value) : value == 0 ? tr("off") : value + " FPS";
    }
    private void changed() { BUDGET.reset(); saved = VelowClient.save(); updatePreset(); }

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
        int l=layout.left(),t=layout.top(),w=layout.width(),h=layout.height();
        frame(g,pageTitle,pageSummary);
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
        int peak=0;
        for(int i=0;i<BUDGET.samples();i++)peak=Math.max(peak,BUDGET.fps(i));
        String range=BUDGET.samples()==0?"-- / -- / --":BUDGET.averageFps()+" / "+BUDGET.minimumFps()+" / "+peak;
        monitorLines=new String[]{tr("last")+": "+BUDGET.fps(0)+" FPS",tr("tier")+": "+detail(BUDGET.tier()),
                tr("skipped")+": "+BUDGET.lastSkipped(),tr("filtered")+": "+BUDGET.lastDraws()+" / "+BUDGET.lastSounds(),
                tr("paced")+": "+BUDGET.lastPaced()+" / "+BUDGET.lastSimplified(),tr("monitor.fps_range")+": "+range+" FPS"};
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
            rounded(g,x,y,b,a,available && over?c.hover:c.card);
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
                            client.options.getMaxFps().getValue(),client.options.getEnableVsync().getValue(),client.options.hudHidden,ClientTools.OPTIONS.hud(),captureEnvironment());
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

    private static io.github.velowgaw.velow.CaptureEnvironment captureEnvironment(){
        var loader=net.fabricmc.loader.api.FabricLoader.getInstance();
        var mods=new java.util.TreeMap<String,String>();
        for(var mod:loader.getAllMods())mods.put(mod.getMetadata().getId(),mod.getMetadata().getVersion().getFriendlyString());
        java.nio.file.Path jar=null;
        var container=loader.getModContainer("velowclient").orElse(null);
        if(container!=null){
            try{
                var paths=container.getOrigin().getPaths();
                if(paths.size()==1)jar=paths.get(0);
            }catch(UnsupportedOperationException|SecurityException ignored){}
        }
        return io.github.velowgaw.velow.CaptureEnvironment.capture(captureGl(org.lwjgl.opengl.GL11.GL_VENDOR),
                captureGl(org.lwjgl.opengl.GL11.GL_RENDERER),captureGl(org.lwjgl.opengl.GL11.GL_VERSION),mods,jar);
    }
    private static String captureGl(int property){
        try{org.lwjgl.opengl.GL.getCapabilities();return org.lwjgl.opengl.GL11.glGetString(property);}
        catch(IllegalStateException|SecurityException|LinkageError unavailable){return null;}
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
}
