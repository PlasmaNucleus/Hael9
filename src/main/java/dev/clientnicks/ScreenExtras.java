package dev.clientnicks;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.LbTickInput;
import dev.clientnicks.RankInput;
import dev.clientnicks.VisualSettings;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class ScreenExtras {
    private static final Map<String, String[]> OPTIONS = new HashMap<String, String[]>();

    private ScreenExtras() {
    }

    private static boolean hael9$legacyHasOptions(String string) {
        if ("customChatRank".equals(string)) {
            return true;
        }
        if ("lbTimer".equals(string)) {
            return true;
        }
        return OPTIONS.containsKey(string);
    }

    public static Object extend(Object object, boolean bl) {
        try {
            Class<?> clazz = object.getClass().getComponentType();
            Constructor<?> constructor = clazz.getDeclaredConstructor(String.class, String.class, String.class);
            constructor.setAccessible(true);
            if (!bl) {
                return object;
            }
            Object object2 = Array.newInstance(clazz, Array.getLength(object) + 1);
            System.arraycopy(object, 0, object2, 0, Array.getLength(object));
            Object obj = constructor.newInstance("damageSplash", "Damage Splash", "Configure SkyBlock floating damage numbers (experimental)");
            Array.set(object2, Array.getLength(object), obj);
            return object2;
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            throw new IllegalStateException("hael9 feature registration", reflectiveOperationException);
        }
    }

    private static Method find(Object object, String string, int n) {
        for (Method method : object.getClass().getDeclaredMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != n) continue;
            method.setAccessible(true);
            return method;
        }
        throw new IllegalStateException("missing gui method " + string + "/" + n);
    }

    private static int sub(Object object, Object object2, int n, int n2, int n3, int n4, String string, String string2, String string3) throws Exception {
        return (Integer)ScreenExtras.find(object, "sub", 8).invoke(object, object2, n, n2, n3, n4, string, string2, string3);
    }

    private static int adjust(Object object, Object object2, int n, int n2, int n3, int n4, String string, String string2, String string3, String string4) throws Exception {
        return (Integer)ScreenExtras.find(object, "adjust", 9).invoke(object, object2, n, n2, n3, n4, string, string2, string3, string4);
    }

    private static String featureId(Object object) throws Exception {
        return (String)object.getClass().getMethod("id", new Class[0]).invoke(object, new Object[0]);
    }

    public static int render(Object object, Object object2, int n, int n2, int n3, int n4, Object object3) {
        try {
            String string = ScreenExtras.featureId(object3);
            if (string.equals("customChatRank")) {
                return RankInput.render(object, object2, n, n2, n3, n4, object3);
            }
            if (string.equals("lbTimer")) {
                return LbTickInput.render(object, object2, n, n2, n3, n4, object3);
            }
            if (string.equals("hidePlayers")) {
                return n3;
            }
            if (string.equals("itemRarity")) {
                n3 = ScreenExtras.sub(object, object2, n, n2, n3, n4, "rarityHotbar", "Draw on Hotbar", "Include hotbar inventory slots");
                n3 = ScreenExtras.sub(object, object2, n, n2, n3, n4, "rarityStyleOutline", "Outline Style", "Outlined or filled rarity backgrounds");
                return ScreenExtras.adjust(object, object2, n, n2, n3, n4, "Opacity", String.format(Locale.ROOT, "%.2f", Float.valueOf(VisualSettings.value("rarityOpacity", 0.45f))), "rarityOpacity-", "rarityOpacity+");
            }
            String[] stringArray = OPTIONS.get(string);
            if (stringArray != null) {
                for (int i = 0; i < stringArray.length; i += 3) {
                    n3 = ScreenExtras.sub(object, object2, n, n2, n3, n4, stringArray[i], stringArray[i + 1], stringArray[i + 2]);
                }
            }
            return n3;
        }
        catch (Exception exception) {
            System.err.println("[hael9] additional options unavailable: " + String.valueOf(exception));
            return n3;
        }
    }

    public static void clicked(String string) {
        switch (string) {
            case "distance-": {
                VisualSettings.setDistance((float)Math.round((VisualSettings.playerDistance() - 0.05f) * 20.0f) / 20.0f);
                break;
            }
            case "distance+": {
                VisualSettings.setDistance((float)Math.round((VisualSettings.playerDistance() + 0.05f) * 20.0f) / 20.0f);
                break;
            }
            case "hitboxSize-": {
                VisualSettings.setHitboxScale((float)Math.round((VisualSettings.hitboxScale() - 0.05f) * 20.0f) / 20.0f);
                break;
            }
            case "hitboxSize+": {
                VisualSettings.setHitboxScale((float)Math.round((VisualSettings.hitboxScale() + 0.05f) * 20.0f) / 20.0f);
                break;
            }
            case "rarityOpacity-": {
                VisualSettings.setValue("rarityOpacity", Math.max(0.0f, (float)Math.round((VisualSettings.value("rarityOpacity", 0.45f) - 0.05f) * 20.0f) / 20.0f));
                break;
            }
            case "rarityOpacity+": {
                VisualSettings.setValue("rarityOpacity", Math.min(1.0f, (float)Math.round((VisualSettings.value("rarityOpacity", 0.45f) + 0.05f) * 20.0f) / 20.0f));
                break;
            }
        }
    }

    public static void toggleSpecial(String string) {
        if (string.equals("disableEmblems")) {
            VisualSettings.set("disableEmblems", !VisualSettings.get("disableEmblems"));
        }
    }

    public static int distanceControl(Object object, Object object2, int n, int n2, int n3, int n4, String string, String string2, float f, float f2, float f3) {
        try {
            return ScreenExtras.adjust(object, object2, n, n2, n3, n4, string, String.format(Locale.ROOT, "%.2f", Float.valueOf(f)), string2 + "-", string2 + "+");
        }
        catch (Exception exception) {
            System.err.println("[hael9] distance control: " + String.valueOf(exception));
            return n3;
        }
    }

    static {
        OPTIONS.put("itemRarity", new String[]{"rarityHotbar", "Hotbar slots", "Show rarity highlighting on the hotbar", "rarityStyleOutline", "Outline style", "Use an outline instead of a filled tint"});
        OPTIONS.put("renderOptimizer", new String[]{"optimizerExplosion", "Explosion Particles", "Hide explosion particles", "optimizerArcher", "Archer Passive", "Hide dungeon archer passive effects", "optimizerHealer", "Healer Fairy", "Hide dungeon healer fairy effects", "optimizerSoul", "Soul Weaver", "Hide dungeon soul-weaver effects", "optimizerFire", "Fire Overlay", "Hide the first-person fire overlay"});
        OPTIONS.put("damageSplash", new String[]{"damageHide", "Hide Damage Nametag", "Hide floating damage numbers", "damageUppercase", "Uppercase", "Use uppercase compact suffixes", "damageClear", "Hide in Dungeon Clear", "Hide damage numbers before the boss room", "damageBoss", "Hide in Boss", "Hide damage numbers during boss fights"});
    }

    public static boolean hasOptions(String string) {
        if (AddonOptions.keys(string).length != 0) {
            return true;
        }
        return ScreenExtras.hael9$legacyHasOptions(string);
    }
}

