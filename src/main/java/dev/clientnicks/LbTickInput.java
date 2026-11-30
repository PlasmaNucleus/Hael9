package dev.clientnicks;

import dev.clientnicks.LbTimer;
import java.lang.reflect.Method;

public final class LbTickInput {
    private static volatile boolean editing;
    private static String typed;
    private static boolean replaceOnType;

    private LbTickInput() {
    }

    public static boolean isEditing() {
        return editing;
    }

    public static void begin() {
        typed = Integer.toString(LbTimer.targetTick());
        replaceOnType = true;
        editing = true;
        UiTextInput.focus(LbTickInput.class, true);
    }

    public static void cancel() {
        editing = false;
        UiTextInput.focus(LbTickInput.class, false);
        typed = "";
    }

    public static boolean clicked(String string) {
        if ("lbTickInput".equals(string)) {
            LbTickInput.begin();
            return true;
        }
        if (editing) {
            LbTickInput.cancel();
        }
        return false;
    }

    public static boolean key(int key) {
        if (!editing) return false;
        if (UiTextInput.escape(key)) cancel();
        else if (UiTextInput.enter(key)) {
            try { if (!typed.isBlank()) LbTimer.setTargetTick(Integer.parseInt(typed)); }
            catch (NumberFormatException ignored) {}
            cancel();
        } else if (UiTextInput.backspace(key) && !typed.isEmpty()) { typed=replaceOnType?"":typed.substring(0,typed.length()-1); replaceOnType=false; }
        else if (UiTextInput.delete(key)) typed="";
        return true;
    }

    public static void character(int codepoint) {
        if (editing && codepoint >= '0' && codepoint <= '9') { if(replaceOnType){typed="";replaceOnType=false;} if(typed.length()<4)typed += (char)codepoint; }
    }

    public static int render(Object object, Object object2, int n, int n2, int n3, int n4, Object object3) {
        try {
            Method method = null;
            for (Method method2 : object.getClass().getDeclaredMethods()) {
                if (!method2.getName().equals("action") || method2.getParameterCount() != 8) continue;
                method = method2;
                break;
            }
            if (method == null) {
                return n3;
            }
            method.setAccessible(true);
            Object object4 = editing ? typed + "|" : Integer.toString(LbTimer.targetTick());
            String string = "LB Tick: " + (String)object4;
            Object object5 = method.invoke(object, object2, n, n2, n3, n4, "lbTickInput", string, "Click to type ticks; Enter saves, Esc cancels (1-1200).");
            return ((Number)object5).intValue();
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            return n3;
        }
    }

    static {
        typed = "";
    }
}

