package dev.clientnicks;

import dev.clientnicks.VisualSettings;

public final class ChatPeekState {
    private static volatile boolean held;

    private ChatPeekState() {
    }

    public static boolean isHeld() {
        return held && VisualSettings.get("peekChat");
    }

    public static void onKey(int n, int n2) {
        if (n == VisualSettings.peekKey()) {
            held = n2 != 0;
        }
    }
}

