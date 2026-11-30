package dev.clientnicks;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.ArrayList;

public final class FeatureStrip {
    private FeatureStrip() {
    }

    public static Object remove(Object object) {
        if (object == null || !object.getClass().isArray()) {
            return object;
        }
        Class<?> clazz = object.getClass().getComponentType();
        int n = Array.getLength(object);
        ArrayList<Object> arrayList = new ArrayList<Object>(n);
        for (int i = 0; i < n; ++i) {
            Object object2;
            Object object3 = Array.get(object, i);
            Object object4 = "";
            try {
                object2 = clazz.getDeclaredMethod("id", new Class[0]);
                ((Method)object2).setAccessible(true);
                object4 = String.valueOf(((Method)object2).invoke(object3, new Object[0]));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            object2 = "";
            try {
                Method method = clazz.getDeclaredMethod("label", new Class[0]);
                method.setAccessible(true);
                object2 = String.valueOf(method.invoke(object3, new Object[0]));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            if (((String)object4).equals("disableEmblems") || ((String)object4).equals("confirmDisconnect") || ((String)object4).equals("damageSplash") || ((String)object2).equalsIgnoreCase("Damage Splash")) continue;
            arrayList.add(object3);
        }
        Object object5 = Array.newInstance(clazz, arrayList.size());
        for (int i = 0; i < arrayList.size(); ++i) {
            Array.set(object5, i, arrayList.get(i));
        }
        return object5;
    }
}

