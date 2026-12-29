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
            look.theme(theme); look.effects(Appearance.Effects.OFF); look.save(path);
            var restored = Appearance.load(path);
            assertEquals(theme,restored.theme()); assertEquals(Appearance.Effects.OFF,restored.effects());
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
                assertTrue(component >= 24 && component <= 90,theme.name());
            }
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
