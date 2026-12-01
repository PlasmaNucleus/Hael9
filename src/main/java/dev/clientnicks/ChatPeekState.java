package dev.clientnicks;

import net.minecraft.client.input.KeyEvent;

public final class ChatPeekState {
    private static volatile boolean held;

    private ChatPeekState() {
    }

    public static boolean isHeld() {
        return held && VisualSettings.get("peekChat");
    }

    public static void onKey(KeyEvent event, int action) {
        if (Hael9Keys.PEEK_CHAT.matches(event)) {
            held = action != 0;
        }
    }
}

