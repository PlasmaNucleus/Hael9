package dev.clientnicks;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.VisualSettings;

public final class LocalTime {
    private static boolean warned;

    private LocalTime() {
    }

    public static long override(long l) {
        if (!VisualSettings.get("timeChanger")) {
            return l;
        }
        double d = AddonOptions.decimal("timeHour", 12.0);
        if (d < 0.0 || d >= 24.0) {
            return l;
        }
        return (Math.round((d - 6.0) * 1000.0) + 24000L) % 24000L;
    }

    public static void apply() {
        block4: {
            if (!VisualSettings.get("timeChanger")) {
                return;
            }
            try {
                Class<?> clazz = Class.forName("net.minecraft.client.Minecraft");
                Object object = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
                Object object2 = clazz.getField("level").get(object);
                if (object2 == null) {
                    return;
                }
                long l = LocalTime.override(0L);
                object2.getClass().getMethod("setDayTime", Long.TYPE).invoke(object2, l);
            }
            catch (Throwable throwable) {
                if (warned) break block4;
                warned = true;
                System.err.println("[hael9] Client time: " + String.valueOf(throwable));
            }
        }
    }
}

