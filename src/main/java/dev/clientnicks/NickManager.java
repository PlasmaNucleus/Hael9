package dev.clientnicks;

import dev.clientnicks.NickEntry;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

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

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("clientnicks.tsv");
    }

    public static synchronized void load() {
        ENTRIES.clear();
        try {
            Path path = NickManager.file();
            if (Files.isRegularFile(path, new LinkOption[0])) {
                for (String string : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                    String[] stringArray;
                    if (string.isBlank()) continue;
                    if (string.startsWith("#speed=")) {
                        speed = NickManager.parse(string.substring(7), 1.0, 0.1, 3.0);
                        continue;
                    }
                    if (string.startsWith("#saturation=")) {
                        saturation = NickManager.parse(string.substring(12), 1.0, 0.0, 1.0);
                        continue;
                    }
                    if (string.startsWith("#") || (stringArray = string.split("\t", -1)).length < 3 || stringArray[0].isEmpty()) continue;
                    String string2 = NickManager.unescape(stringArray[0]);
                    ENTRIES.put(NickManager.key(string2), new NickEntry(string2, NickManager.unescape(stringArray[1]), "1".equals(stringArray[2])));
                }
            }
        }
        catch (Exception exception) {
            System.err.println("[ClientNicks] Failed to load config: " + String.valueOf(exception));
        }
        NickManager.rebuild();
    }

    private static void save() {
        try {
            ArrayList<String> arrayList = new ArrayList<String>();
            arrayList.add("#speed=" + speed);
            arrayList.add("#saturation=" + saturation);
            for (NickEntry nickEntry : ENTRIES.values()) {
                arrayList.add(NickManager.escape(nickEntry.player) + "\t" + NickManager.escape(nickEntry.nick) + "\t" + (nickEntry.rainbow ? "1" : "0"));
            }
            Path path = NickManager.file();
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            Files.write(path, arrayList, StandardCharsets.UTF_8, new OpenOption[0]);
        }
        catch (IOException iOException) {
            System.err.println("[ClientNicks] Failed to save config: " + String.valueOf(iOException));
        }
    }

    private static double parse(String string, double d, double d2, double d3) {
        try {
            return Math.max(d2, Math.min(d3, Double.parseDouble(string.trim())));
        }
        catch (NumberFormatException numberFormatException) {
            return d;
        }
    }

    private static String escape(String string) {
        return string.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "");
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

