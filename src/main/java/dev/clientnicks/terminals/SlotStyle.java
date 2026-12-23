package dev.clientnicks.terminals;

import dev.clientnicks.AddonOptions;

/** How a slot that needs a click is drawn. */
public enum SlotStyle {
    FILLED("Filled"), OUTLINED("Outlined"), BUTTON("Button");

    public final String label;

    SlotStyle(String label) {
        this.label = label;
    }

    /** The style chosen in the options. */
    public static SlotStyle chosen() {
        return values()[AddonOptions.num(TerminalOptions.SLOT_STYLE, 0, 0, values().length - 1)];
    }

    /** Switches to the next style (1) or the previous one (-1), going round at the ends. */
    public static void step(int direction) {
        int next = Math.floorMod(chosen().ordinal() + direction, values().length);
        AddonOptions.set(TerminalOptions.SLOT_STYLE, Integer.toString(next));
    }
}
