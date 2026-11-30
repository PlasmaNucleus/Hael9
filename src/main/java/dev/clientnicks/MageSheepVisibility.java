package dev.clientnicks;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.SkyblockContext;
import dev.clientnicks.VisualSettings;

public final class MageSheepVisibility {
    private MageSheepVisibility() {
    }

    public static boolean hide(Object object) {
        return object != null && VisualSettings.get("mageBeam") && AddonOptions.yes("beamHideSheep") && object.getClass().getName().endsWith(".Sheep") && SkyblockContext.isDungeon();
    }
}

