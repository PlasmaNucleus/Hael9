package dev.clientnicks;

import dev.clientnicks.terminals.SlotStyle;
import dev.clientnicks.terminals.TerminalOptions;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public final class AddonOptions {
    private static final Properties PROPS = new Properties();
    private static boolean loaded;
    private static final Map<String, String> DEFAULTS = new HashMap<>(TerminalOptions.defaults());
    private static final int[] PALETTE;

    private AddonOptions() {
    }

    private static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        PROPS.putAll(Hael9Config.section(Hael9Config.EXTENDED));
        moveOpacity("starOpacity", "starColor", 1);
        // The outline of star mob boxes used to share the fill's colour.
        PROPS.putIfAbsent("starOutlineColor", hex(0xFF000000 | parseColor(PROPS.getProperty("starColor"), defaultColor("starColor"))));
        // The rarity style used to be an "Outline Style" switch.
        if ("true".equals(Hael9Config.section(Hael9Config.VISUALS).getProperty("feature.rarityStyleOutline"))) {
            PROPS.putIfAbsent(RarityStyle.KEY, RarityStyle.OUTLINE.label);
        }
        // The background's normal opacity used to be called 85%.
        moveOpacity("termBackgroundOpacity", TerminalOptions.BACKGROUND, (MenuCard.BODY >>> 24) / 255.0 / 85);
        // The style of terminal buttons used to be saved as a number.
        String style = PROPS.getProperty(TerminalOptions.SLOT_STYLE, "");
        if (style.matches("[0-2]")) {
            PROPS.setProperty(TerminalOptions.SLOT_STYLE, SlotStyle.values()[Integer.parseInt(style)].label);
        }
    }

    /** Moves an opacity that older versions kept as an option of its own into its colour. */
    private static void moveOpacity(String opacityKey, String colorKey, double scale) {
        String opacity = (String) PROPS.remove(opacityKey);
        if (opacity == null) {
            return;
        }
        try {
            double value = Math.max(0, Math.min(1, Double.parseDouble(opacity) * scale));
            if (Double.isNaN(value)) {
                return;
            }
            int color = parseColor(PROPS.getProperty(colorKey), defaultColor(colorKey));
            PROPS.setProperty(colorKey, hex((int) Math.round(value * 255) << 24 | color & 0xFFFFFF));
        } catch (NumberFormatException ignored) {
            // The colour keeps its normal opacity.
        }
    }

    private static int defaultColor(String key) {
        return parseColor(DEFAULTS.get(key), 0xFFFFFFFF);
    }

    /** A colour as it is saved: #RRGGBBAA, with the opacity last. */
    private static String hex(int argb) {
        return String.format(java.util.Locale.ROOT, "#%06X%02X", argb & 0xFFFFFF, argb >>> 24);
    }

    public static synchronized String get(String string) {
        AddonOptions.load();
        if (string.equals("healthOthers") && !PROPS.containsKey(string) && Boolean.parseBoolean(PROPS.getProperty("healthOnlySelf", "false"))) return "false";
        String value = PROPS.getProperty(string, DEFAULTS.getOrDefault(string, ""));
        if (string.endsWith("Color")) return hex(parseColor(value, defaultColor(string)));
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

    /** A colour with its opacity, as 0xAARRGGBB. */
    public static int color(String string, int n) {
        return AddonOptions.parseColor(AddonOptions.get(string), n);
    }

    /** Whether a text is a colour that can be typed: #RRGGBB or #RRGGBBAA. */
    static boolean isColor(String text) {
        return text.matches("(?i)#[0-9a-f]{6}([0-9a-f]{2})?");
    }

    /** Changes a colour without saving it yet, for while it is being dragged. */
    static synchronized void previewColor(String key, int argb) {
        load();
        if (DEFAULTS.containsKey(key)) {
            PROPS.setProperty(key, hex(argb));
        }
    }

    static void setColor(String key, int argb) {
        set(key, hex(argb));
    }

    /** Reads a colour. One without an opacity gets the opacity of the fallback {@code n}. */
    public static int parseColor(String string, int n) {
        if (string == null) {
            return n;
        }
        String string2 = string.strip();
        if (string2.matches("(?i)[&\u00a7][0-9a-f]")) {
            return n & 0xFF000000 | PALETTE[Character.digit(string2.charAt(1), 16)];
        }
        if (isColor(string2)) {
            int rgb = Integer.parseInt(string2.substring(1, 7), 16);
            int alpha = string2.length() > 7 ? Integer.parseInt(string2.substring(7), 16) : n >>> 24;
            return alpha << 24 | rgb;
        }
        return n;
    }

    public static synchronized void set(String string, String string2) {
        AddonOptions.load();
        if (!DEFAULTS.containsKey(string)) {
            return;
        }
        PROPS.setProperty(string, string2);
        Hael9Config.saveSection(Hael9Config.EXTENDED, PROPS);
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

    static {
        DEFAULTS.put("leapUniform", "false");
        DEFAULTS.putAll(Map.of(OldSkulls.SIZE, "true", OldSkulls.HOLD, "true"));
        DEFAULTS.putAll(Map.ofEntries(Map.entry("legacyRagAxe", "false"), Map.entry("legacyAots", "false"), Map.entry("legacyDaeAxe", "false"), Map.entry("swordBlockRagnarok", "false"), Map.entry("swordBlockHalberd", "false"), Map.entry("swordBlockDaedalus", "false"), Map.entry("radioHideWeak", "true"), Map.entry("radioHideStrong", "true"), Map.entry("radioHideEnjoyers", "true"), Map.entry("hellstormRainbow", "false"), Map.entry("hellstormDuration", "20"), Map.entry("ragFailAlert", "true"), Map.entry("ragCastAlert", "true"), Map.entry("ragRainbow", "false"), Map.entry("ragSize", "200"), Map.entry("ragStrength", "true"), Map.entry("ragAnnounce", "false"), Map.entry("slotShowBound", "true"), Map.entry("slotHoverOnly", "true"), Map.entry("slotDrawBorders", "true"), Map.entry("slotDrawLines", "true"), Map.entry("slotBorderColor", "#FFAFAF"), Map.entry("slotLineColor", "#FFFFFF"), Map.entry("healthOnlySelf", "false"), Map.entry("healthSelf", "true"), Map.entry("healthOthers", "true"), Map.entry("healthFirstPerson", "false"), Map.entry("starMiniboss", "false"), Map.entry("starColor", "#FF555540"), Map.entry("starStarred", "true"), Map.entry("starFel", "true"), Map.entry("starBat", "true"), Map.entry("alertClear", "true"), Map.entry("alertGreen", "true"), Map.entry("alertDuration", "40"), Map.entry("beamColor", "#FFFFFF"), Map.entry("beamRainbow", "false"), Map.entry("beamHideSheep", "false"), Map.entry("beamWidth", "3"), Map.entry("beamDuration", "50"), Map.entry("invColor", "#55FFFF66"), Map.entry("invLore", "true"), Map.entry("invMath", "true"), Map.entry("timeHour", "12.0"), Map.entry("pearlColor", "#B266FF"), Map.entry("leapRainbowCorners", "false"), Map.entry("leapShowClass", "true"), Map.entry("leapScale", "100"), Map.entry("leapSmoothness", "6"), Map.entry("leapBoxColor", "#101416D8"), Map.entry("leapAnnounce", "false"), Map.entry("leapKey1", ""), Map.entry("leapKey2", ""), Map.entry("leapKey3", ""), Map.entry("leapKey4", ""), Map.entry("peekHeight", "")));
        DEFAULTS.putAll(Map.of("starStyle", BoxStyle.FILL.label, "starOutlineColor", "#FF5555FF"));
        PALETTE = new int[]{0, 170, 43520, 43690, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};
        DEFAULTS.put(RarityStyle.KEY, RarityStyle.FILLED.label);
        DEFAULTS.put("archCritPhase", "Both");
        DEFAULTS.put("archCritColor", "#FF555540");
    }
}

