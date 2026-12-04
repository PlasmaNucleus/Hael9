package dev.clientnicks;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** Hide Radio Message: drops the chosen Blazetekk Ham Radio status lines from chat. */
public final class RadioMessages {
    private static final String WEAK = "your radio is weak. find another enjoyer to boost it.";
    private static final String STRONG = "your radio signal is strong!";
    private static final String ENJOYERS = "your radio lost signal. there's too many enjoyers on this channel.";

    private RadioMessages() {
    }

    /** Fabric's allow-game-message hook: {@code false} keeps the message out of chat. */
    public static boolean allow(Component message, boolean overlay) {
        if (overlay || message == null || !VisualSettings.get("hideRadio")) {
            return true;
        }
        String text = normalize(message.getString());
        if (!text.startsWith("your radio")) {
            return true;
        }
        return !((text.equals(WEAK) && AddonOptions.yes("radioHideWeak"))
                || (text.equals(STRONG) && AddonOptions.yes("radioHideStrong"))
                || (text.equals(ENJOYERS) && AddonOptions.yes("radioHideEnjoyers")));
    }

    private static String normalize(String text) {
        return text.replaceAll("(?i)§[0-9a-fk-or]", "")
                .replace('’', '\'')
                .replace(' ', ' ')
                .replaceAll("\\s+", " ")
                .strip()
                .toLowerCase(Locale.ROOT);
    }
}
