package dev.clientnicks;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Map;
import java.util.Properties;

public final class AddonOptions {
    private static final Properties PROPS = new Properties();
    private static boolean loaded;
    private static final Map<String, String> DEFAULTS;
    private static final int[] PALETTE;

    private AddonOptions() {
    }

    private static Path path() {
        try {
            Class<?> clazz = Class.forName("net.fabricmc.loader.api.FabricLoader");
            return ((Path)clazz.getMethod("getConfigDir", new Class[0]).invoke(clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]), new Object[0])).resolve("hael9-extended.properties");
        }
        catch (Throwable throwable) {
            return Path.of("config", "hael9-extended.properties");
        }
    }

    private static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        Path path = AddonOptions.path();
        if (Files.isRegularFile(path, new LinkOption[0])) {
            try (InputStream inputStream = Files.newInputStream(path, new OpenOption[0]);){
                PROPS.load(inputStream);
            }
            catch (Exception exception) {
                System.err.println("[hael9] Extended settings: " + String.valueOf(exception));
            }
        }
    }

    public static synchronized String get(String string) {
        AddonOptions.load();
        if (string.equals("healthOthers") && !PROPS.containsKey(string) && Boolean.parseBoolean(PROPS.getProperty("healthOnlySelf", "false"))) return "false";
        String value = PROPS.getProperty(string, DEFAULTS.getOrDefault(string, ""));
        if (string.endsWith("Color")) return String.format(java.util.Locale.ROOT, "#%06X", parseColor(value, parseColor(DEFAULTS.get(string), 0xFFFFFFFF)) & 0xFFFFFF);
        return value;
    }

    public static synchronized boolean yes(String string) {
        return Boolean.parseBoolean(AddonOptions.get(string));
    }

    public static synchronized int num(String string, int n, int n2, int n3) {
        try {
            return Math.max(n2, Math.min(n3, Integer.parseInt(AddonOptions.get(string))));
        }
        catch (Exception exception) {
            return n;
        }
    }

    public static synchronized double decimal(String string, double d) {
        try {
            return Double.parseDouble(AddonOptions.get(string));
        }
        catch (Exception exception) {
            return d;
        }
    }

    public static int color(String string, int n) {
        return AddonOptions.parseColor(AddonOptions.get(string), n);
    }

    public static int parseColor(String string, int n) {
        if (string == null) {
            return n;
        }
        String string2 = string.strip();
        if (string2.matches("(?i)[&\u00a7][0-9a-f]")) {
            return 0xFF000000 | PALETTE[Character.digit(string2.charAt(1), 16)];
        }
        if (string2.matches("(?i)#[0-9a-f]{6}")) {
            return 0xFF000000 | Integer.parseUnsignedInt(string2.substring(1), 16);
        }
        return n;
    }

    public static synchronized void set(String string, String string2) {
        AddonOptions.load();
        if (!DEFAULTS.containsKey(string)) {
            return;
        }
        PROPS.setProperty(string, string2);
        try {
            Files.createDirectories(AddonOptions.path().getParent(), new FileAttribute[0]);
            try (OutputStream outputStream = Files.newOutputStream(AddonOptions.path(), new OpenOption[0]);){
                PROPS.store(outputStream, "hael9 extended options");
            }
        }
        catch (Exception exception) {
            System.err.println("[hael9] Could not save " + string + ": " + String.valueOf(exception));
        }
    }

    public static String[] keys(String string) {
        String[] stringArray;
        switch (string) {
            case "hotbarSize": return new String[]{"hotbarScale", "statsSizeInfo", "inventoryScale", "chestScale", "tooltipScale"};
            case "legacyAxes": return new String[]{"legacyRagAxe", "legacyAots"};
            case "swordBlock": return new String[]{"swordBlockRagnarok", "swordBlockHalberd"};
            case "hellstormTimer": return new String[]{"hellstormRainbow", "hellstormDuration"};
            case "slotBinding": return new String[]{"slotShowBound", "slotHoverOnly", "slotDrawBorders", "slotDrawLines", "slotBorderColor", "slotLineColor"};
            case "hideNametagHealth": return new String[]{"healthSelf", "healthOthers", "healthFirstPerson"};
            case "starMobHighlight": {
                String[] stringArray2 = new String[6];
                stringArray2[4] = "starMiniboss";
                stringArray2[5] = "starOpacity";
                stringArray2[0] = "starColor";
                stringArray2[1] = "starStarred";
                stringArray2[2] = "starFel";
                stringArray = stringArray2;
                stringArray2[3] = "starBat";
                break;
            }
            case "roomAlerts": {
                String[] stringArray3 = new String[3];
                stringArray3[0] = "alertClear";
                stringArray3[1] = "alertGreen";
                stringArray = stringArray3;
                stringArray3[2] = "alertDuration";
                break;
            }
            case "mageBeam": {
                String[] stringArray4 = new String[5];
                stringArray4[0] = "beamColor";
                stringArray4[1] = "beamRainbow";
                stringArray4[2] = "beamHideSheep";
                stringArray4[3] = "beamWidth";
                stringArray = stringArray4;
                stringArray4[4] = "beamDuration";
                break;
            }
            case "inventorySearch": {
                String[] stringArray5 = new String[3];
                stringArray5[0] = "invColor";
                stringArray5[1] = "invLore";
                stringArray = stringArray5;
                stringArray5[2] = "invMath";
                break;
            }
            case "timeChanger": {
                String[] stringArray6 = new String[1];
                stringArray = stringArray6;
                stringArray6[0] = "timeHour";
                break;
            }
            default: {
                stringArray = new String[]{};
            }
        }
        return stringArray;
    }

    public static String label(String string) {
        return switch (string) {
            case "healthOnlySelf" -> "Only Yourself";
            case "healthSelf" -> "Your Health";
            case "healthOthers" -> "Other Players";
            case "healthFirstPerson" -> "First Person";
            case "starMiniboss" -> "Minibosses";
            case "starOpacity" -> "Opacity";
            case "starColor" -> "Hex Color:";
            case "starStarred" -> "Starred mobs";
            case "starFel" -> "Fel mobs";
            case "starBat" -> "Bat mobs";
            case "alertClear" -> "White check: Cleared";
            case "alertGreen" -> "Green check: Secrets Done";
            case "alertDuration" -> "Alert duration (ticks)";
            case "beamColor" -> "Hex Color:";
            case "beamRainbow" -> "Polychromatic beam";
            case "beamHideSheep" -> "Hide Mage Sheep";
            case "beamWidth" -> "Beam width";
            case "beamDuration" -> "Beam duration (ticks)";
            case "invColor" -> "Hex Color:";
            case "invLore" -> "Search item lore";
            case "invMath" -> "Enable calculator";
            case "timeHour" -> "Fixed time (0.0-23.5)";
            default -> string;
        };
    }

    public static String minecraftCode(String value) {
        if (value != null && value.matches("(?i)[&\\u00a7][0-9a-f]")) return "&" + Character.toLowerCase(value.charAt(1));
        int rgb = parseColor(value == null ? "&f" : value, 0xFFFFFFFF);
        int best=15; long distance=Long.MAX_VALUE;
        for(int i=0;i<PALETTE.length;i++) {
            int dr=((rgb>>16)&255)-((PALETTE[i]>>16)&255), dg=((rgb>>8)&255)-((PALETTE[i]>>8)&255), db=(rgb&255)-(PALETTE[i]&255);
            long d=dr*dr+dg*dg+db*db; if(d<distance){distance=d;best=i;}
        }
        return "&" + Integer.toHexString(best);
    }

    public static boolean isBoolean(String string) {
        return AddonOptions.get(string).equals("true") || AddonOptions.get(string).equals("false");
    }

    public static boolean valid(String string, String string2) {
        if (AddonOptions.isBoolean(string)) {
            return "true".equals(string2) || "false".equals(string2);
        }
        if (string.equals("starOpacity")) { try { double v=Double.parseDouble(string2); return Double.isFinite(v) && v>=0 && v<=1; } catch(Exception e) { return false; } }
        if (string.endsWith("Color")) {
            return string2.matches("(?i)#[0-9a-f]{6}");
        }
        if ("timeHour".equals(string)) {
            try {
                double d = Double.parseDouble(string2);
                return d >= 0.0 && d < 24.0 && Math.abs(d * 2.0 - Math.rint(d * 2.0)) < 1.0E-4;
            }
            catch (Exception exception) {
                return false;
            }
        }
        try {
            int n = Integer.parseInt(string2);
            return n > 0 && n <= 1200;
        }
        catch (Exception exception) {
            return false;
        }
    }

    static {
        DEFAULTS = Map.ofEntries(Map.entry("legacyRagAxe", "false"), Map.entry("legacyAots", "false"), Map.entry("swordBlockRagnarok", "false"), Map.entry("swordBlockHalberd", "false"), Map.entry("hellstormRainbow", "false"), Map.entry("hellstormDuration", "20"), Map.entry("slotShowBound", "true"), Map.entry("slotHoverOnly", "true"), Map.entry("slotDrawBorders", "true"), Map.entry("slotDrawLines", "true"), Map.entry("slotBorderColor", "#FFAFAF"), Map.entry("slotLineColor", "#FFFFFF"), Map.entry("healthOnlySelf", "false"), Map.entry("healthSelf", "true"), Map.entry("healthOthers", "true"), Map.entry("healthFirstPerson", "false"), Map.entry("starMiniboss", "false"), Map.entry("starOpacity", "0.25"), Map.entry("starColor", "#FF5555"), Map.entry("starStarred", "true"), Map.entry("starFel", "true"), Map.entry("starBat", "true"), Map.entry("alertClear", "true"), Map.entry("alertGreen", "true"), Map.entry("alertDuration", "10"), Map.entry("beamColor", "#FFFFFF"), Map.entry("beamRainbow", "false"), Map.entry("beamHideSheep", "false"), Map.entry("beamWidth", "3"), Map.entry("beamDuration", "50"), Map.entry("invColor", "#55FFFF"), Map.entry("invLore", "true"), Map.entry("invMath", "true"), Map.entry("timeHour", "12.0"));
        PALETTE = new int[]{0, 170, 43520, 43690, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};
    }
}

