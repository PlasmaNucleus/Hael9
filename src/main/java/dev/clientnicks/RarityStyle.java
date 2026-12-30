package dev.clientnicks;

import java.util.Arrays;
import java.util.List;

/** How the rarity colour behind an item is drawn. The option saves the {@link #label}. */
public enum RarityStyle {
    FILLED("Filled"), OUTLINE("Outline"), FILLED_OUTLINE("Filled Outline"), CIRCLE("Circle");

    public static final String KEY = "rarityStyle";

    public final String label;

    RarityStyle(String label) {
        this.label = label;
    }

    public static List<String> labels() {
        return Arrays.stream(values()).map(style -> style.label).toList();
    }

    /** The style chosen in the options. */
    static RarityStyle chosen() {
        String saved = AddonOptions.get(KEY);
        for (RarityStyle style : values()) {
            if (style.label.equals(saved)) {
                return style;
            }
        }
        return FILLED;
    }
}
