package dev.clientnicks;

import dev.clientnicks.menu.FeatureRegistry;
import dev.clientnicks.menu.MenuFeature;
import dev.clientnicks.menu.MenuOption;
import dev.clientnicks.terminals.SoundPickerScreen;
import dev.clientnicks.terminals.TerminalSimMenu;
import dev.clientnicks.terminals.TerminalSound;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * The /hael9 menu, drawn as a compact dark click GUI: one small floating panel per category from
 * {@link FeatureRegistry}. Drag a panel by its header and right-click the header to fold it.
 * Left-click toggles a feature, right-click expands its options, and the box at the bottom filters
 * by name. The button beside it opens {@link HudEditorScreen}.
 * Panel positions and folds are saved in the {@code gui} section of the config.
 *
 * <p>Everything is drawn by hand each frame. While drawing, every clickable area is recorded as a
 * {@link Hit}, and clicks are matched against that list, topmost first.
 */
public final class VisualsScreen extends Screen implements FeatureRegistry.ScreenActions {
    // Minecraft 26.3 reports mouse buttons as SDL numbers.
    private static final int LEFT_BUTTON = 1;
    private static final int RIGHT_BUTTON = 3;

    private static final int PANEL_WIDTH = 112;
    private static final int PANEL_GAP = 6;
    private static final int MARGIN = 6;
    private static final int HEADER_HEIGHT = 16;
    private static final int ROW_HEIGHT = 13;
    private static final int OPTION_HEIGHT = 12;
    private static final int OPTION_INDENT = 4;
    private static final int SECTION_INDENT = 4;
    private static final int FOOTER_HEIGHT = 4;
    private static final int SEARCH_WIDTH = 150;
    private static final int SEARCH_HEIGHT = 15;
    private static final int SEARCH_SPACE = 28;
    private static final String EDIT_GUI = "Edit GUI";
    private static final int SCROLL_STEP = ROW_HEIGHT * 2;

    // A dark tonal palette with a cyan accent.
    private static final int SURFACE = 0xF2101416;
    private static final int BODY = 0xC0101416;
    private static final int SURFACE_HIGH = 0xFF2A2F31;
    private static final int HOVER = 0x16FFFFFF;
    private static final int ACCENT_CONTAINER = 0xE6004F52;
    private static final int ACCENT = 0xFF4FD8E0;
    private static final int TEXT = 0xFFE0E3E3;
    private static final int TEXT_DIM = 0xFFA9B4B5;
    private static final int OUTLINE = 0xFF4A5557;
    private static final int SHADOW = 0x18000000;
    private static final int SWATCH = 8;

    private final List<FeatureRegistry.Column> columns = FeatureRegistry.columns(this);
    private final Panel[] panels = new Panel[columns.size()];
    /** Panel indexes from back to front. */
    private final List<Integer> order = new ArrayList<>();
    /** The ids of the features and option sections that are unfolded. */
    private final Set<String> expanded = new HashSet<>();
    private final List<Hit> hits = new ArrayList<>();
    private EditBox search;
    private String tooltip;
    private int hoverX;
    private int hoverY;
    private int dragging = -1;
    private int dragOffsetX;
    private int dragOffsetY;
    private boolean capturingPeek;
    /** The colour pickers that are open or still sliding shut, by the key of their option. */
    private final Map<String, ColorPicker> pickers = new HashMap<>();
    /** The lists of values that are open or still sliding shut, by the key of their option. */
    private final Map<String, ChoiceList> choiceLists = new HashMap<>();
    /** The picker being dragged, and the one whose hex code is being typed. Usually null. */
    private ColorPicker draggedPicker;
    private ColorPicker typedPicker;
    /** How far to scroll the panel being drawn, so that a picker that slides open can be seen. */
    private int reveal;
    private double clickX;
    private double clickY;
    private boolean loggedRenderError;
    private boolean placedNewPanels;

    public VisualsScreen() {
        super(Component.literal("hael9"));
        Properties saved = Hael9Config.section(Hael9Config.GUI);
        for (int i = 0; i < panels.length; i++) {
            String key = columns.get(i).title().toLowerCase(Locale.ROOT);
            Panel panel = new Panel();
            panel.x = parse(saved.getProperty(key + ".x"), MARGIN + i * (PANEL_WIDTH + PANEL_GAP));
            panel.y = parse(saved.getProperty(key + ".y"), MARGIN);
            panel.placed = saved.containsKey(key + ".x");
            panel.open = !"false".equals(saved.getProperty(key + ".open"));
            panels[i] = panel;
            order.add(i);
        }
    }

    private static int parse(String value, int fallback) {
        try {
            return value == null ? fallback : Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private void saveLayout() {
        Properties out = new Properties();
        for (int i = 0; i < panels.length; i++) {
            String key = columns.get(i).title().toLowerCase(Locale.ROOT);
            out.setProperty(key + ".x", Integer.toString(panels[i].x));
            out.setProperty(key + ".y", Integer.toString(panels[i].y));
            out.setProperty(key + ".open", Boolean.toString(panels[i].open));
        }
        Hael9Config.saveSection(Hael9Config.GUI, out);
    }

    @Override
    protected void init() {
        String query = search == null ? "" : search.getValue();
        super.init();
        search = new EditBox(font, searchX() + 5, searchY() + 4, SEARCH_WIDTH - 10, 9, Component.literal("Search..."));
        search.setBordered(false);
        search.setMaxLength(60);
        search.setHint(Component.literal("Search..."));
        search.setValue(query);
        if (!placedNewPanels) {
            placedNewPanels = true;
            placeNewPanels();
        }
    }

    // ---- ScreenActions -------------------------------------------------------------------

    @Override
    public void openNicknameEditor() {
        Minecraft.getInstance().gui.setScreen(new NickEditorScreen());
    }

    @Override
    public void openKeybindEditor(String group) {
        Minecraft.getInstance().gui.setScreen(new CommandEditorScreen(group));
    }

    @Override
    public void openSoundPicker(TerminalSound sound) {
        Minecraft.getInstance().gui.setScreen(new SoundPickerScreen(this, sound));
    }

    @Override
    public void openTerminalSimulator() {
        Minecraft.getInstance().gui.setScreen(new TerminalSimMenu(this));
    }

    @Override
    public void capturePeekKey() {
        capturingPeek = true;
    }

    @Override
    public boolean capturingPeekKey() {
        return capturingPeek;
    }

    // ---- Layout --------------------------------------------------------------------------

    private int searchX() {
        return (width - SEARCH_WIDTH) / 2;
    }

    private int searchY() {
        return height - SEARCH_SPACE + 6;
    }

    /** Keeps a panel's header on screen after a resize or drag. */
    private void clampPanel(Panel panel) {
        panel.x = clamp(panel.x, 0, Math.max(0, width - PANEL_WIDTH));
        panel.y = clamp(panel.y, 0, Math.max(0, height - SEARCH_SPACE - HEADER_HEIGHT - FOOTER_HEIGHT));
    }

    /**
     * Finds a free place for panels without a saved position, such as a column that is new in this version.
     * They go beside the other panels when there is room, and otherwise under the shortest one.
     */
    private void placeNewPanels() {
        for (Panel panel : panels) {
            if (panel.placed) {
                clampPanel(panel);
            }
        }
        for (int i = 0; i < panels.length; i++) {
            if (panels[i].placed) {
                continue;
            }
            if (!fitsAt(i, panels[i].x, panels[i].y)) {
                moveToFreePlace(i);
            }
            clampPanel(panels[i]);
            panels[i].placed = true;
        }
    }

    /** Moves a panel beside another one, or else under the shortest one. Leaves it alone when neither fits. */
    private void moveToFreePlace(int index) {
        Panel panel = panels[index];
        for (Panel other : panels) {
            if (other.placed && fitsAt(index, other.x + PANEL_WIDTH + PANEL_GAP, other.y)) {
                panel.x = other.x + PANEL_WIDTH + PANEL_GAP;
                panel.y = other.y;
                return;
            }
        }
        int lowest = Integer.MAX_VALUE;
        for (int i = 0; i < panels.length; i++) {
            Panel other = panels[i];
            int below = other.y + panelHeight(i) + PANEL_GAP;
            if (other.placed && below < lowest && fitsAt(index, other.x, below)) {
                lowest = below;
                panel.x = other.x;
                panel.y = below;
            }
        }
    }

    /** Whether a panel would be fully on the screen at a place, without touching the panels placed so far. */
    private boolean fitsAt(int index, int x, int y) {
        int h = panelHeight(index);
        if (x + PANEL_WIDTH > width || y > MARGIN && y + h > height - SEARCH_SPACE) {
            return false;
        }
        for (int i = 0; i < panels.length; i++) {
            Panel other = panels[i];
            if (i != index && other.placed && x < other.x + PANEL_WIDTH && other.x < x + PANEL_WIDTH
                    && y < other.y + panelHeight(i) && other.y < y + h) {
                return false;
            }
        }
        return true;
    }

    /** The height of a panel with all of its features folded. */
    private int panelHeight(int index) {
        Panel panel = panels[index];
        int content = columns.get(index).features().size() * ROW_HEIGHT;
        return HEADER_HEIGHT + (panel.open ? Math.min(content, maxBody(panel)) : 0) + FOOTER_HEIGHT;
    }

    private int maxBody(Panel panel) {
        return Math.max(ROW_HEIGHT, height - SEARCH_SPACE - panel.y - HEADER_HEIGHT - FOOTER_HEIGHT);
    }

    private boolean hovered(int x, int y, int w, int h) {
        return hoverX >= x && hoverX < x + w && hoverY >= y && hoverY < y + h;
    }

    private boolean matchesSearch(MenuFeature feature) {
        String query = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        return query.isEmpty() || feature.id().toLowerCase(Locale.ROOT).contains(query)
                || feature.label().toLowerCase(Locale.ROOT).contains(query);
    }

    private int featureHeight(MenuFeature feature) {
        int h = ROW_HEIGHT;
        if (expanded.contains(feature.id())) {
            h += optionsHeight(feature.options()) + 2;
        }
        return h;
    }

    private int optionsHeight(List<MenuOption> options) {
        int h = 0;
        for (MenuOption option : options) {
            h += OPTION_HEIGHT;
            if (option instanceof MenuOption.Section section && expanded.contains(section.id())) {
                h += optionsHeight(section.options());
            }
            h += pickerHeight(option) + choiceHeight(option);
        }
        return h;
    }

    private int pickerHeight(MenuOption option) {
        ColorPicker picker = option instanceof MenuOption.ColorBox color ? pickers.get(color.key()) : null;
        return picker == null ? 0 : picker.height();
    }

    private int choiceHeight(MenuOption option) {
        ChoiceList list = option instanceof MenuOption.Choice choice ? choiceLists.get(choice.key()) : null;
        return list == null ? 0 : list.height();
    }

    // ---- Drawing -------------------------------------------------------------------------

    private void rect(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        if (w > 0 && h > 0) {
            g.fill(x, y, x + w, y + h, color);
        }
    }

    /** A rectangle with 2px rounded corners on the top, the bottom or both. */
    private void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color, boolean top, boolean bottom) {
        if (h < 4) {
            rect(g, x, y, w, h, color);
            return;
        }
        int inner = h;
        int innerY = y;
        if (top) {
            rect(g, x + 2, y, w - 4, 1, color);
            rect(g, x + 1, y + 1, w - 2, 1, color);
            inner -= 2;
            innerY += 2;
        }
        if (bottom) {
            rect(g, x + 1, y + h - 2, w - 2, 1, color);
            rect(g, x + 2, y + h - 1, w - 4, 1, color);
            inner -= 2;
        }
        rect(g, x, innerY, w, inner, color);
    }

    private void outline(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        rect(g, x, y, w, 1, color);
        rect(g, x, y + h - 1, w, 1, color);
        rect(g, x, y + 1, 1, h - 2, color);
        rect(g, x + w - 1, y + 1, 1, h - 2, color);
    }

    private void text(GuiGraphicsExtractor g, String text, int x, int y, int color) {
        g.text(font, text, x, y, color, false);
    }

    private void rainbow(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        long now = System.currentTimeMillis();
        for (int i = 0; i < w; i += 4) {
            int rgb = Rainbow.color(now, NickManager.speed, NickManager.saturation, i * 0.85f + x * 0.15f, 0);
            rect(g, x + i, y, Math.min(4, w - i), h, 0x99000000 | rgb);
        }
    }

    private String fit(String text, int maxWidth) {
        String out = text;
        while (out.length() > 3 && font.width(out) > maxWidth) {
            out = out.substring(0, out.length() - 2) + "…";
        }
        return out;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        try {
            draw(g, mouseX, mouseY, partialTick);
        } catch (RuntimeException exception) {
            if (!loggedRenderError) {
                loggedRenderError = true;
                System.err.println("[hael9] Menu render failed");
                exception.printStackTrace();
            }
            hits.clear();
        }
    }

    private void draw(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        hoverX = mouseX;
        hoverY = mouseY;
        tooltip = null;
        hits.clear();
        pickers.values().forEach(ColorPicker::advance);
        pickers.values().removeIf(ColorPicker::closed);
        choiceLists.values().forEach(ChoiceList::advance);
        choiceLists.values().removeIf(ChoiceList::closed);
        rect(g, 0, 0, width, height, 0x40000000);
        if (dragging >= 0) {
            panels[dragging].x = mouseX - dragOffsetX;
            panels[dragging].y = mouseY - dragOffsetY;
        }
        for (int index : order) {
            drawPanel(g, index);
        }
        drawSearch(g, mouseX, mouseY, partialTick);
        drawEditButton(g);
        drawTooltip(g, mouseX, mouseY);
    }

    private void drawPanel(GuiGraphicsExtractor g, int index) {
        Panel panel = panels[index];
        clampPanel(panel);
        FeatureRegistry.Column column = columns.get(index);
        int x = panel.x;
        int y = panel.y;
        int w = PANEL_WIDTH;

        List<MenuFeature> shown = new ArrayList<>();
        int content = 0;
        for (MenuFeature feature : column.features()) {
            if (matchesSearch(feature)) {
                shown.add(feature);
                content += featureHeight(feature);
            }
        }
        int body = panel.open ? Math.min(content, maxBody(panel)) : 0;
        panel.scrollMax = Math.max(0, content - body);
        panel.scroll = clamp(panel.scroll, 0, panel.scrollMax);
        int total = HEADER_HEIGHT + body + FOOTER_HEIGHT;
        panel.height = total;

        // Soft shadow, then a blocker so clicks in the panel never reach panels behind it.
        for (int s = 1; s <= 3; s++) {
            rounded(g, x - s, y - s + 1, w + s * 2, total + s * 2, SHADOW, true, true);
        }
        hits.add(new Hit(x, y, w, total, null, null));

        // Header: drag with left, fold with right.
        rounded(g, x, y, w, HEADER_HEIGHT, SURFACE, true, false);
        String title = column.title();
        text(g, title, x + (w - font.width(title)) / 2, y + 4, TEXT);
        String count = Integer.toString(shown.size());
        text(g, count, x + w - 6 - font.width(count), y + 4, TEXT_DIM);
        hits.add(new Hit(x, y, w, HEADER_HEIGHT, () -> startDrag(index), () -> toggleFold(index)));

        int bodyTop = y + HEADER_HEIGHT;
        if (body > 0) {
            rect(g, x, bodyTop, w, body, BODY);
            int rowY = bodyTop - panel.scroll;
            reveal = 0;
            for (MenuFeature feature : shown) {
                rowY = drawFeature(g, feature, x, rowY, w, bodyTop, bodyTop + body);
            }
            panel.scroll += reveal;
            if (panel.scrollMax > 0) {
                int thumb = Math.max(8, body * body / content);
                int thumbY = bodyTop + (body - thumb) * panel.scroll / panel.scrollMax;
                rect(g, x + w - 2, thumbY, 1, thumb, ACCENT);
            }
        }
        rounded(g, x, bodyTop + body, w, FOOTER_HEIGHT, SURFACE, false, true);
    }

    private void startDrag(int index) {
        dragging = index;
        dragOffsetX = hoverX - panels[index].x;
        dragOffsetY = hoverY - panels[index].y;
        order.remove(Integer.valueOf(index));
        order.add(index);
    }

    private void toggleFold(int index) {
        panels[index].open = !panels[index].open;
        saveLayout();
    }

    /** True when a row lies fully inside the visible part of a panel body. */
    private static boolean inside(int y, int h, int top, int bottom) {
        return y >= top && y + h <= bottom;
    }

    private int drawFeature(GuiGraphicsExtractor g, MenuFeature feature, int x, int y, int w, int top, int bottom) {
        boolean open = expanded.contains(feature.id());
        if (inside(y, ROW_HEIGHT, top, bottom)) {
            boolean on = feature.enabled().getAsBoolean();
            boolean hover = hovered(x, y, w, ROW_HEIGHT);
            if (on) {
                if (VisualSettings.get("staticEnabledColor")) {
                    rect(g, x, y, w, ROW_HEIGHT, ACCENT_CONTAINER);
                } else {
                    rainbow(g, x, y, w, ROW_HEIGHT);
                }
                rect(g, x, y, 1, ROW_HEIGHT, ACCENT);
            }
            if (hover) {
                rect(g, x, y, w, ROW_HEIGHT, HOVER);
            }
            int labelWidth = w - 8 - (feature.expandable() ? 10 : 0);
            text(g, fit(feature.label(), labelWidth), x + 5, y + 3, on ? TEXT : TEXT_DIM);
            if (feature.expandable()) {
                text(g, open ? "-" : "+", x + w - 9, y + 3, TEXT_DIM);
            }
            hits.add(new Hit(x, y, w, ROW_HEIGHT, feature.toggle(),
                    feature.expandable() ? () -> toggleExpanded(feature.id()) : null));
            if (hover) {
                tooltip = feature.help() != null ? feature.help() : feature.label();
            }
        }
        y += ROW_HEIGHT;
        if (!open) {
            return y;
        }
        int optionX = x + OPTION_INDENT;
        int optionW = w - OPTION_INDENT * 2;
        return drawOptions(g, feature.options(), optionX, y + 1, optionW, top, bottom) + 1;
    }

    /** Draws options below each other, with the contents of unfolded sections indented. Returns where they end. */
    private int drawOptions(GuiGraphicsExtractor g, List<MenuOption> options, int x, int y, int w, int top, int bottom) {
        for (MenuOption option : options) {
            if (inside(y, OPTION_HEIGHT, top, bottom)) {
                drawOption(g, option, x, y, w);
            }
            y += OPTION_HEIGHT;
            if (option instanceof MenuOption.Section section && expanded.contains(section.id())) {
                int start = y;
                y = drawOptions(g, section.options(), x + SECTION_INDENT, y, w - SECTION_INDENT, top, bottom);
                int lineTop = Math.max(start, top);
                rect(g, x + 1, lineTop, 1, Math.min(y, bottom) - lineTop, OUTLINE);
            }
            if (option instanceof MenuOption.ColorBox color && pickers.containsKey(color.key())) {
                y = drawPicker(g, pickers.get(color.key()), x, y, w, top, bottom);
            }
            if (option instanceof MenuOption.Choice choice && choiceLists.containsKey(choice.key())) {
                y = drawChoices(g, choice, choiceLists.get(choice.key()), x, y, w, top, bottom);
            }
        }
        return y;
    }

    /** Draws the part of a picker that has slid open and lies inside the panel. Returns where it ends. */
    private int drawPicker(GuiGraphicsExtractor g, ColorPicker picker, int x, int y, int w, int top, int bottom) {
        int end = y + picker.height();
        if (picker.opening() && end > bottom) {
            reveal = Math.max(0, Math.min(end - bottom, y - OPTION_HEIGHT - top));
        }
        int from = Math.max(y, top);
        int to = Math.min(end, bottom);
        if (to > from) {
            g.enableScissor(x, from, x + w, to);
            picker.draw(g, font, x, y, w);
            g.disableScissor();
            hits.add(new Hit(x, from, w, to - from, () -> pressPicker(picker), null));
            if (picker != typedPicker && hovered(x, from, w, to - from) && picker.onField(hoverX, hoverY)) {
                tooltip = "Click to select the code. Ctrl+C copies it, and typing or Ctrl+V replaces it.";
            }
        }
        return end;
    }

    /** Draws the values of an open choice that have slid open and lie inside the panel. Returns where the list ends. */
    private int drawChoices(GuiGraphicsExtractor g, MenuOption.Choice choice, ChoiceList list, int x, int y, int w, int top, int bottom) {
        int end = y + list.height();
        if (list.opening() && end > bottom) {
            reveal = Math.max(0, Math.min(end - bottom, y - OPTION_HEIGHT - top));
        }
        int from = Math.max(y, top);
        int to = Math.min(end, bottom);
        if (to <= from) {
            return end;
        }
        String chosen = AddonOptions.get(choice.key());
        g.enableScissor(x, from, x + w, to);
        rect(g, x + 1, y, 1, end - y, OUTLINE);
        int rowY = y;
        for (String value : choice.values()) {
            int rowTop = Math.max(rowY, from);
            int rowHeight = Math.min(rowY + OPTION_HEIGHT, to) - rowTop;
            if (rowHeight > 0) {
                boolean on = value.equals(chosen);
                boolean hover = hovered(x, rowTop, w, rowHeight);
                if (hover) {
                    rect(g, x + SECTION_INDENT, rowY, w - SECTION_INDENT, OPTION_HEIGHT, HOVER);
                }
                if (on) {
                    rect(g, x + 1, rowY, 1, OPTION_HEIGHT, ACCENT);
                }
                text(g, fit(value, w - SECTION_INDENT - 4), x + SECTION_INDENT + 2, rowY + 2, on ? ACCENT : hover ? TEXT : TEXT_DIM);
                hits.add(new Hit(x, rowTop, w, rowHeight, () -> AddonOptions.set(choice.key(), value), null));
            }
            rowY += OPTION_HEIGHT;
        }
        g.disableScissor();
        return end;
    }

    private void toggleExpanded(String id) {
        if (!expanded.add(id)) {
            expanded.remove(id);
        }
    }

    private void drawOption(GuiGraphicsExtractor g, MenuOption option, int x, int y, int w) {
        boolean hover = hovered(x, y, w, OPTION_HEIGHT);
        switch (option) {
            case MenuOption.Toggle toggle -> {
                boolean on = toggle.enabled().getAsBoolean();
                if (hover) {
                    rect(g, x, y, w, OPTION_HEIGHT, HOVER);
                }
                int box = 7;
                int boxY = y + (OPTION_HEIGHT - box) / 2;
                if (on) {
                    rect(g, x + 1, boxY, box, box, ACCENT);
                } else {
                    outline(g, x + 1, boxY, box, box, OUTLINE);
                }
                text(g, fit(toggle.label(), w - 14), x + 12, y + 2, on ? TEXT : TEXT_DIM);
                hits.add(new Hit(x, y, w, OPTION_HEIGHT, toggle.flip(), null));
                if (hover) {
                    tooltip = toggle.help();
                }
            }
            case MenuOption.Stepper stepper -> {
                String value = stepper.value().get();
                int valueW = font.width(value);
                int plusX = x + w - 7;
                int valueX = plusX - 4 - valueW;
                int minusX = valueX - 9;
                text(g, fit(stepper.label(), minusX - x - 4), x + 1, y + 2, TEXT_DIM);
                boolean minusHover = hovered(minusX - 2, y, 9, OPTION_HEIGHT);
                boolean plusHover = hovered(plusX - 2, y, 9, OPTION_HEIGHT);
                text(g, "-", minusX, y + 2, minusHover ? ACCENT : TEXT_DIM);
                text(g, value, valueX, y + 2, TEXT);
                text(g, "+", plusX, y + 2, plusHover ? ACCENT : TEXT_DIM);
                hits.add(new Hit(minusX - 2, y, 9, OPTION_HEIGHT, () -> stepper.step().accept(-1),
                        () -> stepper.step().accept(-1)));
                hits.add(new Hit(plusX - 2, y, 9, OPTION_HEIGHT, () -> stepper.step().accept(1),
                        () -> stepper.step().accept(1)));
                if (hover) {
                    tooltip = stepper.help();
                }
            }
            case MenuOption.Button button -> {
                rect(g, x, y, w, OPTION_HEIGHT - 1, hover ? SURFACE_HIGH : 0xFF1C2123);
                outline(g, x, y, w, OPTION_HEIGHT - 1, hover ? ACCENT : OUTLINE);
                String label = fit(button.label(), w - 6);
                text(g, label, x + (w - font.width(label)) / 2, y + 2, TEXT);
                hits.add(new Hit(x, y, w, OPTION_HEIGHT, button.press(), null));
                if (hover) {
                    tooltip = button.help();
                }
            }
            case MenuOption.Section section -> {
                if (hover) {
                    rect(g, x, y, w, OPTION_HEIGHT, HOVER);
                }
                text(g, fit(section.label(), w - 12), x + 1, y + 2, TEXT);
                text(g, expanded.contains(section.id()) ? "-" : "+", x + w - 7, y + 2, TEXT_DIM);
                Runnable fold = () -> toggleExpanded(section.id());
                hits.add(new Hit(x, y, w, OPTION_HEIGHT, fold, fold));
                if (hover) {
                    tooltip = section.help();
                }
            }
            case MenuOption.Info info -> {
                text(g, fit(info.label(), w - 2), x + 1, y + 2, TEXT_DIM);
                if (hover) {
                    tooltip = info.help();
                }
            }
            case MenuOption.Choice choice -> {
                if (hover) {
                    rect(g, x, y, w, OPTION_HEIGHT, HOVER);
                }
                String label = choice.label() + ":";
                text(g, label, x + 1, y + 2, TEXT_DIM);
                String value = fit(AddonOptions.get(choice.key()), w - font.width(label) - 8);
                text(g, value, x + w - 2 - font.width(value), y + 2, TEXT);
                Runnable slide = () -> choiceLists.computeIfAbsent(choice.key(),
                        key -> new ChoiceList(choice.values().size() * OPTION_HEIGHT)).toggle();
                hits.add(new Hit(x, y, w, OPTION_HEIGHT, slide, slide));
                // An open list would be hidden behind the tooltip.
                if (hover && !choiceLists.containsKey(choice.key())) {
                    tooltip = choice.help();
                }
            }
            case MenuOption.ColorBox color -> {
                if (hover) {
                    rect(g, x, y, w, OPTION_HEIGHT, HOVER);
                }
                int swatchX = x + w - SWATCH - 2;
                text(g, fit(color.label(), swatchX - x - 8) + ":", x + 1, y + 2, TEXT_DIM);
                ColorPicker.swatch(g, swatchX, y + 2, SWATCH, AddonOptions.color(color.key(), 0xFFFFFFFF));
                hits.add(new Hit(x, y, w, OPTION_HEIGHT,
                        () -> pickers.computeIfAbsent(color.key(), ColorPicker::new).toggle(), null));
                // An open picker would be hidden behind the tooltip.
                if (hover && !pickers.containsKey(color.key())) {
                    tooltip = color.help();
                }
            }
        }
    }

    private void drawSearch(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = searchX();
        int y = searchY();
        rounded(g, x - 1, y - 1, SEARCH_WIDTH + 2, SEARCH_HEIGHT + 2, search.isFocused() ? ACCENT : OUTLINE, true, true);
        rounded(g, x, y, SEARCH_WIDTH, SEARCH_HEIGHT, SURFACE, true, true);
        search.extractWidgetRenderState(g, mouseX, mouseY, partialTick);
    }

    /** The button beside the search box that opens the editor for things drawn over the game. */
    private void drawEditButton(GuiGraphicsExtractor g) {
        int x = searchX() + SEARCH_WIDTH + PANEL_GAP;
        int y = searchY();
        int w = font.width(EDIT_GUI) + 12;
        boolean hover = hovered(x, y, w, SEARCH_HEIGHT);
        rounded(g, x - 1, y - 1, w + 2, SEARCH_HEIGHT + 2, hover ? ACCENT : OUTLINE, true, true);
        rounded(g, x, y, w, SEARCH_HEIGHT, hover ? SURFACE_HIGH : SURFACE, true, true);
        text(g, EDIT_GUI, x + 6, y + 4, TEXT);
        hits.add(new Hit(x, y, w, SEARCH_HEIGHT, () -> Minecraft.getInstance().gui.setScreen(new HudEditorScreen()), null));
        if (hover) {
            tooltip = "Move the things that Hael9 draws on your screen.";
        }
    }

    private void drawTooltip(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        if (tooltip == null || tooltip.isEmpty() || dragging >= 0 || draggedPicker != null) {
            return;
        }
        int maxWidth = Math.min(width - 12, Math.max(100, Math.min(220, font.width(tooltip) + 12)));
        List<String> lines = new ArrayList<>();
        String rest = tooltip;
        while (font.width(rest) > maxWidth - 10 && rest.contains(" ")) {
            int end = rest.length();
            while (end > 1 && font.width(rest.substring(0, end)) > maxWidth - 10) {
                end--;
            }
            int space = rest.lastIndexOf(' ', end);
            if (space <= 0) {
                space = end;
            }
            lines.add(rest.substring(0, space));
            rest = rest.substring(Math.min(rest.length(), space + 1));
        }
        lines.add(rest);
        int boxWidth = 10;
        for (String line : lines) {
            boxWidth = Math.max(boxWidth, font.width(line) + 10);
        }
        int boxHeight = lines.size() * 10 + 6;
        int x = mouseX + 10;
        if (x + boxWidth > width - 2) {
            x = mouseX - 10 - boxWidth;
        }
        x = clamp(x, 2, Math.max(2, width - boxWidth - 2));
        int y = clamp(mouseY + 4, 2, Math.max(2, height - boxHeight - 2));
        rounded(g, x - 1, y - 1, boxWidth + 2, boxHeight + 2, OUTLINE, true, true);
        rounded(g, x, y, boxWidth, boxHeight, 0xFA161B1D, true, true);
        for (int i = 0; i < lines.size(); i++) {
            text(g, lines.get(i), x + 5, y + 4 + i * 10, TEXT);
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    // ---- Colour pickers ------------------------------------------------------------------

    private void pressPicker(ColorPicker picker) {
        if (picker.press(clickX, clickY)) {
            draggedPicker = picker;
        } else if (picker.onField(clickX, clickY)) {
            typedPicker = picker;
            picker.beginTyping();
            search.setFocused(false);
            UiTextInput.focus(this, true);
        }
    }

    private void releasePicker() {
        if (draggedPicker != null) {
            draggedPicker.release();
            draggedPicker = null;
        }
    }

    /** Ends typing a hex code, keeping it when it is a valid colour. */
    private void finishTyping(boolean save) {
        if (typedPicker != null) {
            typedPicker.finishTyping(save);
            typedPicker = null;
            UiTextInput.focus(this, false);
        }
    }

    // ---- Input ---------------------------------------------------------------------------

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (SlotBinding.captureKey(event) || LeapMenu.captureKey(event)) {
            return true;
        }
        if (capturingPeek) {
            if (event.key() > 0) {
                Hael9Keys.bindKey(Hael9Keys.PEEK_CHAT, event.key());
                capturingPeek = false;
            }
            return true;
        }
        if (LbTickInput.isEditing()) {
            return LbTickInput.key(event.shortcutKey());
        }
        if (typedPicker != null) {
            int key = event.shortcutKey();
            if (event.isCopy()) {
                typedPicker.copy();
            } else if (event.isSelectAll()) {
                typedPicker.selectAll();
            } else if (event.isPaste()) {
                typedPicker.paste();
            } else if (UiTextInput.escape(key)) {
                finishTyping(false);
            } else if (UiTextInput.enter(key)) {
                finishTyping(true);
            } else if (UiTextInput.delete(key)) {
                typedPicker.clear();
            } else if (UiTextInput.backspace(key)) {
                typedPicker.backspace();
            }
            return true;
        }
        if (search.isFocused()) {
            if (UiTextInput.escape(event.shortcutKey()) || UiTextInput.enter(event.shortcutKey())) {
                search.setFocused(false);
                return true;
            }
            if (search.keyPressed(event)) {
                return true;
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (LbTickInput.isEditing()) {
            LbTickInput.character(event.codepoint());
            return true;
        }
        if (typedPicker != null) {
            typedPicker.type(event.codepoint());
            return true;
        }
        if (search.isFocused() && search.charTyped(event)) {
            return true;
        }
        return super.charTyped(event);
    }


    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (SlotBinding.captureMouse(event)) {
            return true;
        }
        LbTickInput.cancel();
        LeapMenu.cancelCapture();
        finishTyping(true);
        double x = event.x();
        double y = event.y();
        clickX = x;
        clickY = y;
        boolean onSearch = x >= searchX() && x < searchX() + SEARCH_WIDTH && y >= searchY() && y < searchY() + SEARCH_HEIGHT;
        search.setFocused(onSearch);
        if (onSearch) {
            search.onClick(event, doubleClick);
            return true;
        }
        int button = event.button();
        if (button == LEFT_BUTTON || button == RIGHT_BUTTON) {
            for (int i = hits.size() - 1; i >= 0; i--) {
                Hit hit = hits.get(i);
                if (!hit.inside(x, y)) {
                    continue;
                }
                Runnable action = button == LEFT_BUTTON ? hit.leftClick() : hit.rightClick();
                if (action != null) {
                    try {
                        action.run();
                    } catch (RuntimeException exception) {
                        System.err.println("[hael9] Menu action failed");
                        exception.printStackTrace();
                    }
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (draggedPicker != null) {
            draggedPicker.drag(event.x(), event.y());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggedPicker != null && event.button() == LEFT_BUTTON) {
            releasePicker();
            return true;
        }
        if (dragging >= 0) {
            dragging = -1;
            saveLayout();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        for (int i = order.size() - 1; i >= 0; i--) {
            Panel panel = panels[order.get(i)];
            if (mouseX >= panel.x && mouseX < panel.x + PANEL_WIDTH
                    && mouseY >= panel.y && mouseY < panel.y + panel.height) {
                panel.scroll = clamp(panel.scroll - (int) Math.signum(scrollY) * SCROLL_STEP, 0, panel.scrollMax);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void removed() {
        LbTickInput.cancel();
        SlotBinding.cancelCapture();
        LeapMenu.cancelCapture();
        finishTyping(false);
        releasePicker();
        if (dragging >= 0) {
            dragging = -1;
            saveLayout();
        }
        super.removed();
    }

    /** One category panel's position and state. */
    private static final class Panel {
        int x;
        int y;
        boolean open = true;
        /** Whether it has a position that the player saved or that was found for it. */
        boolean placed;
        int scroll;
        int scrollMax;
        int height;
    }

    private record Hit(int x, int y, int w, int h, Runnable leftClick, Runnable rightClick) {
        boolean inside(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }
}
