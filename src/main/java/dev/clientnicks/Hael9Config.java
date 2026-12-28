package dev.clientnicks;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Hael9's single settings file, {@code config/hael9.properties}. Each part of the mod owns a
 * section, stored as keys prefixed with {@code <section>.}.
 *
 * <p>Older versions kept seven separate files. The first time this file is missing, those are read
 * into their sections, the combined file is written, and each old file is renamed to
 * {@code <name>.migrated} so nothing is lost.
 */
public final class Hael9Config {
    public static final String VISUALS = "visuals";
    public static final String EXTENDED = "extended";
    public static final String KEYBINDS = "keybinds";
    public static final String SLOTS = "slots";
    public static final String LEVELS = "levels";
    public static final String NICKS = "nicks";
    public static final String GUI = "gui";
    public static final String TERMINALS = "terminals";
    public static final String HUD = "hud";

    private static final String FILE_NAME = "hael9.properties";
    /** Feature switches for features that no longer exist; dropped when migrating. */
    private static final Set<String> RETIRED_KEYS = Set.of(
            "feature.damageSplash", "feature.hidePartyRanks", "feature.customChatRank",
            "feature.disableEmblems", "feature.confirmDisconnect", "feature.wardrobeKeybinds",
            "feature.loadoutKeybinds", "feature.oldPlayerHeadSize", "feature.damageHide",
            "feature.damageBoss", "feature.damageClear", "feature.damageUppercase");

    private static Properties all;

    private Hael9Config() {
    }

    private static Path dir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    /** A copy of one section's keys, without the section prefix. */
    public static synchronized Properties section(String section) {
        load();
        Properties out = new Properties();
        String prefix = section + ".";
        for (String key : all.stringPropertyNames()) {
            if (key.startsWith(prefix)) {
                out.setProperty(key.substring(prefix.length()), all.getProperty(key));
            }
        }
        return out;
    }

    /** Replaces one section with {@code values} and writes the file. */
    public static synchronized void saveSection(String section, Properties values) {
        load();
        replaceSection(all, section, values);
        write();
    }

    private static void replaceSection(Properties target, String section, Properties values) {
        String prefix = section + ".";
        target.stringPropertyNames().stream().filter(key -> key.startsWith(prefix)).forEach(target::remove);
        for (String key : values.stringPropertyNames()) {
            target.setProperty(prefix + key, values.getProperty(key));
        }
    }

    private static void load() {
        if (all != null) {
            return;
        }
        all = new Properties();
        Path file = dir().resolve(FILE_NAME);
        if (Files.isRegularFile(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                all.load(reader);
            } catch (IOException exception) {
                System.err.println("[hael9] Could not read " + FILE_NAME + ": " + exception);
            }
            return;
        }
        migrate();
    }

    private static void migrate() {
        List<Map.Entry<String, String>> legacy = List.of(
                Map.entry(VISUALS, "hael9-visuals.properties"),
                Map.entry(EXTENDED, "hael9-extended.properties"),
                Map.entry(KEYBINDS, "hael9-keybinds.properties"),
                Map.entry(SLOTS, "hael9-slot-bindings.properties"),
                Map.entry(LEVELS, "clientnicks-level-visibility.properties"));
        boolean found = false;
        for (Map.Entry<String, String> entry : legacy) {
            Path old = dir().resolve(entry.getValue());
            Properties values = readProperties(old);
            if (values == null) {
                continue;
            }
            if (entry.getKey().equals(VISUALS)) {
                RETIRED_KEYS.forEach(values::remove);
            }
            replaceSection(all, entry.getKey(), values);
            retire(old);
            found = true;
        }
        Path nicks = dir().resolve("clientnicks.tsv");
        if (Files.isRegularFile(nicks)) {
            replaceSection(all, NICKS, NickManager.fromLegacyTsv(nicks));
            retire(nicks);
            found = true;
        }
        if (found) {
            write();
        }
    }

    private static Properties readProperties(Path file) {
        if (!Files.isRegularFile(file)) {
            return null;
        }
        Properties values = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            values.load(reader);
            return values;
        } catch (IOException exception) {
            System.err.println("[hael9] Could not migrate " + file.getFileName() + ": " + exception);
            return null;
        }
    }

    private static void retire(Path file) {
        try {
            Files.move(file, file.resolveSibling(file.getFileName() + ".migrated"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            System.err.println("[hael9] Could not rename " + file.getFileName() + ": " + exception);
        }
    }

    private static void write() {
        Path file = dir().resolve(FILE_NAME);
        Path tmp = file.resolveSibling(FILE_NAME + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                all.store(writer, "hael9 settings - all client-side");
            }
            try {
                Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            System.err.println("[hael9] Could not save " + FILE_NAME + ": " + exception);
        }
    }
}
