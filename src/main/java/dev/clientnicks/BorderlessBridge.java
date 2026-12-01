package dev.clientnicks;

import net.minecraft.client.Minecraft;

/**
 * Borderless Fullscreen. Minecraft 26.3 can already run fullscreen as a borderless desktop window
 * (its "exclusive fullscreen" video option turned off), so Hael9's switch drives that option
 * instead of needing another mod.
 */
public final class BorderlessBridge {
    private static Boolean applied;
    private static boolean warned;

    private BorderlessBridge() {
    }

    /** Runs every client tick; only touches the window when the Hael9 switch changed. */
    public static void applyIfChanged() {
        boolean borderless = VisualSettings.get("borderlessFullscreen");
        if (applied != null && applied == borderless) {
            return;
        }
        // On startup with the switch off, leave the player's own video setting alone.
        if (applied == null && !borderless) {
            applied = false;
            return;
        }
        applied = borderless;
        try {
            Minecraft mc = Minecraft.getInstance();
            boolean exclusive = !borderless;
            if (mc.options.exclusiveFullscreen().get() != exclusive) {
                mc.options.exclusiveFullscreen().set(exclusive);
                mc.options.save();
            }
            mc.getWindow().setExclusiveFullscreen(exclusive);
        } catch (RuntimeException exception) {
            if (!warned) {
                warned = true;
                System.err.println("[hael9] Could not change fullscreen mode: " + exception);
            }
        }
    }
}
