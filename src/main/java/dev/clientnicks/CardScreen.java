package dev.clientnicks;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * A small window in the middle of the screen, drawn as a card in the Leap Menu's style. Each frame,
 * {@link #content} says what is in it with the helpers here, which also remember what can be clicked.
 * Closing it goes back to the screen it was opened from.
 */
public abstract class CardScreen extends Screen {
    private static final int LEFT_BUTTON = 1;
    private static final int BUTTON = 0xFF1C2123;
    private static final int BUTTON_HOVER = 0xFF2A2F31;
    private static final int BUTTON_ON = 0xFF004F52;
    private static final int BUTTON_RADIUS = 3;

    private record Label(String text, int x, int y, int color) {
    }

    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    protected final Screen parent;
    private final String heading;
    private final int cardWidth;
    private final int contentHeight;
    private final List<Label> labels = new ArrayList<>();
    private final List<Hit> hits = new ArrayList<>();
    private ShapeBatch shapes;
    private int scale;
    private int mouseX;
    private int mouseY;

    /** {@code parent} may be null, and {@code contentHeight} is the space between the header and the footer. */
    protected CardScreen(Screen parent, String heading, int cardWidth, int contentHeight) {
        super(Component.literal(heading));
        this.parent = parent;
        this.heading = heading.toUpperCase(Locale.ROOT);
        this.cardWidth = cardWidth;
        this.contentHeight = contentHeight;
    }

    /** Draws what is in the card with the helpers below. Its top left corner is at {@link #left}, {@link #top}. */
    protected abstract void content();

    /** The card's colours. */
    protected MenuCard.Look look() {
        return MenuCard.look(false, MenuCard.OUTLINE);
    }

    protected final int left() {
        return (width - cardWidth) / 2;
    }

    protected final int top() {
        return Math.max(0, (height - MenuCard.HEADER - contentHeight - MenuCard.FOOTER) / 2) + MenuCard.HEADER;
    }

    // ---- Helpers for content() -----------------------------------------------------------

    protected final boolean hovered(int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    protected final void label(String text, int x, int y, int color) {
        labels.add(new Label(text, x, y, color));
    }

    protected final void centered(String text, int x, int y, int w, int color) {
        label(text, x + (w - font.width(text)) / 2, y, color);
    }

    /** Shortens a text that is too wide. */
    protected final String fit(String text, int maxWidth) {
        String out = text;
        while (out.length() > 3 && font.width(out) > maxWidth) {
            out = out.substring(0, out.length() - 2) + "…";
        }
        return out;
    }

    /** A filled rounded rectangle, in GUI pixels. */
    protected final void box(int x, int y, int w, int h, int radius, int color) {
        PixelShapes.smoothFill(shapes, x * scale, y * scale, (x + w) * scale, (y + h) * scale, radius * scale, color);
    }

    /** A rounded button without text. Returns whether the mouse is over it. */
    protected final boolean button(int x, int y, int w, int h, boolean on, Runnable action) {
        boolean hover = hovered(x, y, w, h);
        box(x, y, w, h, BUTTON_RADIUS, on ? BUTTON_ON : hover ? BUTTON_HOVER : BUTTON);
        int edge = hover ? MenuCard.ACCENT : MenuCard.OUTLINE;
        PixelShapes.outline(shapes, x * scale, y * scale, (x + w) * scale, (y + h) * scale, BUTTON_RADIUS * scale, scale,
                position -> edge, Integer.MAX_VALUE);
        clickable(x, y, w, h, action);
        return hover;
    }

    /** A rounded button with its text in the middle. */
    protected final void button(int x, int y, int w, int h, String text, boolean on, Runnable action) {
        button(x, y, w, h, on, action);
        centered(text, x, y + (h - 8) / 2, w, MenuCard.TEXT);
    }

    protected final void clickable(int x, int y, int w, int h, Runnable action) {
        hits.add(new Hit(x, y, w, h, action));
    }

    // ---- Screen --------------------------------------------------------------------------

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        labels.clear();
        hits.clear();
        scale = PixelShapes.scale();
        shapes = new ShapeBatch(g, scale);
        int x0 = left();
        int y0 = top() - MenuCard.HEADER;
        int x1 = x0 + cardWidth;
        int bodyBottom = top() + contentHeight;
        int y1 = bodyBottom + MenuCard.FOOTER;
        MenuCard.draw(shapes, new MenuCard.Box(x0 * scale, y0 * scale, x1 * scale, y1 * scale, top() * scale,
                bodyBottom * scale, MenuCard.RADIUS * scale), look(), 0, scale);
        centered(heading, x0, y0 + (MenuCard.HEADER - 8) / 2 + 1, cardWidth, MenuCard.TEXT);
        content();
        shapes.draw();
        for (Label label : labels) {
            g.text(font, label.text(), label.x(), label.y(), label.color(), false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == LEFT_BUTTON) {
            for (int i = hits.size() - 1; i >= 0; i--) {
                Hit hit = hits.get(i);
                if (hit.contains(event.x(), event.y())) {
                    hit.action().run();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
