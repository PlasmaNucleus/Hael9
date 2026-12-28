package dev.clientnicks;

import java.util.Arrays;
import java.util.List;

/** How a box around a mob is drawn. Options save the {@link #label}. */
public enum BoxStyle {
    FILL("Fill"),
    FILLED_OUTLINE("Filled Outline"),
    OUTLINE("Outline");

    public final String label;

    BoxStyle(String label) {
        this.label = label;
    }

    public static List<String> labels() {
        return Arrays.stream(values()).map(style -> style.label).toList();
    }

    /** The style chosen for an extended option. */
    public static BoxStyle of(String key) {
        String saved = AddonOptions.get(key);
        for (BoxStyle style : values()) {
            if (style.label.equals(saved)) {
                return style;
            }
        }
        return FILL;
    }
}
