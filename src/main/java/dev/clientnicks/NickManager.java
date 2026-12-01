package dev.clientnicks;

import dev.clientnicks.NickEntry;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

public final class NickManager {
    private static final Map<String, NickEntry> ENTRIES = new LinkedHashMap<String, NickEntry>();
    private static volatile NickEntry[] snapshot = new NickEntry[0];
    public static volatile double speed = 1.0;
    public static volatile double saturation = 1.0;

    private NickManager() {
    }

    public static NickEntry[] snapshot() {
        return snapshot;
    }

    public static synchronized List<NickEntry> list() {
        ArrayList<NickEntry> arrayList = new ArrayList<NickEntry>(ENTRIES.values());
        arrayList.sort(Comparator.comparing(nickEntry -> nickEntry.player.toLowerCase(Locale.ROOT)));
        return arrayList;
    }

    public static synchronized void set(String string, String string2, boolean bl) {
        ENTRIES.put(NickManager.key(string), new NickEntry(string, string2, bl));
        NickManager.rebuild();
        NickManager.save();
    }

    public static synchronized boolean remove(String string) {
        boolean bl;
        boolean bl2 = bl = ENTRIES.remove(NickManager.key(string)) != null;
        if (bl) {
            NickManager.rebuild();
            NickManager.save();
        }
        return bl;
    }

    public static synchronized void setSpeed(double d) {
        speed = (double)Math.round(Math.max(0.1, Math.min(3.0, d)) * 10.0) / 10.0;
        NickManager.save();
    }

    public static synchronized void setSaturation(double d) {
        saturation = (double)Math.round(Math.max(0.0, Math.min(1.0, d)) * 20.0) / 20.0;
        NickManager.save();
    }

    private static String key(String string) {
        return string.toLowerCase(Locale.ROOT);
    }

    private static void rebuild() {
        NickEntry[] nickEntryArray = ENTRIES.values().toArray(new NickEntry[0]);
        Arrays.sort(nickEntryArray, (nickEntry, nickEntry2) -> Integer.compare(nickEntry2.lowerCps.length, nickEntry.lowerCps.length));
        snapshot = nickEntryArray;
    }

    public static synchronized void load() {
        ENTRIES.clear();
        Properties properties = Hael9Config.section(Hael9Config.NICKS);
        speed = NickManager.parse(properties.getProperty("speed", "1.0"), 1.0, 0.1, 3.0);
        saturation = NickManager.parse(properties.getProperty("saturation", "1.0"), 1.0, 0.0, 1.0);
        for (int i = 0; properties.containsKey("entry." + i + ".player"); ++i) {
            String player = properties.getProperty("entry." + i + ".player");
            if (player.isEmpty()) continue;
            String nick = properties.getProperty("entry." + i + ".nick", "");
            boolean rainbow = Boolean.parseBoolean(properties.getProperty("entry." + i + ".rainbow", "false"));
            ENTRIES.put(NickManager.key(player), new NickEntry(player, nick, rainbow));
        }
        NickManager.rebuild();
    }

    private static void save() {
        Properties properties = new Properties();
        properties.setProperty("speed", String.valueOf(speed));
        properties.setProperty("saturation", String.valueOf(saturation));
        int i = 0;
        for (NickEntry nickEntry : ENTRIES.values()) {
            properties.setProperty("entry." + i + ".player", nickEntry.player);
            properties.setProperty("entry." + i + ".nick", nickEntry.nick);
            properties.setProperty("entry." + i + ".rainbow", String.valueOf(nickEntry.rainbow));
            ++i;
        }
        Hael9Config.saveSection(Hael9Config.NICKS, properties);
    }

    /** Reads the old tab-separated {@code clientnicks.tsv} into the properties layout used by {@link #save()}. */
    static Properties fromLegacyTsv(Path path) {
        Properties properties = new Properties();
        int i = 0;
        try {
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                String[] parts;
                if (line.isBlank()) continue;
                if (line.startsWith("#speed=")) {
                    properties.setProperty("speed", line.substring(7).trim());
                    continue;
                }
                if (line.startsWith("#saturation=")) {
                    properties.setProperty("saturation", line.substring(12).trim());
                    continue;
                }
                if (line.startsWith("#") || (parts = line.split("\t", -1)).length < 3 || parts[0].isEmpty()) continue;
                properties.setProperty("entry." + i + ".player", NickManager.unescape(parts[0]));
                properties.setProperty("entry." + i + ".nick", NickManager.unescape(parts[1]));
                properties.setProperty("entry." + i + ".rainbow", String.valueOf("1".equals(parts[2])));
                ++i;
            }
        }
        catch (IOException iOException) {
            System.err.println("[hael9] Could not migrate clientnicks.tsv: " + iOException);
        }
        return properties;
    }

    private static double parse(String string, double d, double d2, double d3) {
        try {
            return Math.max(d2, Math.min(d3, Double.parseDouble(string.trim())));
        }
        catch (NumberFormatException numberFormatException) {
            return d;
        }
    }

    private static String unescape(String string) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (c == '\\' && i + 1 < string.length()) {
                char c2;
                stringBuilder.append((char)((c2 = string.charAt(++i)) == 't' ? 9 : (c2 == 'n' ? 10 : (int)c2)));
                continue;
            }
            stringBuilder.append(c);
        }
        return stringBuilder.toString();
    }
}

