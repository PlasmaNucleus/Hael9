package dev.clientnicks;

import dev.clientnicks.VisualSettings;

public final class EnabledFeatureColors {
    private EnabledFeatureColors() {
    }

    public static int textColor(boolean bl) {
        return bl && VisualSettings.get("staticEnabledColor") ? -10307362 : -985608;
    }
}

