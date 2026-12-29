package dev.clientnicks.terminals;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.Hael9Config;
import dev.clientnicks.TextReplacer;
import java.util.Locale;
import java.util.Properties;
import java.util.StringJoiner;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

/** Tells the player how long terminals took, and keeps the best time for each. Real and simulated ones are kept apart. */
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

    /**
     * Takes in the time of a finished terminal, and tells it in chat when Announce Time is on. Returns a
     * line that also has the best time, such as "Rubix solved in 2.31s (best 2.05s)".
     */
    static String finished(TerminalType type, long millis, boolean simulated) {
        if (AddonOptions.yes(TerminalOptions.TIMES)) {
            tell(type.label + " Completed in " + seconds(millis) + "!");
        }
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

    /** Shows the player a line in chat that nobody else sees, after a polychromatic [hael9]. */
    private static void tell(String line) {
        Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(TextReplacer.chroma("[hael9]").append(
                Component.literal(" " + line).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xFFFFFF)))));
    }

    // ---- Reset button --------------------------------------------------------------------

    private static boolean confirming() {
        return TerminalView.now() - resetPressedAt < RESET_CONFIRM_MS;
    }

    /** The text of the reset button in the /hael9 menu. */
    public static String resetText() {
        return confirming() ? "Click to Confirm" : "Reset Best Times";
    }

    /** The reset button's tooltip. It has the best times of real terminals; the simulator's menu shows its own. */
    public static String resetHelp() {
        StringJoiner times = new StringJoiner(", ", "Your best times: ", ". ").setEmptyValue("");
        for (TerminalType type : TerminalType.values()) {
            long millis = best(type, false);
            if (millis > 0) {
                times.add(type.label + " " + seconds(millis));
            }
        }
        return times + "Click twice to forget all best times, also the simulator's.";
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
