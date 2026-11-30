package dev.clientnicks;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.GuiEnhancer;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;

public final class ClassicExpandedStyle {
    public static final String STYLE_NAME = "Classic Expanded Controls";
    private static volatile boolean warned;
    private static Class<?> cachedScreen;
    private static Method subMethod;
    private static Method adjustMethod;
    private static Method actionMethod;
    private static Field expandedField;
    private static Method stateMethod;
    private static Field hitListField;
    private static Constructor<?> hitConstructor;
    private static Field editKeyField;
    private static Field draftField;

    private ClassicExpandedStyle() {
    }

    public static boolean handlesEnabled(String string) {
        if ("starStarred".equals(string)) {
            return true;
        }
        if ("starFel".equals(string)) {
            return true;
        }
        if ("starBat".equals(string)) {
            return true;
        }
        return "beamRainbow".equals(string) || "beamHideSheep".equals(string);
    }

    public static boolean optionEnabled(String string) {
        return AddonOptions.yes(string);
    }

    private static Method method(Class<?> clazz, String string, int n) throws ReflectiveOperationException {
        for (Method method : clazz.getDeclaredMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != n) continue;
            method.setAccessible(true);
            return method;
        }
        throw new NoSuchMethodException(String.valueOf(clazz) + "." + string + "/" + n);
    }

    private static synchronized void prepare(Object object) throws ReflectiveOperationException {
        Class<?> clazz = object.getClass();
        if (cachedScreen == clazz) {
            return;
        }
        Method method = ClassicExpandedStyle.method(clazz, "sub", 8);
        Method method2 = ClassicExpandedStyle.method(clazz, "adjust", 9);
        Method method3 = ClassicExpandedStyle.method(clazz, "action", 8);
        Field field = clazz.getDeclaredField("expanded");
        field.setAccessible(true);
        Method method4 = ClassicExpandedStyle.method(GuiEnhancer.class, "state", 1);
        Class<?> clazz2 = Class.forName("dev.clientnicks.GuiEnhancer$State");
        Field field2 = clazz2.getDeclaredField("hits");
        field2.setAccessible(true);
        Field field3 = clazz2.getDeclaredField("editKey");
        field3.setAccessible(true);
        Field field4 = clazz2.getDeclaredField("draft");
        field4.setAccessible(true);
        Class<?> clazz3 = Class.forName("dev.clientnicks.GuiEnhancer$Hit");
        Constructor<?> constructor = clazz3.getDeclaredConstructor(Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, String.class, String.class);
        constructor.setAccessible(true);
        subMethod = method;
        adjustMethod = method2;
        actionMethod = method3;
        expandedField = field;
        stateMethod = method4;
        hitListField = field2;
        editKeyField = field3;
        draftField = field4;
        hitConstructor = constructor;
        cachedScreen = clazz;
    }

    private static void hit(Object object, int n, int n2, int n3, int n4, String string, String string2) throws ReflectiveOperationException {
        List list = (List)hitListField.get(object);
        list.add(hitConstructor.newInstance(n, n2, n3, n4, string, string2));
    }

    private static int sub(Object object, Object object2, int n, int n2, int n3, int n4, String string, String string2, String string3) throws ReflectiveOperationException {
        return (Integer)subMethod.invoke(object, object2, n, n2, n3, n4, string, string2, string3);
    }

    private static int adjust(Object object, Object object2, int n, int n2, int n3, int n4, String string, String string2, String string3, String string4) throws ReflectiveOperationException {
        return (Integer)adjustMethod.invoke(object, object2, n, n2, n3, n4, string, string2, string3, string4);
    }

    private static int action(Object object, Object object2, int n, int n2, int n3, int n4, String string, String string2, String string3) throws ReflectiveOperationException {
        return (Integer)actionMethod.invoke(object, object2, n, n2, n3, n4, string, string2, string3);
    }

    public static int mageBeam(int n, Object object, Object object2, int n2, int n3, int n4, Object object3) {
        try {
            ClassicExpandedStyle.prepare(object);
            Set set = (Set)expandedField.get(object);
            if (!set.contains("mageBeam")) {
                return n;
            }
            Object object4 = stateMethod.invoke(null, object);
            int n5 = n;
            n = ClassicExpandedStyle.sub(object, object2, n2, n3, n, n4, "beamRainbow", "Polychromatic beam", "Render beam with animated rainbow colours.");
            ClassicExpandedStyle.hit(object4, n3 + 6, n5, Math.max(1, n4 - 6), 17, "beamRainbow", "toggle");
            n5 = n;
            n = ClassicExpandedStyle.sub(object, object2, n2, n3, n, n4, "beamHideSheep", "Hide Mage Sheep", "Hide the Mage Sheep entity client-side.");
            ClassicExpandedStyle.hit(object4, n3 + 6, n5, Math.max(1, n4 - 6), 17, "beamHideSheep", "toggle");
            n5 = n;
            n = ClassicExpandedStyle.adjust(object, object2, n2, n3, n, n4, "Width", AddonOptions.get("beamWidth"), "beamWidth-", "beamWidth+");
            ClassicExpandedStyle.hit(object4, n3 + n4 - 41, n5, 20, 18, "beamWidth", "minus");
            ClassicExpandedStyle.hit(object4, n3 + n4 - 21, n5, 20, 18, "beamWidth", "plus");
            n5 = n;
            n = ClassicExpandedStyle.adjust(object, object2, n2, n3, n, n4, "Duration", AddonOptions.get("beamDuration"), "beamDuration-", "beamDuration+");
            ClassicExpandedStyle.hit(object4, n3 + n4 - 41, n5, 20, 18, "beamDuration", "minus");
            ClassicExpandedStyle.hit(object4, n3 + n4 - 21, n5, 20, 18, "beamDuration", "plus");
            n5 = n;
            Object object5 = AddonOptions.get("beamColor");
            if ("beamColor".equals(editKeyField.get(object4))) {
                object5 = String.valueOf(draftField.get(object4)) + "_";
            }
            n = ClassicExpandedStyle.action(object, object2, n2, n3, n, n4, "beamColor", "Hex Color: " + (String)object5, "Enter a hex color such as #FF5555, then press Enter.");
            ClassicExpandedStyle.hit(object4, n3 + 6, n5, Math.max(1, n4 - 6), 17, "beamColor", "edit");
            return n;
        }
        catch (Throwable throwable) {
            if (!warned) {
                warned = true;
                System.err.println("[hael9] Classic Expanded Controls for Mage Beam failed: " + String.valueOf(throwable));
                throwable.printStackTrace();
            }
            return n;
        }
    }
}

