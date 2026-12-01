package dev.clientnicks;

import dev.clientnicks.menu.FeatureRegistry;
import dev.clientnicks.menu.MenuFeature;
import dev.clientnicks.menu.MenuOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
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
 * The /hael9 menu: four scrollable columns of features from {@link FeatureRegistry}. Left-click
 * toggles a feature, right-click expands its options, and the box at the bottom filters by name.
 *
 * <p>Everything is drawn by hand each frame. While drawing, every clickable area is recorded as a
 * {@link Hit}, and clicks are matched against that list.
 */
public final class VisualsScreen extends Screen implements FeatureRegistry.ScreenActions {
    // Minecraft 26.3 reports mouse buttons as SDL numbers.
    private static final int LEFT_BUTTON = 1;
    private static final int RIGHT_BUTTON = 3;

    private static final int COLUMNS = 4;
    private static final int SIDE_MARGIN = 8;
    private static final int COLUMN_GAP = 7;
    private static final int HEADER_Y = 38;
    private static final int LIST_TOP = 66;
    private static final int ROW_HEIGHT = 17;
    private static final int ROW_STEP = 18;
    private static final int STEPPER_HEIGHT = 18;
    private static final int SEARCH_MAX_WIDTH = 235;

    private static final int TEXT = 0xFFF0F5F8;
    private static final int ROW_OFF = 0xE9131C24;
    private static final int ROW_OFF_SUB = 0xED22313B;
    private static final int ROW_HOVER = 0xE9314958;
    private static final int ACTION = 0xE72B3D49;
    private static final int STEPPER = 0xE7273841;
    private static final int ENABLED_STATIC = 0xB01C3744;
    private static final int ENABLED_HOVER_TINT = 0x5562B8DE;
    private static final int ENABLED_EDGE = 0xFFF5FFFF;
    private static final int HEADER_FILL = 0xF00C1118;
    private static final int HEADER_ACCENT = 0xFF62B8DE;
    private static final int SCROLLBAR = 0xFF6DC7E8;
    private static final int TOOLTIP_FILL = 0xFC0A1119;
    private static final int TOOLTIP_EDGE = 0xFF5AB7D8;
    private static final int HEX_VALID = 0xFF99FFED;
    private static final int HEX_INVALID = 0xFFFFBB99;

    private final List<FeatureRegistry.Column> columns = FeatureRegistry.columns(this);
    private final Set<String> expanded = new HashSet<>();
    private final List<Hit> hits = new ArrayList<>();
    private final int[] scroll = new int[COLUMNS];
    private final int[] scrollMax = new int[COLUMNS];
    private EditBox search;
    private String tooltip;
    private int hoverX;
    private int hoverY;
    private boolean capturingPeek;
    /** The extended-option key of the hex colour being typed, or null. */
    private String colorKey;
    private String colorDraft = "";
    private boolean loggedRenderError;

    public VisualsScreen() {
        super(Component.literal("hael9"));
    }

    @Override
    protected void init() {
        String query = search == null ? "" : search.getValue();
        super.init();
        int boxWidth = searchWidth();
        search = new EditBox(font, (width - boxWidth) / 2, searchY(), boxWidth, 18, Component.literal("Search Features"));
        search.setMaxLength(60);
        search.setHint(Component.literal("Search Features"));
        search.setValue(query);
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
    public void capturePeekKey() {
        capturingPeek = true;
    }

    @Override
    public boolean capturingPeekKey() {
        return capturingPeek;
    }

    // ---- Layout --------------------------------------------------------------------------

    private int columnWidth() {
        return (width - SIDE_MARGIN * 2 - COLUMN_GAP * (COLUMNS - 1)) / COLUMNS;
    }

    private int columnX(int column) {
        return SIDE_MARGIN + column * (columnWidth() + COLUMN_GAP);
    }

    private int listBottom() {
        return height - 8;
    }

    private int searchWidth() {
        return Math.min(SEARCH_MAX_WIDTH, Math.max(110, width - 28));
    }

    private int searchY() {
        return Math.max(30, height - 32);
    }

    private boolean visible(int y, int rowHeight) {
        return y + rowHeight >= LIST_TOP && y <= listBottom();
    }

    private boolean hovered(int x, int y, int w, int h) {
        return hoverX >= x && hoverX < x + w && hoverY >= y && hoverY < y + h;
    }

    private boolean matchesSearch(MenuFeature feature) {
        String query = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        return query.isEmpty() || feature.id().toLowerCase(Locale.ROOT).contains(query)
                || feature.label().toLowerCase(Locale.ROOT).contains(query);
    }

    // ---- Drawing -------------------------------------------------------------------------

    private void rect(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        if (w > 0 && h > 0) {
            g.fill(x, y, x + w, y + h, color);
        }
    }

    private void text(GuiGraphicsExtractor g, String text, int x, int y, int color) {
        g.text(font, text, x, y, color, true);
    }

    private void rainbow(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean hover) {
        long now = System.currentTimeMillis();
        for (int i = 0; i < w; i += 4) {
            int rgb = Rainbow.color(now, NickManager.speed, NickManager.saturation, i * 0.85f + x * 0.15f, 0);
            rect(g, x + i, y, Math.min(4, w - i), h, 0xEE000000 | rgb);
        }
        if (hover) {
            rect(g, x, y, w, h, 0x26000000);
        }
    }

    private void enabledFill(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean hover) {
        if (VisualSettings.get("staticEnabledColor")) {
            rect(g, x, y, w, h, ENABLED_STATIC);
            if (hover) {
                rect(g, x, y, w, h, ENABLED_HOVER_TINT);
            }
        } else {
            rainbow(g, x, y, w, h, hover);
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
        rect(g, 0, 0, width, height, 0x65000000);
        drawTitle(g);
        int columnWidth = columnWidth();
        for (int c = 0; c < COLUMNS; c++) {
            FeatureRegistry.Column column = columns.get(c);
            int x = columnX(c);
            drawHeader(g, column.title(), x, columnWidth);
            int y = LIST_TOP - scroll[c];
            for (MenuFeature feature : column.features()) {
                if (matchesSearch(feature)) {
                    y = drawFeature(g, feature, x, y, columnWidth);
                }
            }
            scrollMax[c] = Math.max(0, y + scroll[c] - listBottom() + 4);
            scroll[c] = Math.min(scroll[c], scrollMax[c]);
            drawScrollbar(g, c, x + columnWidth - 3);
        }
        search.extractWidgetRenderState(g, mouseX, mouseY, partialTick);
        drawTooltip(g, mouseX, mouseY);
    }

    private void drawTitle(GuiGraphicsExtractor g) {
        String title = "hael9";
        int x = (width - font.width(title)) / 2;
        long now = System.currentTimeMillis();
        for (int i = 0; i < title.length(); i++) {
            String letter = title.substring(i, i + 1);
            text(g, letter, x, 12, 0xFF000000 | Rainbow.color(now, NickManager.speed, NickManager.saturation, i * 7, 0));
            x += font.width(letter);
        }
    }

    private void drawHeader(GuiGraphicsExtractor g, String title, int x, int w) {
        rect(g, x, HEADER_Y, w, 24, HEADER_FILL);
        rect(g, x, HEADER_Y, w, 2, HEADER_ACCENT);
        text(g, title, x + (w - font.width(title)) / 2, HEADER_Y + 8, TEXT);
    }

    private void drawScrollbar(GuiGraphicsExtractor g, int column, int x) {
        if (scrollMax[column] <= 0) {
            return;
        }
        int track = height - LIST_TOP - 8;
        int thumb = Math.max(12, track * track / (track + scrollMax[column]));
        int y = LIST_TOP + (track - thumb) * scroll[column] / scrollMax[column];
        rect(g, x, y, 2, thumb, SCROLLBAR);
    }

    private int drawFeature(GuiGraphicsExtractor g, MenuFeature feature, int x, int y, int w) {
        boolean open = expanded.contains(feature.id());
        String marker = feature.expandable() ? (open ? "v" : "+") : "";
        drawSwitch(g, x, y, w, 0, feature.label(), feature.help(), feature.enabled().getAsBoolean(), marker,
                feature.toggle(), feature.expandable() ? () -> toggleExpanded(feature.id()) : null);
        y += ROW_STEP;
        if (!open) {
            return y;
        }
        for (MenuOption option : feature.options()) {
            y = drawOption(g, option, x, y, w);
        }
        return y;
    }

    private void toggleExpanded(String id) {
        if (!expanded.add(id)) {
            expanded.remove(id);
        }
    }

    /** Draws a feature row (indent 0) or a sub-switch (indent 1). */
    private void drawSwitch(GuiGraphicsExtractor g, int x, int y, int w, int indent, String label, String help,
                            boolean on, String marker, Runnable leftClick, Runnable rightClick) {
        if (!visible(y, ROW_HEIGHT)) {
            return;
        }
        boolean hover = hovered(x, y, w, ROW_HEIGHT);
        if (on) {
            enabledFill(g, x, y, w, ROW_HEIGHT, hover);
            rect(g, x, y, 2, ROW_HEIGHT, ENABLED_EDGE);
        } else {
            rect(g, x, y, w, ROW_HEIGHT, hover ? ROW_HOVER : (indent == 0 ? ROW_OFF : ROW_OFF_SUB));
        }
        if (marker.isEmpty() && on) {
            marker = "-";
        }
        int textColor = EnabledFeatureColors.textColor(on);
        int labelWidth = w - 17 - indent * 5 - (marker.isEmpty() ? 0 : 10);
        text(g, fit(label, labelWidth), x + 6 + indent * 5, y + 4, textColor);
        if (!marker.isEmpty()) {
            text(g, marker, x + w - 11, y + 4, textColor);
        }
        hits.add(new Hit(x, y, w, ROW_HEIGHT, leftClick, rightClick));
        if (hover) {
            tooltip = help != null ? help : label;
        }
    }

    private int drawOption(GuiGraphicsExtractor g, MenuOption option, int x, int y, int w) {
        int subX = x + 6;
        int subW = w - 6;
        switch (option) {
            case MenuOption.Toggle toggle -> {
                drawSwitch(g, subX, y, subW, 1, toggle.label(), toggle.help(), toggle.enabled().getAsBoolean(), "",
                        toggle.flip(), null);
                return y + ROW_STEP;
            }
            case MenuOption.Stepper stepper -> {
                if (visible(y, STEPPER_HEIGHT)) {
                    rect(g, subX, y, subW, STEPPER_HEIGHT, STEPPER);
                    text(g, fit(stepper.label() + ": " + stepper.value().get(), subW - 46), x + 10, y + 5, TEXT);
                    text(g, "-", x + w - 34, y + 5, TEXT);
                    text(g, "+", x + w - 15, y + 5, TEXT);
                    hits.add(new Hit(x + w - 41, y, 20, STEPPER_HEIGHT, () -> stepper.step().accept(-1), null));
                    hits.add(new Hit(x + w - 21, y, 20, STEPPER_HEIGHT, () -> stepper.step().accept(1), null));
                    if (hovered(subX, y, subW, STEPPER_HEIGHT)) {
                        tooltip = stepper.help();
                    }
                }
                return y + STEPPER_HEIGHT + 1;
            }
            case MenuOption.Button button -> {
                drawAction(g, subX, y, subW, button.label(), button.help(), TEXT, button.press());
                return y + ROW_STEP;
            }
            case MenuOption.Info info -> {
                drawAction(g, subX, y, subW, info.label(), info.help(), TEXT, null);
                return y + ROW_STEP;
            }
            case MenuOption.HexColor color -> {
                boolean editing = color.key().equals(colorKey);
                String value = editing ? colorDraft + "_" : AddonOptions.get(color.key());
                int textColor = editing ? (AddonOptions.valid(color.key(), colorDraft) ? HEX_VALID : HEX_INVALID) : TEXT;
                drawAction(g, subX, y, subW, color.label() + ": " + value, color.help(), textColor,
                        () -> beginColorEdit(color.key()));
                return y + ROW_STEP;
            }
        }
    }

    private void drawAction(GuiGraphicsExtractor g, int x, int y, int w, String label, String help, int textColor,
                            Runnable press) {
        if (!visible(y, ROW_HEIGHT)) {
            return;
        }
        boolean hover = hovered(x, y, w, ROW_HEIGHT);
        rect(g, x, y, w, ROW_HEIGHT, hover && press != null ? ROW_HOVER : ACTION);
        text(g, fit(label, w - 12), x + 6, y + 4, textColor);
        if (press != null) {
            hits.add(new Hit(x, y, w, ROW_HEIGHT, press, null));
        }
        if (hover) {
            tooltip = help;
        }
    }

    private void drawTooltip(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        if (tooltip == null || tooltip.isEmpty()) {
            return;
        }
        int maxWidth = Math.min(width - 12, Math.max(120, Math.min(340, font.width(tooltip) + 14)));
        List<String> lines = new ArrayList<>();
        String rest = tooltip;
        while (font.width(rest) > maxWidth - 13 && rest.contains(" ")) {
            int end = rest.length();
            while (end > 1 && font.width(rest.substring(0, end)) > maxWidth - 13) {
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
        int boxWidth = 12;
        for (String line : lines) {
            boxWidth = Math.max(boxWidth, font.width(line) + 12);
        }
        int boxHeight = lines.size() * 12 + 8;
        int x = clamp(mouseX + 12, 2, Math.max(2, width - boxWidth - 2));
        int y = clamp(mouseY + 10, 2, Math.max(2, height - boxHeight - 2));
        rect(g, x, y, boxWidth, boxHeight, TOOLTIP_FILL);
        rect(g, x, y, boxWidth, 1, TOOLTIP_EDGE);
        for (int i = 0; i < lines.size(); i++) {
            text(g, lines.get(i), x + 6, y + 4 + i * 12, TEXT);
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    // ---- Typed values --------------------------------------------------------------------

    private void beginColorEdit(String key) {
        colorKey = key;
        colorDraft = "";
        search.setFocused(false);
        UiTextInput.focus(this, true);
    }

    /** Ends hex typing, saving the draft when it is a valid colour. */
    private void finishColorEdit(boolean save) {
        if (colorKey == null) {
            return;
        }
        if (save && AddonOptions.valid(colorKey, colorDraft)) {
            AddonOptions.set(colorKey, colorDraft);
        }
        colorKey = null;
        colorDraft = "";
        UiTextInput.focus(this, false);
    }

    private void typeColor(int codepoint) {
        if (codepoint == '#') {
            colorDraft = "#";
        } else if (Character.digit(codepoint, 16) >= 0) {
            if (colorDraft.isEmpty()) {
                colorDraft = "#";
            }
            if (colorDraft.length() < 7) {
                colorDraft += Character.toString(Character.toUpperCase(codepoint));
            }
        }
    }

    // ---- Input ---------------------------------------------------------------------------

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (SlotBinding.captureKey(event)) {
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
        if (colorKey != null) {
            int key = event.shortcutKey();
            if (event.isPaste()) {
                String digits = HexPaste.read();
                if (digits != null) {
                    colorDraft = "#" + digits;
                }
            } else if (UiTextInput.escape(key)) {
                finishColorEdit(false);
            } else if (UiTextInput.enter(key)) {
                finishColorEdit(true);
            } else if (UiTextInput.delete(key)) {
                colorDraft = "";
            } else if (UiTextInput.backspace(key) && !colorDraft.isEmpty()) {
                colorDraft = colorDraft.substring(0, colorDraft.length() - 1);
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
        if (colorKey != null) {
            typeColor(event.codepoint());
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
        finishColorEdit(true);
        double x = event.x();
        double y = event.y();
        boolean onSearch = x >= search.getX() && x < search.getX() + search.getWidth()
                && y >= search.getY() && y < search.getY() + search.getHeight();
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
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int columnWidth = columnWidth();
        for (int c = 0; c < COLUMNS; c++) {
            int x = columnX(c);
            if (mouseX >= x && mouseX < x + columnWidth) {
                scroll[c] = clamp(scroll[c] - (int) Math.signum(scrollY) * 25, 0, scrollMax[c]);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void removed() {
        LbTickInput.cancel();
        SlotBinding.cancelCapture();
        finishColorEdit(false);
        super.removed();
    }

    private record Hit(int x, int y, int w, int h, Runnable leftClick, Runnable rightClick) {
        boolean inside(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }
}
