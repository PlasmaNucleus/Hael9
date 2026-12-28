package dev.clientnicks;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Edit GUI, opened from the /hael9 menu: drag any {@link HudElement} to where it should be. Holding Shift shows
 * a grid that starts in the middle of the screen, and the middle of the dragged element then sticks to its lines.
 */
public final class HudEditorScreen extends Screen {
    // Minecraft 26.3 reports mouse buttons as SDL numbers.
    private static final int LEFT_BUTTON = 1;
    private static final int RIGHT_BUTTON = 3;

    /** Space between the grid's lines, in GUI pixels. */
    static final int GRID = 16;
    /** Space between an element and the box round it. */
    private static final int PADDING = 4;
    private static final int RADIUS = 3;
    private static final int LINE_HEIGHT = 10;

    private static final int DIM = 0x40000000;
    private static final int BOX = 0x90101416;
    private static final int GRID_LINE = 0x2CFFFFFF;
    private static final int GRID_MIDDLE = 0x804FD8E0;

    private static final List<String> HINT = List.of("Drag to move, hold Shift for a grid", "Right-click to reset, Esc when done");

    private HudElement dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudEditorScreen() {
        super(Component.literal("Edit GUI"));
    }

    // ---- Grid ----------------------------------------------------------------------------

    /**
     * Where an element starts when its middle sticks to the nearest grid line that keeps it on the screen.
     * Used for both directions: {@code start} and {@code size} are its left and width, or its top and height.
     */
    static int snap(int start, int size, int screen) {
        double fromMiddle = start + size / 2.0 - screen / 2.0;
        int furthest = Math.max(0, (screen - size) / 2 / GRID);
        long line = Math.clamp(Math.round(fromMiddle / GRID), -furthest, furthest);
        return (int) Math.round(screen / 2.0 + line * GRID - size / 2.0);
    }

    private void drawGrid(PixelShapes.Canvas canvas, int scale) {
        int thickness = Math.max(1, scale / 2);
        int right = width * scale;
        int bottom = height * scale;
        for (int line = -(width / 2 / GRID); line <= width / 2 / GRID; line++) {
            int x = (width * scale - thickness) / 2 + line * GRID * scale;
            canvas.fill(x, 0, x + thickness, bottom, line == 0 ? GRID_MIDDLE : GRID_LINE);
        }
        for (int line = -(height / 2 / GRID); line <= height / 2 / GRID; line++) {
            int y = (height * scale - thickness) / 2 + line * GRID * scale;
            canvas.fill(0, y, right, y + thickness, line == 0 ? GRID_MIDDLE : GRID_LINE);
        }
    }

    // ---- Drawing -------------------------------------------------------------------------

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        // No blur, so the game stays readable behind the elements.
        g.fill(0, 0, width, height, DIM);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        boolean grid = Minecraft.getInstance().hasShiftDown();
        if (dragging != null) {
            drag(mouseX, mouseY, grid);
        }
        int scale = PixelShapes.scale();
        ShapeBatch shapes = new ShapeBatch(g, scale);
        if (grid) {
            drawGrid(shapes, scale);
        }
        HudElement hovered = dragging != null ? dragging : elementAt(mouseX, mouseY);
        for (HudElement element : HudLayout.elements()) {
            int x = HudLayout.x(element, font, width);
            int y = HudLayout.y(element, font, height);
            box(shapes, scale, x - PADDING, y - PADDING, x + element.width(font) + PADDING, y + element.height(font) + PADDING, BOX,
                    element == hovered ? MenuCard.ACCENT : MenuCard.OUTLINE);
        }
        // The hint makes way while dragging, so an element can go there too.
        int hintWidth = HINT.stream().mapToInt(font::width).max().orElse(0);
        int hintTop = height - 8 - HINT.size() * LINE_HEIGHT;
        if (dragging == null) {
            box(shapes, scale, (width - hintWidth) / 2 - 6, hintTop - 5, (width + hintWidth) / 2 + 6, height - 5,
                    MenuCard.SURFACE, MenuCard.OUTLINE);
        }
        shapes.draw();

        if (dragging == null) {
            for (int i = 0; i < HINT.size(); i++) {
                String line = HINT.get(i);
                g.text(font, line, (width - font.width(line)) / 2, hintTop + i * LINE_HEIGHT, MenuCard.TEXT_DIM, false);
            }
        }
        for (HudElement element : HudLayout.elements()) {
            int x = HudLayout.x(element, font, width);
            int y = HudLayout.y(element, font, height);
            element.draw(g, font, x, y, true);
            // The element may be as bare as a number, so say what it is.
            String name = element.enabled() ? element.label() : element.label() + " is off";
            int above = y - PADDING - LINE_HEIGHT;
            g.text(font, name, Math.clamp(x + (element.width(font) - font.width(name)) / 2, 2, Math.max(2, width - font.width(name) - 2)),
                    above >= 0 ? above : y + element.height(font) + PADDING + 2, MenuCard.TEXT_DIM, true);
        }
    }

    private static void box(PixelShapes.Canvas canvas, int scale, int x0, int y0, int x1, int y1, int fill, int edge) {
        PixelShapes.smoothFill(canvas, x0 * scale, y0 * scale, x1 * scale, y1 * scale, RADIUS * scale, fill);
        PixelShapes.outline(canvas, x0 * scale, y0 * scale, x1 * scale, y1 * scale, RADIUS * scale, scale,
                position -> edge, Integer.MAX_VALUE);
    }

    // ---- Moving --------------------------------------------------------------------------

    private void drag(int mouseX, int mouseY, boolean grid) {
        int x = mouseX - dragOffsetX;
        int y = mouseY - dragOffsetY;
        if (grid) {
            x = snap(x, dragging.width(font), width);
            y = snap(y, dragging.height(font), height);
        }
        HudLayout.move(dragging, font, x, y, width, height);
    }

    /** The topmost element at a place, or null. */
    private HudElement elementAt(double mouseX, double mouseY) {
        for (HudElement element : HudLayout.elements().reversed()) {
            int x = HudLayout.x(element, font, width);
            int y = HudLayout.y(element, font, height);
            if (mouseX >= x - PADDING && mouseX < x + element.width(font) + PADDING
                    && mouseY >= y - PADDING && mouseY < y + element.height(font) + PADDING) {
                return element;
            }
        }
        return null;
    }

    private void drop() {
        if (dragging != null) {
            dragging = null;
            HudLayout.save();
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        HudElement element = elementAt(event.x(), event.y());
        if (element == null || dragging != null) {
            return super.mouseClicked(event, doubleClick);
        }
        if (event.button() == LEFT_BUTTON) {
            dragging = element;
            dragOffsetX = (int) event.x() - HudLayout.x(element, font, width);
            dragOffsetY = (int) event.y() - HudLayout.y(element, font, height);
        } else if (event.button() == RIGHT_BUTTON) {
            HudLayout.reset(element);
            HudLayout.save();
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null && event.button() == LEFT_BUTTON) {
            drag((int) event.x(), (int) event.y(), Minecraft.getInstance().hasShiftDown());
            drop();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        drop();
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
