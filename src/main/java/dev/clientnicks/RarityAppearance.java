package dev.clientnicks;

import dev.clientnicks.SkyblockRarity;
import dev.clientnicks.VisualSettings;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class RarityAppearance {
    private static Method rarity;
    private static Method fill;
    private static Field slotIndex;
    private static Field slotX;
    private static Field slotY;

    private RarityAppearance() {
    }

    private static int color(Object object) throws Exception {
        if (rarity == null) {
            for (Method method : SkyblockRarity.class.getMethods()) {
                if (!method.getName().equals("color") || method.getParameterCount() != 1) continue;
                rarity = method;
                break;
            }
        }
        return ((Number)rarity.invoke(null, object)).intValue();
    }

    private static int position(Object object, String string) throws Exception {
        Field field = object.getClass().getField(string);
        return field.getInt(object);
    }

    private static void fill(Object object, int n, int n2, int n3, int n4, int n5) throws Exception {
        if (fill == null) {
            fill = object.getClass().getMethod("fill", Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE);
        }
        fill.invoke(object, n, n2, n3, n4, n5);
    }

    private static void draw(Object object, Object object2, int n, int n2) throws Exception {
        if (object2 == null) {
            return;
        }
        int n3 = RarityAppearance.color(object2);
        if (n3 < 0) {
            return;
        }
        float f = Math.max(0.0f, Math.min(1.0f, VisualSettings.value("rarityOpacity", 0.45f)));
        int n4 = (int)(RarityAppearance.opact(f) * 255.0f) << 24 | n3 & 0xFFFFFF;
        boolean bl = VisualSettings.get("rarityStyleOutline");
        if (!bl) {
            RarityAppearance.fill(object, n, n2, n + 16, n2 + 16, n4);
        } else {
            RarityAppearance.fill(object, n, n2, n + 16, n2 + 1, n4);
            RarityAppearance.fill(object, n, n2 + 15, n + 16, n2 + 16, n4);
            RarityAppearance.fill(object, n, n2 + 1, n + 1, n2 + 15, n4);
            RarityAppearance.fill(object, n + 15, n2 + 1, n + 16, n2 + 15, n4);
        }
    }

    private static float opact(float f) {
        return f;
    }

    public static void inventory(Object object, Object object2, Object object3) {
        try {
            if (!VisualSettings.get("itemRarity")) {
                return;
            }
            if (VisualSettings.get("hideOffhand") && object.getClass().getName().endsWith("InventoryScreen") && RarityAppearance.position(object3, "index") == 45) {
                return;
            }
            Object object4 = object3.getClass().getMethod("getItem", new Class[0]).invoke(object3, new Object[0]);
            RarityAppearance.draw(object2, object4, RarityAppearance.position(object3, "x"), RarityAppearance.position(object3, "y"));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void hotbar(Object object, Object object2, int n, int n2) {
        try {
            if (VisualSettings.get("itemRarity") && VisualSettings.get("rarityHotbar")) {
                RarityAppearance.draw(object, object2, n, n2);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}

