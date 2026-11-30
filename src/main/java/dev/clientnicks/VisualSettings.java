package dev.clientnicks;

import dev.clientnicks.BorderlessBridge;
import dev.clientnicks.HellstormTimer;
import dev.clientnicks.NickEntry;
import dev.clientnicks.NickManager;
import dev.clientnicks.PeekKeyNames;
import java.io.BufferedWriter;
import java.io.Reader;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

public final class VisualSettings {
    public static volatile boolean displayNamesEnabled = true;
    public static volatile boolean polychromaticEnabled = true;
    public static volatile boolean noHandSwayEnabled = false;
    public static volatile boolean oldRodEnabled = false;
    public static volatile boolean oldBowEnabled = false;
    public static volatile boolean fastCrouchEnabled = false;
    private static final NickEntry[] EMPTY = new NickEntry[0];
    private static final Map<String, Boolean> switches = new ConcurrentHashMap<String, Boolean>();
    private static volatile float playerDistance = 8.0f;
    private static volatile float hitboxScale = 0.55f;
    private static volatile int peekKey = 1073742050;
    private static final Map<String, Float> numbers = new ConcurrentHashMap<String, Float>();

    private VisualSettings() {
    }

    private static Path file() {
        try {
            Class<?> clazz = Class.forName("net.fabricmc.loader.api.FabricLoader");
            Object object = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            return ((Path)clazz.getMethod("getConfigDir", new Class[0]).invoke(object, new Object[0])).resolve("hael9-visuals.properties");
        }
        catch (Throwable throwable) {
            return Path.of("config", "hael9-visuals.properties");
        }
    }

    public static synchronized void load() {
        Properties properties = new Properties();
        Path path = VisualSettings.file();
        if (Files.isRegularFile(path, new LinkOption[0])) {
            try (Reader reader = Files.newBufferedReader(path)){
                properties.load(reader);
            }
            catch (Exception exception) {
                System.err.println("[hael9] Could not read config: " + String.valueOf(exception));
            }
        }
        displayNamesEnabled = Boolean.parseBoolean(properties.getProperty("displayNamesEnabled", "true"));
        polychromaticEnabled = Boolean.parseBoolean(properties.getProperty("polychromaticEnabled", "true"));
        noHandSwayEnabled = Boolean.parseBoolean(properties.getProperty("noHandSwayEnabled", "false"));
        oldRodEnabled = Boolean.parseBoolean(properties.getProperty("oldRodEnabled", "false"));
        oldBowEnabled = Boolean.parseBoolean(properties.getProperty("oldBowEnabled", "false"));
        fastCrouchEnabled = Boolean.parseBoolean(properties.getProperty("fastCrouchEnabled", "false"));
        switches.clear();
        numbers.clear();
        for (String string : properties.stringPropertyNames()) {
            if (!string.startsWith("number.")) continue;
            try {
                numbers.put(string.substring(7), Float.valueOf(Float.parseFloat(properties.getProperty(string))));
            }
            catch (Exception exception) {}
        }
        for (String string : properties.stringPropertyNames()) {
            if (!string.startsWith("feature.")) continue;
            switches.put(string.substring(8), Boolean.parseBoolean(properties.getProperty(string)));
        }
        if (!(!Boolean.TRUE.equals(switches.get("renderOptimizer")) || properties.containsKey("feature.optimizerArmorStands") || properties.containsKey("feature.optimizerFallingBlocks") || properties.containsKey("feature.optimizerExperienceOrbs") || properties.containsKey("feature.optimizerLightning"))) {
            switches.put("optimizerArmorStands", true);
        }
        playerDistance = VisualSettings.number(properties.getProperty("hidePlayers.distance"), 8.0f, 1.0f, 64.0f);
        hitboxScale = VisualSettings.number(properties.getProperty("hidePlayers.hitboxScale"), 0.55f, 0.15f, 1.0f);
        try {
            peekKey = Integer.parseInt(properties.getProperty("peekChat.key", "1073742050"));
        }
        catch (NumberFormatException numberFormatException) {
            peekKey = 1073742050;
        }
        if (!Files.exists(path, new LinkOption[0])) {
            VisualSettings.save();
        }
    }

    private static float number(String string, float f, float f2, float f3) {
        try {
            return Math.max(f2, Math.min(f3, Float.parseFloat(string)));
        }
        catch (Exception exception) {
            return f;
        }
    }

    public static NickEntry[] enabledEntries() {
        return displayNamesEnabled ? NickManager.snapshot() : EMPTY;
    }

    public static boolean get(String string) {
        if ("staticEnabledColor".equals(string) && !switches.containsKey(string)) {
            return true;
        }
        return switch (string) {
            case "customNames" -> displayNamesEnabled;
            case "polychromatic" -> polychromaticEnabled;
            case "noHandSway" -> noHandSwayEnabled;
            case "oldRod" -> oldRodEnabled;
            case "oldBow" -> oldBowEnabled;
            case "fastCrouch" -> fastCrouchEnabled;
            default -> switches.getOrDefault(string, false);
        };
    }

    public static synchronized void set(String string, boolean bl) {
        if (!bl && "hellstormTimer".equals(string)) {
            HellstormTimer.reset();
        }
        switch (string) {
            case "customNames": {
                displayNamesEnabled = bl;
                break;
            }
            case "polychromatic": {
                polychromaticEnabled = bl;
                break;
            }
            case "noHandSway": {
                noHandSwayEnabled = bl;
                break;
            }
            case "oldRod": {
                oldRodEnabled = bl;
                break;
            }
            case "oldBow": {
                oldBowEnabled = bl;
                break;
            }
            case "fastCrouch": {
                fastCrouchEnabled = bl;
                break;
            }
            default: {
                switches.put(string, bl);
            }
        }
        VisualSettings.save();
        if (string.equals("borderlessFullscreen")) {
            BorderlessBridge.applyIfChanged();
        }
    }

    public static synchronized void setDisplayNamesEnabled(boolean bl) {
        VisualSettings.set("customNames", bl);
    }

    public static synchronized void setPolychromaticEnabled(boolean bl) {
        VisualSettings.set("polychromatic", bl);
    }

    public static synchronized void setNoHandSwayEnabled(boolean bl) {
        VisualSettings.set("noHandSway", bl);
    }

    public static synchronized void setOldRodEnabled(boolean bl) {
        VisualSettings.set("oldRod", bl);
    }

    public static synchronized void setOldBowEnabled(boolean bl) {
        VisualSettings.set("oldBow", bl);
    }

    public static synchronized void setFastCrouchEnabled(boolean bl) {
        VisualSettings.set("fastCrouch", bl);
    }

    public static float value(String string, float f) {
        return numbers.getOrDefault(string, Float.valueOf(f)).floatValue();
    }

    public static synchronized void setValue(String string, float f) {
        if (!Float.isFinite(f)) {
            return;
        }
        numbers.put(string, Float.valueOf(f));
        VisualSettings.save();
    }

    public static int peekKey() {
        return peekKey;
    }

    public static String peekKeyLabel() {
        return PeekKeyNames.label(peekKey);
    }

    public static synchronized void setPeekKey(int n) {
        if (n <= 0) {
            return;
        }
        peekKey = n;
        VisualSettings.save();
    }

    public static float playerDistance() {
        return playerDistance;
    }

    public static float hitboxScale() {
        return hitboxScale;
    }

    public static synchronized void setDistance(float f) {
        playerDistance = Math.max(1.0f, Math.min(64.0f, f));
        VisualSettings.save();
    }

    public static synchronized void setHitboxScale(float f) {
        hitboxScale = Math.max(0.15f, Math.min(1.0f, f));
        VisualSettings.save();
    }

    private static synchronized void save() {
        Path path = VisualSettings.file();
        Path path2 = path.resolveSibling(String.valueOf(path.getFileName()) + ".tmp");
        Properties properties = new Properties();
        properties.setProperty("displayNamesEnabled", String.valueOf(displayNamesEnabled));
        properties.setProperty("polychromaticEnabled", String.valueOf(polychromaticEnabled));
        properties.setProperty("noHandSwayEnabled", String.valueOf(noHandSwayEnabled));
        properties.setProperty("oldRodEnabled", String.valueOf(oldRodEnabled));
        properties.setProperty("oldBowEnabled", String.valueOf(oldBowEnabled));
        properties.setProperty("fastCrouchEnabled", String.valueOf(fastCrouchEnabled));
        for (Map.Entry<String, Boolean> entry : switches.entrySet()) {
            properties.setProperty("feature." + entry.getKey(), String.valueOf(entry.getValue()));
        }
        for (Map.Entry<String, Float> entry : numbers.entrySet()) {
            properties.setProperty("number." + entry.getKey(), String.valueOf(entry.getValue()));
        }
        properties.setProperty("hidePlayers.distance", String.valueOf(playerDistance));
        properties.setProperty("hidePlayers.hitboxScale", String.valueOf(hitboxScale));
        properties.setProperty("peekChat.key", String.valueOf(peekKey));
        try {
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path2, new OpenOption[0]);){
                properties.store(bufferedWriter, "hael9 1.1.1 settings - all client-side");
            }
            try {
                Files.move(path2, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        catch (Exception exception) {
            System.err.println("[hael9] Could not save config: " + String.valueOf(exception));
        }
    }

    static {
        VisualSettings.load();
    }
}

