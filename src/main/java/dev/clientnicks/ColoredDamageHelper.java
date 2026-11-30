package dev.clientnicks;

import dev.clientnicks.VisualSettings;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ColoredDamageHelper {
    private static final Pattern NUMBER = Pattern.compile("(?<![0-9])([0-9][0-9,]{3,})(?![0-9])");

    private ColoredDamageHelper() {
    }

    public static void apply(Object object, Object object2) {
        if (!VisualSettings.get("compactDamage") || !"ArmorStand".equals(object.getClass().getSimpleName())) {
            return;
        }
        try {
            Object object3;
            Field field = object2.getClass().getField("nameTag");
            Object object4 = field.get(object2);
            if (object4 == null) {
                return;
            }
            String string = (String)object4.getClass().getMethod("getString", new Class[0]).invoke(object4, new Object[0]);
            if (string.length() > 60 || string.matches(".*[A-Za-z].*")) {
                return;
            }
            Matcher matcher = NUMBER.matcher(string);
            ArrayList<Replacement> arrayList = new ArrayList<Replacement>();
            while (matcher.find()) {
                long l;
                object3 = matcher.group(1);
                try {
                    l = Long.parseLong(((String)object3).replace(",", ""));
                }
                catch (NumberFormatException numberFormatException) {
                    continue;
                }
                if (l < 1000L) continue;
                String string2 = ColoredDamageHelper.compact(l);
                arrayList.add(new Replacement(matcher.start(1), matcher.end(1), string2));
            }
            if (arrayList.isEmpty()) {
                return;
            }
            object3 = ColoredDamageHelper.styles(object4, string);
            ArrayList<Object> arrayList2 = new ArrayList<Object>();
            StringBuilder stringBuilder = new StringBuilder();
            int n = 0;
            for (Replacement replacement : arrayList) {
                ColoredDamageHelper.appendOriginal(stringBuilder, arrayList2, string, (List<Object>)object3, n, replacement.start);
                for (int i = 0; i < replacement.value.length(); ++i) {
                    stringBuilder.append(replacement.value.charAt(i));
                    int n2 = replacement.value.length() <= 1 ? 0 : Math.round((float)i * ((float)(replacement.end - replacement.start) - 1.0f) / (float)(replacement.value.length() - 1));
                    arrayList2.add(ColoredDamageHelper.styleAt((List<Object>)object3, replacement.start + n2));
                }
                n = replacement.end;
            }
            ColoredDamageHelper.appendOriginal(stringBuilder, arrayList2, string, (List<Object>)object3, n, string.length());
            Object object5 = ColoredDamageHelper.rebuild(object4, stringBuilder.toString(), arrayList2);
            if (object5 != null) {
                field.set(object2, object5);
            }
        }
        catch (LinkageError | ReflectiveOperationException throwable) {
            // empty catch block
        }
    }

    private static String compact(long l) {
        double d;
        d = l >= 1000000000L ? 1.0E9 : (l >= 1000000L ? 1000000.0 : 1000.0);
        String string = d == 1.0E9 ? "B" : (d == 1000000.0 ? "M" : "K");
        double d3 = (double)l / d;
        String string2 = String.format(Locale.ROOT, d3 >= 100.0 ? "%.0f" : (d3 >= 10.0 ? "%.1f" : "%.2f"), d3);
        if (string2.contains(".")) {
            string2 = string2.replaceFirst("0+$", "").replaceFirst("\\.$", "");
        }
        return string2 + string;
    }

    private static void appendOriginal(StringBuilder stringBuilder, List<Object> list, String string, List<Object> list2, int n, int n2) {
        for (int i = n; i < n2; ++i) {
            stringBuilder.append(string.charAt(i));
            list.add(ColoredDamageHelper.styleAt(list2, i));
        }
    }

    private static Object styleAt(List<Object> list, int n) {
        return list.isEmpty() ? null : list.get(Math.max(0, Math.min(list.size() - 1, n)));
    }

    private static List<Object> styles(Object object2, String string) throws ReflectiveOperationException {
        ArrayList<Object> arrayList = new ArrayList<Object>();
        Object object3 = object2.getClass().getMethod("getStyle", new Class[0]).invoke(object2, new Object[0]);
        for (Method method2 : object2.getClass().getMethods()) {
            if (!method2.getName().equals("visit") || method2.getParameterCount() != 2 || !method2.getParameterTypes()[0].getName().endsWith("$StyledContentConsumer")) continue;
            Class<?> clazz = method2.getParameterTypes()[0];
            Object object4 = Proxy.newProxyInstance(clazz.getClassLoader(), new Class[]{clazz}, (object, method, objectArray) -> {
                if ("accept".equals(method.getName()) && objectArray != null && objectArray.length == 2 && objectArray[1] instanceof String segment) {
                    for (int i = 0; i < segment.length(); ++i) {
                        arrayList.add(objectArray[0]);
                    }
                    return Optional.empty();
                }
                if ("hashCode".equals(method.getName())) {
                    return System.identityHashCode(object);
                }
                if ("toString".equals(method.getName())) {
                    return "hael9-styled-damage";
                }
                return null;
            });
            method2.invoke(object2, object4, object3);
            break;
        }
        while (arrayList.size() < string.length()) {
            arrayList.add(object3);
        }
        return arrayList;
    }

    private static Object rebuild(Object object, String string, List<Object> list) throws ReflectiveOperationException {
        Class<?> clazz = Class.forName("net.minecraft.network.chat.Component");
        Method method = clazz.getMethod("literal", String.class);
        Object object2 = method.invoke(null, "");
        Method method2 = object2.getClass().getMethod("append", clazz);
        Object object3 = null;
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < string.length(); ++i) {
            Object object4 = list.get(i);
            if (stringBuilder.length() > 0 && !Objects.equals(object4, object3)) {
                ColoredDamageHelper.appendPart(object2, method2, method, stringBuilder.toString(), object3);
                stringBuilder.setLength(0);
            }
            stringBuilder.append(string.charAt(i));
            object3 = object4;
        }
        if (stringBuilder.length() > 0) {
            ColoredDamageHelper.appendPart(object2, method2, method, stringBuilder.toString(), object3);
        }
        return object2;
    }

    private static void appendPart(Object object, Method method, Method method2, String string, Object object2) throws ReflectiveOperationException {
        Object object3 = method2.invoke(null, string);
        if (object2 != null) {
            object3.getClass().getMethod("setStyle", object2.getClass()).invoke(object3, object2);
        }
        method.invoke(object, object3);
    }

    private record Replacement(int start, int end, String value) {
    }
}

