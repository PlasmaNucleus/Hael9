package dev.clientnicks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class HellstormTimer {
    private static final int COOLDOWN_TICKS = 30 * 20;
    private static final String ALERT = "HELLSTORM";
    private static final CompoundTag STAFF_ID = new CompoundTag();
    static { STAFF_ID.putString("id", "HELLSTORM_STAFF"); }

    // Use, server packet handling, resets, and HUD extraction all run on the client thread.
    private static int cooldownTicks;
    private static int alertTicks;

    private HellstormTimer() {}

    public static int alertDuration() {
        return AddonOptions.num("hellstormDuration", 20, 5, 1200);
    }

    public static void onUse(ItemStack heldStack) {
        if (cooldownTicks > 0 || !VisualSettings.get("hellstormTimer") || heldStack.isEmpty()) return;
        CustomData data = heldStack.get(DataComponents.CUSTOM_DATA);
        if (data != null && data.matchedBy(STAFF_ID)) cooldownTicks = COOLDOWN_TICKS;
    }

    public static void onServerTick() {
        if (cooldownTicks == 0 && alertTicks == 0) return;
        if (!VisualSettings.get("hellstormTimer")) {
            reset();
            return;
        }
        if (alertTicks > 0) alertTicks--;
        if (cooldownTicks > 0 && --cooldownTicks == 0) alertTicks = alertDuration();
    }

    public static void reset() {
        cooldownTicks = 0;
        alertTicks = 0;
    }

    public static void draw(GuiGraphicsExtractor graphics) {
        if (alertTicks == 0 || !VisualSettings.get("hellstormTimer")) return;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.gui.hud.isHidden()) return;
        int x = graphics.guiWidth() / 2;
        int y = (graphics.guiHeight() - client.font.lineHeight) / 2;
        if (AddonOptions.yes("hellstormRainbow")) {
            graphics.centeredText(client.font, TextReplacer.rainbowText(ALERT), x, y, 0xFFFFFFFF);
        } else {
            graphics.centeredText(client.font, ALERT, x, y, 0xFFFF5555);
        }
    }
}
