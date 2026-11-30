package dev.clientnicks;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

public final class FeatureLayout19 {
    private FeatureLayout19() {
    }

    public static Object dungeons(Object object) {
        return FeatureLayout19.append(Array.newInstance(object.getClass().getComponentType(), 0), "lbTimer", "LB Timer", "Dungeons: game-tick countdown after lightning callouts. Right-click to expand, then click Target Tick to type the release tick.");
    }

    public static Object misc(Object object) {
        return FeatureLayout19.append(FeatureLayout19.append(object, "leatherHexTooltip", "Leather Hex Tooltip", "Append a #RRGGBB dye code to dyed leather-armour lore."), "staticEnabledColor", "Static Enabled Colour", "Show active features in the column-accent cyan rather than animated polychromatic shading (enabled by default).");
    }

    public static Object without(Object object, String string) {
        try {
            Object[] objectArray = (Object[])object;
            Class<?> clazz = object.getClass().getComponentType();
            Method method = clazz.getMethod("id", new Class[0]);
            int n = 0;
            for (Object object2 : objectArray) {
                if (string.equals(method.invoke(object2, new Object[0]))) continue;
                ++n;
            }
            if (n == objectArray.length) {
                return object;
            }
            Object object3 = Array.newInstance(clazz, n);
            int n2 = 0;
            for (Object object4 : objectArray) {
                if (string.equals(method.invoke(object4, new Object[0]))) continue;
                Array.set(object3, n2++, object4);
            }
            return object3;
        }
        catch (Exception exception) {
            throw new IllegalStateException("Unable to remove feature " + string, exception);
        }
    }

    private static Object append(Object object, String string, String string2, String string3) {
        try {
            Object[] objectArray = (Object[])object;
            Class<?> clazz = object.getClass().getComponentType();
            for (Object object2 : objectArray) {
                if (!string.equals(clazz.getMethod("id", new Class[0]).invoke(object2, new Object[0]))) continue;
                return object;
            }
            Constructor<?> constructor = clazz.getDeclaredConstructor(String.class, String.class, String.class);
            constructor.setAccessible(true);
            Object object3 = Array.newInstance(clazz, objectArray.length + 1);
            for (int i = 0; i < objectArray.length; ++i) {
                Array.set(object3, i, objectArray[i]);
            }
            Array.set(object3, objectArray.length, constructor.newInstance(string, string2, string3));
            return object3;
        }
        catch (Exception exception) {
            throw new IllegalStateException("Unable to add feature " + string, exception);
        }
    }
}

