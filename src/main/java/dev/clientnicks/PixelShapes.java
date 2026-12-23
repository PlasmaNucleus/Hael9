package dev.clientnicks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Rounded rectangles and outlines drawn at the window's real pixel size rather than the GUI's,
 * so curves stay smooth at every GUI scale. Coordinates are in real pixels: multiply GUI
 * coordinates by {@link #scale()}. Shapes go either straight to the screen ({@code g::fill}, with
 * {@link #begin} before drawing and {@link #end} after) or into a {@link ShapeBatch}. Text should
 * be drawn separately, at normal GUI size.
 */
public final class PixelShapes {
    private static final float NO_COVER = 0.004f;
    private static final float FULL_COVER = 0.996f;

    /** Something that filled rectangles can be drawn on. */
    public interface Canvas {
        void fill(int x0, int y0, int x1, int y1, int color);
    }

    /** The colour of an outline at a point, from 0 to 1 clockwise round it, starting top left. */
    public interface EdgeColor {
        int at(float position);
    }

    private PixelShapes() {
    }

    /** Real pixels per GUI pixel. */
    public static int scale() {
        return Math.max(1, (int) Math.round((double) Minecraft.getInstance().getWindow().getGuiScale()));
    }

    static void begin(GuiGraphicsExtractor g, int scale) {
        g.pose().pushMatrix();
        g.pose().scale(1f / scale, 1f / scale);
    }

    static void end(GuiGraphicsExtractor g) {
        g.pose().popMatrix();
    }

    private static void rect(Canvas canvas, int x0, int y0, int x1, int y1, int color) {
        if (x1 > x0 && y1 > y0 && (color >>> 24) != 0) {
            canvas.fill(x0, y0, x1, y1, color);
        }
    }

    /** The colour with its alpha multiplied by {@code amount} (0 to 1). */
    public static int fade(int color, float amount) {
        int alpha = Math.round((color >>> 24) * Math.max(0f, Math.min(1f, amount)));
        return alpha << 24 | (color & 0xFFFFFF);
    }

    /** The colour {@code amount} (0 to 1) of the way from one colour to another. */
    public static int blend(int from, int to, float amount) {
        int result = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int a = from >>> shift & 0xFF;
            int b = to >>> shift & 0xFF;
            result |= Math.round(a + (b - a) * amount) << shift;
        }
        return result;
    }

    /** An animated rainbow, with one full colour cycle round the shape. Matches polychromatic names. */
    public static EdgeColor chroma() {
        long now = System.currentTimeMillis();
        // The cycle is 4000 ms and each offset unit is 15 ms.
        float cycle = Rainbow.CYCLE_MS / 15f;
        return position -> 0xFF000000 | Rainbow.color(now, NickManager.speed, NickManager.saturation, position * cycle, 0);
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    /**
     * Fills a rectangle whose top and/or bottom corners are rounded. {@code band} rows are drawn at
     * a time: 1 for a crisp curve, or more for soft shapes such as shadows, which then cost less.
     */
    public static void fill(Canvas canvas, int x0, int y0, int x1, int y1, int radius, boolean top, boolean bottom,
                            int color, int band) {
        int w = x1 - x0;
        int h = y1 - y0;
        if (w <= 0 || h <= 0) {
            return;
        }
        int r = Math.max(0, Math.min(radius, Math.min(w / 2, top && bottom ? h / 2 : h)));
        int topRows = top ? r : 0;
        int bottomRows = bottom ? r : 0;
        int rows = Math.max(1, band);
        rect(canvas, x0, y0 + topRows, x1, y1 - bottomRows, color);
        for (int j = 0; j < topRows; j += rows) {
            int height = Math.min(rows, topRows - j);
            int inset = inset(r, r - j - height / 2f);
            rect(canvas, x0 + inset, y0 + j, x1 - inset, y0 + j + height, color);
        }
        for (int j = 0; j < bottomRows; j += rows) {
            int height = Math.min(rows, bottomRows - j);
            int inset = inset(r, r - j - height / 2f);
            rect(canvas, x0 + inset, y1 - j - height, x1 - inset, y1 - j, color);
        }
    }

    /** Fills a rectangle with all four corners rounded and smoothed, for shapes that have no outline to hide the steps. */
    public static void smoothFill(Canvas canvas, int x0, int y0, int x1, int y1, int radius, int color) {
        int w = x1 - x0;
        int h = y1 - y0;
        if (w <= 0 || h <= 0) {
            return;
        }
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        rect(canvas, x0, y0 + r, x1, y1 - r, color);
        for (int j = 0; j < r; j++) {
            float dy = r - j - 0.5f;
            int solid = r;
            for (int i = r - 1; i >= 0; i--) {
                float dx = r - i - 0.5f;
                float cover = clamp01(r - (float) Math.sqrt(dx * dx + dy * dy) + 0.5f);
                if (cover >= FULL_COVER) {
                    solid = i;
                } else if (cover > NO_COVER) {
                    int soft = fade(color, cover);
                    rect(canvas, x0 + i, y0 + j, x0 + i + 1, y0 + j + 1, soft);
                    rect(canvas, x1 - 1 - i, y0 + j, x1 - i, y0 + j + 1, soft);
                    rect(canvas, x0 + i, y1 - 1 - j, x0 + i + 1, y1 - j, soft);
                    rect(canvas, x1 - 1 - i, y1 - 1 - j, x1 - i, y1 - j, soft);
                } else {
                    break;
                }
            }
            rect(canvas, x0 + solid, y0 + j, x1 - solid, y0 + j + 1, color);
            rect(canvas, x0 + solid, y1 - 1 - j, x1 - solid, y1 - j, color);
        }
    }

    /** How far a row of a rounded corner is pushed in, for a row {@code dy} above or below the corner's centre. */
    private static int inset(int r, float dy) {
        float inside = (float) Math.sqrt(Math.max(0f, (float) r * r - dy * dy));
        return Math.round(r - inside);
    }

    /**
     * Draws an outline {@code thickness} pixels wide just inside the rectangle, with all four corners
     * rounded and smoothed. The colour may change along the outline: straight sides are drawn in
     * pieces {@code step} pixels long so that a changing colour looks continuous.
     */
    public static void outline(Canvas canvas, int x0, int y0, int x1, int y1, int radius, int thickness,
                               EdgeColor color, int step) {
        int w = x1 - x0;
        int h = y1 - y0;
        if (w <= 0 || h <= 0 || thickness <= 0) {
            return;
        }
        int r = Math.max(Math.min(thickness, Math.min(w, h) / 2), Math.min(radius, Math.min(w, h) / 2));
        int piece = Math.max(1, step);

        // Straight sides between the corners.
        for (int x = x0 + r; x < x1 - r; ) {
            int end = (int) Math.min((long) x + piece, x1 - r);
            float mid = (x + end) / 2f;
            rect(canvas, x, y0, end, y0 + thickness, color.at(position(mid, y0, x0, y0, x1, y1)));
            rect(canvas, x, y1 - thickness, end, y1, color.at(position(mid, y1, x0, y0, x1, y1)));
            x = end;
        }
        for (int y = y0 + r; y < y1 - r; ) {
            int end = (int) Math.min((long) y + piece, y1 - r);
            float mid = (y + end) / 2f;
            rect(canvas, x1 - thickness, y, x1, end, color.at(position(x1, mid, x0, y0, x1, y1)));
            rect(canvas, x0, y, x0 + thickness, end, color.at(position(x0, mid, x0, y0, x1, y1)));
            y = end;
        }

        // Corners: each pixel's share of the ring between the outer and inner circles, which share a centre.
        float inner = r - thickness;
        float[] cover = new float[r];
        for (int j = 0; j < r; j++) {
            float dy = r - j - 0.5f;
            for (int i = 0; i < r; i++) {
                float dx = r - i - 0.5f;
                float distance = (float) Math.sqrt(dx * dx + dy * dy);
                cover[i] = clamp01(r - distance + 0.5f) - clamp01(inner - distance + 0.5f);
            }
            cornerRow(canvas, cover, y0 + j, true, x0, y0, x1, y1, color);
            cornerRow(canvas, cover, y0 + j, false, x0, y0, x1, y1, color);
            cornerRow(canvas, cover, y1 - 1 - j, true, x0, y0, x1, y1, color);
            cornerRow(canvas, cover, y1 - 1 - j, false, x0, y0, x1, y1, color);
        }
    }

    /** One row of one corner: runs of solid pixels, plus single see-through pixels along the curves. */
    private static void cornerRow(Canvas canvas, float[] cover, int y, boolean leftSide,
                                  int x0, int y0, int x1, int y1, EdgeColor color) {
        int r = cover.length;
        int i = 0;
        while (i < r) {
            float amount = cover[i];
            if (amount <= NO_COVER) {
                i++;
            } else if (amount < FULL_COVER) {
                int x = leftSide ? x0 + i : x1 - 1 - i;
                rect(canvas, x, y, x + 1, y + 1, fade(color.at(position(x + 0.5f, y + 0.5f, x0, y0, x1, y1)), amount));
                i++;
            } else {
                int start = i;
                while (i < r && cover[i] >= FULL_COVER) {
                    i++;
                }
                int a = leftSide ? x0 + start : x1 - i;
                int b = leftSide ? x0 + i : x1 - start;
                rect(canvas, a, y, b, y + 1, color.at(position((a + b) / 2f, y + 0.5f, x0, y0, x1, y1)));
            }
        }
    }

    /**
     * Where a point lies round the rectangle's edge, from 0 to 1 clockwise from the top left
     * corner, measured on the nearest side.
     */
    private static float position(float px, float py, int x0, int y0, int x1, int y1) {
        float w = x1 - x0;
        float h = y1 - y0;
        float top = py - y0;
        float right = x1 - px;
        float bottom = y1 - py;
        float left = px - x0;
        float nearest = Math.min(Math.min(top, right), Math.min(bottom, left));
        float along;
        if (nearest == top) {
            along = left;
        } else if (nearest == right) {
            along = w + top;
        } else if (nearest == bottom) {
            along = w + h + right;
        } else {
            along = 2 * w + h + bottom;
        }
        return along / (2 * (w + h));
    }
}
