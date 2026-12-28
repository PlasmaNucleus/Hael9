package dev.clientnicks;

/**
 * The card that the Leap Menu's buttons and the terminal screens are made of: a soft shadow, a dark
 * header and footer, a see-through body between them, and a thin rounded edge.
 */
public final class MenuCard {
    /** Header and footer height, corner radius and inner margin at normal size, in GUI pixels. */
    public static final int HEADER = 16;
    public static final int FOOTER = 6;
    public static final int RADIUS = 6;
    public static final int PADDING = 8;

    // The /hael9 menu palette.
    public static final int SURFACE = 0xF2101416;
    public static final int BODY = 0xD8101416;
    public static final int HOVER = 0x16FFFFFF;
    public static final int ACCENT = 0xFF4FD8E0;
    public static final int TEXT = 0xFFE0E3E3;
    public static final int TEXT_DIM = 0xFFA9B4B5;
    public static final int OUTLINE = 0xFF4A5557;
    private static final int SHADOW = 0x14000000;

    /**
     * Where a card goes, in real pixels. The header ends at {@code bodyTop} and the footer starts at {@code bodyBottom}.
     * Either can have no height, and the body then takes over its rounded corners.
     */
    public record Box(int x0, int y0, int x1, int y1, int bodyTop, int bodyBottom, int radius) {
    }

    /** A card's colours. An edge whose colour changes along its length is drawn in pieces, see {@link #edge}. */
    public record Look(int surface, int body, PixelShapes.EdgeColor edge, boolean chroma) {
    }

    private MenuCard() {
    }

    /** The usual colours, with a rainbow edge or one plain edge colour. */
    public static Look look(boolean chroma, int edgeColor) {
        return new Look(SURFACE, BODY, edge(chroma, edgeColor), chroma);
    }

    /** The header and footer colour for a body colour. They are a little more solid than the body, as in the usual colours. */
    public static int surface(int body) {
        return Math.min(0xFF, Math.round((body >>> 24) * (SURFACE >>> 24) / (float) (BODY >>> 24))) << 24 | body & 0xFFFFFF;
    }

    public static PixelShapes.EdgeColor edge(boolean chroma, int color) {
        return chroma ? PixelShapes.chroma() : position -> color;
    }

    /** Draws a card. {@code hover} (0 to 1) lights up its body, and {@code scale} is real pixels per GUI pixel. */
    public static void draw(PixelShapes.Canvas canvas, Box box, Look look, float hover, int scale) {
        int x0 = box.x0();
        int y0 = box.y0();
        int x1 = box.x1();
        int y1 = box.y1();
        int radius = box.radius();
        int edge = scale;
        // The fill reaches halfway under the edge, so the edge's smooth inner curve has no gap.
        int overlap = edge / 2;
        for (int i = 1; i <= 3; i++) {
            int spread = i * scale;
            PixelShapes.fill(canvas, x0 - spread, y0 - spread + scale, x1 + spread, y1 + spread + scale,
                    radius + spread, true, true, SHADOW, scale);
        }
        int inner = Math.max(0, radius - overlap);
        boolean header = box.bodyTop() > y0;
        boolean footer = box.bodyBottom() < y1;
        int bodyTop = header ? box.bodyTop() : y0 + overlap;
        int bodyBottom = footer ? box.bodyBottom() : y1 - overlap;
        PixelShapes.fill(canvas, x0 + overlap, y0 + overlap, x1 - overlap, bodyTop, inner, true, false, look.surface(), 1);
        PixelShapes.fill(canvas, x0 + overlap, bodyTop, x1 - overlap, bodyBottom, inner, !header, !footer, look.body(), 1);
        if (hover > 0) {
            PixelShapes.fill(canvas, x0 + overlap, bodyTop, x1 - overlap, bodyBottom, inner, !header, !footer,
                    PixelShapes.fade(HOVER, hover), 1);
        }
        PixelShapes.fill(canvas, x0 + overlap, bodyBottom, x1 - overlap, y1 - overlap, inner, false, true, look.surface(), 1);
        PixelShapes.outline(canvas, x0, y0, x1, y1, radius, edge, look.edge(), look.chroma() ? 2 * scale : Integer.MAX_VALUE);
    }
}
