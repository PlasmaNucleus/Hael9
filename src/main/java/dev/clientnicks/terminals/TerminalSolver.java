package dev.clientnicks.terminals;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.VisualSettings;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.HashedStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

/**
 * Terminal Solver: shows a Floor 7 terminal as a small custom screen with only the slots to click,
 * in place of its chest. A terminal is recognised by the title of its window and solved from the
 * items in it. Clicking a slot clicks the same slot of the real chest, so the server sees a normal
 * terminal. Clicks on wrong slots are not sent.
 */
public final class TerminalSolver {
    public static final String FEATURE = "terminalSolver";
    private static final Pattern FORMATTING = Pattern.compile("§.");
    // Terminals ignore which button is used, except that a right click turns a Rubix pane back.
    private static final int RIGHT_BUTTON = 1;
    private static final int MIDDLE_BUTTON = 2;

    /** The container screen seen last, and the terminal in it, or null when it is another kind of window. */
    private static Object lastScreen;
    private static ChestTerminal lastTerminal;

    private TerminalSolver() {
    }

    /** A real terminal, kept up to date with its chest. */
    private static final class ChestTerminal extends TerminalView {
        private final AbstractContainerMenu menu;
        private final ItemStack[] stacks;
        private final TerminalItem[] items;
        private boolean finished;

        ChestTerminal(AbstractContainerMenu menu, Terminal terminal) {
            super(terminal);
            this.menu = menu;
            stacks = new ItemStack[Math.min(terminal.type.slots, menu.slots.size())];
            items = new TerminalItem[stacks.length];
            Arrays.fill(items, TerminalItem.EMPTY);
        }

        /** Reads one slot. Returns whether it holds something else than before. */
        private boolean read(int slot) {
            ItemStack stack = menu.slots.get(slot).getItem();
            if (stack == stacks[slot]) {
                return false;
            }
            stacks[slot] = stack;
            TerminalItem before = items[slot];
            items[slot] = TerminalItem.of(stack);
            return !items[slot].equals(before);
        }

        /** Takes in changes that did not come one slot at a time, and gives up on unanswered clicks. */
        void refresh() {
            int[] changed = new int[items.length];
            int count = 0;
            for (int slot = 0; slot < items.length; slot++) {
                if (read(slot)) {
                    changed[count++] = slot;
                }
            }
            if (count > 0) {
                terminal.update(items, Arrays.copyOf(changed, count));
            } else if (terminal.expire(now())) {
                terminal.update(items);
            }
        }

        /** Takes in a slot the server just sent. Even an unchanged slot is the answer to a click on it. */
        void slotSent(int slot) {
            if (slot >= 0 && slot < items.length) {
                read(slot);
                terminal.update(items, slot);
            }
        }

        @Override
        void send(Terminal.Click click) {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection == null) {
                return;
            }
            // Sent as is, because the usual way also applies the click here, and a right click would pick up the pane.
            connection.send(new ServerboundContainerClickPacket(menu.containerId, menu.getStateId(), (short) click.slot(),
                    (byte) (click.right() ? RIGHT_BUTTON : MIDDLE_BUTTON),
                    click.right() ? ContainerInput.PICKUP : ContainerInput.CLONE,
                    new Int2ObjectOpenHashMap<>(), HashedStack.EMPTY));
        }
    }

    // ---- Which screen is a terminal ------------------------------------------------------

    /** The terminal shown on a screen, or null when the screen is something else or the solver is off for it. */
    private static ChestTerminal terminal(Object screen) {
        if (screen != lastScreen && screen instanceof AbstractContainerScreen<?> container) {
            lastScreen = screen;
            lastTerminal = VisualSettings.get(FEATURE) ? find(container) : null;
        }
        return screen == lastScreen ? lastTerminal : null;
    }

    private static ChestTerminal find(AbstractContainerScreen<?> screen) {
        String title = plain(screen.getTitle());
        Terminal terminal = Terminal.open(title, TerminalView.rules(), TerminalView.now());
        if (terminal == null || !AddonOptions.yes(TerminalOptions.enabledKey(terminal.type))) {
            return null;
        }
        ServerClickSound.terminalOpened();
        return new ChestTerminal(screen.getMenu(), terminal);
    }

    static String plain(Component text) {
        return FORMATTING.matcher(text.getString()).replaceAll("").strip();
    }

    /** True when a screen is shown as a custom terminal. */
    public static boolean active(Object screen) {
        return terminal(screen) != null;
    }

    /** True while a terminal, real or simulated, is on the screen. */
    public static boolean showing() {
        Screen screen = Minecraft.getInstance().gui.screen();
        return screen instanceof TerminalSimScreen || active(screen);
    }

    /** Forgets the last terminal, when the player changes world. */
    public static void reset() {
        lastScreen = null;
        lastTerminal = null;
    }

    // ---- Drawing and input ---------------------------------------------------------------

    /** Draws the custom terminal in place of the chest. Returns false when the screen is not a terminal. */
    public static boolean render(Screen screen, GuiGraphicsExtractor g, int mouseX, int mouseY) {
        ChestTerminal shown = terminal(screen);
        if (shown == null) {
            return false;
        }
        try {
            ServerClickSound.terminalShown();
            shown.refresh();
            shown.draw(screen, g, mouseX, mouseY);
            return true;
        } catch (RuntimeException exception) {
            System.err.println("[hael9] Terminal render failed, showing the chest instead");
            exception.printStackTrace();
            lastTerminal = null;
            return false;
        }
    }

    public static boolean mouse(Object screen, MouseButtonEvent event) {
        ChestTerminal shown = terminal(screen);
        if (shown == null) {
            return false;
        }
        shown.mouse((Screen) screen, event);
        return true;
    }

    public static boolean key(Object screen, KeyEvent event) {
        ChestTerminal shown = terminal(screen);
        return shown != null ? shown.key((Screen) screen, event) : MelodyKeys.key(screen, event);
    }

    // ---- What the server sends -----------------------------------------------------------

    /** Called after the server has changed one slot of a window. */
    public static void slotSet(AbstractContainerMenu menu, int slot) {
        ChestTerminal last = lastTerminal;
        if (last != null && last.menu == menu) {
            last.slotSent(slot);
        }
    }

    /**
     * Called for every sound the server sends, possibly on the network thread. Returns true for a
     * terminal click that should stay silent because the chosen click sound takes its place.
     */
    public static boolean replacesSound(ClientboundSoundPacket packet) {
        if (!ServerClickSound.expected() || !TerminalSound.CLICK.on() || !ServerClickSound.matches(packet)) {
            return false;
        }
        Minecraft.getInstance().execute(() -> {
            if (lastTerminal != null) {
                lastTerminal.confirmed();
            }
        });
        return true;
    }

    /** Called on the client thread for every packet, before other mods can change or hide a line in chat. */
    public static void onPacket(Packet<?> raw) {
        if (raw instanceof ClientboundSystemChatPacket packet && !packet.overlay() && VisualSettings.get(FEATURE)) {
            onChat(plain(packet.content()));
        }
    }

    private static void onChat(String line) {
        if (line.equals("The gate has been destroyed!") || line.equals("The Core entrance is opening!")) {
            // These come with the same sound as a click, which is silenced while a terminal is open.
            if (ServerClickSound.expected() && TerminalSound.CLICK.on()) {
                ServerClickSound.playPling();
            }
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        ChestTerminal last = lastTerminal;
        if (last == null || last.finished || player == null
                || !line.startsWith(player.getGameProfile().name() + " activated a terminal!")) {
            return;
        }
        last.finished = true;
        TerminalSound.FINISH.play();
        TerminalTimes.finished(last.terminal.type, TerminalView.now() - last.terminal.openedAt, false);
    }
}
