package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.RenderBudget;
import io.github.velowgaw.velow.Settings.Option;
import io.github.velowgaw.velow.Settings.Profile;
import io.github.velowgaw.velow.VelowClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;

import java.util.Locale;

import static io.github.velowgaw.velow.VelowClient.BUDGET;
import static io.github.velowgaw.velow.VelowClient.SETTINGS;
import static io.github.velowgaw.velow.ui.Panel.*;

public final class VelowScreen extends ScreenBase {
    private enum Page {
        RENDER(0), OPTIMIZER(14), WORLD(5), FRAMES(1), PROFILES(2), MONITOR(3);
        final int icon;
        Page(int icon) { this.icon = icon; }
    }
    private static final int[] PROFILE_ICONS = {0, 14, 15, 9, 10};
    private final Screen parent;
    private Page page = Page.RENDER;
    private int left, top, w, h, rail, body, content, gap;
    private boolean saved = true;
    private String preset;

    public VelowScreen(Screen parent) {
        super(Text.literal("VelowClient"));
        this.parent = parent;
        updatePreset();
    }

    public static ClickableWidget launcher(MinecraftClient client, Screen parent) {
        var button = new Action(6, 6, 78, 20, "VelowClient", (g, x, y, w, h, over) -> {
            box(g, x, y, w, h, over ? BLUE : 0xf0121927);
            logo(g, x + 4, y + 3, 14);
            center(g, "VelowClient", x + 47, y + 10, TEXT);
        }, () -> client.setScreen(new VelowScreen(parent)));
        button.setTooltip(Tooltip.of(Text.translatable("key.velowclient.open")));
        return button;
    }

    private static String tr(String key) { return I18n.translate("velow." + key); }
    private static String key(Enum<?> item) { return item.name().toLowerCase(Locale.ROOT); }
    private static String title(Enum<?> item) { return tr(key(item)); }
    private static String detail(int tier) { return tr("tier." + tier); }

    @Override protected void init() {
        w = Math.min(530, width - 16);
        h = Math.min(282, height - 12);
        left = (width - w) / 2;
        top = (height - h) / 2;
        rail = w >= 430 ? 114 : 83;
        gap = w >= 430 ? 12 : 6;
        body = left + rail + gap;
        content = w - rail - 2 * gap;
        int line = Math.min(30, (h - 90) / 6);
        for (Page p : Page.values()) {
            addDrawableChild(new Action(left + 6, top + 43 + p.ordinal() * line, rail - 12, line - 2, title(p),
                    (g,x,y,b,a,over) -> {
                        if (p == page || over) box(g, x, y, b, a, p == page ? BLUE : OVER);
                        icon(g, p.icon, x + 5, y + a / 2 - 5, 11);
                        fit(g, title(p), x + 19, y + a / 2 - 4, b - 20, p == page ? TEXT : MUTED);
                    }, () -> { if (p != page) { page = p; clearAndInit(); } }));
        }
        addDrawableChild(new Action(left + w - gap - 18, top + 10, 18, 18, tr("close"),
                (g,x,y,b,a,over) -> {
                    if (over) box(g,x,y,b,a,OVER);
                    icon(g, 12, x + 4, y + 4, 10);
                }, this::close));
        switch (page) {
            case RENDER -> options(Option.DETAIL, Option.PARTICLES, Option.ITEMS, Option.WEATHER, Option.SHADOWS);
            case OPTIMIZER -> options(Option.DROPS, Option.CARTS, Option.STANDS, Option.PROJECTILES, Option.SOUNDS);
            case WORLD -> options(Option.CLOUDS, Option.SIGNS, Option.SPAWNERS, Option.DECOR, Option.BEHIND);
            case FRAMES -> options(Option.TARGET, Option.GAME, Option.MENU, Option.BACKGROUND);
            case PROFILES -> profiles();
            case MONITOR -> { }
        }
    }

    private void options(Option... options) {
        int stride = (h - 44) / options.length;
        for (int i = 0; i < options.length; i++) {
            Option option = options[i];
            int icon = switch (option) {
                case DETAIL, STANDS -> 2;
                case PARTICLES, SPAWNERS -> 4;
                case ITEMS, DROPS, DECOR -> 5;
                case WEATHER, CLOUDS -> 6;
                case SHADOWS, BEHIND -> 7;
                case TARGET, PROJECTILES -> 8;
                case GAME -> 1;
                case MENU, SIGNS -> 10;
                case BACKGROUND -> 11;
                case SOUNDS -> 3;
                case CARTS -> 14;
            };
            row(option, icon, i, stride, () -> {
                SETTINGS.step(option, hasShiftDown() ? -1 : 1);
                changed();
            });
        }
    }

    private void profiles() {
        for (Profile p : Profile.values()) {
            row(p, PROFILE_ICONS[p.ordinal()], p.ordinal(), (h - 44) / Profile.values().length, () -> {
                SETTINGS.apply(p);
                changed();
            });
        }
    }

    private void row(Enum<?> item, int sprite, int index, int stride, Runnable click) {
        String name = title(item), desc = tr(key(item) + ".desc");
        Action action = new Action(body, top + 38 + index * stride, content, stride - 4, name,
                (g,x,y,b,a,over) -> {
                    int mid = y + a / 2;
                    boolean selected = item instanceof Profile p && SETTINGS.matches(p);
                    box(g, x, y, b, a, selected ? BLUE : over ? 0xff485f84 : LINE);
                    box(g, x + 1, y + 1, b - 2, a - 2, over ? OVER : selected ? 0xff1e315d : CARD);
                    int offset = b >= 280 ? 39 : 8;
                    if (b >= 280) {
                        box(g, x + 8, mid - 11, 22, 22, 0xff2a3751);
                        icon(g, sprite, x + 12, mid - 7, 14);
                    }
                    int end = x + b - 8;
                    if (item instanceof Option opt && opt.toggle()) {
                        boolean on = SETTINGS.enabled(opt);
                        box(g, end - 23, mid - 6, 23, 12, on ? BLUE : 0xff48546a);
                        box(g, end - (on ? 10 : 21), mid - 4, 8, 8, TEXT);
                        end -= 30;
                    } else if (item instanceof Option opt) {
                        box(g, end - 53, mid - 9, 53, 18, over ? BLUE : 0xff2b3a57);
                        center(g, value(opt), end - 26, mid, TEXT);
                        end -= 60;
                    } else if (selected) {
                        box(g, end - 18, mid - 9, 18, 18, BLUE);
                        icon(g, 13, end - 15, mid - 6, 12);
                        end -= 24;
                    }
                    fit(g, name, x + offset, mid - 10, end - x - offset, TEXT);
                    fit(g, desc, x + offset, mid + 2, end - x - offset, MUTED);
                }, click);
        int controls = item instanceof Option opt ? (opt.toggle() ? 30 : 60) : 24;
        if (textRenderer.getWidth(styled(desc)) > content - (content >= 280 ? 39 : 8) - 8 - controls) {
            action.setTooltip(Tooltip.of(styled(desc)));
            delay(action);
        }
        addDrawableChild(action);
    }

    private String value(Option option) {
        int value = SETTINGS.get(option);
        if (option == Option.DETAIL) return detail(value);
        return value == 0 ? tr("off") : value + " FPS";
    }

    private void changed() {
        BUDGET.reset();
        saved = VelowClient.save();
        updatePreset();
    }

    private void updatePreset() {
        preset = tr("custom");
        for (Profile p : Profile.values()) if (SETTINGS.matches(p)) preset = title(p);
    }

    @Override public void render(DrawContext g, int mx, int my, float delta) {
        backdrop(g, delta);
        g.fillGradient(0, 0, width, height, 0xb50b1327, 0xd0070a16);
        box(g, left - 1, top - 1, w + 2, h + 2, LINE);
        box(g, left, top, w, h, 0xff101621);
        box(g, left, top, rail, h, 0xff161e2d);
        g.fill(left + rail, top + 1, left + rail + 1, top + h - 1, LINE);
        logo(g, left + 10, top + 10, 18);
        label(g, rail < 100 ? "Velow" : "VelowClient", left + 32, top + 15, TEXT);
        g.fill(left + 8, top + 37, left + rail - 8, top + 38, LINE);
        label(g, title(page), body + 2, top + 15, TEXT);
        int right = left + w - gap;
        box(g, right - 81, top + 10, 57, 18, CARD);
        center(g, client.getCurrentFps() + " FPS", right - 53, top + 19, TEAL);
        int bottom = top + h - 41;
        g.fill(left + 8, bottom, left + rail - 8, bottom + 1, LINE);
        label(g, tr("profile"), left + 11, bottom + 8, MUTED);
        fit(g, saved ? preset : tr("error"), left + 11, bottom + 21, rail - 15, saved ? TEAL : 0xffff8787);
        if (page == Page.MONITOR) monitor(g);
        for (var child : children()) {
            if (child instanceof ClickableWidget button) button.render(g, mx, my, delta);
        }
    }

    private void monitor(DrawContext g) {
        int x = body, y = top + 38, b = content, a = h - 48;
        box(g, x, y, b, a, CARD);
        label(g, tr("history"), x + 10, y + 10, TEXT);
        int count = BUDGET.samples(), peak = 1;
        int base = y + a - 82;
        for (int i = 0; i < count; i++) peak = Math.max(peak, BUDGET.fps(i));
        for (int i = 0; i < 4; i++) {
            int line = base - i * (a - 112) / 3;
            g.fill(x + 10, line, x + b - 10, line + 1, LINE);
        }
        if (count == 0) fit(g, tr("empty"), x + 12, y + (a - 56) / 2, b - 24, MUTED);
        for (int i = 0; i < count; i++) {
            int x2 = x + b - 10 - i * (b - 20) / RenderBudget.HISTORY;
            int x1 = x + b - 10 - (i + 1) * (b - 20) / RenderBudget.HISTORY;
            int height = Math.max(1, BUDGET.fps(i) * (a - 112) / peak);
            g.fill(x1 + 1, base - height, x2, base, i == 0 ? TEAL : BLUE);
        }
        label(g, tr("last") + ": " + BUDGET.fps(0) + " FPS", x + 10, base + 9, TEXT);
        label(g, tr("tier") + ": " + detail(BUDGET.tier()), x + 10, base + 24, MUTED);
        label(g, tr("skipped") + ": " + BUDGET.lastSkipped(), x + 10, base + 39, MUTED);
        label(g, tr("filtered") + ": " + BUDGET.lastDraws() + " / " + BUDGET.lastSounds(), x + 10, base + 54, TEAL);
    }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (VelowClient.isMenuKey(key, scan)) { close(); return true; }
        return super.keyPressed(key, scan, modifiers);
    }
    @Override public void close() { client.setScreen(parent); }
    @Override public boolean shouldPause() { return parent != null && parent.shouldPause(); }
}
