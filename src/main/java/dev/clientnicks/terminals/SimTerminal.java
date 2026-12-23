package dev.clientnicks.terminals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;
import net.minecraft.world.item.DyeColor;

/**
 * A pretend terminal to practice on: fills the slots of one terminal at random and answers clicks
 * the way the server does. Set up like Odin's terminal simulator (github.com/odtheking/Odin, BSD-3).
 */
final class SimTerminal {
    private static final List<DyeColor> RUBIX_COLORS =
            List.of(DyeColor.ORANGE, DyeColor.YELLOW, DyeColor.GREEN, DyeColor.BLUE, DyeColor.RED);
    /** Item names to fill Starts With with. The screen never shows them, but the solver reads them. */
    private static final List<String> NAMES = List.of(
            "Anvil", "Apple", "Arrow", "Bone", "Book", "Bread", "Bucket", "Cake", "Carrot", "Clock", "Compass",
            "Diamond", "Dirt", "Dispenser", "Glass", "Gravel", "Gunpowder", "Map", "Melon", "Minecart", "Netherrack",
            "Note Block", "Nether Brick", "Rail", "Redstone", "Ruby", "Saddle", "Sand", "Stick", "Stone",
            "Torch", "Trapdoor", "Tripwire Hook", "Water Bucket", "Wheat", "Web");
    private static final int MELODY_COLUMNS = TerminalType.MELODY_BUTTONS;
    /** Game ticks between two steps of Melody's lime pane. */
    private static final int MELODY_STEP = 10;
    /** The rows of Melody's window that hold the magenta panes. */
    private static final int[] MELODY_TARGET_ROWS = {0, 4};

    final TerminalType type;
    final String title;
    final TerminalItem[] items;
    private final Random random;
    /** The slots to pick in Starts With and Colors. */
    private final Set<Integer> targets = new HashSet<>();

    private int melodyRow;
    private int melodyTarget;
    private int melodyPointer;
    private int melodyDirection = 1;
    private int ticks;

    SimTerminal(TerminalType type, Random random) {
        this.type = type;
        this.random = random;
        items = new TerminalItem[type.slots];
        Arrays.fill(items, pane(DyeColor.BLACK, 1));
        title = switch (type) {
            case PANES -> panes();
            case RUBIX -> rubix();
            case NUMBERS -> numbers();
            case STARTS_WITH -> startsWith();
            case COLORS -> colors();
            case MELODY -> melody();
        };
    }

    private static TerminalItem pane(DyeColor color, int count) {
        return new TerminalItem(color, count, "", false, false);
    }

    private static TerminalItem named(String name, boolean picked) {
        return new TerminalItem(null, 1, name, picked, false);
    }

    private int[] grid() {
        return IntStream.range(0, type.rows * type.columns)
                .map(i -> type.slot(i / type.columns, i % type.columns)).toArray();
    }

    private <T> T pick(List<T> choices) {
        return choices.get(random.nextInt(choices.size()));
    }

    // ---- Filling the slots ---------------------------------------------------------------

    private String panes() {
        int[] grid = grid();
        int sure = grid[random.nextInt(grid.length)];
        for (int slot : grid) {
            items[slot] = pane(slot == sure || random.nextFloat() < 0.75f ? DyeColor.RED : DyeColor.LIME, 1);
        }
        return "Correct all the panes!";
    }

    private String rubix() {
        do {
            for (int slot : grid()) {
                items[slot] = pane(pick(RUBIX_COLORS), 1);
            }
        } while (solved());
        return "Change all to same color!";
    }

    private String numbers() {
        int[] grid = grid();
        List<Integer> numbers = new ArrayList<>(IntStream.rangeClosed(1, grid.length).boxed().toList());
        Collections.shuffle(numbers, random);
        for (int i = 0; i < grid.length; i++) {
            items[grid[i]] = pane(DyeColor.RED, numbers.get(i));
        }
        return "Click in order!";
    }

    private String startsWith() {
        String letter = pick(NAMES).substring(0, 1);
        fill(NAMES.stream().filter(name -> name.startsWith(letter)).toList(),
                NAMES.stream().filter(name -> !name.startsWith(letter)).toList());
        return "What starts with: '" + letter + "'?";
    }

    private String colors() {
        DyeColor wanted = pick(List.of(DyeColor.values()));
        fill(List.of(colorName(wanted) + " Wool"),
                Arrays.stream(DyeColor.values()).filter(color -> color != wanted).map(color -> colorName(color) + " Wool").toList());
        return "Select all the " + (wanted == DyeColor.LIGHT_GRAY ? "SILVER" : colorName(wanted)) + " items!";
    }

    private static String colorName(DyeColor color) {
        return color.name().replace('_', ' ').toUpperCase(Locale.ROOT);
    }

    private void fill(List<String> right, List<String> wrong) {
        int[] grid = grid();
        int sure = grid[random.nextInt(grid.length)];
        for (int slot : grid) {
            boolean target = slot == sure || random.nextFloat() < 0.3f;
            items[slot] = named(pick(target ? right : wrong), false);
            if (target) {
                targets.add(slot);
            }
        }
    }

    private String melody() {
        melodyTarget = random.nextInt(MELODY_COLUMNS);
        melodyRows();
        return "Click the button on time!";
    }

    // ---- Clicks --------------------------------------------------------------------------

    /** Applies a click. Returns the slots that changed: none when the click was wrong. */
    int[] click(Terminal.Click click) {
        int slot = click.slot();
        TerminalItem item = items[slot];
        switch (type) {
            case PANES -> {
                if (item.pane() != DyeColor.RED) {
                    return new int[0];
                }
                items[slot] = pane(DyeColor.LIME, 1);
            }
            case NUMBERS -> {
                boolean next = item.pane() == DyeColor.RED && Arrays.stream(items)
                        .noneMatch(other -> other.pane() == DyeColor.RED && other.count() < item.count());
                if (!next) {
                    return new int[0];
                }
                items[slot] = pane(DyeColor.LIME, item.count());
            }
            case RUBIX -> {
                int color = RUBIX_COLORS.indexOf(item.pane()) + (click.right() ? -1 : 1);
                items[slot] = pane(RUBIX_COLORS.get(Math.floorMod(color, RUBIX_COLORS.size())), 1);
            }
            case STARTS_WITH, COLORS -> {
                if (!targets.contains(slot) || item.glint()) {
                    return new int[0];
                }
                items[slot] = named(item.name(), true);
            }
            case MELODY -> {
                return melodyClick(slot);
            }
        }
        return new int[] {slot};
    }

    private int[] melodyClick(int slot) {
        if (melodyRow >= type.rows || melodyPointer != melodyTarget
                || slot != type.slot(melodyRow, TerminalType.MELODY_BUTTONS)) {
            return new int[0];
        }
        melodyRow++;
        melodyTarget = random.nextInt(MELODY_COLUMNS);
        ticks = 0;
        return melodyRows();
    }

    /** Moves Melody's lime pane. Call once every game tick. Returns the slots that changed. */
    int[] tick() {
        if (type != TerminalType.MELODY || solved() || ++ticks < MELODY_STEP) {
            return new int[0];
        }
        ticks = 0;
        melodyPointer += melodyDirection;
        if (melodyPointer == 0 || melodyPointer == MELODY_COLUMNS - 1) {
            melodyDirection = -melodyDirection;
        }
        return melodyRows();
    }

    /** Puts Melody's panes in place. Returns the slots that changed. */
    private int[] melodyRows() {
        TerminalItem[] before = items.clone();
        for (int row : MELODY_TARGET_ROWS) {
            for (int column = 0; column < MELODY_COLUMNS; column++) {
                items[row * TerminalType.WINDOW_COLUMNS + 1 + column] =
                        pane(column == melodyTarget ? DyeColor.MAGENTA : DyeColor.BLACK, 1);
            }
        }
        for (int row = 0; row < type.rows; row++) {
            for (int column = 0; column < MELODY_COLUMNS; column++) {
                DyeColor color = row != melodyRow ? DyeColor.WHITE : column == melodyPointer ? DyeColor.LIME : DyeColor.RED;
                items[type.slot(row, column)] = pane(color, 1);
            }
        }
        return IntStream.range(0, items.length).filter(slot -> !items[slot].equals(before[slot])).toArray();
    }

    boolean solved() {
        return switch (type) {
            case PANES, NUMBERS -> Arrays.stream(items).noneMatch(item -> item.pane() == DyeColor.RED);
            case RUBIX -> Arrays.stream(grid()).mapToObj(slot -> items[slot].pane()).distinct().count() == 1;
            case STARTS_WITH, COLORS -> targets.stream().allMatch(slot -> items[slot].glint());
            case MELODY -> melodyRow >= type.rows;
        };
    }
}
