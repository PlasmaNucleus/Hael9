package dev.clientnicks;

import dev.clientnicks.HudNotices;
import dev.clientnicks.VisualSettings;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class LbTimer {
    private static volatile int remainingServerTicks;
    private static volatile int releaseNowTicks;
    private static int elapsedTicks;
    private static boolean active;

    private LbTimer() {
    }

    public static int targetTick() {
        float f = VisualSettings.value("lbTargetTick", 133.0f);
        return Float.isFinite(f) ? Math.max(1, Math.min(1200, Math.round(f))) : 133;
    }

    public static synchronized void setTargetTick(int n) {
        VisualSettings.setValue("lbTargetTick", Math.max(1, Math.min(1200, n)));
        if (active && (remainingServerTicks = Math.max(0, LbTimer.targetTick() - elapsedTicks)) == 0) {
            active = false;
            releaseNowTicks = 10;
        }
    }

    public static synchronized void onChat(Object object) {
        if (!VisualSettings.get("lbTimer") || object == null) {
            return;
        }
        try {
            String string = (String)object.getClass().getMethod("getString", new Class[0]).invoke(object, new Object[0]);
            if (string.contains("ENERGY HEED MY CALL!") || string.contains("THUNDER LET ME BE YOUR CATALYST!")) {
                elapsedTicks = 0;
                remainingServerTicks = LbTimer.targetTick();
                releaseNowTicks = 0;
                active = true;
            }
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            // empty catch block
        }
    }

    public static synchronized void onServerTick() {
        if (!VisualSettings.get("lbTimer")) {
            LbTimer.reset();
            return;
        }
        if (active) {
            remainingServerTicks = Math.max(0, LbTimer.targetTick() - ++elapsedTicks);
            if (remainingServerTicks == 0) {
                active = false;
                releaseNowTicks = 10;
            }
        } else if (releaseNowTicks > 0) {
            --releaseNowTicks;
        }
    }

    public static synchronized void reset() {
        elapsedTicks = 0;
        remainingServerTicks = 0;
        releaseNowTicks = 0;
        active = false;
    }

    public static int remainingTicks() {
        return remainingServerTicks;
    }

    public static boolean releaseNow() {
        return releaseNowTicks > 0;
    }

    public static void draw(Object object) {
        if (object instanceof GuiGraphicsExtractor) {
            LbTimer.drawExact((GuiGraphicsExtractor)object, null);
        }
        HudNotices.draw(object);
    }

    public static void drawExact(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        int color;
        String text;
        if (!VisualSettings.get("lbTimer") || remainingServerTicks <= 0 && releaseNowTicks <= 0) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.gui.screen() != null) {
            return;
        }
        if (remainingServerTicks > 0) {
            text = String.format("%.2f", (double)remainingServerTicks / 20.0);
            color = remainingServerTicks <= 40 ? -43691 : -171;
        } else {
            text = "RELEASE NOW";
            color = -43521;
        }
        float scaledWidth = (float)client.font.width(text) * 1.7f;
        float x = (float)graphics.guiWidth() / 2.0f - scaledWidth / 2.0f;
        float y = (float)graphics.guiHeight() / 2.0f - 30.0f;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(1.7f, 1.7f);
        graphics.text(client.font, text, 0, 0, color);
        graphics.pose().popMatrix();
    }
}

