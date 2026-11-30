package dev.clientnicks;

import dev.clientnicks.InventorySearch;
import dev.clientnicks.MageBeamTracks;
import dev.clientnicks.RoomNotice;
import dev.clientnicks.StarMobWorld;
import dev.clientnicks.VisualSettings;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class NoammRoomBridge {
    private static final List<Object> listeners = new ArrayList<Object>();
    private static Object trackedWorld;
    private static boolean warned;
    private static boolean nativeRenderer;

    private NoammRoomBridge() {
    }

    public static boolean nativeRenderAvailable() {
        return nativeRenderer;
    }

    public static synchronized void install() {
        if (!listeners.isEmpty()) {
            return;
        }
        NoammRoomBridge.register("com.github.noamm9.event.impl.DungeonEvent$RoomEvent$onStateChange", NoammRoomBridge::onStateChange);
        NoammRoomBridge.register("com.github.noamm9.event.impl.DungeonEvent$RoomEvent$onEnter", context -> {
            Object room=call(call(context,"getEvent"),"getRoom");
            RoomNotice.enter(id(room),state(room));
        });
        NoammRoomBridge.register("com.github.noamm9.event.impl.DungeonEvent$RoomEvent$onExit", context -> RoomNotice.reset());
        NoammRoomBridge.register("com.github.noamm9.event.impl.WorldChangeEvent", context -> {RoomNotice.reset();LbTimer.reset();StarMobWorld.resetIfWorldChanged(null);});
        nativeRenderer = NoammRoomBridge.register("com.github.noamm9.event.impl.RenderWorldEvent", object -> {
            MageBeamTracks.renderNoamm(object);
            StarMobWorld.renderNoamm(object);
        });
        NoammRoomBridge.register("com.github.noamm9.event.impl.MainThreadPacketReceivedEvent$Post", object -> {
            try {
                Object object2 = NoammRoomBridge.call(NoammRoomBridge.call(object, "getEvent"), "getPacket");
                StarMobWorld.onEntityPacket(object2);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        });
        NoammRoomBridge.register("com.github.noamm9.event.impl.ScreenEvent$PostRender", object -> {
            try {
                Object object2 = NoammRoomBridge.call(object, "getEvent");
                InventorySearch.draw(NoammRoomBridge.call(object2, "getScreen"), NoammRoomBridge.call(object2, "getContext"));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        });
        NoammRoomBridge.register("com.github.noamm9.event.impl.KeyboardEvent$CharTyped", object -> {
            try {
                InventorySearch.noammCharacter(NoammRoomBridge.call(object, "getEvent"));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        });
        NoammRoomBridge.register("com.github.noamm9.event.impl.KeyboardEvent$KeyPressed", object -> {
            try {
                InventorySearch.noammKey(NoammRoomBridge.call(object, "getEvent"));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        });
        NoammRoomBridge.register("com.github.noamm9.event.impl.MouseClickEvent", object -> {
            try {
                InventorySearch.noammMouse(NoammRoomBridge.call(object, "getEvent"));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        });
        NoammRoomBridge.register("com.github.noamm9.event.impl.MainThreadPacketReceivedEvent$Pre", object -> {
            try {
                Object object2 = NoammRoomBridge.call(object, "getEvent");
                MageBeamTracks.onParticlePacket(NoammRoomBridge.call(object2, "getPacket"));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        });
    }

    private static boolean register(String string, Handler handler) {
        try {
            Class<?> clazz = Class.forName(string);
            Class<?> clazz2 = Class.forName("com.github.noamm9.event.priority.EventPriority");
            Class<?> clazz3 = Class.forName("kotlin.jvm.functions.Function1");
            Class<?> clazz4 = Class.forName("com.github.noamm9.event.EventListener");
            Enum enum_ = Enum.valueOf(clazz2.asSubclass(Enum.class), "NORMAL");
            Object object2 = Proxy.newProxyInstance(clazz3.getClassLoader(), new Class[]{clazz3}, (object, method, objectArray) -> {
                if (method.getDeclaringClass() == Object.class) {
                    return switch (method.getName()) {
                        case "toString" -> "hael9 optional Noamm bridge";
                        case "hashCode" -> System.identityHashCode(object);
                        case "equals" -> objectArray != null && objectArray.length > 0 && objectArray[0] == object;
                        default -> null;
                    };
                }
                if (method.getName().equals("invoke") && objectArray != null && objectArray.length > 0) {
                    block14: {
                        try {
                            handler.accept(objectArray[0]);
                        }
                        catch (Throwable throwable) {
                            if (warned) break block14;
                            warned = true;
                            System.err.println("[hael9] Noamm event: " + String.valueOf(throwable));
                        }
                    }
                    return Class.forName("kotlin.Unit").getField("INSTANCE").get(null);
                }
                return null;
            });
            Object obj = clazz4.getConstructor(Class.class, clazz2, Boolean.TYPE, clazz3).newInstance(clazz, enum_, false, object2);
            clazz4.getMethod("register", new Class[0]).invoke(obj, new Object[0]);
            listeners.add(obj);
            return true;
        }
        catch (ClassNotFoundException classNotFoundException) {
        }
        catch (Throwable throwable) {
            System.err.println("[hael9] Noamm bridge " + string + ": " + String.valueOf(throwable));
        }
        return false;
    }

    private static Object call(Object object, String string) throws Exception {
        return object.getClass().getMethod(string, new Class[0]).invoke(object, new Object[0]);
    }

    private static String state(Object object) throws Exception {
        Object object2 = NoammRoomBridge.call(object, "getMainRoom");
        return object2 == null ? "" : String.valueOf(NoammRoomBridge.call(object2, "getState"));
    }

    private static String id(Object object) throws Exception {
        Object object2 = NoammRoomBridge.call(object, "getCenterPos");
        return String.valueOf(NoammRoomBridge.call(object, "getName")) + "@" + String.valueOf(object2);
    }

    private static void onStateChange(Object context) throws Exception {
        if(!VisualSettings.get("roomAlerts"))return;
        Object event=call(context,"getEvent"),room=call(event,"getRoom"),data=call(room,"getData");
        String type=String.valueOf(call(data,"getType"));
        if(!Set.of("NORMAL","PUZZLE","RARE","TRAP").contains(type))return;
        if(type.equals("PUZZLE")&&!String.valueOf(call(room,"getName")).equals("Blaze"))return;
        Class<?> listener=Class.forName("com.github.noamm9.utils.dungeons.DungeonListener");
        Object self=call(listener.getField("INSTANCE").get(null),"getThePlayer");
        Object players=call(event,"getRoomPlayers");
        if(self==null || !(players instanceof Collection<?>) || !((Collection<?>)players).contains(self))return;
        RoomNotice.transition(id(room),String.valueOf(call(event,"getOldState")),String.valueOf(call(event,"getNewState")),((Number)call(data,"getSecrets")).intValue());
    }

    public static void poll() {
        try {
            Object mc=Class.forName("net.minecraft.client.Minecraft").getMethod("getInstance").invoke(null);
            Object world=mc.getClass().getField("level").get(mc);
            if(world!=trackedWorld) {
                trackedWorld=world;RoomNotice.reset();LbTimer.reset();StarMobWorld.resetIfWorldChanged(world);
            }
        } catch(ReflectiveOperationException ignored) {}
    }

    private static interface Handler {
        public void accept(Object var1) throws Throwable;
    }
}

