package dev.clientnicks;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.InventoryMatcher;
import dev.clientnicks.VisualSettings;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.Locale;
import java.util.function.Consumer;

public final class InventorySearch {
    private static String query = "";
    private static boolean focused;
    private static Object lastScreen;
    private static Object editBox;
    private static boolean installFailed;

    private InventorySearch() {
    }

    public static boolean focused() {
        if (!VisualSettings.get("inventorySearch") || currentScreen() != lastScreen) return false;
        if (editBox != null) {
            try { focused = (Boolean) Reflect.call(editBox, "isFocused"); }
            catch (ReflectiveOperationException ignored) { }
        }
        return focused;
    }

    // The query belongs to the search feature, while focus and widgets belong to a GUI.
    private static void attach(Object screen) {
        if (screen == lastScreen) return;
        if (lastScreen != null) setFocus(lastScreen, false);
        lastScreen = screen;
        editBox = null;
        focused = false;
        installFailed = false;
    }

    private static void setFocus(Object screen, boolean value) {
        focused = value;
        if (editBox != null) {
            try {
                Reflect.call(editBox, "setFocused", value);
                if (value) Reflect.call(screen, "setFocused", editBox);
            } catch (ReflectiveOperationException ignored) { }
        }
        UiTextInput.focus(screen, value);
    }

    private static boolean active(Object screen) {
        if (!VisualSettings.get("inventorySearch") || !isInventory(screen)) return false;
        attach(screen);
        if (editBox != null) {
            try { focused = (Boolean) Reflect.call(editBox, "isFocused"); }
            catch (ReflectiveOperationException ignored) { }
        }
        return focused;
    }

    private static boolean isInventory(Object object) {
        if (object == null) {
            return false;
        }
        for (Class<?> clazz = object.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            if (!clazz.getName().endsWith("AbstractContainerScreen")) continue;
            return true;
        }
        return false;
    }

    private static Object currentScreen() {
        try {
            Object object = Class.forName("net.minecraft.client.Minecraft").getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            Object object2 = object.getClass().getField("gui").get(object);
            return object2.getClass().getMethod("screen", new Class[0]).invoke(object2, new Object[0]);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    public static void tick() {
        Object screen = currentScreen();
        attach(VisualSettings.get("inventorySearch") && isInventory(screen) ? screen : null);
    }

    private static void install(Object object) {
        if (editBox != null || installFailed) {
            return;
        }
        try {
            Object object2 = Class.forName("net.minecraft.client.Minecraft").getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            Class<?> clazz = Class.forName("net.minecraft.client.gui.Font");
            Class<?> clazz2 = Class.forName("net.minecraft.network.chat.Component");
            Class<?> clazz3 = Class.forName("net.minecraft.client.gui.components.EditBox");
            Class<?> clazz4 = Class.forName("net.minecraft.client.gui.screens.Screen");
            int n = InventorySearch.getFieldInt(object, "width");
            int n2 = (n - 178) / 2;
            Object object3 = clazz2.getMethod("literal", String.class).invoke(null, "Search Inventory");
            Object obj = clazz3.getConstructor(clazz, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, clazz2).newInstance(object2.getClass().getField("font").get(object2), n2, 4, 178, 18, object3);
            clazz3.getMethod("setMaxLength", Integer.TYPE).invoke(obj, 70);
            clazz3.getMethod("setHint", clazz2).invoke(obj, object3);
            clazz3.getMethod("setValue", String.class).invoke(obj, query);
            clazz3.getMethod("setResponder", Consumer.class).invoke(obj, (Consumer<String>) value -> query = value);
            Method method = null;
            for (Method method2 : clazz4.getDeclaredMethods()) {
                if (!method2.getName().equals("addRenderableWidget") || method2.getParameterCount() != 1) continue;
                method = method2;
                break;
            }
            if (method == null) {
                throw new NoSuchMethodException("addRenderableWidget");
            }
            method.setAccessible(true);
            method.invoke(object, obj);
            editBox = obj;
        }
        catch (Throwable throwable) {
            installFailed = true;
            System.err.println("[hael9] Inventory search EditBox: " + String.valueOf(throwable));
        }
    }

    public static void draw(Object object, Object object2) {
        if (!VisualSettings.get("inventorySearch") || !InventorySearch.isInventory(object)) {
            return;
        }
        attach(object);
        InventorySearch.install(object);
        try {
            Double d;
            int n = InventorySearch.getFieldInt(object, "width");
            Object object3 = Class.forName("net.minecraft.client.Minecraft").getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            Object object4 = object3.getClass().getField("font").get(object3);
            Method method = object2.getClass().getMethod("text", Class.forName("net.minecraft.client.gui.Font"), String.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Boolean.TYPE);
            Double d2 = d = AddonOptions.yes("invMath") ? InventoryMatcher.calculate(query) : null;
            if (d != null) {
                method.invoke(object2, object4, "= " + String.format(Locale.ROOT, "%.5f", d), (n - 178) / 2, 24, -3477761, true);
            }
            if (query.isBlank() || d != null) {
                return;
            }
            Object object5 = InventorySearch.getField(object, "menu");
            Object object6 = InventorySearch.getField(object5, "slots");
            if (!(object6 instanceof Iterable)) {
                return;
            }
            Iterable iterable = (Iterable)object6;
            Method method2 = object2.getClass().getMethod("fill", Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE);
            int n2 = InventorySearch.getFieldInt(object, "leftPos");
            int n3 = InventorySearch.getFieldInt(object, "topPos");
            int n4 = 0;
            for (Object t : iterable) {
                if (++n4 <= 180) {
                    String string;
                    Object object7 = t.getClass().getMethod("getItem", new Class[0]).invoke(t, new Object[0]);
                    if (((Boolean)object7.getClass().getMethod("isEmpty", new Class[0]).invoke(object7, new Object[0])).booleanValue()) continue;
                    Object object8 = object7.getClass().getMethod("getHoverName", new Class[0]).invoke(object7, new Object[0]);
                    String string2 = (String)object8.getClass().getMethod("getString", new Class[0]).invoke(object8, new Object[0]);
                    String string3 = string = AddonOptions.yes("invLore") ? InventorySearch.lore(object7) : "";
                    if (!InventoryMatcher.matches(query, string2, string)) continue;
                    int n5 = n2 + InventorySearch.getFieldInt(t, "x");
                    int n6 = n3 + InventorySearch.getFieldInt(t, "y");
                    int n7 = AddonOptions.color("invColor", -10307362);
                    method2.invoke(object2, n5, n6, n5 + 16, n6 + 16, 0x66000000 | n7 & 0xFFFFFF);
                    continue;
                }
                break;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static boolean mouse(Object screen, Object event) {
        if (!VisualSettings.get("inventorySearch") || !isInventory(screen)) return false;
        attach(screen);
        install(screen);
        try {
            int width = Reflect.number(screen, "width");
            double x = ((Number) Reflect.call(event, "x")).doubleValue();
            double y = ((Number) Reflect.call(event, "y")).doubleValue();
            boolean inside = x >= (width - 178) / 2 && x <= (width + 178) / 2 && y >= 4 && y <= 22;
            if (!inside) { setFocus(screen, false); return false; }
            if (((Number) Reflect.call(event, "button")).intValue() == 1) {
                setFocus(screen, true);
                if (editBox != null) Reflect.call(editBox, "onClick", event, false);
            }
            return true;
        } catch (ReflectiveOperationException ignored) { return focused; }
    }

    public static boolean keyEvent(Object screen, Object event) {
        if (!active(screen)) return false;
        try {
            int key = ((Number) Reflect.call(event, "shortcutKey")).intValue();
            if (UiTextInput.escape(key) || UiTextInput.enter(key)) setFocus(screen, false);
            else if (editBox != null) Reflect.call(editBox, "keyPressed", event);
            else key(screen, key);
        } catch (ReflectiveOperationException ignored) { }
        // An EditBox returning false means it did not edit text, not permission to drop/swap items.
        return true;
    }

    // Accepts logical keycodes. Native events use keyEvent so EditBox receives all modifiers.
    public static boolean key(Object screen, int key) {
        if (!active(screen)) return false;
        if (UiTextInput.escape(key) || UiTextInput.enter(key)) setFocus(screen, false);
        else if (editBox == null && UiTextInput.backspace(key) && !query.isEmpty())
            query = query.substring(0, query.offsetByCodePoints(query.length(), -1));
        return true;
    }

    public static boolean character(Object screen, Object event) {
        if (!active(screen)) return false;
        try {
            if (editBox != null) Reflect.call(editBox, "charTyped", event);
            else {
                int codepoint = ((Number) Reflect.call(event, "codepoint")).intValue();
                if (Character.isValidCodePoint(codepoint) && !Character.isISOControl(codepoint) && query.length() < 70)
                    query += new String(Character.toChars(codepoint));
            }
        } catch (ReflectiveOperationException ignored) { }
        return true;
    }

    // Container mixins own keyboard input. Noamm's observer does not cancel events,
    // so editing here too would insert characters and run Backspace twice.
    public static boolean noammKey(Object event) { return false; }
    public static boolean noammCharacter(Object event) { return false; }

    public static boolean noammMouse(Object object) {
        return false;
    }

    /*
     * WARNING - void declaration
     */
    private static String lore(Object object) {
        try {

            Class<?> clazz = Class.forName("net.minecraft.core.component.DataComponents");
            Object object2 = clazz.getField("LORE").get(null);
            Object object3 = null;
            for (Method method : object.getClass().getMethods()) {
                if (!method.getName().equals("get") || method.getParameterCount() != 1) continue;
                try {
                    object3 = method.invoke(object, object2);
                    break;
                }
                catch (IllegalArgumentException illegalArgumentException) {
                    // empty catch block
                }
            }
            if (object3 == null) {
                return "";
            }
            Object lines = null;
            for (String string : new String[]{"styledLines", "lines"}) {
                try {
                    lines = object3.getClass().getMethod(string, new Class[0]).invoke(object3, new Object[0]);
                    break;
                }
                catch (NoSuchMethodException noSuchMethodException) {
                }
            }
            if (lines instanceof Iterable) {
                Iterable iterable = (Iterable)lines;
                StringBuilder stringBuilder = new StringBuilder();
                Iterator iterator = iterable.iterator();
                while (iterator.hasNext()) {
                    Object string = iterator.next();
                    if (string == null) continue;
                    try {
                        stringBuilder.append(string.getClass().getMethod("getString", new Class[0]).invoke(string, new Object[0])).append(' ');
                    }
                    catch (Exception exception) {}
                }
                return stringBuilder.toString();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return "";
    }

    private static Object getField(Object object, String string) throws Exception {
        for (Class<?> clazz = object.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            try {
                Field field = clazz.getDeclaredField(string);
                field.setAccessible(true);
                return field.get(object);
            }
            catch (NoSuchFieldException noSuchFieldException) {
                continue;
            }
        }
        throw new NoSuchFieldException(string);
    }

    private static int getFieldInt(Object object, String string) throws Exception {
        return ((Number)InventorySearch.getField(object, string)).intValue();
    }
}

