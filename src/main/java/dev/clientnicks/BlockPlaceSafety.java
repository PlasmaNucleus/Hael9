package dev.clientnicks;

import java.util.Locale;

public final class BlockPlaceSafety {
    private BlockPlaceSafety() {
    }

    public static boolean allowHeadPlaceOnHypixel() {
        try {
            Class<?> clazz = Class.forName("net.minecraft.client.Minecraft");
            Object object = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            Object object2 = clazz.getMethod("getCurrentServer", new Class[0]).invoke(object, new Object[0]);
            if (object2 == null) {
                return false;
            }
            Object object3 = object2.getClass().getField("ip").get(object2);
            if (!(object3 instanceof String)) {
                return true;
            }
            String string = ((String)object3).toLowerCase(Locale.ROOT).trim();
            if (string.contains(":")) {
                string = string.substring(0, string.indexOf(58));
            }
            return string.equals("hypixel.net") || string.endsWith(".hypixel.net");
        }
        catch (Throwable throwable) {
            return true;
        }
    }
}

