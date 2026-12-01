package dev.clientnicks;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Draws the current Room Alerts message, large and centred above the crosshair. */
public final class HudNotices {
    private static final float SCALE = 2.5f;

    private HudNotices() {
    }

    public static void draw(GuiGraphicsExtractor graphics) {
        String message = RoomNotice.message();
        Minecraft mc = Minecraft.getInstance();
        if (message.isEmpty() || mc.gui.screen() != null) {
            return;
        }
        float width = mc.font.width(message) * SCALE;
        graphics.pose().pushMatrix();
        graphics.pose().translate(graphics.guiWidth() / 2.0f - width / 2.0f, graphics.guiHeight() * 0.444f - 4.5f * SCALE);
        graphics.pose().scale(SCALE, SCALE);
        int x = 0;
        long now = System.currentTimeMillis();
        for (int i = 0; i < message.length(); ++i) {
            String letter = message.substring(i, i + 1);
            float hue = ((now % 4000L) / 4000.0f + i * 0.018f) % 1.0f;
            graphics.text(mc.font, letter, x, 0, 0xFF000000 | Color.HSBtoRGB(hue, 0.65f, 1.0f));
            x += mc.font.width(letter);
        }
        graphics.pose().popMatrix();
    }
}
