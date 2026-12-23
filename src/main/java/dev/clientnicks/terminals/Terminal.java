package dev.clientnicks.terminals;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.world.item.DyeColor;

/**
 * One open terminal: which slots still need a click. The list is worked out from the server's items
 * and, with click prediction, clicks that are still on their way are already taken off it.
 *
 * <p>The solving rules and the prediction are ported from Odin's terminal handlers
 * (github.com/odtheking/Odin, BSD-3, see licenses/LICENSE_odin).
 */
abstract class Terminal {
    /**
     * Settings that decide which clicks are needed and allowed. {@code anyButton} is about Rubix, where the player
     * otherwise has to press the button that a pane needs. Delays are in milliseconds.
     */
    record Rules(boolean predict, boolean leftClicksOnly, boolean anyButton, int firstClickDelay, int lastClickDelay, int resyncDelay) {
    }

    /** A click to send. Only Rubix uses right clicks, to turn a pane back one colour. */
    record Click(int slot, boolean right) {
    }

    final TerminalType type;
    /** The heading of the custom screen, such as "Starts With: S". */
    final String heading;
    final long openedAt;
    private final Rules rules;
    /** Slots still to click, in order. A slot that needs several clicks is in here once for each. */
    protected final List<Integer> solution = new ArrayList<>();
    /** Clicked slots the server has not answered for yet, oldest first. */
    private final List<Integer> pending = new ArrayList<>();
    private long lastClickAt;
    private int mostClicks;

    private Terminal(TerminalType type, String heading, Rules rules, long now) {
        this.type = type;
        this.heading = heading;
        this.rules = rules;
        this.openedAt = now;
    }

    /** The solver for a window with this title, or null when it is not a terminal. */
    static Terminal open(String windowTitle, Rules rules, long now) {
        TerminalType.Match match = TerminalType.match(windowTitle);
        if (match == null) {
            return null;
        }
        String label = match.type().label;
        return switch (match.type()) {
            case PANES -> new Panes(label, rules, now);
            case RUBIX -> new Rubix(label, rules, now);
            case NUMBERS -> new Numbers(label, rules, now);
            case STARTS_WITH -> new StartsWith(label + ": " + match.wanted(), match.wanted(), rules, now);
            case COLORS -> new Colors(label + ": " + match.wanted(), match.wanted(), rules, now);
            case MELODY -> new Melody(label, rules, now);
        };
    }

    // ---- What the server says ------------------------------------------------------------

    /**
     * Takes in the terminal's items after the server changed some slots. An answer for one clicked
     * slot also settles every click made before it, because the server handles them in order.
     */
    final void update(TerminalItem[] items, int... changed) {
        for (int slot : changed) {
            int index = pending.indexOf(slot);
            if (index >= 0) {
                pending.subList(0, index + 1).clear();
            }
            answered(slot);
        }
        solution.clear();
        solve(items, changed);
        mostClicks = Math.max(mostClicks, solution.size());
        if (rules.predict()) {
            pending.forEach(this::predict);
        }
    }

    /**
     * Gives up on clicks the server has left unanswered for too long. Returns true if there were
     * any, in which case the terminal needs an {@link #update} to show those slots again.
     */
    final boolean expire(long now) {
        if (pending.isEmpty() || now - lastClickAt < rules.resyncDelay()) {
            return false;
        }
        pending.clear();
        return true;
    }

    // ---- Clicking ------------------------------------------------------------------------

    /**
     * Clicks a slot. {@code right} is whether the player used the right mouse button. Returns the click
     * to send, or null when that slot should not be clicked now or not with that button.
     */
    final Click click(int slot, boolean right, long now) {
        if (!clickable(slot) || wrongButton(slot, right) || tooEarly(slot, now)) {
            return null;
        }
        Click click = new Click(slot, rightClick(slot));
        pending.add(slot);
        lastClickAt = now;
        clicked(slot);
        if (rules.predict()) {
            predict(slot);
        }
        return click;
    }

    /** The server can refuse clicks right after opening, and a terminal that is finished too soon. */
    private boolean tooEarly(int slot, long now) {
        long open = now - openedAt;
        return open < rules.firstClickDelay() || open < rules.lastClickDelay() && lastClick(slot);
    }

    // ---- For drawing ---------------------------------------------------------------------

    /** Clicks a slot still needs: 0 when it is done, and negative for right clicks. */
    final int clicksFor(int slot) {
        int clicks = 0;
        for (int needed : solution) {
            if (needed == slot) {
                clicks++;
            }
        }
        return rightClick(slot) ? -clicks : clicks;
    }

    /** Where a slot comes in the order of clicks still to make, from 0, or -1 when it needs none. */
    final int order(int slot) {
        return solution.indexOf(slot);
    }

    /** How far along the terminal is, such as "3/10". */
    String progress() {
        return mostClicks == 0 ? "" : mostClicks - solution.size() + "/" + mostClicks;
    }

    // ---- What differs between terminals --------------------------------------------------

    /** Fills the empty {@link #solution} from the server's items. */
    abstract void solve(TerminalItem[] items, int... changed);

    boolean clickable(int slot) {
        return solution.contains(slot);
    }

    boolean rightClick(int slot) {
        return false;
    }

    /** Whether the player pressed a mouse button that does not do what a slot needs. */
    boolean wrongButton(int slot, boolean right) {
        return false;
    }

    /** Whether a click on a clickable slot is known to be right before the server has answered it. */
    boolean surelyRight(int slot) {
        return true;
    }

    /** Whether clicking this slot would finish the terminal. */
    boolean lastClick(int slot) {
        return solution.size() == 1 && solution.contains(slot);
    }

    /** Takes one click on a slot off the solution before the server has answered it. */
    void predict(Integer slot) {
        solution.remove(slot);
    }

    void clicked(int slot) {
    }

    void answered(int slot) {
    }

    /** "Correct all the panes!": turn every red pane green. */
    private static final class Panes extends Terminal {
        Panes(String heading, Rules rules, long now) {
            super(TerminalType.PANES, heading, rules, now);
        }

        @Override
        void solve(TerminalItem[] items, int... changed) {
            for (int slot = 0; slot < items.length; slot++) {
                if (items[slot].pane() == DyeColor.RED) {
                    solution.add(slot);
                }
            }
        }
    }

    /** "Click in order!": red panes, numbered by their stack size. */
    static final class Numbers extends Terminal {
        private int[] numbers = {};

        private Numbers(String heading, Rules rules, long now) {
            super(TerminalType.NUMBERS, heading, rules, now);
        }

        @Override
        void solve(TerminalItem[] items, int... changed) {
            numbers = new int[items.length];
            for (int slot = 0; slot < items.length; slot++) {
                if (items[slot].pane() == DyeColor.RED) {
                    numbers[slot] = items[slot].count();
                    solution.add(slot);
                }
            }
            solution.sort(Comparator.comparingInt(slot -> numbers[slot]));
        }

        /** The number on a slot. */
        int number(int slot) {
            return slot < numbers.length ? numbers[slot] : 0;
        }

        @Override
        boolean clickable(int slot) {
            return !solution.isEmpty() && solution.get(0) == slot;
        }
    }

    /** "Change all to same color!": a left click moves a pane one colour on, a right click one back. */
    private static final class Rubix extends Terminal {
        private static final List<DyeColor> CYCLE =
                List.of(DyeColor.ORANGE, DyeColor.YELLOW, DyeColor.GREEN, DyeColor.BLUE, DyeColor.RED);
        private static final int PANES = 9;

        private final boolean leftClicksOnly;
        private final boolean anyButton;
        /** The colour every pane is turned to. Chosen once, so that it does not change between clicks. */
        private DyeColor goal;
        private final Set<Integer> rightClicks = new HashSet<>();

        Rubix(String heading, Rules rules, long now) {
            super(TerminalType.RUBIX, heading, rules, now);
            leftClicksOnly = rules.leftClicksOnly();
            anyButton = rules.anyButton();
        }

        @Override
        void solve(TerminalItem[] items, int... changed) {
            rightClicks.clear();
            List<Integer> panes = new ArrayList<>();
            for (int slot = 0; slot < items.length; slot++) {
                DyeColor pane = items[slot].pane();
                if (pane != null && CYCLE.contains(pane)) {
                    panes.add(slot);
                }
            }
            if (goal == null && panes.size() == PANES) {
                goal = cheapestGoal(items, panes);
            }
            if (goal == null) {
                return;
            }
            for (int slot : panes) {
                int clicks = clicksBetween(items[slot].pane(), goal);
                if (clicks < 0) {
                    rightClicks.add(slot);
                }
                for (int i = 0; i < Math.abs(clicks); i++) {
                    solution.add(slot);
                }
            }
        }

        private DyeColor cheapestGoal(TerminalItem[] items, List<Integer> panes) {
            DyeColor best = null;
            int fewest = Integer.MAX_VALUE;
            for (DyeColor color : CYCLE) {
                int total = 0;
                for (int slot : panes) {
                    total += Math.abs(clicksBetween(items[slot].pane(), color));
                }
                if (total < fewest) {
                    fewest = total;
                    best = color;
                }
            }
            return best;
        }

        /** Left clicks from one colour to another, or fewer right clicks as a negative number. */
        private int clicksBetween(DyeColor from, DyeColor to) {
            int left = Math.floorMod(CYCLE.indexOf(to) - CYCLE.indexOf(from), CYCLE.size());
            return !leftClicksOnly && left > CYCLE.size() / 2 ? left - CYCLE.size() : left;
        }

        @Override
        boolean rightClick(int slot) {
            return rightClicks.contains(slot);
        }

        @Override
        boolean wrongButton(int slot, boolean right) {
            return !anyButton && right != rightClick(slot);
        }
    }

    /** "What starts with": picked items start to shimmer. */
    private static final class StartsWith extends Terminal {
        private final String letter;
        /** Clicked slots waiting for an answer, and slots known to be done, for items that always shimmer. */
        private final Set<Integer> clicked = new HashSet<>();
        private final Set<Integer> done = new HashSet<>();

        StartsWith(String heading, String letter, Rules rules, long now) {
            super(TerminalType.STARTS_WITH, heading, rules, now);
            this.letter = letter;
        }

        @Override
        void solve(TerminalItem[] items, int... changed) {
            for (int slot = 0; slot < items.length; slot++) {
                TerminalItem item = items[slot];
                if (item.name().regionMatches(true, 0, letter, 0, letter.length())
                        && (!item.glint() || item.alwaysGlints()) && !done.contains(slot)) {
                    solution.add(slot);
                }
            }
        }

        @Override
        void clicked(int slot) {
            clicked.add(slot);
        }

        @Override
        void answered(int slot) {
            if (clicked.remove(slot)) {
                done.add(slot);
            }
        }
    }

    /** "Select all the ... items!": picked items start to shimmer. */
    private static final class Colors extends Terminal {
        private final List<String> prefixes;

        Colors(String heading, String color, Rules rules, long now) {
            super(TerminalType.COLORS, heading, rules, now);
            prefixes = prefixes(color.toLowerCase(Locale.ROOT));
        }

        /** How the names of items of a colour can start. */
        private static List<String> prefixes(String color) {
            return switch (color) {
                case "black" -> List.of("black", "ink");
                case "blue" -> List.of("blue", "lapis");
                case "brown" -> List.of("brown", "cocoa");
                case "white" -> List.of("white", "bone", "wool");
                case "green" -> List.of("green", "cactus");
                case "red" -> List.of("red", "rose");
                case "yellow" -> List.of("yellow", "dandelion");
                case "silver", "light gray" -> List.of("silver", "light gray");
                default -> List.of(color);
            };
        }

        @Override
        void solve(TerminalItem[] items, int... changed) {
            for (int slot = 0; slot < items.length; slot++) {
                TerminalItem item = items[slot];
                String name = item.name().toLowerCase(Locale.ROOT);
                if (item.pane() != DyeColor.BLACK && !item.glint() && prefixes.stream().anyMatch(name::startsWith)) {
                    solution.add(slot);
                }
            }
        }
    }

    /** "Click the button on time!": press the row's button while its lime pane is under the magenta one. */
    static final class Melody extends Terminal {
        /** The magenta panes' column, and the row and column of the lime pane. All -1 until known. */
        private int target = -1;
        private int row = -1;
        private int pointer = -1;

        private Melody(String heading, Rules rules, long now) {
            super(TerminalType.MELODY, heading, rules, now);
        }

        @Override
        void solve(TerminalItem[] items, int... changed) {
            int magenta = -1;
            int lime = -1;
            for (int slot = items.length - 1; slot >= 0; slot--) {
                if (items[slot].pane() == DyeColor.MAGENTA) {
                    magenta = slot;
                } else if (items[slot].pane() == DyeColor.LIME && lime < 0) {
                    lime = slot;
                }
            }
            // The lime pane moves as two changes, so the one that just turned lime is where it is now.
            for (int slot : changed) {
                if (items[slot].pane() == DyeColor.LIME) {
                    lime = slot;
                }
            }
            if (magenta >= 0) {
                target = magenta % TerminalType.WINDOW_COLUMNS - 1;
            }
            if (lime >= 0) {
                row = lime / TerminalType.WINDOW_COLUMNS - 1;
                pointer = lime % TerminalType.WINDOW_COLUMNS - 1;
            }
        }

        int target() {
            return target;
        }

        int row() {
            return row;
        }

        int pointer() {
            return pointer;
        }

        /** Whether the row's button counts if it is pressed right now. */
        boolean lined() {
            return pointer >= 0 && pointer == target;
        }

        @Override
        boolean surelyRight(int slot) {
            return lined() && slot == type.slot(row, TerminalType.MELODY_BUTTONS);
        }

        /** Every button can be pressed at any time: only the server knows if a press was on time. */
        @Override
        boolean clickable(int slot) {
            for (int i = 0; i < type.rows; i++) {
                if (type.slot(i, TerminalType.MELODY_BUTTONS) == slot) {
                    return true;
                }
            }
            return false;
        }

        @Override
        boolean lastClick(int slot) {
            return slot == type.slot(type.rows - 1, TerminalType.MELODY_BUTTONS);
        }

        @Override
        String progress() {
            return Math.max(0, row) + "/" + type.rows;
        }
    }
}
