package dev.clientnicks.menu;

import dev.clientnicks.VisualSettings;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * A row in the /hael9 menu. Left-click runs {@code toggle}; right-click shows {@code options}.
 * Most features store their switch as {@code feature.<id>} in the visuals section of {@code hael9.properties}.
 */
public record MenuFeature(String id, String label, String help, BooleanSupplier enabled, Runnable toggle,
                          List<MenuOption> options) {

    /** A feature whose switch is the plain {@code feature.<id>} flag. */
    public static MenuFeature of(String id, String label, String help, MenuOption... options) {
        return new MenuFeature(id, label, help, () -> VisualSettings.get(id),
                () -> VisualSettings.set(id, !VisualSettings.get(id)), List.of(options));
    }

    public boolean expandable() {
        return !options.isEmpty();
    }
}
