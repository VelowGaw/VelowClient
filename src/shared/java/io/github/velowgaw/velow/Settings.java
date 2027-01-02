package io.github.velowgaw.velow;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/** Shared configuration. Zero means vanilla for every limiter. */
public final class Settings {
    public enum Profile { BALANCED, BOOST, BATTERY, VANILLA, MOBILE }

    public enum Option {
        // Presets: balanced, boost, battery, vanilla, mobile. Then valid choices.
        DETAIL(0, 1, 2, 0, 1, 0, 1, 2),
        PARTICLES, ITEMS, WEATHER, SHADOWS,
        // FPS Boost keeps TNT, every trajectory, explosion flashes, gear and terrain timing intact.
        DROPS, STACKS(false), CARTS(1,0,1,0,1,0,1), STANDS, PROJECTILES(0,0,1,0,1,0,1), SOUNDS,
        CLOUDS(false), SIGNS, SPAWNERS(false), DECOR(false), BEHIND,
        CHUNKS(1,0,1,0,1,0,1), CROWD, BURSTS(0,0,1,0,1,0,1), DEBRIS(false), BLOCKS(false), MARKS(false),
        GEAR(0, 0, 0, 0, 0, 0, 1), BADGES(0, 0, 0, 0, 0, 0, 1),
        NAMETAG_SIDE(0, 0, 0, 0, 0, 0, 1), TAB_SIDE(0, 0, 0, 0, 0, 0, 1),
        TARGET(60, 240, 30, 0, 45, 0, 30, 45, 60, 75, 90, 120, 144, 165, 240),
        GAME(0, 0, 30, 0, 45, 0, 30, 45, 60, 75, 90, 120, 144, 165, 240),
        MENU(45, 60, 30, 0, 30, 0, 30, 45, 60),
        BACKGROUND(15, 15, 10, 0, 10, 0, 10, 15, 20, 30);

        private final int[] presets;
        private final int[] choices;

        Option() { this(true); }
        Option(boolean balanced) { this(balanced ? 1 : 0, 1, 1, 0, 1, 0, 1); }

        Option(int balanced, int boost, int battery, int vanilla, int mobile, int... choices) {
            presets = new int[]{balanced, boost, battery, vanilla, mobile};
            this.choices = choices;
        }

        public boolean position() { return this == NAMETAG_SIDE || this == TAB_SIDE; }
        public boolean toggle() { return choices.length == 2 && !position(); }
        private boolean profiled() { return this != BADGES && !position(); }

        private int index(int value) {
            for (int i = 0; i < choices.length; i++) if (choices[i] == value) return i;
            return -1;
        }
    }

    private static final Option[] OPTIONS = Option.values();
    private final int[] values = new int[OPTIONS.length];

    // Badges are the only default-on option. A saved off switch still wins on upgrade.
    public Settings() { values[Option.BADGES.ordinal()] = 1; }

    public int get(Option option) { return values[option.ordinal()]; }
    public boolean enabled(Option option) { return get(option) != 0; }

    public void step(Option option, int direction) {
        int next = Math.floorMod(option.index(get(option)) + direction, option.choices.length);
        values[option.ordinal()] = option.choices[next];
    }

    public void apply(Profile profile) {
        for (Option option : OPTIONS) {
            if (option.profiled()) values[option.ordinal()] = option.presets[profile.ordinal()];
        }
    }

    public boolean matches(Profile profile) {
        for (Option option : OPTIONS) {
            if (option.profiled() && get(option) != option.presets[profile.ordinal()]) return false;
        }
        return true;
    }

    public static Settings load(Path path) throws IOException {
        Settings result = new Settings();
        if (Files.notExists(path)) return result;
        Properties props = new Properties();
        try (var input = Files.newBufferedReader(path)) {
            props.load(input);
        } catch (IllegalArgumentException malformed) {
            throw new IOException("Invalid properties", malformed);
        }
        for (Option option : OPTIONS) {
            String value = props.getProperty(option.name());
            if (value == null) continue;
            if (option == Option.BADGES) result.values[option.ordinal()] = 0; // Invalid sharing preference: stay off.
            try {
                int parsed = Integer.parseInt(value.trim());
                if (option.index(parsed) >= 0) result.values[option.ordinal()] = parsed;
            } catch (NumberFormatException ignored) { /* Keep this option's default. */ }
        }
        return result;
    }

    public void save(Path path) throws IOException {
        Properties props = new Properties();
        for (Option option : OPTIONS) props.setProperty(option.name(), String.valueOf(get(option)));
        Path parent = path.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path tmp = Files.createTempFile(parent, "velowclient", ".tmp");
        try {
            try (var output = Files.newBufferedWriter(tmp)) {
                props.store(output, "VelowClient | 0 = off for toggles and FPS limits; DETAIL = 0..2");
            }
            try {
                Files.move(tmp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
}
