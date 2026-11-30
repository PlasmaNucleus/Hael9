package dev.clientnicks;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;

public final class ChatFeatureLayout {
    private ChatFeatureLayout() {
    }

    public static Object add(Object object) {
        try {
            Object[] objectArray = (Object[])object;
            Class<?> clazz = object.getClass().getComponentType();
            for (Object object2 : objectArray) {
                if (!"hidePartyRanks".equals(clazz.getMethod("id", new Class[0]).invoke(object2, new Object[0]))) continue;
                return object;
            }
            Constructor<?> constructor = clazz.getDeclaredConstructor(String.class, String.class, String.class);
            constructor.setAccessible(true);
            Object object3 = Array.newInstance(clazz, objectArray.length + 2);
            System.arraycopy(objectArray, 0, object3, 0, objectArray.length);
            Array.set(object3, objectArray.length, constructor.newInstance("hidePartyRanks", "Hide Party Ranks", "Hide rank badges in Hypixel party chat only. Takes priority over custom rank colours."));
            Array.set(object3, objectArray.length + 1, constructor.newInstance("customChatRank", "Custom Chat Rank", "Customize displayed chat rank text and colours client-side. Right-click to edit tag and hex colours."));
            return object3;
        }
        catch (Exception exception) {
            throw new IllegalStateException("Unable to register VISUALS chat options", exception);
        }
    }
}

