package dev.clientnicks.terminals;

import dev.clientnicks.MenuCard;
import dev.clientnicks.PixelShapes;
import dev.clientnicks.ShapeBatch;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Draws a terminal as one card in the Leap Menu's style, with a rounded button for every slot that
 * needs a click. Used for real terminals and for the simulator. Shapes are drawn at real pixel size
 * and text at the game's normal size, never scaled.
 */
final class TerminalGui {
    /** A slot's width and height at 100%, in GUI pixels. */
    private static final int SLOT = 28;
    private static final int SMALLEST_SLOT = 10;
    private static final int SCREEN_MARGIN = 6;
    private static final int DIM = 0x60000000;
    private static final int EMPTY_SLOT = 0x12FFFFFF;

    /** Where the card and its slots go, in GUI pixels. */
    private record Layout(int x, int y, int width, int height, int radius, int header, int footer, int gridX, int gridY, int slot, int gap) {
        int slotX(int column) {
            return gridX + column * (slot + gap);
        }

        int slotY(int row) {
            return gridY + row * (slot + gap);
        }

        /** The place in a row or column of slots under a point, counting half of each gap. -1 when outside. */
        private int index(double offset, int count) {
            double index = Math.floor((offset + gap / 2.0) / (slot + gap));
            return index >= 0 && index < count ? (int) index : -1;
        }
    }

    private TerminalGui() {
    }

    private static String heading(Terminal terminal) {
        return terminal.heading.toUpperCase(Locale.ROOT);
    }

    /**
     * A card in the middle of the screen, shrunk if needed so that it fits. Without a name it has no header and
     * footer either, and is only an even margin round the slots.
     */
    private static Layout layout(Font font, Terminal terminal, TerminalStyle style, int screenWidth, int screenHeight) {
        int rows = terminal.type.rows;
        int columns = terminal.type.columns;
        int gap = style.gap;
        int header = 0;
        int footer = 0;
        int nameWidth = 0;
        if (style.showName) {
            header = MenuCard.HEADER;
            // Tall enough that the bottom corners fit inside the footer.
            footer = Math.max(MenuCard.FOOTER, style.radius);
            nameWidth = font.width(heading(terminal)) + 2 * MenuCard.PADDING;
        }
        int sides = 2 * (style.padding + SCREEN_MARGIN);
        int slot = Math.round(SLOT * style.size(terminal.type));
        slot = Math.min(slot, (screenWidth - sides - (columns - 1) * gap) / columns);
        slot = Math.min(slot, (screenHeight - sides - header - footer - (rows - 1) * gap) / rows);
        slot = Math.max(SMALLEST_SLOT, slot);
        int gridWidth = columns * slot + (columns - 1) * gap;
        int gridHeight = rows * slot + (rows - 1) * gap;
        int width = Math.max(gridWidth + 2 * style.padding, nameWidth);
        int height = header + gridHeight + 2 * style.padding + footer;
        // Without a header and footer, a rounder card would cut into the buttons in its corners.
        int radius = style.showName ? style.radius : Math.min(style.radius, slot / 2 + style.padding);
        int x = (screenWidth - width) / 2;
        int y = (screenHeight - height) / 2;
        return new Layout(x, y, width, height, radius, header, footer, x + (width - gridWidth) / 2, y + header + style.padding, slot, gap);
    }

    /** The window slot drawn at a point of the screen, or -1. */
    static int slotAt(Font font, Terminal terminal, TerminalStyle style, int screenWidth, int screenHeight, double x, double y) {
        Layout layout = layout(font, terminal, style, screenWidth, screenHeight);
        int column = layout.index(x - layout.gridX(), terminal.type.columns);
        int row = layout.index(y - layout.gridY(), terminal.type.rows);
        return column < 0 || row < 0 ? -1 : terminal.type.slot(row, column);
    }

    // ---- Drawing -------------------------------------------------------------------------

    static void draw(GuiGraphicsExtractor g, Font font, Terminal terminal, TerminalStyle style,
                     int screenWidth, int screenHeight, int mouseX, int mouseY) {
        g.fill(0, 0, screenWidth, screenHeight, DIM);
        Layout layout = layout(font, terminal, style, screenWidth, screenHeight);
        int hovered = style.hoverHighlight ? slotAt(font, terminal, style, screenWidth, screenHeight, mouseX, mouseY) : -1;
        int scale = PixelShapes.scale();

        ShapeBatch shapes = new ShapeBatch(g, scale);
        MenuCard.Look look = new MenuCard.Look(style.surface, style.body, MenuCard.edge(style.chroma, style.edge), style.chroma);
        int bottom = layout.y() + layout.height();
        MenuCard.draw(shapes, new MenuCard.Box(layout.x() * scale, layout.y() * scale, (layout.x() + layout.width()) * scale,
                bottom * scale, (layout.y() + layout.header()) * scale, (bottom - layout.footer()) * scale,
                layout.radius() * scale), look, 0, scale);
        if (terminal instanceof Terminal.Melody melody) {
            drawMelody(shapes, melody, style, layout, hovered, scale);
        } else {
            drawSlots(shapes, terminal, style, layout, hovered, scale);
        }
        shapes.draw();

        drawText(g, font, terminal, style, layout);
    }

    private static void drawSlots(ShapeBatch shapes, Terminal terminal, TerminalStyle style, Layout layout, int hovered, int scale) {
        for (int row = 0; row < terminal.type.rows; row++) {
            for (int column = 0; column < terminal.type.columns; column++) {
                int slot = terminal.type.slot(row, column);
                TerminalStyle.Mark mark = style.mark(terminal, slot);
                int color = mark == null ? 0 : mark.color();
                drawSlot(shapes, style, layout, row, column, color, slot == hovered && terminal.clickable(slot), scale);
            }
        }
    }

    /**
     * The magenta column to aim for, the pane that moves along the current row, and a button per row.
     * The current row's button changes colour when the pane is in the column.
     */
    private static void drawMelody(ShapeBatch shapes, Terminal.Melody melody, TerminalStyle style, Layout layout, int hovered, int scale) {
        int rows = melody.type.rows;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < TerminalType.MELODY_BUTTONS; column++) {
                if (column != melody.target()) {
                    drawSlot(shapes, style, layout, row, column, 0, false, scale);
                }
            }
        }
        if (melody.target() >= 0) {
            fillSlot(shapes, style, layout, 0, melody.target(), rows, style.melodyColumn, false, scale);
        }
        if (melody.row() >= 0 && melody.row() < rows) {
            fillSlot(shapes, style, layout, melody.row(), melody.pointer(), 1, style.melodyPointer, false, scale);
        }
        for (int row = 0; row < rows; row++) {
            int slot = melody.type.slot(row, TerminalType.MELODY_BUTTONS);
            int color = row != melody.row() ? 0 : melody.lined() ? style.melodyReady : style.melodyWait;
            drawSlot(shapes, style, layout, row, TerminalType.MELODY_BUTTONS, color, slot == hovered, scale);
        }
    }

    /** Draws one slot: a button in a colour, or a faint empty slot when the colour is 0. */
    private static void drawSlot(ShapeBatch shapes, TerminalStyle style, Layout layout, int row, int column, int color, boolean hovered, int scale) {
        if (color != 0) {
            fillSlot(shapes, style, layout, row, column, 1, color, hovered, scale);
        } else if (style.emptySlots) {
            int x = layout.slotX(column) * scale;
            int y = layout.slotY(row) * scale;
            int size = layout.slot() * scale;
            PixelShapes.smoothFill(shapes, x, y, x + size, y + size, style.radius * scale, EMPTY_SLOT);
        }
    }

    /** Draws a button that covers one or more slots of a column. */
    private static void fillSlot(ShapeBatch shapes, TerminalStyle style, Layout layout, int row, int column, int rows, int color, boolean hovered, int scale) {
        int x0 = layout.slotX(column) * scale;
        int y0 = layout.slotY(row) * scale;
        int x1 = x0 + layout.slot() * scale;
        int y1 = (layout.slotY(row + rows - 1) + layout.slot()) * scale;
        int radius = style.radius * scale;
        int bright = hovered ? PixelShapes.blend(color, 0xFFFFFFFF, 0.35f) : color;
        switch (style.slotStyle) {
            case FILLED -> PixelShapes.smoothFill(shapes, x0, y0, x1, y1, radius, bright);
            case OUTLINED -> {
                PixelShapes.smoothFill(shapes, x0, y0, x1, y1, radius, PixelShapes.fade(bright, hovered ? 0.4f : 0.2f));
                PixelShapes.outline(shapes, x0, y0, x1, y1, radius, scale, position -> bright, Integer.MAX_VALUE);
            }
            case BUTTON -> {
                PixelShapes.smoothFill(shapes, x0, y0, x1, y1, radius, PixelShapes.blend(color, color & 0xFF000000, 0.45f));
                PixelShapes.smoothFill(shapes, x0, y0, x1, y1 - 2 * scale, radius, bright);
            }
        }
    }

    private static void drawText(GuiGraphicsExtractor g, Font font, Terminal terminal, TerminalStyle style, Layout layout) {
        if (style.showName) {
            String heading = heading(terminal);
            g.text(font, heading, layout.x() + (layout.width() - font.width(heading)) / 2,
                    layout.y() + (layout.header() - 8) / 2 + 1, style.titleColor, false);
        }
        for (int row = 0; row < terminal.type.rows; row++) {
            for (int column = 0; column < terminal.type.columns; column++) {
                TerminalStyle.Mark mark = style.mark(terminal, terminal.type.slot(row, column));
                if (mark != null && !mark.text().isEmpty()) {
                    int x = layout.slotX(column) + (layout.slot() - font.width(mark.text()) + 1) / 2;
                    int y = layout.slotY(row) + (layout.slot() - 8) / 2;
                    g.text(font, mark.text(), x, y, mark.color() == 0 ? MenuCard.TEXT_DIM : style.textOn(mark.color()), false);
                }
            }
        }
    }
}
