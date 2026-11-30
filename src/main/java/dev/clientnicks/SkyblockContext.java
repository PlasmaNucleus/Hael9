package dev.clientnicks;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class SkyblockContext {
    private static long lastCheck;
    private static boolean dungeon;

    private SkyblockContext() {
    }

    public static boolean isDungeon() {
        long l = System.currentTimeMillis();
        if (l - lastCheck < 1200L) {
            return dungeon;
        }
        lastCheck = l;
        dungeon = false;
        try {
            Minecraft minecraft = Minecraft.getInstance();
            Object object = minecraft.getClass().getField("level").get(minecraft);
            if (object == null) {
                return false;
            }
            Object object2 = object.getClass().getMethod("getScoreboard", new Class[0]).invoke(object, new Object[0]);
            Class<?> clazz = Class.forName("net.minecraft.world.scores.DisplaySlot");
            Enum enum_ = Enum.valueOf(clazz.asSubclass(Enum.class), "SIDEBAR");
            Object object3 = object2.getClass().getMethod("getDisplayObjective", clazz).invoke(object2, enum_);
            if (object3 == null) {
                return false;
            }
            String string = String.valueOf(object3.getClass().getMethod("getDisplayName", new Class[0]).invoke(object3, new Object[0])).toLowerCase(Locale.ROOT);
            StringBuilder stringBuilder = new StringBuilder(string);
            Method[] methods = object2.getClass().getMethods();
            int n = methods.length;
            for (int i = 0; i < n; ++i) {
                Method method = methods[i];
                if (method.getParameterCount() != 1 || !method.getName().equals("listPlayerScores")) continue;
                Object object5 = method.invoke(object2, object3);
                if (!(object5 instanceof Collection)) break;
                Collection collection = (Collection)object5;
                for (Object e : collection) {
                    stringBuilder.append(' ').append(e);
                }
                break;
            }
            String scoreboardText = stringBuilder.toString().toLowerCase(Locale.ROOT);
            dungeon = scoreboardText.contains("catacombs") || scoreboardText.contains("dungeon") || scoreboardText.contains("master mode");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return dungeon;
    }
}

