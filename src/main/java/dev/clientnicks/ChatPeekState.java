package dev.clientnicks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.KeyEvent;

public final class ChatPeekState {
    private static final String HEIGHT = "peekHeight";
    private static final int HEIGHT_STEP = 5;
    private static final int MIN_HEIGHT = 20;
    /** The space Minecraft keeps free below the chat. */
    private static final int BELOW_CHAT = 40;

    private static volatile boolean held;

    private ChatPeekState() {
    }

    public static boolean isHeld() {
        return held && VisualSettings.get("peekChat");
    }

    /** Whether the chat is being peeked at, rather than opened to type in. */
    public static boolean isPeeking() {
        return isHeld() && !(Minecraft.getInstance().gui.screen() instanceof ChatScreen);
    }

    /** The chat's height while peeking. Until the player changes it, this is Minecraft's height for the closed chat. */
    public static int height() {
        Minecraft minecraft = Minecraft.getInstance();
        int normal = ChatComponent.getHeight(minecraft.options.chatHeightUnfocused().get());
        double scale = Math.max(0.1, minecraft.options.chatScale().get());
        int fits = (int) ((minecraft.getWindow().getGuiScaledHeight() - BELOW_CHAT) / scale);
        int max = Math.max(MIN_HEIGHT, fits / HEIGHT_STEP * HEIGHT_STEP);
        return AddonOptions.num(HEIGHT, Math.min(normal, max), MIN_HEIGHT, max);
    }

    public static void stepHeight(int direction) {
        AddonOptions.set(HEIGHT, Integer.toString(Math.max(MIN_HEIGHT, height() + HEIGHT_STEP * direction)));
    }

    public static void onKey(KeyEvent event, int action) {
        if (Hael9Keys.PEEK_CHAT.matches(event)) {
            held = action != 0;
        }
    }
}
