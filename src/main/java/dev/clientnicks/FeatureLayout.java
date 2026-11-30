package dev.clientnicks;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class FeatureLayout {
    private FeatureLayout() {
    }

    private static String id(Object object) {
        try {
            Method method = object.getClass().getMethod("id", new Class[0]);
            return (String)method.invoke(object, new Object[0]);
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            return "";
        }
    }

    private static Object arrayOf(Object[] objectArray, List<Object> list) {
        Object object = Array.newInstance(objectArray.getClass().getComponentType(), list.size());
        for (int i = 0; i < list.size(); ++i) {
            Array.set(object, i, list.get(i));
        }
        return object;
    }

    public static Object visuals(Object[] objectArray) {
        ArrayList<Object> arrayList = new ArrayList<Object>();
        for (Object object2 : objectArray) {
            if (FeatureLayout.id(object2).equals("compactDamage")) continue;
            arrayList.add(object2);
        }
        boolean bl = arrayList.stream().anyMatch(object -> FeatureLayout.id(object).equals("disableEnchantmentGlint"));
        if (!bl) {
            try {
                Constructor<?> constructor = objectArray.getClass().getComponentType().getDeclaredConstructor(String.class, String.class, String.class);
                constructor.setAccessible(true);
                arrayList.add(constructor.newInstance("disableEnchantmentGlint", "Disable Enchantment Glint", "Hide the enchanted shimmer on items (client-side only)."));
            }
            catch (ReflectiveOperationException reflectiveOperationException) {
                System.err.println("[hael9] Failed to add glint setting: " + String.valueOf(reflectiveOperationException));
            }
        }
        return FeatureLayout.arrayOf(objectArray, arrayList);
    }

    public static Object skyblock(Object[] objectArray, Object[] objectArray2) {
        ArrayList<Object> arrayList = new ArrayList<Object>();
        for (Object object2 : objectArray) {
            arrayList.add(object2);
        }
        boolean bl = arrayList.stream().anyMatch(object -> FeatureLayout.id(object).equals("compactDamage"));
        if (!bl) {
            for (Object object3 : objectArray2) {
                if (!FeatureLayout.id(object3).equals("compactDamage")) continue;
                arrayList.add(object3);
                break;
            }
        }
        return FeatureLayout.arrayOf(objectArray, arrayList);
    }
}

