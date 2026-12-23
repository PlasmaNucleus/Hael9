package dev.clientnicks.terminals;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The six Floor 7 terminals. Each is recognised by its window title, and its slots form a grid in
 * the window. Titles, sizes and grids are the ones Odin uses (github.com/odtheking/Odin, BSD-3).
 */
public enum TerminalType {
    PANES("Panes", "^Correct all the panes!$", 45, 3, 5, 11),
    RUBIX("Rubix", "^Change all to same color!$", 45, 3, 3, 12),
    NUMBERS("Numbers", "^Click in order!$", 36, 2, 5, 11),
    STARTS_WITH("Starts With", "^What starts with: '(\\w)'\\?$", 45, 3, 7, 10),
    COLORS("Colors", "^Select all the ([\\w ]+) items!$", 54, 4, 7, 10),
    /** Five moving panes and a button in each row. The buttons sit one slot further right than drawn. */
    MELODY("Melody", "^Click the button on time!$", 54, 3, 6, 10);

    /** The width of a chest window. */
    static final int WINDOW_COLUMNS = 9;
    /** The column of Melody's buttons as drawn, and in the window. */
    static final int MELODY_BUTTONS = 5;
    private static final int MELODY_WINDOW_BUTTONS = 7;

    public final String label;
    /** How many slots the terminal's window has, without the player's inventory. */
    final int slots;
    final int rows;
    final int columns;
    private final Pattern title;
    private final int firstSlot;

    TerminalType(String label, String title, int slots, int rows, int columns, int firstSlot) {
        this.label = label;
        this.title = Pattern.compile(title);
        this.slots = slots;
        this.rows = rows;
        this.columns = columns;
        this.firstSlot = firstSlot;
    }

    /** The window slot drawn at a place in the grid. */
    int slot(int row, int column) {
        if (this == MELODY && column == MELODY_BUTTONS) {
            return (row + 1) * WINDOW_COLUMNS + MELODY_WINDOW_BUTTONS;
        }
        return firstSlot + row * WINDOW_COLUMNS + column;
    }

    /** A window title that belongs to a terminal, with the letter or colour it asks for ("" when it names none). */
    record Match(TerminalType type, String wanted) {
    }

    /** Finds the terminal with this window title, or null when it is some other window. */
    static Match match(String windowTitle) {
        for (TerminalType type : values()) {
            Matcher matcher = type.title.matcher(windowTitle);
            if (matcher.matches()) {
                return new Match(type, matcher.groupCount() > 0 ? matcher.group(1) : "");
            }
        }
        return null;
    }
}
