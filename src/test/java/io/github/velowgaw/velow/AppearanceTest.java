package io.github.velowgaw.velow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;

class AppearanceTest {
    @Test void themesRoundTripAndNeverAffectProfiles(@TempDir Path root) throws Exception {
        var path = root.resolve("appearance.properties");
        var look = Appearance.load(path);
        assertEquals(Appearance.Theme.SLATE,look.theme());
        assertFalse(look.reducedMotion());
        for (var theme : Appearance.Theme.values()) {
            look.theme(theme); look.save(path);
            var restored = Appearance.load(path);
            assertEquals(theme,restored.theme());
            var config = new Settings();
            for (var profile : Settings.Profile.values()) { config.apply(profile); assertEquals(theme,look.theme()); }
        }
        look.toggleMotion(); look.save(path);
        assertTrue(Appearance.load(path).reducedMotion());
        Files.writeString(path,"THEME=missing\nEFFECTS=broken\n");
        assertEquals(Appearance.Theme.SLATE,Appearance.load(path).theme());
    }

    @Test void allThemesHaveReadableTextAndModerateBackgrounds() {
        for (var theme : Appearance.Theme.values()) {
            assertTrue(contrast(theme.text,theme.card) >= 4.5,theme.name());
            assertTrue(contrast(theme.muted,theme.card) >= 4.5,theme.name());
            for (int shift : new int[]{0,8,16}) {
                int component = theme.background >> shift & 255;
                assertTrue(component >= (theme==Appearance.Theme.SLATE?15:18) && component <= 90,theme.name());
            }
        }
    }
    @Test void flatDarkSlateKeepsTextLegibleAndResetIndependentOfSharing() {
        var theme = Appearance.Theme.SLATE;
        assertEquals(0xff0f1115,theme.background);
        assertEquals(0xff12151b,theme.sidebar); assertEquals(0xff161920,theme.card);
        assertEquals(0xff292b32,theme.border); assertEquals(0xfff1f5f9,theme.text);
        assertEquals(0xff64748b,theme.inactive()); assertEquals(0xff38bdf8,theme.accent);
        assertEquals(theme.accent,theme.positive);
        assertTrue(contrast(theme.inactive(),theme.card)>=3);
        var look = new Appearance(); var settings = new Settings();
        settings.step(Settings.Option.BADGES,1); settings.step(Settings.Option.TAB_SIDE,1);
        look.theme(Appearance.Theme.ROSE); look.toggleMotion(); look.uiScale(140);
        settings.apply(Settings.Profile.BOOST);
        settings.apply(Settings.Profile.VANILLA); look.reset();
        assertEquals(theme,look.theme());
        assertFalse(look.reducedMotion()); assertTrue(settings.matches(Settings.Profile.VANILLA));
        assertEquals(Appearance.DEFAULT_UI_SCALE,look.uiScale());
        assertFalse(settings.enabled(Settings.Option.BADGES)); assertEquals(1,settings.get(Settings.Option.TAB_SIDE));
    }
    @Test void uiSizeRoundTripsWithoutChangingOtherPreferences(@TempDir Path root) throws Exception {
        var path = root.resolve("appearance.properties");
        var look = new Appearance();
        look.theme(Appearance.Theme.IRIS); look.toggleMotion();
        for (int size = Appearance.MIN_UI_SCALE; size <= Appearance.MAX_UI_SCALE; size += 10) {
            look.uiScale(size); look.save(path);
            var restored = Appearance.load(path);
            assertEquals(size,restored.uiScale()); assertEquals(Appearance.Theme.IRIS,restored.theme());
            assertTrue(restored.reducedMotion());
        }
    }
    @Test void oldAndMalformedUiSizeSettingsRemainSafe(@TempDir Path root) throws Exception {
        var path = root.resolve("appearance.properties");
        assertEquals(100,Appearance.load(path).uiScale());
        for (String value : new String[]{"", "UI_SCALE=broken\n", "UI_SCALE=999999999999999999999\n"}) {
            Files.writeString(path,"THEME=ROSE\n" + value);
            var look = Appearance.load(path);
            assertEquals(100,look.uiScale()); assertEquals(Appearance.Theme.ROSE,look.theme());
        }
        Files.writeString(path,"UI_SCALE=-999\n"); assertEquals(Appearance.MIN_UI_SCALE,Appearance.load(path).uiScale());
        Files.writeString(path,"UI_SCALE=999\n"); assertEquals(Appearance.MAX_UI_SCALE,Appearance.load(path).uiScale());
        Files.writeString(path,"UI_SCALE= 120 \n"); assertEquals(120,Appearance.load(path).uiScale());
    }
    @Test void uiSizeIsIndependentOfPerformanceProfiles() {
        var look = new Appearance(); var settings = new Settings();
        look.uiScale(80); settings.step(Settings.Option.BADGES,1);
        for (var profile : Settings.Profile.values()) {
            settings.apply(profile);
            assertEquals(80,look.uiScale()); assertFalse(settings.enabled(Settings.Option.BADGES));
        }
        look.uiScale(Integer.MIN_VALUE); assertEquals(Appearance.MIN_UI_SCALE,look.uiScale());
        look.uiScale(Integer.MAX_VALUE); assertEquals(Appearance.MAX_UI_SCALE,look.uiScale());
    }
    @Test void legacyVfxPreferencesAreIgnoredWithoutLosingOtherChoices(@TempDir Path root) throws Exception {
        var path = root.resolve("appearance.properties");
        for (String effect : new String[]{"ATMOSPHERE","SOFT","OFF","broken"}) {
            Files.writeString(path,"EFFECTS=" + effect + "\nTHEME=IRIS\nREDUCED_MOTION=true\nUI_SCALE=80\n");
            var look = Appearance.load(path);
            assertEquals(Appearance.Theme.IRIS,look.theme()); assertTrue(look.reducedMotion()); assertEquals(80,look.uiScale());
            look.save(path);
            assertFalse(Files.readString(path).contains("EFFECTS="));
        }
    }
    private static double contrast(int a,int b) {
        return (luminance(a) + .05) / (luminance(b) + .05);
    }
    private static double luminance(int c) {
        return channel(c >> 16) * .2126 + channel(c >> 8) * .7152 + channel(c) * .0722;
    }
    private static double channel(int c) {
        double v = (c & 255) / 255.0;
        return v <= .04045 ? v / 12.92 : Math.pow((v + .055) / 1.055,2.4);
    }
}
