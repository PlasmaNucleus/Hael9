package dev.clientnicks;

import dev.clientnicks.terminals.TerminalSolver;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;

public final class ContainerSizes {
    private static float renderScale = 1;
    private ContainerSizes() {}
    static boolean isSetting(String key) {
        return "hotbarScale".equals(key) || "inventoryScale".equals(key) || "chestScale".equals(key) || "tooltipScale".equals(key);
    }
    private static int quarters(String key) {
        float value = VisualSettings.value(key, 1);
        return Float.isFinite(value) ? Math.clamp(Math.round(value * 4), 2, 8) : 4;
    }
    public static String label(String key) {
        return String.format(Locale.ROOT, "%.2fx", quarters(key) / 4f);
    }
    public static void adjust(String key, int direction) {
        if (!isSetting(key)) return;
        VisualSettings.setValue(key, Math.clamp(quarters(key) + direction, 2, 8) / 4f);
    }
    public static float hotbar() {
        return VisualSettings.get("hotbarSize") ? quarters("hotbarScale") / 4f : 1;
    }
    public static float stats() {
        return hotbar();
    }
    public static float statOffset(float distanceFromBottom) {
        return distanceFromBottom * hotbar();
    }
    public static float tooltip() {
        return VisualSettings.get("hotbarSize") ? quarters("tooltipScale") / 4f : 1;
    }

    public static void drawItemTooltip(GuiGraphicsExtractor graphics, Font font,
            List<ClientTooltipComponent> lines,
            int x, int y, ClientTooltipPositioner positioner,
            Identifier style, boolean titleGap) {
        float previous = renderScale;
        float target = tooltip();
        if (target == previous) {
            graphics.tooltip(font, lines, x, y, positioner, style, titleGap);
            return;
        }
        float ratio = target / previous;
        graphics.pose().pushMatrix();
        try {
            renderScale = target;
            graphics.pose().scale(ratio, ratio);
            graphics.tooltip(font, lines, Math.round(x / ratio), Math.round(y / ratio), positioner, style, titleGap);
        } finally {
            renderScale = previous;
            graphics.pose().popMatrix();
        }
    }

    public static float previewScale() { return renderScale; }

    // The item atlas is shared by the hotbar and all open containers. Keep one stable
    // resolution across screen changes so opening an inventory doesn't recreate GPU textures.
    public static int itemRasterScale(int windowGuiScale) {
        int maxQuarters = 4;
        if (VisualSettings.get("hotbarSize")) {
            maxQuarters = Math.max(4, Math.max(quarters("hotbarScale"),
                    Math.max(quarters("tooltipScale"), Math.max(quarters("inventoryScale"), quarters("chestScale")))));
        }
        return Math.ceilDiv(windowGuiScale * maxQuarters, 4);
    }
    public static float screenScale(Object screen) {
        if (!VisualSettings.get("hotbarSize") || LeapMenu.active(screen) || TerminalSolver.active(screen)) return 1;
        if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) return quarters("inventoryScale")/4f;
        if (screen instanceof ContainerScreen) return quarters("chestScale")/4f;
        return 1;
    }
    public static double mouse(double coordinate) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.gui == null) return coordinate;
        return coordinate / screenScale(client.gui.screen());
    }
    public static int layout(Object screen, int dimension) {return Math.round(dimension / screenScale(screen));}
    public static int graphicsSize(int dimension) {return Math.round(dimension / renderScale);}
    public static void render(Screen screen, GuiGraphicsExtractor graphics, int x, int y, float partial) {
        if (LeapMenu.render(screen, graphics, x, y) || TerminalSolver.render(screen, graphics, x, y)) return;
        float scale = screenScale(screen);
        if (scale == 1) { screen.extractRenderStateWithTooltipAndSubtitles(graphics,x,y,partial); return; }
        float previous = renderScale;
        graphics.pose().pushMatrix();
        try {
            renderScale = scale;
            graphics.pose().scale(scale,scale);
            screen.extractRenderStateWithTooltipAndSubtitles(graphics,x,y,partial);
        } finally {
            renderScale = previous;
            graphics.pose().popMatrix();
        }
    }
}
