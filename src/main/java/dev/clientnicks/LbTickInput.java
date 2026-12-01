package dev.clientnicks;

import dev.clientnicks.LbTimer;

public final class LbTickInput {
    private static volatile boolean editing;
    private static String typed;
    private static boolean replaceOnType;

    private LbTickInput() {
    }

    public static boolean isEditing() {
        return editing;
    }

    /** The digits typed so far while editing. */
    public static String typed() {
        return typed;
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

    static {
        typed = "";
    }
}

