package dev.clientnicks;

import dev.clientnicks.ChatRankFormatter;
import dev.clientnicks.LbTimer;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.fabricmc.fabric.api.event.Event;

public final class Hael9ChatEvents {
    private static boolean installed;

    private Hael9ChatEvents() {
    }

    public static synchronized void install() {
        Class<?> clazz;
        if (installed) {
            return;
        }
        installed = true;
        try {
            clazz = Class.forName("net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents");
            Hael9ChatEvents.installEvent(clazz, "MODIFY_GAME", "ModifyGame", objectArray -> {
                if (objectArray != null && objectArray.length > 0) {
                    LbTimer.onChat(objectArray[0]);
                    return ChatRankFormatter.format(objectArray[0]);
                }
                return null;
            });
            Hael9ChatEvents.installEvent(clazz, "GAME", "Game", objectArray -> {
                if (objectArray != null && objectArray.length > 0) {
                    LbTimer.onChat(objectArray[0]);
                }
                return null;
            });
            Hael9ChatEvents.installEvent(clazz, "CHAT", "Chat", objectArray -> {
                if (objectArray != null && objectArray.length > 0) {
                    LbTimer.onChat(objectArray[0]);
                }
                return null;
            });
        }
        catch (Exception exception) {
            System.err.println("[hael9] Chat event registration failed: " + String.valueOf(exception));
        }
        try {
            clazz = Class.forName("net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry");
            Class<?> clazz2 = Class.forName("net.minecraft.resources.Identifier");
            Class<?> clazz3 = Class.forName("net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement");
            Object object2 = clazz2.getMethod("fromNamespaceAndPath", String.class, String.class).invoke(null, "hael9", "lb_timer");
            Object object3 = Proxy.newProxyInstance(clazz3.getClassLoader(), new Class[]{clazz3}, (object, method, objectArray) -> {
                if (method.getDeclaringClass() == Object.class) {
                    return Hael9ChatEvents.objectMethod(object, method, objectArray);
                }
                if (objectArray != null && objectArray.length > 0) {
                    LbTimer.draw(objectArray[0]);
                }
                return null;
            });
            clazz.getMethod("addLast", clazz2, clazz3).invoke(null, object2, object3);
        }
        catch (Exception exception) {
            System.err.println("[hael9] LB HUD registration failed: " + String.valueOf(exception));
        }
    }

    private static void installEvent(Class<?> clazz, String string, String string2, Handler handler) {
        try {
            Object object2 = clazz.getField(string).get(null);
            Class<?> clazz2 = Class.forName("net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents$" + string2);
            Object object3 = Proxy.newProxyInstance(clazz2.getClassLoader(), new Class[]{clazz2}, (object, method, objectArray) -> {
                if (method.getDeclaringClass() == Object.class) {
                    return Hael9ChatEvents.objectMethod(object, method, objectArray);
                }
                try {
                    return handler.call(objectArray);
                }
                catch (Throwable throwable) {
                    System.err.println("[hael9] " + string + " handler: " + String.valueOf(throwable));
                    if (method.getReturnType() == Boolean.TYPE) {
                        return true;
                    }
                    return method.getReturnType() == Void.TYPE ? null : (objectArray == null || objectArray.length == 0 ? null : objectArray[0]);
                }
            });
            Event.class.getMethod("register", Object.class).invoke(object2, object3);
        }
        catch (Exception exception) {
            System.err.println("[hael9] " + string + " registration failed: " + String.valueOf(exception));
        }
    }

    private static Object objectMethod(Object object, Method method, Object[] objectArray) {
        return switch (method.getName()) {
            case "hashCode" -> System.identityHashCode(object);
            case "equals" -> objectArray != null && objectArray.length == 1 && object == objectArray[0];
            default -> "hael9 Fabric listener";
        };
    }

    private static interface Handler {
        public Object call(Object[] var1) throws Exception;
    }
}

