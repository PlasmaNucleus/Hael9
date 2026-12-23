package dev.clientnicks.terminals;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.Hael9Config;
import java.util.Locale;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

/** The best time for each terminal. Real terminals and simulated ones are kept apart. */
public final class TerminalTimes {
    private static final long RESET_CONFIRM_MS = 4000;

    private static long resetPressedAt = -RESET_CONFIRM_MS;

    private TerminalTimes() {
    }

    private static String key(TerminalType type, boolean simulated) {
        return (simulated ? "sim." : "best.") + type.name().toLowerCase(Locale.ROOT);
    }

    /** The best time in milliseconds, or 0 when there is none yet. */
    static long best(TerminalType type, boolean simulated) {
        try {
            return Long.parseLong(Hael9Config.section(Hael9Config.TERMINALS).getProperty(key(type, simulated), "0"));
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    /** Takes in the time of a finished terminal. Returns a line about it, such as "Rubix solved in 2.31s (best 2.05s)". */
    static String finished(TerminalType type, long millis, boolean simulated) {
        long best = best(type, simulated);
        boolean better = best == 0 || millis < best;
        if (better) {
            Properties times = Hael9Config.section(Hael9Config.TERMINALS);
            times.setProperty(key(type, simulated), Long.toString(millis));
            Hael9Config.saveSection(Hael9Config.TERMINALS, times);
        }
        return type.label + " solved in " + seconds(millis) + (better ? " (new best!)" : " (best " + seconds(best) + ")");
    }

    static String seconds(long millis) {
        return String.format(Locale.ROOT, "%.2fs", millis / 1000.0);
    }

    /** Shows the player a line in chat that nobody else sees. */
    static void tell(String line) {
        Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(
                colored("[hael9] ", 0x4FD8E0).append(colored(line, 0xFFFFFF)));
    }

    private static MutableComponent colored(String text, int rgb) {
        return Component.literal(text).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)));
    }

    // ---- Reset button --------------------------------------------------------------------

    private static boolean confirming() {
        return TerminalView.now() - resetPressedAt < RESET_CONFIRM_MS;
    }

    /** The text of the reset button in the /hael9 menu. */
    public static String resetText() {
        return confirming() ? "Click to Confirm" : "Reset Best Times";
    }

    /** Clears every best time when pressed twice in a row. */
    public static void pressReset() {
        if (confirming()) {
            Hael9Config.saveSection(Hael9Config.TERMINALS, new Properties());
            resetPressedAt -= RESET_CONFIRM_MS;
        } else {
            resetPressedAt = TerminalView.now();
        }
    }
}
