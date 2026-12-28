package dev.clientnicks;

import java.util.Locale;
import net.minecraft.client.Minecraft;

final class HexPaste {
    static String read() {
        String text = Minecraft.getInstance().keyboardHandler.getClipboard().strip();
        if (text.startsWith("#")) text = text.substring(1);
        return text.matches("[0-9a-fA-F]{6}([0-9a-fA-F]{2})?") ? text.toUpperCase(Locale.ROOT) : null;
    }
}
