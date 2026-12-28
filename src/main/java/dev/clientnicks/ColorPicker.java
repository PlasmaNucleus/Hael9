package dev.clientnicks;

import java.awt.Color;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * The picker that slides open under a colour option in the /hael9 menu: a bar for opacity, a bar for
 * the hue, a square for how strong and how bright the colour is, and the colour's hex code, which can
 * also be typed. Works on one colour of {@link AddonOptions}, and shows every change right away.
 */
final class ColorPicker {
    /** The parts that can be dragged. */
    enum Part { OPACITY, HUE, SQUARE }

    private static final int TOP = 3;
    private static final int BAR = 8;
    private static final int GAP = 4;
    /** A multiple of 6, so that each of the hue bar's six parts is a whole number of pixels high. */
    private static final int SIZE = 60;
    private static final int FIELD_HEIGHT = 12;
    private static final int BOTTOM = 4;
    private static final int FULL_HEIGHT = TOP + SIZE + GAP + FIELD_HEIGHT + BOTTOM;
    private static final float SLIDE_NANOS = 150_000_000f;
    private static final long COPIED_NANOS = 1_000_000_000L;

    private static final int FIELD = 0xFF1C2123;
    private static final int CHECKER_LIGHT = 0xFF8C9294;
    private static final int CHECKER_DARK = 0xFF50575A;
    private static final int VALID = 0xFF99FFED;
    private static final int INVALID = 0xFFFFBB99;
    private static final int SELECTION = 0xFF006A6E;

    private final String key;
    private boolean open;
    private boolean moving;
    /** How far the picker is open, from 0 to 1. */
    private float progress;
    private long lastFrame = System.nanoTime();

    private int argb;
    // Kept apart from the colour, because grey has no hue and black has no strength either.
    private float hue;
    private float saturation;
    private float brightness;

    private Part held;
    /** The hex code being typed, or null. */
    private String draft;
    /** Whether the whole code is selected, so that it can be copied and the next key replaces it. */
    private boolean selected;
    /** When the code was last copied, or 0 once something else was typed. */
    private long copiedAt;

    // Where the picker was last drawn.
    private int left;
    private int top;
    private int width;

    ColorPicker(String key) {
        this.key = key;
        read(AddonOptions.color(key, -1));
    }

    private void read(int color) {
        argb = color;
        float[] hsb = Color.RGBtoHSB(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, null);
        if (hsb[1] > 0 && hsb[2] > 0) {
            hue = hsb[0];
        }
        saturation = hsb[1];
        brightness = hsb[2];
    }

    // ---- Sliding open and closed ---------------------------------------------------------

    void toggle() {
        open = !open;
    }

    /** Moves the slide on. Called once per frame, before anything asks for the height. */
    void advance() {
        long now = System.nanoTime();
        float step = (now - lastFrame) / SLIDE_NANOS;
        lastFrame = now;
        moving = progress != (open ? 1 : 0);
        progress = Math.clamp(progress + (open ? step : -step), 0f, 1f);
    }

    boolean opening() {
        return open && moving;
    }

    boolean closed() {
        return !open && progress == 0;
    }

    int height() {
        float left = 1 - progress;
        return Math.round(FULL_HEIGHT * (1 - left * left));
    }

    // ---- Drawing -------------------------------------------------------------------------

    /** A colour on a checkerboard, which shows through when the colour is see-through. */
    static void swatch(GuiGraphicsExtractor g, int x, int y, int size, int color) {
        checkerboard(g, x, y, size, size, 2);
        g.fill(x, y, x + size, y + size, color);
        outline(g, x - 1, y - 1, size + 2, size + 2, MenuCard.OUTLINE);
    }

    private static void checkerboard(GuiGraphicsExtractor g, int x, int y, int w, int h, int cell) {
        g.fill(x, y, x + w, y + h, CHECKER_DARK);
        for (int row = 0; row * cell < h; row++) {
            for (int column = row % 2; column * cell < w; column += 2) {
                g.fill(x + column * cell, y + row * cell, Math.min(x + w, x + (column + 1) * cell),
                        Math.min(y + h, y + (row + 1) * cell), CHECKER_LIGHT);
            }
        }
    }

    private static void outline(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    private int hueX() {
        return left + 1 + BAR + GAP;
    }

    private int squareX() {
        return hueX() + BAR + GAP;
    }

    private int squareWidth() {
        return left + width - 1 - squareX();
    }

    private int fieldY() {
        return top + TOP + SIZE + GAP;
    }

    /** Draws the picker at a place. The caller cuts off what is not on the screen yet. */
    void draw(GuiGraphicsExtractor g, Font font, int x, int y, int w) {
        left = x;
        top = y;
        width = w;
        int stored = AddonOptions.color(key, -1);
        if (stored != argb) {
            read(stored);
        }
        int barY = y + TOP;
        int rgb = argb & 0xFFFFFF;

        checkerboard(g, x + 1, barY, BAR, SIZE, 4);
        g.fillGradient(x + 1, barY, x + 1 + BAR, barY + SIZE, 0xFF000000 | rgb, rgb);
        marker(g, x + 1, barY, 1 - (argb >>> 24) / 255f);

        int part = SIZE / 6;
        for (int i = 0; i < 6; i++) {
            g.fillGradient(hueX(), barY + i * part, hueX() + BAR, barY + (i + 1) * part,
                    Color.HSBtoRGB(i / 6f, 1, 1), Color.HSBtoRGB((i + 1) / 6f, 1, 1));
        }
        marker(g, hueX(), barY, hue);

        // From left to right the colour gets stronger, and from top to bottom darker.
        int squareWidth = squareWidth();
        for (int i = 0; i < squareWidth; i++) {
            g.fillGradient(squareX() + i, barY, squareX() + i + 1, barY + SIZE,
                    Color.HSBtoRGB(hue, i / (float) (squareWidth - 1), 1), 0xFF000000);
        }
        int pointX = squareX() + Math.round(saturation * (squareWidth - 1));
        int pointY = barY + Math.round((1 - brightness) * (SIZE - 1));
        outline(g, pointX - 3, pointY - 3, 7, 7, 0xFF000000);
        outline(g, pointX - 2, pointY - 2, 5, 5, 0xFFFFFFFF);

        g.fill(x + 1, fieldY(), x + w - 1, fieldY() + FIELD_HEIGHT, FIELD);
        outline(g, x + 1, fieldY(), w - 2, FIELD_HEIGHT, draft != null ? MenuCard.ACCENT : MenuCard.OUTLINE);
        boolean copied = copiedAt != 0 && System.nanoTime() - copiedAt < COPIED_NANOS;
        String shown = draft == null ? code() : selected ? draft : draft + "_";
        int codeColor = draft == null || selected ? MenuCard.TEXT : AddonOptions.isColor(draft) ? VALID : INVALID;
        if (draft != null && selected) {
            g.fill(x + 3, fieldY() + 1, x + 4 + font.width(shown), fieldY() + FIELD_HEIGHT - 1, SELECTION);
        }
        g.text(font, shown, x + 4, fieldY() + 2, codeColor, false);
        String opacity = copied ? "Copied" : Math.round((argb >>> 24) / 2.55f) + "%";
        g.text(font, opacity, x + w - 4 - font.width(opacity), fieldY() + 2, copied ? VALID : MenuCard.TEXT_DIM, false);
    }

    private static void marker(GuiGraphicsExtractor g, int x, int y, float at) {
        int middle = y + Math.round(at * (SIZE - 1));
        g.fill(x - 1, middle - 1, x + BAR + 1, middle + 2, 0xFF000000);
        g.fill(x - 1, middle, x + BAR + 1, middle + 1, 0xFFFFFFFF);
    }

    // ---- Dragging ------------------------------------------------------------------------

    /** Starts dragging the part under a point. Returns false when there is none. */
    boolean press(double x, double y) {
        double down = y - top - TOP;
        if (down < 0 || down >= SIZE) {
            return false;
        }
        // Half of each gap belongs to the bar beside it, so that the thin bars are easy to hit.
        held = x < hueX() - GAP / 2 ? Part.OPACITY : x < squareX() - GAP / 2 ? Part.HUE : Part.SQUARE;
        drag(x, y);
        return true;
    }

    void drag(double x, double y) {
        if (held == null) {
            return;
        }
        float down = (float) Math.clamp((y - top - TOP) / SIZE, 0.0, 1.0);
        int alpha = argb >>> 24;
        if (held == Part.OPACITY) {
            // Whole percents, so that the number beside the hex code is exact.
            alpha = Math.round(Math.round((1 - down) * 100) * 2.55f);
            argb = alpha << 24 | argb & 0xFFFFFF;
        } else {
            if (held == Part.HUE) {
                hue = down;
            } else {
                saturation = (float) Math.clamp((x - squareX()) / squareWidth(), 0.0, 1.0);
                brightness = 1 - down;
            }
            argb = alpha << 24 | Color.HSBtoRGB(hue, saturation, brightness) & 0xFFFFFF;
        }
        AddonOptions.previewColor(key, argb);
    }

    /** Ends a drag and saves its colour. */
    void release() {
        if (held != null) {
            held = null;
            AddonOptions.setColor(key, argb);
        }
    }

    // ---- Typing a hex code ---------------------------------------------------------------

    /** The colour's code without its opacity, which is shown beside it. */
    private String code() {
        return String.format(Locale.ROOT, "#%06X", argb & 0xFFFFFF);
    }

    boolean onField(double x, double y) {
        return x >= left && x < left + width && y >= fieldY() && y < fieldY() + FIELD_HEIGHT;
    }

    /** Selects the whole code, so that it can be copied, and typing replaces it. */
    void beginTyping() {
        draft = code();
        selected = true;
    }

    /** Empties the field when everything in it is selected. Returns whether it did. */
    private boolean replaceSelection() {
        if (!selected) {
            return false;
        }
        selected = false;
        draft = "#";
        return true;
    }

    void type(int codepoint) {
        copiedAt = 0;
        boolean digit = codepoint < 128 && Character.digit(codepoint, 16) >= 0;
        if (digit || codepoint == '#') {
            replaceSelection();
        }
        if (digit && draft.length() < 9) {
            draft += Character.toString(Character.toUpperCase(codepoint));
        }
    }

    void backspace() {
        if (!replaceSelection() && draft.length() > 1) {
            draft = draft.substring(0, draft.length() - 1);
        }
    }

    void clear() {
        selected = false;
        draft = "#";
    }

    void selectAll() {
        selected = true;
    }

    /** Copies the code in the field, or the colour's own code while the typed one is not complete. */
    void copy() {
        Minecraft.getInstance().keyboardHandler.setClipboard(AddonOptions.isColor(draft) ? draft : code());
        copiedAt = System.nanoTime();
    }

    void paste() {
        copiedAt = 0;
        String digits = HexPaste.read();
        if (digits != null) {
            selected = false;
            draft = "#" + digits;
        }
    }

    /** Ends typing. A six-digit code keeps the opacity, and the last two of eight digits set it. */
    void finishTyping(boolean save) {
        if (save && AddonOptions.isColor(draft) && !draft.equals(code())) {
            read(AddonOptions.parseColor(draft, argb));
            AddonOptions.setColor(key, argb);
        }
        draft = null;
        selected = false;
        copiedAt = 0;
    }
}
