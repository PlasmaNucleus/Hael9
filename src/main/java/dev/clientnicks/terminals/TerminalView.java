package dev.clientnicks.terminals;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.UiTextInput;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

/** A terminal on the screen: draws it, and turns clicks and keys into clicks on its slots. */
abstract class TerminalView {
    private static final int RIGHT_BUTTON = 3;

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
                AddonOptions.yes(TerminalOptions.RUBIX_ANY_BUTTON),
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

    final void mouse(Screen screen, MouseButtonEvent event) {
        click(screen, event.x(), event.y(), event.button() == RIGHT_BUTTON);
    }

    /** Clicks whatever is under a point. A click on a wrong slot, or with the wrong button, does nothing. */
    private boolean click(Screen screen, double x, double y, boolean rightButton) {
        return click(TerminalGui.slotAt(Minecraft.getInstance().font, terminal, style, screen.width, screen.height, x, y), rightButton);
    }

    private boolean click(int slot, boolean rightButton) {
        boolean correct = terminal.surelyRight(slot);
        Terminal.Click click = terminal.click(slot, rightButton, now());
        if (click == null) {
            return false;
        }
        soundWaiting = !correct;
        if (correct) {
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
     * The drop and hotbar keys left click the slot under the mouse, or right click it with Ctrl, also
     * while held down. With Melody Keys, 1 to 3 click Melody's buttons instead, wherever the mouse is.
     * Returns false for the keys that close the screen. Every other key does nothing.
     */
    final boolean key(Screen screen, KeyEvent event) {
        int melodyButton = terminal.type == TerminalType.MELODY ? MelodyKeys.button(event) : -1;
        if (melodyButton >= 0) {
            MelodyKeys.press(event, () -> click(melodyButton, false));
            return true;
        }
        Options options = Minecraft.getInstance().options;
        if (UiTextInput.escape(event.shortcutKey()) || options.keyInventory.matches(event)) {
            return false;
        }
        boolean clicks = options.keyDrop.matches(event)
                || Arrays.stream(options.keyHotbarSlots).anyMatch(slot -> slot.matches(event));
        long now = now();
        if (clicks && now - lastKeyClick >= 1000 / AddonOptions.num(TerminalOptions.KEY_CPS, 15, 1, 20)
                && click(screen, mouseX, mouseY, event.hasControlDown())) {
            lastKeyClick = now;
        }
        return true;
    }
}
