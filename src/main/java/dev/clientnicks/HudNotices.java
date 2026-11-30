package dev.clientnicks;

import dev.clientnicks.RoomNotice;
import java.awt.Color;
import java.lang.reflect.Method;

public final class HudNotices {
    private static boolean warned;

    private HudNotices() {
    }

    public static void draw(Object object) {
        block8: {
            if (object == null) {
                return;
            }
            String string = RoomNotice.message();
            if (string.isEmpty()) {
                return;
            }
            try {
                Class<?> clazz = Class.forName("net.minecraft.client.Minecraft");
                Object object2 = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
                Object object3 = clazz.getField("gui").get(object2);
                if (object3.getClass().getMethod("screen", new Class[0]).invoke(object3, new Object[0]) != null) {
                    return;
                }
                Object object4 = clazz.getField("font").get(object2);
                int n = ((Number)object.getClass().getMethod("guiWidth", new Class[0]).invoke(object, new Object[0])).intValue();
                int n2 = ((Number)object.getClass().getMethod("guiHeight", new Class[0]).invoke(object, new Object[0])).intValue();
                int n3 = ((Number)object4.getClass().getMethod("width", String.class).invoke(object4, string)).intValue();
                Class<?> clazz2 = Class.forName("net.minecraft.client.gui.Font");
                Method method = object.getClass().getMethod("text", clazz2, String.class, Integer.TYPE, Integer.TYPE, Integer.TYPE);
                int n4 = (n - n3) / 2;
                int n5 = n2 / 2 - 48;
                if (RoomNotice.polychromatic()) {
                    int n6 = 0;
                    for (int i = 0; i < string.length(); ++i) {
                        String string2 = string.substring(i, i + 1);
                        float f = ((float)(System.currentTimeMillis() % 4000L) / 4000.0f + (float)i * 0.018f) % 1.0f;
                        int n7 = 0xFF000000 | Color.HSBtoRGB(f, 0.65f, 1.0f);
                        method.invoke(object, object4, string2, n4 + n6, n5, n7);
                        n6 += ((Number)object4.getClass().getMethod("width", String.class).invoke(object4, string2)).intValue();
                    }
                } else {
                    method.invoke(object, object4, string, n4, n5, -5592406);
                }
            }
            catch (Throwable throwable) {
                if (warned) break block8;
                warned = true;
                System.err.println("[hael9] Room alerts HUD: " + String.valueOf(throwable));
            }
        }
    }
}

