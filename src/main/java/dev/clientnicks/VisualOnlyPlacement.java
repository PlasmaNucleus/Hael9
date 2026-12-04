package dev.clientnicks;

import dev.clientnicks.SwingSuppressor;
import dev.clientnicks.SwordAttack;
import dev.clientnicks.VisualSettings;
import java.util.Locale;

public final class VisualOnlyPlacement {
    private static long lastContextCheck;
    private static boolean skyblock;

    private VisualOnlyPlacement() {
    }

    public static boolean suppressSwing() {
        if (!VisualSettings.get("noItemPlace")) {
            return false;
        }
        try {
            Class<?> clazz = Class.forName("net.minecraft.client.Minecraft");
            Object object = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            if (object == null || !VisualOnlyPlacement.isSkyblock(object, clazz)) {
                return false;
            }
            Object object2 = clazz.getField("options").get(object);
            Object object3 = object2.getClass().getField("keyUse").get(object2);
            if (!Boolean.TRUE.equals(object3.getClass().getMethod("isDown", new Class[0]).invoke(object3, new Object[0]))) {
                return false;
            }
            if (SwordAttack.isAttacking()) {
                return false;
            }
            Object object4 = clazz.getField("player").get(object);
            if (object4 == null) {
                return false;
            }
            Object object5 = object4.getClass().getMethod("getMainHandItem", new Class[0]).invoke(object4, new Object[0]);
            if (object5 == null) {
                return false;
            }
            Object object6 = object5.getClass().getMethod("getItem", new Class[0]).invoke(object5, new Object[0]);
            return Class.forName("net.minecraft.world.item.BlockItem").isInstance(object6);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static boolean isSkyblock(Object object, Class<?> clazz) {
        long l = System.currentTimeMillis();
        if (l - lastContextCheck < 750L) {
            return skyblock;
        }
        lastContextCheck = l;
        skyblock = false;
        try {
            Object object2 = clazz.getMethod("getCurrentServer", new Class[0]).invoke(object, new Object[0]);
            if (object2 == null) {
                return false;
            }
            Object object3 = object2.getClass().getField("ip").get(object2);
            if (!(object3 instanceof String)) {
                return false;
            }
            String string = (String)object3;
            String string2 = string.toLowerCase(Locale.ROOT).split(":", 2)[0];
            if (!string2.equals("hypixel.net") && !string2.endsWith(".hypixel.net")) {
                return false;
            }
            Object object4 = clazz.getField("level").get(object);
            if (object4 == null) {
                return false;
            }
            Object object5 = object4.getClass().getMethod("getScoreboard", new Class[0]).invoke(object4, new Object[0]);
            Class<?> clazz2 = Class.forName("net.minecraft.world.scores.DisplaySlot");
            Enum enum_ = Enum.valueOf(clazz2.asSubclass(Enum.class), "SIDEBAR");
            Object object6 = object5.getClass().getMethod("getDisplayObjective", clazz2).invoke(object5, enum_);
            if (object6 == null) {
                return false;
            }
            Object object7 = object6.getClass().getMethod("getDisplayName", new Class[0]).invoke(object6, new Object[0]);
            String string3 = String.valueOf(object7).toLowerCase(Locale.ROOT);
            try {
                string3 = String.valueOf(object7.getClass().getMethod("getString", new Class[0]).invoke(object7, new Object[0])).toLowerCase(Locale.ROOT);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            skyblock = string3.contains("skyblock") || string3.contains("catacombs");
        }
        catch (Throwable throwable) {
            skyblock = false;
        }
        return skyblock;
    }

    public static boolean skipAnyFirstPersonSwing() {
        return SwingSuppressor.suppress() || VisualOnlyPlacement.suppressSwing() || SwordPoseHelper.suppressDaedalusSwing();
    }
}

