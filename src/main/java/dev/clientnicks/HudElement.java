package dev.clientnicks;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Something drawn over the game that the player can move in Edit GUI. To add one, implement this and
 * list it in {@link HudLayout}, which draws it, remembers its place and shows it in the editor.
 */
public interface HudElement {
    /** The name its place is saved under. */
    String id();

    /** The feature's name, as in the /hael9 menu. */
    String label();

    /** Whether its feature is on. */
    boolean enabled();

    /** Whether there is something to show right now. */
    boolean visible();

    /** Its place until the player moves it: 0 is the left of the screen, 0.5 the middle and 1 the right. */
    double defaultX();

    /** Like {@link #defaultX}, from top to bottom. */
    double defaultY();

    /** The size of everything it could draw, in GUI pixels, so it does not shift when its text changes. */
    int width(Font font);

    int height(Font font);

    /** Draws it with its top left corner at a place. {@code example} asks for made-up contents, for the editor. */
    void draw(GuiGraphicsExtractor graphics, Font font, int x, int y, boolean example);
}
