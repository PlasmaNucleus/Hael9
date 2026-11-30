package dev.clientnicks;

import dev.clientnicks.LevelToggle;
import dev.clientnicks.NametagToggle;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Supplier;

public final class LevelUi {
    private LevelUi() {
    }

    public static void addButtons(Object object) {
        try {
            Class<?> clazz = object.getClass();
            Field field = clazz.getDeclaredField("left");
            Field field2 = clazz.getDeclaredField("top");
            Field field3 = clazz.getDeclaredField("buttons");
            field.setAccessible(true);
            field2.setAccessible(true);
            field3.setAccessible(true);
            int n = field.getInt(object);
            int n2 = field2.getInt(object);
            List list = (List)field3.get(object);
            Class<?> clazz2 = Class.forName("dev.clientnicks.NickScreen$Btn");
            Constructor<?> constructor = clazz2.getDeclaredConstructor(Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Supplier.class, Runnable.class);
            constructor.setAccessible(true);
            LevelUi.add(list, constructor, n + 82, n2 + 166, 62, 18, 0);
            LevelUi.add(list, constructor, n + 148, n2 + 166, 58, 18, 1);
            LevelUi.add(list, constructor, n + 210, n2 + 166, 98, 18, 2);
            LevelUi.addNametag(list, constructor, n + 106, n2 + 210, 98, 18, 3);
            LevelUi.addNametag(list, constructor, n + 208, n2 + 210, 100, 18, 4);
        }
        catch (Throwable throwable) {
            System.err.println("[Client Nicks] Could not add level visibility buttons: " + String.valueOf(throwable));
        }
    }

    private static void addNametag(List<Object> list, Constructor<?> constructor, int n, int n2, int n3, int n4, int n5) throws Exception {
        NametagToggle nametagToggle = new NametagToggle(n5);
        list.add(constructor.newInstance(n, n2, n3, n4, nametagToggle, nametagToggle));
    }

    private static void add(List<Object> list, Constructor<?> constructor, int n, int n2, int n3, int n4, int n5) throws Exception {
        LevelToggle levelToggle = new LevelToggle(n5);
        list.add(constructor.newInstance(n, n2, n3, n4, levelToggle, levelToggle));
    }
}

