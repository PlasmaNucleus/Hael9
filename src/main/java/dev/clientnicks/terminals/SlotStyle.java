package dev.clientnicks.terminals;

import dev.clientnicks.AddonOptions;
import java.util.Arrays;
import java.util.List;

/** How a slot that needs a click is drawn. The option saves the {@link #label}. */
public enum SlotStyle {
    FILLED("Filled"), OUTLINED("Outlined"), BUTTON("Button");

    public final String label;

    SlotStyle(String label) {
        this.label = label;
    }

    public static List<String> labels() {
        return Arrays.stream(values()).map(style -> style.label).toList();
    }

    /** The style chosen in the options. */
    static SlotStyle chosen() {
        String saved = AddonOptions.get(TerminalOptions.SLOT_STYLE);
        return Arrays.stream(values()).filter(style -> style.label.equals(saved)).findFirst().orElse(FILLED);
    }
}
