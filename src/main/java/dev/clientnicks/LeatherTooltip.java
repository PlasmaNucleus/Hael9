package dev.clientnicks;

import dev.clientnicks.VisualSettings;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class LeatherTooltip {
    private LeatherTooltip() {
    }

    public static List<?> add(Object object, List<?> list) {
        if (list == null || !VisualSettings.get("leatherHexTooltip")) {
            return list;
        }
        try {
            Object object22;
            Object object3 = object.getClass().getMethod("getItem", new Class[0]).invoke(object, new Object[0]);
            if (!String.valueOf(object3).toLowerCase(Locale.ROOT).contains("leather")) {
                return list;
            }
            Class<?> clazz = Class.forName("net.minecraft.core.component.DataComponents");
            Object object4 = clazz.getField("DYED_COLOR").get(null);
            Method method2 = Arrays.stream(object.getClass().getMethods()).filter(method -> method.getName().equals("get") && method.getParameterCount() == 1).findFirst().orElse(null);
            if (method2 == null) {
                return list;
            }
            Object object5 = method2.invoke(object, object4);
            if (object5 == null) {
                return list;
            }
            int n = ((Number)object5.getClass().getMethod("rgb", new Class[0]).invoke(object5, new Object[0])).intValue() & 0xFFFFFF;
            String string = String.format(Locale.ROOT, "Hex: #%06X", n);
            for (Object line : list) {
                if (!line.toString().contains(string)) continue;
                return list;
            }
            Class<?> clazz2 = Class.forName("net.minecraft.network.chat.Component");
            object22 = clazz2.getMethod("literal", String.class).invoke(null, string);
            ArrayList arrayList = new ArrayList(list);
            arrayList.add(object22);
            return arrayList;
        }
        catch (Throwable throwable) {
            return list;
        }
    }
}

