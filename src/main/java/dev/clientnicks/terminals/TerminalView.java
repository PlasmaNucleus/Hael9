package dev.clientnicks.terminals;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.UiTextInput;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

/** A terminal on the screen: draws it, and turns clicks and keys into clicks on its slots. */
abstract class TerminalView {
    final Terminal terminal;
    private final TerminalStyle style = new TerminalStyle();
    private int mouseX;
    private int mouseY;
    private long lastKeyClick;
    /** Set after a Melody press that looked mistimed. If it counts after all, its sound is played late. */
    private boolean soundWaiting;

    TerminalView(Terminal terminal) {
        this.terminal = terminal;
    }

    /** Milliseconds on a clock that never jumps. */
    static long now() {
        return System.nanoTime() / 1_000_000;
    }

    /** The clicking rules from the options. */
    static Terminal.Rules rules() {
        return new Terminal.Rules(
                AddonOptions.yes(TerminalOptions.PREDICTION),
                AddonOptions.yes(TerminalOptions.RUBIX_LEFT_ONLY),
                AddonOptions.num(TerminalOptions.FIRST_CLICK_DELAY, 350, 0, 600),
                AddonOptions.num(TerminalOptions.LAST_CLICK_DELAY, 350, 0, 600),
                AddonOptions.num(TerminalOptions.RESYNC_DELAY, 600, 300, 1200));
    }

    /** Passes a click on to the terminal. */
    abstract void send(Terminal.Click click);

    final void draw(Screen screen, GuiGraphicsExtractor g, int mouseX, int mouseY) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        TerminalGui.draw(g, Minecraft.getInstance().font, terminal, style, screen.width, screen.height, mouseX, mouseY);
    }

    /** Clicks whatever is under a point. Any mouse button works, and a click on a wrong slot does nothing. */
    final boolean click(Screen screen, double x, double y) {
        int slot = TerminalGui.slotAt(Minecraft.getInstance().font, terminal, style, screen.width, screen.height, x, y);
        boolean right = terminal.surelyRight(slot);
        Terminal.Click click = terminal.click(slot, now());
        if (click == null) {
            return false;
        }
        soundWaiting = !right;
        if (right) {
            TerminalSound.CLICK.play();
        }
        send(click);
        return true;
    }

    /** Called when the server lets the player know that a click was right. */
    final void confirmed() {
        if (soundWaiting) {
            soundWaiting = false;
            TerminalSound.CLICK.play();
        }
    }

    /**
     * The drop and hotbar keys click the slot under the mouse, also while held down. Returns false
     * for the keys that close the screen. Every other key does nothing.
     */
    final boolean key(Screen screen, KeyEvent event) {
        Options options = Minecraft.getInstance().options;
        if (UiTextInput.escape(event.shortcutKey()) || options.keyInventory.matches(event)) {
            return false;
        }
        boolean clicks = options.keyDrop.matches(event)
                || Arrays.stream(options.keyHotbarSlots).anyMatch(slot -> slot.matches(event));
        long now = now();
        if (clicks && now - lastKeyClick >= 1000 / AddonOptions.num(TerminalOptions.KEY_CPS, 15, 1, 20)
                && click(screen, mouseX, mouseY)) {
            lastKeyClick = now;
        }
        return true;
    }
}
