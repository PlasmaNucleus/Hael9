package dev.clientnicks;

import dev.clientnicks.SkyblockContext;
import dev.clientnicks.VisualSettings;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class DamageSplashHelper {
    private DamageSplashHelper() {
    }

    public static void apply(Object object, Object object2) {
        if (!VisualSettings.get("damageSplash") || !object.getClass().getSimpleName().equals("ArmorStand")) {
            return;
        }
        try {
            String string;
            boolean bl;
            Field field = object2.getClass().getField("nameTag");
            Object object3 = field.get(object2);
            if (object3 == null) {
                return;
            }
            String string2 = (String)object3.getClass().getMethod("getString", new Class[0]).invoke(object3, new Object[0]);
            String string3 = string2.replaceAll("(?i)\u00a7[0-9a-fk-or]", "").trim();
            if (string3.length() > 40 || !string3.matches("[\\d, .\u2727\u2726\u2694\u2620\u2764\u2739\u2733\u2741\u272f\u270e]+")) {
                return;
            }
            boolean bl2 = false;
            boolean bl3 = bl = VisualSettings.get("damageHide") || SkyblockContext.isDungeon() && (bl2 && VisualSettings.get("damageBoss") || !bl2 && VisualSettings.get("damageClear"));
            if (bl) {
                field.set(object2, null);
                return;
            }
            if (VisualSettings.get("damageUppercase") && !(string = string2.replace('k', 'K').replace('m', 'M').replace('b', 'B')).equals(string2)) {
                Class<?> clazz = Class.forName("net.minecraft.network.chat.Component");
                Object object4 = clazz.getMethod("literal", String.class).invoke(null, string);
                Object object5 = object3.getClass().getMethod("getStyle", new Class[0]).invoke(object3, new Object[0]);
                for (Method method : object4.getClass().getMethods()) {
                    if (!method.getName().equals("setStyle") || method.getParameterCount() != 1) continue;
                    method.invoke(object4, object5);
                    break;
                }
                field.set(object2, object4);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}

