package dev.clientnicks.terminals;

import dev.clientnicks.CardScreen;
import dev.clientnicks.MenuCard;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;

/** A list of every Minecraft sound to choose from. Clicking one plays it and saves the choice. */
public final class SoundPickerScreen extends CardScreen {
    private static final int WIDTH = 260;
    private static final int ROW = 13;
    private static final int ROWS = 12;
    private static final int SEARCH = 16;
    private static final int GAP = 5;
    private static final int BUTTON = 16;
    private static final int LIST_TOP = MenuCard.PADDING + SEARCH + GAP;
    private static final int HEIGHT = LIST_TOP + ROWS * ROW + GAP + BUTTON + 2;
    private static final int ROWS_PER_SCROLL = 3;
    private static final String HINT = "Search sounds...";
    private static final int HINT_COLOR = 0xFF707879;

    private record Sound(String id, String name) {
    }

    private final TerminalSound target;
    private final List<Sound> all = new ArrayList<>();
    /** The sounds that match the search, in the same order. */
    private List<Sound> shown = all;
    private EditBox search;
    private int scroll;

    public SoundPickerScreen(Screen parent, TerminalSound target) {
        super(parent, target.label, WIDTH, HEIGHT);
        this.target = target;
        for (SoundEvent event : BuiltInRegistries.SOUND_EVENT) {
            String id = event.location().toString();
            all.add(new Sound(id, TerminalSound.name(id)));
        }
        // Note block sounds suit clicks best, so they come first.
        all.sort(Comparator.comparing((Sound sound) -> !sound.name().startsWith("NOTE_BLOCK_")).thenComparing(Sound::name));
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).id().equals(target.chosen())) {
                scrollTo(i - ROWS / 2);
            }
        }
    }

    @Override
    protected void init() {
        String query = search == null ? "" : search.getValue();
        super.init();
        search = new EditBox(font, left() + MenuCard.PADDING + 5, top() + MenuCard.PADDING + 4,
                WIDTH - 2 * MenuCard.PADDING - 10, 9, Component.literal(HINT));
        search.setBordered(false);
        search.setMaxLength(60);
        search.setValue(query);
        search.setFocused(true);
    }

    private void scrollTo(int row) {
        scroll = Math.max(0, Math.min(row, shown.size() - ROWS));
    }

    /** Shows only the sounds whose name or id contains the typed text. Spaces match underscores. */
    private void filter() {
        String query = search.getValue().strip().toLowerCase(Locale.ROOT);
        String words = query.replace(' ', '_');
        shown = all.stream().filter(sound -> sound.id().contains(query)
                || sound.name().toLowerCase(Locale.ROOT).contains(words)).toList();
        scrollTo(0);
    }

    @Override
    protected void content() {
        int x = left() + MenuCard.PADDING;
        int w = WIDTH - 2 * MenuCard.PADDING;
        box(x, top() + MenuCard.PADDING, w, SEARCH, 3, 0xFF2A2F31);
        if (search.getValue().isEmpty()) {
            // The search box always has the focus, and then it does not show a hint of its own.
            label(HINT, search.getX(), search.getY(), HINT_COLOR);
        }
        int y = top() + LIST_TOP;
        for (int i = scroll; i < Math.min(shown.size(), scroll + ROWS); i++) {
            Sound sound = shown.get(i);
            boolean chosen = sound.id().equals(target.chosen());
            if (chosen) {
                box(x, y, w - 5, ROW, 3, 0xE6004F52);
            } else if (hovered(x, y, w - 5, ROW)) {
                box(x, y, w - 5, ROW, 3, MenuCard.HOVER);
            }
            label(fit(sound.name(), w - 14), x + 5, y + 3, chosen ? MenuCard.TEXT : MenuCard.TEXT_DIM);
            clickable(x, y, w - 5, ROW, () -> choose(sound));
            y += ROW;
        }
        if (shown.isEmpty()) {
            centered("No sound found", x, top() + LIST_TOP + 2 * ROW, w, MenuCard.TEXT_DIM);
        }
        if (shown.size() > ROWS) {
            int track = ROWS * ROW;
            int thumb = Math.max(8, track * ROWS / shown.size());
            box(x + w - 2, top() + LIST_TOP + (track - thumb) * scroll / (shown.size() - ROWS), 2, thumb, 1, MenuCard.ACCENT);
        }
        int buttonY = top() + LIST_TOP + ROWS * ROW + GAP;
        button(x, buttonY, (w - GAP) / 2, BUTTON, "Play Again", false, () -> target.play(target.chosen()));
        button(x + (w + GAP) / 2, buttonY, (w - GAP) / 2, BUTTON, "Done", false, this::onClose);
    }

    private void choose(Sound sound) {
        target.choose(sound.id());
        target.play(sound.id());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        search.extractWidgetRenderState(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        boolean onSearch = event.x() >= left() + MenuCard.PADDING && event.x() < left() + WIDTH - MenuCard.PADDING
                && event.y() >= top() + MenuCard.PADDING && event.y() < top() + MenuCard.PADDING + SEARCH;
        if (onSearch) {
            search.setFocused(true);
            search.onClick(event, doubleClick);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scrollTo(scroll - (int) Math.signum(scrollY) * ROWS_PER_SCROLL);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (search.keyPressed(event)) {
            filter();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (search.charTyped(event)) {
            filter();
            return true;
        }
        return super.charTyped(event);
    }
}
