package dev.clientnicks.terminals;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.StainedGlassPaneBlock;

/**
 * What the solvers need to know about the item in one terminal slot.
 *
 * @param pane         the colour of a stained glass pane, or null for any other item
 * @param glint        whether it has the enchanted shimmer, which marks an item already picked
 * @param alwaysGlints whether this kind of item shimmers even before it is picked
 */
record TerminalItem(DyeColor pane, int count, String name, boolean glint, boolean alwaysGlints) {
    static final TerminalItem EMPTY = new TerminalItem(null, 0, "", false, false);
    private static final Pattern FORMATTING = Pattern.compile("§.");

    /** Items such as nether stars, found on first use because that needs the item registry. */
    private static final class Shiny {
        static final Set<Item> ITEMS = find();

        private static Set<Item> find() {
            Set<Item> items = new HashSet<>();
            for (Item item : BuiltInRegistries.ITEM) {
                if (item.components().has(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)) {
                    items.add(item);
                }
            }
            items.add(Items.GOLDEN_APPLE);
            return items;
        }
    }

    static TerminalItem of(ItemStack stack) {
        if (stack.isEmpty()) {
            return EMPTY;
        }
        DyeColor pane = stack.getItem() instanceof BlockItem block && block.getBlock() instanceof StainedGlassPaneBlock glass
                ? glass.getColor() : null;
        String name = FORMATTING.matcher(stack.getHoverName().getString()).replaceAll("").strip();
        // Read from the item itself: hasFoil() is switched off by the mod's own Enchant Shimmer option.
        boolean glint = Boolean.TRUE.equals(stack.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)) || stack.isEnchanted();
        return new TerminalItem(pane, stack.getCount(), name, glint, Shiny.ITEMS.contains(stack.getItem()));
    }
}
