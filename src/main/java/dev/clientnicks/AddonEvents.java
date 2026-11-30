package dev.clientnicks;

import dev.clientnicks.InventorySearch;
import dev.clientnicks.LbTimer;
import dev.clientnicks.LocalTime;
import dev.clientnicks.MageBeamTracks;
import dev.clientnicks.NoammRoomBridge;
import dev.clientnicks.RoomNotice;
import dev.clientnicks.StarMobWorld;
import java.lang.reflect.GenericDeclaration;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import net.fabricmc.fabric.api.event.Event;

public final class AddonEvents {
    private static boolean installed;

    private AddonEvents() {
    }

    public static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;
        NoammRoomBridge.install();
        AddonEvents.subscribe("net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents", "END_CLIENT_TICK", objectArray -> {
            RoomNotice.tick();
            InventorySearch.tick();
            MageBeamTracks.tick();
            LocalTime.apply();
            NoammRoomBridge.poll();
        });
        AddonEvents.subscribe("net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents", "GAME", objectArray -> AddonEvents.message(objectArray));
        AddonEvents.subscribe("net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents", "CHAT", objectArray -> AddonEvents.message(objectArray));
        AddonEvents.subscribe("net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents", "COLLECT_SUBMITS", objectArray -> {
            if (objectArray != null && objectArray.length > 0) {
                StarMobWorld.render(objectArray[0]);
                MageBeamTracks.render(objectArray[0]);
            }
        });
    }

    private static void message(Object[] objectArray) {
        if (objectArray == null || objectArray.length == 0 || objectArray[0] == null) {
            return;
        }
        LbTimer.onChat(objectArray[0]);
        try {
            RoomNotice.onChat((String)objectArray[0].getClass().getMethod("getString", new Class[0]).invoke(objectArray[0], new Object[0]));
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private static void subscribe(String string, String string2, Handle handle) {
        try {
            GenericDeclaration genericDeclaration;
            Object object3;
            Class<?> clazz = Class.forName(string);
            Object object4 = clazz.getField(string2).get(null);
            Class<?> clazz2 = null;
            Type type = clazz.getField(string2).getGenericType();
            if (type instanceof ParameterizedType eventType && eventType.getActualTypeArguments().length > 0) {
                Type callback = eventType.getActualTypeArguments()[0];
                if (callback instanceof ParameterizedType parameterized) callback = parameterized.getRawType();
                if (callback instanceof Class<?> candidate && candidate.isInterface()) clazz2 = candidate;
            }
            if (clazz2 == null) {
                object3 = switch (string2) {
                    case "END_CLIENT_TICK" -> "EndTick";
                    case "COLLECT_SUBMITS" -> "CollectSubmits";
                    case "GAME" -> "Game";
                    default -> "Chat";
                };
                for (Class<?> clazz4 : clazz.getDeclaredClasses()) {
                    if (!clazz4.isInterface() || !clazz4.getSimpleName().equalsIgnoreCase((String)object3)) continue;
                    clazz2 = clazz4;
                    break;
                }
            }
            if (clazz2 == null) {
                throw new NoSuchMethodException("No callback for " + string2);
            }
            object3 = clazz2;
            Object object2 = Proxy.newProxyInstance(((Class)object3).getClassLoader(), new Class[]{clazz2}, (object, method, objectArray) -> {
                if (method.getDeclaringClass() == Object.class) {
                    return switch (method.getName()) {
                        case "toString" -> "hael9 " + string2;
                        case "hashCode" -> System.identityHashCode(object);
                        case "equals" -> objectArray != null && objectArray.length > 0 && objectArray[0] == object;
                        default -> null;
                    };
                }
                try {
                    handle.handle(objectArray);
                }
                catch (Throwable throwable) {
                    System.err.println("[hael9] " + string2 + " event: " + String.valueOf(throwable));
                }
                return method.getReturnType() == Boolean.TYPE ? Boolean.valueOf(true) : null;
            });
            genericDeclaration = null;
            for (Method method2 : Event.class.getMethods()) {
                if (!method2.getName().equals("register") || method2.getParameterCount() != 1) continue;
                genericDeclaration = method2;
                break;
            }
            if (genericDeclaration == null) {
                throw new NoSuchMethodException("Event.register");
            }
            ((Method)genericDeclaration).invoke(object4, object2);
        }
        catch (Throwable throwable) {
            System.err.println("[hael9] Registration " + string2 + ": " + String.valueOf(throwable));
        }
    }

    private static interface Handle {
        public void handle(Object[] var1);
    }
}

