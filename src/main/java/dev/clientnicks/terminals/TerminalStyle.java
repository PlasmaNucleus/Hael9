package dev.clientnicks.terminals;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.MenuCard;

/** How the terminal screen looks. Read from the options once, when a terminal opens. */
final class TerminalStyle {
    /** A slot that is part of the solution: its colour, or 0 for a plain slot, and the text on it. */
    record Mark(int color, String text) {
    }

    private static final int HEADER_ALPHA = MenuCard.SURFACE >>> 24;
    private static final int BODY_ALPHA = MenuCard.BODY >>> 24;
    private static final int DARK_TEXT = 0xFF101416;
    private static final int LIGHT_TEXT = 0xFFFFFFFF;

    final boolean chroma = AddonOptions.yes(TerminalOptions.CHROMA_EDGE);
    final boolean showName = AddonOptions.yes(TerminalOptions.SHOW_NAME);
    /** Corner radius, slot gap and inner margin in GUI pixels. */
    final int radius = AddonOptions.num(TerminalOptions.SMOOTHNESS, 6, 0, 15);
    final int gap = AddonOptions.num(TerminalOptions.GAP, 4, 0, 12);
    /** At least as wide as the edge, so that the buttons never cover it. */
    final int padding = Math.max(1, AddonOptions.num(TerminalOptions.PADDING, 8, 0, 20));
    final SlotStyle slotStyle = SlotStyle.chosen();
    final boolean emptySlots = AddonOptions.yes(TerminalOptions.EMPTY_SLOTS);
    final int edge = color(TerminalOptions.EDGE);
    final int titleColor = color(TerminalOptions.TITLE);
    final int surface;
    final int body;
    final int melodyColumn = color(TerminalOptions.MELODY_COLUMN);
    final int melodyPointer = color(TerminalOptions.MELODY_POINTER);
    final int melodyReady = color(TerminalOptions.MELODY_READY);
    final int melodyWait = color(TerminalOptions.MELODY_WAIT);

    private final boolean autoText = AddonOptions.yes(TerminalOptions.AUTO_TEXT);
    private final int text = color(TerminalOptions.TEXT);
    private final float size = AddonOptions.num(TerminalOptions.SIZE, 100, 50, 300) / 100f;
    private final float melodySize = AddonOptions.num(TerminalOptions.MELODY_SIZE, 100, 50, 300) / 100f;
    private final int panes = color(TerminalOptions.PANES);
    private final int colors = color(TerminalOptions.COLORS);
    private final int startsWith = color(TerminalOptions.STARTS_WITH);
    /** Colours for the next number, the one after it, and so on. */
    private final int[] numbers = {color(TerminalOptions.NUMBER_1), color(TerminalOptions.NUMBER_2),
            color(TerminalOptions.NUMBER_3), color(TerminalOptions.NUMBER_4)};
    private final int numbersColored = AddonOptions.num(TerminalOptions.NUMBERS_COLORED, 3, 1, 4);
    private final boolean showNumbers = AddonOptions.yes(TerminalOptions.NUMBERS_SHOWN);
    private final int rubixLeft1 = color(TerminalOptions.RUBIX_LEFT_1);
    private final int rubixLeft2 = color(TerminalOptions.RUBIX_LEFT_2);
    private final int rubixRight1 = color(TerminalOptions.RUBIX_RIGHT_1);
    private final int rubixRight2 = color(TerminalOptions.RUBIX_RIGHT_2);

    TerminalStyle() {
        int background = color(TerminalOptions.BACKGROUND) & 0xFFFFFF;
        int opacity = AddonOptions.num(TerminalOptions.BACKGROUND_OPACITY, 85, 0, 100);
        // At the normal 85% this is exactly the Leap Menu's card, whose header is a little more solid than its body.
        body = Math.min(0xFF, Math.round(BODY_ALPHA * opacity / 85f)) << 24 | background;
        surface = Math.min(0xFF, Math.round(HEADER_ALPHA * opacity / 85f)) << 24 | background;
    }

    private static int color(String key) {
        return 0xFF000000 | AddonOptions.color(key, 0xFFFFFFFF);
    }

    /** The colour of the text on a button. */
    int textOn(int button) {
        if (!autoText) {
            return text;
        }
        if (slotStyle == SlotStyle.OUTLINED) {
            // The middle of an outlined button is always dark.
            return LIGHT_TEXT;
        }
        // How bright the eye finds the colour, from 0 to 1.
        float brightness = (0.299f * (button >> 16 & 0xFF) + 0.587f * (button >> 8 & 0xFF) + 0.114f * (button & 0xFF)) / 255f;
        return brightness > 0.45f ? DARK_TEXT : LIGHT_TEXT;
    }

    float size(TerminalType type) {
        return type == TerminalType.MELODY ? melodySize : size;
    }

    /** How to mark a slot, or null when it needs no click. Melody draws its slots differently. */
    Mark mark(Terminal terminal, int slot) {
        int order = terminal.order(slot);
        if (order < 0) {
            return null;
        }
        return switch (terminal.type) {
            case PANES -> new Mark(panes, "");
            case COLORS -> new Mark(colors, "");
            case STARTS_WITH -> new Mark(startsWith, "");
            case NUMBERS -> new Mark(order < numbersColored ? numbers[order] : 0,
                    showNumbers ? Integer.toString(((Terminal.Numbers) terminal).number(slot)) : "");
            case RUBIX -> {
                int clicks = terminal.clicksFor(slot);
                int color = clicks < 0 ? clicks < -1 ? rubixRight2 : rubixRight1 : clicks > 1 ? rubixLeft2 : rubixLeft1;
                yield new Mark(color, Integer.toString(clicks));
            }
            case MELODY -> null;
        };
    }
}
