package dev.clientnicks;

import dev.clientnicks.ImprovedRarity;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

public final class SkyblockRarity {
    private static final String[] NAMES = new String[]{"VERY SPECIAL", "SUPREME", "LEGENDARY", "UNCOMMON", "ULTIMATE", "SPECIAL", "DIVINE", "MYTHIC", "COMMON", "EPIC", "RARE"};
    private static final int[] COLORS = new int[]{0xFF5555, 0xAA00AA, 0xFFAA00, 0x55FF55, 0xAA00AA, 0xFF5555, 0x55FFFF, 0xFF55FF, 0xFFFFFF, 0xAA00AA, 0x5555FF};

    private SkyblockRarity() {
    }

    public static int fromText(String string) {
        return ImprovedRarity.fromText(string);
    }

    public static int color(ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty()) {
            return -1;
        }
        ItemLore itemLore = itemStack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY);
        if (itemLore != null) {
            List<Component> list = itemLore.styledLines();
            for (int i = list.size() - 1; i >= 0; --i) {
                int n = SkyblockRarity.fromText(list.get(i).getString());
                if (n == -1) continue;
                return n;
            }
        }
        return -1;
    }
}

