package dev.clientnicks.terminals;

import com.mojang.blaze3d.platform.InputConstants;
import dev.clientnicks.AddonOptions;
import dev.clientnicks.InventorySearch;
import dev.clientnicks.VisualSettings;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.ContainerInput;

/**
 * Melody Keys: the 1, 2 and 3 keys click the buttons of the first, second and third row of the Melody
 * terminal, wherever the mouse is. Works in the custom screen of {@link TerminalSolver}, in the
 * simulator and in the plain chest. Behaves like the Devonian mod's feature of the same name.
 */
public final class MelodyKeys {
    public static final String FEATURE = "melodyKeys";
    private static final int[] KEYS = {InputConstants.KEY_1, InputConstants.KEY_2, InputConstants.KEY_3};

    private static int lastKey;
    private static long lastClick;

    private MelodyKeys() {
    }

    /** The window slot of the Melody button that a key clicks, or -1 when it clicks none. */
    static int button(KeyEvent event) {
        if (VisualSettings.get(FEATURE)) {
            for (int row = 0; row < KEYS.length; row++) {
                if (KEYS[row] == event.key()) {
                    return TerminalType.MELODY.slot(row, TerminalType.MELODY_BUTTONS);
                }
            }
        }
        return -1;
    }

    /** Clicks for a key, unless it is held down and clicked too recently. {@code click} returns whether it was sent. */
    static void press(KeyEvent event, BooleanSupplier click) {
        long now = TerminalView.now();
        boolean tooSoon = event.key() == lastKey && now - lastClick < 1000 / AddonOptions.num(TerminalOptions.KEY_CPS, 15, 1, 20);
        if (!tooSoon && click.getAsBoolean()) {
            lastKey = event.key();
            lastClick = now;
        }
    }

    /** Handles a key in a chest that is not shown as a custom terminal. Returns whether it clicked a Melody button. */
    static boolean key(Object screen, KeyEvent event) {
        int slot = button(event);
        if (slot < 0 || !(screen instanceof AbstractContainerScreen<?> container) || InventorySearch.typing(screen)) {
            return false;
        }
        TerminalType.Match match = TerminalType.match(TerminalSolver.plain(container.getTitle()));
        if (match == null || match.type() != TerminalType.MELODY) {
            return false;
        }
        press(event, () -> leftClick(container, slot));
        return true;
    }

    /** The same as a left click on the slot with the mouse. */
    private static boolean leftClick(AbstractContainerScreen<?> screen, int slot) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gameMode == null || minecraft.player == null) {
            return false;
        }
        minecraft.gameMode.handleContainerInput(screen.getMenu().containerId, slot, 0, ContainerInput.PICKUP, minecraft.player);
        return true;
    }
}
