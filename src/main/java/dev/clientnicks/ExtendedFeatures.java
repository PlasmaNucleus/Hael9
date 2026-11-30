package dev.clientnicks;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.ArrayList;

public final class ExtendedFeatures {
    private ExtendedFeatures() {
    }

    public static Object dungeons(Object object) {
        return ExtendedFeatures.add(ExtendedFeatures.add(ExtendedFeatures.add(object, "starMobHighlight", "Star Mob Highlight", "Colour-coded filled boxes around starred dungeon mobs, Fels and bats. Right-click to configure."), "roomAlerts", "Room Alerts", "Room clear and secret-completion notices. Right-click to configure events and duration."), "mageBeam", "Mage Beam", "Highlight mage beam casts. Right-click to set colour, width, and tick duration.");
    }

    public static Object misc(Object object) {
        return ExtendedFeatures.add(ExtendedFeatures.add(ExtendedFeatures.add(object, "inventorySearch", "Inventory Search", "Search item names and optionally lore while an inventory is open. Right-click for options."), "timeChanger", "Time Changer", "Freeze the visual world time locally. Right-click to set a half-hour increment."), "hideNametagHealth", "Hide Nametag Health", "Hide the health line under player names in third person");
    }

    public static Object visuals(Object object) {
        return ExtendedFeatures.without(ExtendedFeatures.without(ExtendedFeatures.without(object, "customChatRank"), "hidePartyRanks"), "skyblockLevels");
    }

    public static Object skyblock(Object object) {
        Object features = ExtendedFeatures.add(ExtendedFeatures.add(ExtendedFeatures.add(object, "skyblockLevels", "SkyBlock Levels", "Hide [level] badges in chat, tab and nametags independently."), "oldMasterStar", "Old Master Star", "Replace the master-star numeral with the old red and gold stars."), "slotBinding", "Slot Binding", "Link inventory, hotbar or armor slots. Shift-click a linked slot to swap.");
        features = add(features, "legacyAxes", "Legacy Axes", "Choose classic axe textures for Ragnarok and the Halberd of the Shredded.");
        return add(features, "hellstormTimer", "Hellstorm Timer", "Show a ready alert 30 seconds after using the Hellstorm Wand.");
    }

    public static Object without(Object object, String string) {
        try {
            Object[] objectArray = (Object[])object;
            ArrayList<Object> arrayList = new ArrayList<Object>();
            Object[] object3 = objectArray;
            int n = object3.length;
            for (int i = 0; i < n; ++i) {
                Object object2 = object3[i];
                if (string.equals(object2.getClass().getMethod("id", new Class[0]).invoke(object2, new Object[0]))) continue;
                arrayList.add(object2);
            }
            Object object4 = Array.newInstance(object.getClass().getComponentType(), arrayList.size());
            for (n = 0; n < arrayList.size(); ++n) {
                Array.set(object4, n, arrayList.get(n));
            }
            return object4;
        }
        catch (Exception exception) {
            System.err.println("[hael9] Feature menu edit: " + String.valueOf(exception));
            return object;
        }
    }

    public static Object add(Object object, String string, String string2, String string3) {
        try {
            Object[] objectArray = (Object[])object;
            Class<?> clazz = object.getClass().getComponentType();
            for (Object object2 : objectArray) {
                if (!string.equals(clazz.getMethod("id", new Class[0]).invoke(object2, new Object[0]))) continue;
                return object;
            }
            Constructor<?> constructor = clazz.getDeclaredConstructor(String.class, String.class, String.class);
            constructor.setAccessible(true);
            Object object3 = Array.newInstance(clazz, objectArray.length + 1);
            System.arraycopy(objectArray, 0, object3, 0, objectArray.length);
            Array.set(object3, objectArray.length, constructor.newInstance(string, string2, string3));
            return object3;
        }
        catch (Exception exception) {
            System.err.println("[hael9] Could not add feature " + string + ": " + String.valueOf(exception));
            return object;
        }
    }
}

