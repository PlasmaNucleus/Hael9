package dev.clientnicks;

import dev.clientnicks.VisualSettings;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PartySimplify {
    private static final Pattern PARTY = Pattern.compile("(?is)^\\s*(?:\\[[^]]{1,35}\\]\\s*)?party\\s*>\\s*(?:\\[[^]]{1,40}\\]\\s*)?(\\(?[A-Za-z0-9_]{1,16}\\)?\\s*:\\s*.*)$");

    private PartySimplify() {
    }

    public static String plain(String string, boolean bl) {
        if (!bl || string == null) {
            return string;
        }
        Matcher matcher = PARTY.matcher(string);
        return matcher.matches() ? matcher.group(1) : string;
    }

    public static Object format(Object object) {
        if (object == null || !VisualSettings.get("hidePartyRanks")) {
            return object;
        }
        try {
            String string = (String)object.getClass().getMethod("getString", new Class[0]).invoke(object, new Object[0]);
            String string2 = PartySimplify.plain(string, true);
            if (string.equals(string2)) {
                return object;
            }
            Class<?> clazz = Class.forName("net.minecraft.network.chat.Component");
            return clazz.getMethod("literal", String.class).invoke(null, string2);
        }
        catch (Exception exception) {
            return object;
        }
    }
}

