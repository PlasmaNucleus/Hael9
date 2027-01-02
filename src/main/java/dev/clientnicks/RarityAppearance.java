package dev.clientnicks;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Item Rarity: colours the slot behind an item by its SkyBlock rarity. */
public final class RarityAppearance {
    private static final int SLOT = 16;
    private static final int OFFHAND_SLOT = 45;

    private RarityAppearance() {
    }

    public static void inventory(Object screen, GuiGraphicsExtractor g, Slot slot) {
        if (!VisualSettings.get("itemRarity")) {
            return;
        }
        if (VisualSettings.get("hideOffhand") && screen.getClass().getName().endsWith("InventoryScreen") && slot.index == OFFHAND_SLOT) {
            return;
        }
        draw(g, slot.getItem(), slot.x, slot.y);
    }

    public static void hotbar(GuiGraphicsExtractor g, ItemStack stack, int x, int y) {
        if (VisualSettings.get("itemRarity") && VisualSettings.get("rarityHotbar")) {
            draw(g, stack, x, y);
        }
    }

    private static void draw(GuiGraphicsExtractor g, ItemStack stack, int x, int y) {
        int rgb = SkyblockRarity.color(stack);
        if (rgb < 0) {
            return;
        }
        float opacity = Math.clamp(VisualSettings.value("rarityOpacity", 0.45f), 0f, 1f);
        int color = (int) (opacity * 255) << 24 | rgb;
        switch (RarityStyle.chosen()) {
            case FILLED -> g.fill(x, y, x + SLOT, y + SLOT, color);
            case OUTLINE -> border(g, x, y, color);
            case FILLED_OUTLINE -> {
                g.fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, color);
                border(g, x, y, 0xFF000000 | rgb);
            }
            case CIRCLE -> {
                // Drawn at the window's real pixel size, so the edge is smooth.
                int scale = PixelShapes.scale();
                ShapeBatch batch = new ShapeBatch(g, scale);
                PixelShapes.smoothFill(batch, x * scale, y * scale, (x + SLOT) * scale, (y + SLOT) * scale, SLOT * scale / 2, color);
                batch.draw();
            }
        }
    }

    private static void border(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x, y, x + SLOT, y + 1, color);
        g.fill(x, y + SLOT - 1, x + SLOT, y + SLOT, color);
        g.fill(x, y + 1, x + 1, y + SLOT - 1, color);
        g.fill(x + SLOT - 1, y + 1, x + SLOT, y + SLOT - 1, color);
    }
}
