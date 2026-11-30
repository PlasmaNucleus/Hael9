package dev.clientnicks;

import java.util.UUID;

public final class PlayerFilter {
    private PlayerFilter() {
    }

    public static boolean realPlayer(Object object) {
        if (object == null) {
            return false;
        }
        try {
            Class<?> clazz = Class.forName("net.minecraft.world.entity.player.Player");
            if (!clazz.isInstance(object)) {
                return false;
            }
            String string = (String)object.getClass().getMethod("getName", new Class[0]).invoke(object, new Object[0]).getClass().getMethod("getString", new Class[0]).invoke(object.getClass().getMethod("getName", new Class[0]).invoke(object, new Object[0]), new Object[0]);
            if (!string.matches("[A-Za-z0-9_]{3,16}")) {
                return false;
            }
            UUID uUID = (UUID)object.getClass().getMethod("getUUID", new Class[0]).invoke(object, new Object[0]);
            if (uUID == null || uUID.version() != 4) {
                return false;
            }
            Class<?> clazz2 = Class.forName("net.minecraft.client.Minecraft");
            Object object2 = clazz2.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            Object object3 = clazz2.getField("player").get(object2);
            if (object3 == null || object3 == object) {
                return false;
            }
            Object object4 = object3.getClass().getField("connection").get(object3);
            if (object4 == null) {
                return false;
            }
            Object object5 = object4.getClass().getMethod("getPlayerInfo", UUID.class).invoke(object4, uUID);
            if (object5 == null) {
                return false;
            }
            return Boolean.TRUE.equals(object5.getClass().getMethod("isListed", new Class[0]).invoke(object5, new Object[0]));
        }
        catch (Throwable throwable) {
            return false;
        }
    }
}

