package dev.clientnicks;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Every {@link HudElement} and where it goes. Places are saved in the {@code hud} section of the config as a
 * share of the free space, from 0 (left or top) to 1 (right or bottom). An element in the middle or against
 * an edge therefore stays there when the window or the GUI scale changes.
 */
public final class HudLayout {
    private static final List<HudElement> ELEMENTS = List.of(VenomStacks.HUD);

    private record Place(double x, double y) {
    }

    /** Places the player chose, by element id. */
    private static final Map<String, Place> places = new HashMap<>();
    private static boolean loaded;

    private HudLayout() {
    }

    public static List<HudElement> elements() {
        return ELEMENTS;
    }

    private static void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        Properties saved = Hael9Config.section(Hael9Config.HUD);
        for (HudElement element : ELEMENTS) {
            try {
                places.put(element.id(), new Place(share(Double.parseDouble(saved.getProperty(element.id() + ".x"))),
                        share(Double.parseDouble(saved.getProperty(element.id() + ".y")))));
            } catch (NullPointerException | NumberFormatException exception) {
                // Not moved yet, or not a number: use the default place.
            }
        }
    }

    public static void save() {
        load();
        Properties out = new Properties();
        places.forEach((id, place) -> {
            out.setProperty(id + ".x", Double.toString(place.x()));
            out.setProperty(id + ".y", Double.toString(place.y()));
        });
        Hael9Config.saveSection(Hael9Config.HUD, out);
    }

    private static Place place(HudElement element) {
        load();
        Place place = places.get(element.id());
        return place != null ? place : new Place(element.defaultX(), element.defaultY());
    }

    /** The left edge of an element, in GUI pixels. */
    public static int x(HudElement element, Font font, int screenWidth) {
        return (int) Math.round(place(element).x() * Math.max(0, screenWidth - element.width(font)));
    }

    /** The top edge of an element, in GUI pixels. */
    public static int y(HudElement element, Font font, int screenHeight) {
        return (int) Math.round(place(element).y() * Math.max(0, screenHeight - element.height(font)));
    }

    /** Moves an element's top left corner, keeping all of it on the screen. Call {@link #save} when done. */
    public static void move(HudElement element, Font font, int x, int y, int screenWidth, int screenHeight) {
        load();
        places.put(element.id(), new Place(share(x / (double) Math.max(1, screenWidth - element.width(font))),
                share(y / (double) Math.max(1, screenHeight - element.height(font)))));
    }

    /** Puts an element back in its default place. */
    public static void reset(HudElement element) {
        load();
        places.remove(element.id());
    }

    private static double share(double value) {
        return Double.isFinite(value) ? Math.clamp(value, 0.0, 1.0) : 0.0;
    }

    /** Draws every element that has something to show. */
    public static void draw(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        // The editor draws the elements itself.
        if (mc.player == null || mc.gui.hud.isHidden() || mc.gui.screen() instanceof HudEditorScreen) {
            return;
        }
        for (HudElement element : ELEMENTS) {
            if (element.enabled() && element.visible()) {
                element.draw(graphics, mc.font, x(element, mc.font, graphics.guiWidth()),
                        y(element, mc.font, graphics.guiHeight()), false);
            }
        }
    }
}
