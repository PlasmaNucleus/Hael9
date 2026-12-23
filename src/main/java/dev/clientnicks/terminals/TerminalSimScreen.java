package dev.clientnicks.terminals;

import dev.clientnicks.MenuCard;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** A simulated terminal. It is drawn, clicked and solved by the same code as a real one. */
final class TerminalSimScreen extends Screen {
    private static final int STATUS_GAP = 14;

    private final TerminalSimMenu menu;
    /** The terminal to practise, or null for a random one each time. */
    private final TerminalType chosen;
    private final Random random = new Random();
    private SimulatedTerminal current;
    private String status = "";

    /** Stands in for the server: clicks take effect after the chosen ping. */
    private static final class SimulatedTerminal extends TerminalView {
        private record Sent(Terminal.Click click, long arrives) {
        }

        private final SimTerminal server;
        private final int ping = TerminalSimMenu.ping();
        private final Deque<Sent> sent = new ArrayDeque<>();
        private boolean solved;
        /** How long it took, once solved. */
        private long millis;

        SimulatedTerminal(SimTerminal server) {
            super(Terminal.open(server.title, rules(), now()));
            this.server = server;
            terminal.update(server.items);
        }

        @Override
        void send(Terminal.Click click) {
            sent.add(new Sent(click, now() + ping));
        }

        /** Handles the clicks that have arrived by now. */
        void run() {
            long now = now();
            while (!solved && !sent.isEmpty() && sent.peek().arrives() <= now) {
                Terminal.Click click = sent.remove().click();
                int[] changed = server.click(click);
                if (changed.length == 0) {
                    // Like a real server, answer a wrong click by sending the slot again.
                    terminal.update(server.items, click.slot());
                    continue;
                }
                confirmed();
                terminal.update(server.items, changed);
                if (server.solved()) {
                    solved = true;
                    millis = now - terminal.openedAt;
                }
            }
            if (terminal.expire(now)) {
                terminal.update(server.items);
            }
        }

        /** Moves Melody along. Call every game tick. */
        void tick() {
            int[] changed = server.tick();
            if (changed.length > 0) {
                terminal.update(server.items, changed);
            }
        }
    }

    TerminalSimScreen(TerminalSimMenu menu, TerminalType chosen) {
        super(Component.literal("Terminal Simulator"));
        this.menu = menu;
        this.chosen = chosen;
        next();
    }

    private void next() {
        TerminalType[] types = TerminalType.values();
        TerminalType type = chosen != null ? chosen : types[random.nextInt(types.length)];
        current = new SimulatedTerminal(new SimTerminal(type, random));
    }

    @Override
    public void tick() {
        current.run();
        current.tick();
        if (!current.solved) {
            return;
        }
        TerminalSound.FINISH.play();
        status = TerminalTimes.finished(current.terminal.type, current.millis, true);
        menu.setStatus(status);
        if (TerminalSimMenu.autoNext()) {
            next();
        } else {
            onClose();
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        // Real terminals have no blurred background either.
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        current.run();
        current.draw(this, g, mouseX, mouseY);
        g.text(font, status, (width - font.width(status)) / 2, height - STATUS_GAP, MenuCard.TEXT, true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        current.click(this, event.x(), event.y());
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!current.key(this, event)) {
            onClose();
        }
        return true;
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(menu);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
