package dev.clientnicks.terminals;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.CardScreen;
import dev.clientnicks.MenuCard;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** The terminal simulator's menu: pick a terminal to practice, away from any dungeon. */
public final class TerminalSimMenu extends CardScreen {
    private static final int WIDTH = 260;
    private static final int GAP = 4;
    private static final int BIG = 28;
    private static final int SMALL = 18;
    private static final int COLUMNS = 2;
    private static final int TERMINAL_ROWS = 3;
    private static final int HEIGHT = 2 * MenuCard.PADDING + TERMINAL_ROWS * (BIG + GAP) + 2 * (SMALL + GAP) + 8;
    private static final int PING_STEP = 25;
    private static final int MAX_PING = 500;

    private final Map<TerminalType, String> best = new EnumMap<>(TerminalType.class);
    /** What happened in the terminal just played, or how to use the menu. */
    private String status = "Pick a terminal to practice";

    public TerminalSimMenu(Screen parent) {
        super(parent, "Terminal Simulator", WIDTH, HEIGHT);
    }

    /** A simulated terminal that goes back to the menu when it is done. Null picks a random one each time. */
    public static Screen play(TerminalType type) {
        return new TerminalSimScreen(new TerminalSimMenu(null), type);
    }

    void setStatus(String status) {
        this.status = status;
    }

    static int ping() {
        return AddonOptions.num(TerminalOptions.SIM_PING, 0, 0, MAX_PING);
    }

    static boolean autoNext() {
        return AddonOptions.yes(TerminalOptions.SIM_AUTO_NEXT);
    }

    @Override
    protected void init() {
        super.init();
        for (TerminalType type : TerminalType.values()) {
            long millis = TerminalTimes.best(type, true);
            best.put(type, millis == 0 ? "No time yet" : "Best " + TerminalTimes.seconds(millis));
        }
    }

    /** The card looks the way the player has set terminals to look. */
    @Override
    protected MenuCard.Look look() {
        return MenuCard.look(AddonOptions.yes(TerminalOptions.CHROMA_EDGE), 0xFF000000 | AddonOptions.color(TerminalOptions.EDGE, MenuCard.OUTLINE));
    }

    private void open(TerminalType type) {
        Minecraft.getInstance().gui.setScreen(new TerminalSimScreen(this, type));
    }

    private void changePing(int direction) {
        int ping = Math.max(0, Math.min(MAX_PING, ping() + direction * PING_STEP));
        AddonOptions.set(TerminalOptions.SIM_PING, Integer.toString(ping));
    }

    @Override
    protected void content() {
        int x = left() + MenuCard.PADDING;
        int y = top() + MenuCard.PADDING;
        int full = WIDTH - 2 * MenuCard.PADDING;
        int w = (full - GAP) / COLUMNS;
        TerminalType[] types = TerminalType.values();
        for (int i = 0; i < types.length; i++) {
            TerminalType type = types[i];
            int bx = x + i % COLUMNS * (w + GAP);
            int by = y + i / COLUMNS * (BIG + GAP);
            button(bx, by, w, BIG, false, () -> open(type));
            centered(type.label, bx, by + 5, w, MenuCard.TEXT);
            centered(best.get(type), bx, by + 16, w, MenuCard.TEXT_DIM);
        }
        y += TERMINAL_ROWS * (BIG + GAP);
        button(x, y, full, SMALL, "Random Terminal", false, () -> open(null));
        y += SMALL + GAP;
        button(x, y, w, SMALL, "Auto Next: " + (autoNext() ? "On" : "Off"), autoNext(),
                () -> AddonOptions.set(TerminalOptions.SIM_AUTO_NEXT, Boolean.toString(!autoNext())));
        int px = x + w + GAP;
        button(px, y, SMALL, SMALL, "-", false, () -> changePing(-1));
        centered("Ping: " + ping() + "ms", px + SMALL, y + (SMALL - 8) / 2, w - 2 * SMALL, MenuCard.TEXT);
        button(px + w - SMALL, y, SMALL, SMALL, "+", false, () -> changePing(1));
        y += SMALL + GAP;
        centered(fit(status, full), x, y + 1, full, MenuCard.TEXT_DIM);
    }
}
