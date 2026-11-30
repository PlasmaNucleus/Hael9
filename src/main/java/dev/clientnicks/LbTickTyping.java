package dev.clientnicks;

public final class LbTickTyping {
    private LbTickTyping() {}
    public static boolean clicked(String id) { return LbTickInput.clicked(id); }
    public static boolean key(int key) { return LbTickInput.key(key); }
    public static boolean character(Object event) {
        if (!LbTickInput.isEditing()) return false;
        try { LbTickInput.character(((Number)event.getClass().getMethod("codepoint").invoke(event)).intValue()); }
        catch (ReflectiveOperationException ignored) { }
        return true;
    }
}
