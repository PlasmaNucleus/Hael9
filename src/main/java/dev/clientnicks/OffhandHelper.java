package dev.clientnicks;

import dev.clientnicks.VisualSettings;

public final class OffhandHelper {
    public static void hide(Object object, Object object2, Object object3) {
        if (!VisualSettings.get("hideOffhand") || !object.getClass().getName().endsWith("InventoryScreen")) {
            return;
        }
        try {
            if (object2.getClass().getField("index").getInt(object2) == 45) {
                object3.getClass().getMethod("cancel", new Class[0]).invoke(object3, new Object[0]);
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }
}

