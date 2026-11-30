package dev.clientnicks;

import dev.clientnicks.VisualSettings;

public final class BorderlessBridge {
    private static Boolean applied;
    private static boolean warned;

    private BorderlessBridge() {
    }

    public static void applyIfChanged() {
        block5: {
            boolean bl = VisualSettings.get("borderlessFullscreen");
            if (applied != null && applied == bl) {
                return;
            }
            try {
                Class<?> clazz = Class.forName("b100.fullscreenfix.FullscreenFix");
                Class<?> clazz2 = Class.forName("b100.fullscreenfix.FullscreenMode");
                Enum enum_ = Enum.valueOf(clazz2.asSubclass(Enum.class), bl ? "BORDERLESS" : "OFF");
                clazz.getMethod("setFullscreenMode", clazz2).invoke(null, enum_);
                applied = bl;
                warned = false;
            }
            catch (ClassNotFoundException classNotFoundException) {
                if (bl && !warned) {
                    warned = true;
                    System.err.println("[hael9] BorderlessFullscreen requires the BorderlessFullscreen mod.");
                }
            }
            catch (Throwable throwable) {
                if (warned) break block5;
                warned = true;
                System.err.println("[hael9] Could not change fullscreen mode: " + String.valueOf(throwable));
            }
        }
    }

    public static boolean available() {
        try {
            Class.forName("b100.fullscreenfix.FullscreenFix");
            return true;
        }
        catch (Throwable throwable) {
            return false;
        }
    }
}

