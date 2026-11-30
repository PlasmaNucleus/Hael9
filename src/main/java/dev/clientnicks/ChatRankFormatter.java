package dev.clientnicks;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChatRankFormatter {
    private static final Pattern RANK = Pattern.compile("\\[(?:MVP\\+{0,2}|VIP\\+?|YOUTUBE|ADMIN|OWNER|MOD|HELPER|GM|PIG\\+{0,3}|MOJANG|STAFF|BUILD\\s*TEAM)\\]", 2);
    private static final Pattern PARTY = Pattern.compile("(?:^|\\s)Party\\s*>", 2);
    private static boolean warned;

    private ChatRankFormatter() {
    }

    public static String plain(String string, boolean bl, boolean bl2, String string2) {
        boolean bl3;
        if (string == null) {
            return null;
        }
        Matcher matcher = RANK.matcher(string);
        if (!matcher.find()) {
            return string;
        }
        Matcher matcher2 = PARTY.matcher(string);
        boolean bl4 = bl3 = matcher2.find() && matcher2.start() <= matcher.start();
        if (bl3 && bl && matcher.start() < ChatRankFormatter.firstColon(string, matcher2.end())) {
            int n = matcher.end();
            if (n < string.length() && string.charAt(n) == ' ') {
                ++n;
            }
            return string.substring(0, matcher.start()) + string.substring(n);
        }
        if (bl2) {
            return string.substring(0, matcher.start()) + "[" + string2 + "]" + string.substring(matcher.end());
        }
        return string;
    }

    private static int firstColon(String string, int n) {
        int n2 = string.indexOf(58, n);
        return n2 < 0 ? string.length() : n2;
    }

    public static Object format(Object object) {
        return object;
    }

    private static boolean belongsToLocalPlayer(String string, int n) {
        try {
            int n2;
            Object object;
            Class<?> clazz = Class.forName("net.minecraft.client.Minecraft");
            Object object2 = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            Object object3 = null;
            try {
                object = clazz.getField("player").get(object2);
                if (object != null) {
                    Object object4 = object.getClass().getMethod("getGameProfile", new Class[0]).invoke(object, new Object[0]);
                    object3 = object4.getClass().getMethod("getName", new Class[0]).invoke(object4, new Object[0]);
                }
            }
            catch (ReflectiveOperationException reflectiveOperationException) {
                // empty catch block
            }
            if (object3 == null) {
                try {
                    object = clazz.getMethod("getUser", new Class[0]).invoke(object2, new Object[0]);
                    object3 = object.getClass().getMethod("getName", new Class[0]).invoke(object, new Object[0]);
                }
                catch (ReflectiveOperationException reflectiveOperationException) {
                    // empty catch block
                }
            }
            if (!(object3 instanceof String) || ((String)(object = (String)object3)).isBlank()) {
                return false;
            }
            for (n2 = n; n2 < string.length() && Character.isWhitespace(string.charAt(n2)); ++n2) {
            }
            int n3 = n2 + ((String)object).length();
            return n3 <= string.length() && string.regionMatches(true, n2, (String)object, 0, ((String)object).length()) && (n3 == string.length() || !Character.isLetterOrDigit(string.charAt(n3)) && string.charAt(n3) != '_');
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            return false;
        }
    }

    private static void collect(List<Span> list, String string, List<Object> list2, int n, int n2) {
        for (int i = n; i < n2; ++i) {
            Object object = list2.size() > i ? list2.get(i) : null;
            list.add(new Span(string.substring(i, i + 1), object, -1));
        }
    }

    private static List<Object> flatten(Object object2, String string) throws ReflectiveOperationException {
        Class<?> clazz = Class.forName("net.minecraft.network.chat.Component");
        Class<?> clazz2 = Class.forName("net.minecraft.network.chat.Style");
        Class<?> clazz3 = Class.forName("net.minecraft.network.chat.FormattedText$StyledContentConsumer");
        ArrayList<Segment> arrayList = new ArrayList<>();
        Object object3 = Proxy.newProxyInstance(clazz3.getClassLoader(), new Class[]{clazz3}, (object, method, objectArray) -> {
            if (method.getName().equals("accept") && objectArray != null && objectArray.length == 2) {
                arrayList.add(new Segment((String)objectArray[1], objectArray[0]));
                return Optional.empty();
            }
            if (method.getName().equals("hashCode")) {
                return System.identityHashCode(object);
            }
            if (method.getName().equals("equals")) {
                return object == objectArray[0];
            }
            return null;
        });
        Object object4 = clazz2.getField("EMPTY").get(null);
        clazz.getMethod("visit", clazz3, clazz2).invoke(object2, object3, object4);
        StringBuilder stringBuilder = new StringBuilder();
        ArrayList<Object> arrayList2 = new ArrayList<Object>();
        for (Segment segment : arrayList) {
            stringBuilder.append(segment.text);
            for (int i = 0; i < segment.text.length(); ++i) {
                arrayList2.add(segment.style);
            }
        }
        if (!string.equals(stringBuilder.toString())) {
            arrayList2.clear();
            Object object5 = clazz.getMethod("getStyle", new Class[0]).invoke(object2, new Object[0]);
            for (int i = 0; i < string.length(); ++i) {
                arrayList2.add(object5);
            }
        }
        return arrayList2;
    }

    private static final class Span {
        final String text;
        final Object style;
        final int color;

        Span(String string, Object object, int n) {
            this.text = string;
            this.style = object;
            this.color = n;
        }
    }

    private static final class Segment {
        final String text;
        final Object style;

        Segment(String string, Object object) {
            this.text = string;
            this.style = object;
        }
    }
}

