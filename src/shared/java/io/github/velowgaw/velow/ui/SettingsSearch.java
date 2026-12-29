package io.github.velowgaw.velow.ui;

import java.util.Locale;

/** Every search word must occur in the localized title or description. */
public final class SettingsSearch {
    private SettingsSearch() {}
    public static boolean matches(String query, String name, String description) {
        String haystack = (name + " " + description).toLowerCase(Locale.ROOT);
        for (String word : query.strip().toLowerCase(Locale.ROOT).split("\\s+")) {
            if (!haystack.contains(word)) return false;
        }
        return true;
    }
}
