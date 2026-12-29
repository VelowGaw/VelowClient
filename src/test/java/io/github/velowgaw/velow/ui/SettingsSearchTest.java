package io.github.velowgaw.velow.ui;

import org.junit.jupiter.api.Test;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;

class SettingsSearchTest {
    @Test void searchIncludesDescriptionsAndEveryWordRegardlessOfCase() {
        assertTrue(SettingsSearch.matches("  FPS   MENU ","Menu limit","Cap FPS while paused."));
        assertTrue(SettingsSearch.matches("","Rendering","Particles"));
        assertTrue(SettingsSearch.matches("hujan","Hujan dan salju","Kurangi presipitasi."));
        assertFalse(SettingsSearch.matches("FPS shadow","Menu limit","Cap FPS while paused."));
        assertFalse(SettingsSearch.matches("missing","Rendering","Particles"));
    }
    @Test void resultsDoNotDependOnSystemLocale() {
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertTrue(SettingsSearch.matches("ITEM","Item & XP","Resting drops"));
        } finally { Locale.setDefault(before); }
    }
}
