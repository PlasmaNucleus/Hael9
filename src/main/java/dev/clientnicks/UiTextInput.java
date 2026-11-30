package dev.clientnicks;

/** Minecraft 26.3 uses SDL keycodes, not SDL scancodes or GLFW codes. */
public final class UiTextInput {
    private UiTextInput() {}
    public static boolean escape(int key) { return key == 27 || key == 256; }
    public static boolean enter(int key) { return key == 13 || key == 1073741912 || key == 257 || key == 335; }
    public static boolean backspace(int key) { return key == 8 || key == 259; }
    public static boolean delete(int key) { return key == 127 || key == 261; }
    public static void focus(Object owner, boolean active) {
        try {
            Object mc=Class.forName("net.minecraft.client.Minecraft").getMethod("getInstance").invoke(null);
            Object manager=mc.getClass().getMethod("textInputManager").invoke(mc);
            manager.getClass().getMethod("onTextInputFocusChange",Object.class,boolean.class).invoke(manager,owner,active);
        } catch (ReflectiveOperationException ignored) { }
    }
}
