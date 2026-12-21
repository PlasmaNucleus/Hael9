package dev.clientnicks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Draws the current Room Alerts message, large and centred above the crosshair. */
public final class HudNotices {
    /** Drawn size at 1.0x. */
    private static final float BASE_SCALE = 2.5f;

    private HudNotices() {
    }

    public static void draw(GuiGraphicsExtractor graphics) {
        String message = RoomNotice.message();
        Minecraft mc = Minecraft.getInstance();
        if (message.isEmpty() || mc.gui.screen() != null) {
            return;
        }
        float scale = BASE_SCALE * Math.max(0.25f, Math.min(2.0f, VisualSettings.value("alertScale", 1.0f)));
        float width = mc.font.width(message) * scale;
        graphics.pose().pushMatrix();
        graphics.pose().translate(graphics.guiWidth() / 2.0f - width / 2.0f, graphics.guiHeight() * 0.444f - 4.5f * scale);
        graphics.pose().scale(scale, scale);
        // Same rainbow, speed and saturation as polychromatic nicknames.
        graphics.text(mc.font, TextReplacer.rainbowText(message), 0, 0, 0xFFFFFFFF, true);
        graphics.pose().popMatrix();
    }
}
