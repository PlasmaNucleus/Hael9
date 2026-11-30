package dev.clientnicks;

import dev.clientnicks.SwordPoseHelper;
import dev.clientnicks.VisualSettings;

public final class VisualFeatureSupport {
    private VisualFeatureSupport() {
    }

    public static boolean oldRod() {
        if (!VisualSettings.oldRodEnabled) {
            return false;
        }
        try {
            Class<?> clazz = Class.forName("net.fabricmc.loader.api.FabricLoader");
            Object object = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            if (Boolean.TRUE.equals(clazz.getMethod("isModLoaded", String.class).invoke(object, "ziyno-addons"))) {
                return false;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return true;
    }

    public static boolean swordBlock() {
        return VisualSettings.get("swordBlock") && SwordPoseHelper.blocking();
    }
}

