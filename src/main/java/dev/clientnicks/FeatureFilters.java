package dev.clientnicks;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.ArrayList;

public final class FeatureFilters {
    private FeatureFilters() {
    }

    public static Object stripDeprecated(Object object) {
        try {
            int n = Array.getLength(object);
            ArrayList<Object> arrayList = new ArrayList<Object>();
            for (int i = 0; i < n; ++i) {
                Object object2 = Array.get(object, i);
                Method method = object2.getClass().getMethod("id", new Class[0]);
                String string = (String)method.invoke(object2, new Object[0]);
                if ("wardrobeKeybinds".equals(string) || "loadoutKeybinds".equals(string)) continue;
                arrayList.add(object2);
            }
            Object object3 = Array.newInstance(object.getClass().getComponentType(), arrayList.size());
            for (int i = 0; i < arrayList.size(); ++i) {
                Array.set(object3, i, arrayList.get(i));
            }
            return object3;
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            throw new IllegalStateException("Unable to filter retired SkyBlock features", reflectiveOperationException);
        }
    }
}

