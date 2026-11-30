package dev.clientnicks;

import dev.clientnicks.CommandBindings;
import dev.clientnicks.MageInputGate;
import java.lang.reflect.Field;

public final class MouseInputBridge {
    private MouseInputBridge() {
    }

    public static int encode(int n) {
        return 10000 + n;
    }

    public static String display(Object object) {
        Integer n;
        if (object instanceof Integer && (n = (Integer)object) >= 10001 && n <= 10024) {
            return "Mouse " + (n - 10000);
        }
        return String.valueOf(object);
    }

    public static String format(int n, String string) {
        return MouseInputBridge.display(n) + ": " + string;
    }

    public static void onButton(Object object, int n) {
        if (object == null) {
            return;
        }
        try {
            int n2 = ((Number)object.getClass().getMethod("button", new Class[0]).invoke(object, new Object[0])).intValue();
            MageInputGate.mouse(n2, n);
            if (n != 1) {
                return;
            }
            Object object2 = Class.forName("net.minecraft.client.Minecraft").getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            Object object3 = object2.getClass().getField("gui").get(object2);
            Object object4 = object3.getClass().getMethod("screen", new Class[0]).invoke(object3, new Object[0]);
            if (object4 == null) {
                CommandBindings.pressed(MouseInputBridge.encode(n2));
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Field f(Class<?> clazz, String string) throws Exception {
        for (Class<?> clazz2 = clazz; clazz2 != null; clazz2 = clazz2.getSuperclass()) {
            try {
                Field field = clazz2.getDeclaredField(string);
                field.setAccessible(true);
                return field;
            }
            catch (NoSuchFieldException noSuchFieldException) {
                continue;
            }
        }
        throw new NoSuchFieldException(string);
    }

    public static boolean capture(Object object, Object object2) {
        try {
            Field field = MouseInputBridge.f(object.getClass(), "capturing");
            if (!field.getBoolean(object)) {
                return false;
            }
            int n = ((Number)object2.getClass().getMethod("button", new Class[0]).invoke(object2, new Object[0])).intValue();
            if (n <= 0) {
                return false;
            }
            MouseInputBridge.f(object.getClass(), "key").setInt(object, MouseInputBridge.encode(n));
            field.setBoolean(object, false);
            MouseInputBridge.f(object.getClass(), "status").set(object, "Mouse " + n + " selected");
            return true;
        }
        catch (Throwable throwable) {
            return false;
        }
    }
}

