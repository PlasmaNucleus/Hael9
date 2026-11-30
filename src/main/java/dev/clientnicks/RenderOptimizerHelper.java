package dev.clientnicks;

import dev.clientnicks.VisualSettings;
import java.util.Locale;

public final class RenderOptimizerHelper {
    private RenderOptimizerHelper() {
    }

    public static void entity(Object object, Object object2) {
        if (!VisualSettings.get("renderOptimizer")) {
            return;
        }
        try {
            boolean bl;
            Object object3 = object.getClass().getMethod("getName", new Class[0]).invoke(object, new Object[0]);
            String string = String.valueOf(object3.getClass().getMethod("getString", new Class[0]).invoke(object3, new Object[0])).toLowerCase(Locale.ROOT);
            boolean bl2 = bl = VisualSettings.get("optimizerArcher") && string.contains("archer") && string.contains("passive") || VisualSettings.get("optimizerHealer") && string.contains("healer") && string.contains("fairy") || VisualSettings.get("optimizerSoul") && string.contains("soul") && string.contains("weaver");
            if (bl) {
                object2.getClass().getMethod("setReturnValue", Object.class).invoke(object2, Boolean.FALSE);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void particle(Object object, Object object2) {
        if (!VisualSettings.get("renderOptimizer")) {
            return;
        }
        try {
            boolean bl;
            String string = object.getClass().getSimpleName().toLowerCase(Locale.ROOT);
            boolean bl2 = bl = VisualSettings.get("optimizerExplosion") && (string.contains("explosion") || string.contains("hugeexplosion"));
            if (bl) {
                object2.getClass().getMethod("cancel", new Class[0]).invoke(object2, new Object[0]);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}

