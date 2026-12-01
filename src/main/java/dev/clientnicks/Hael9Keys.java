package dev.clientnicks;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * Hael9's vanilla key mappings. They show up under Options &gt; Controls &gt; Key Binds and are saved in
 * options.txt like any other bind. The buttons in the Hael9 menu change the same mappings.
 */
public final class Hael9Keys {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("hael9", "main"));

    public static final KeyMapping PEEK_CHAT = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.hael9.peek_chat", InputConstants.Type.KEYBOARD, InputConstants.KEY_LALT, CATEGORY));
    public static final KeyMapping SLOT_LINK = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.hael9.slot_link", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, CATEGORY));

    /**
     * Keyboard key values index the window's key-state table, so anything outside it crashes
     * KeyMapping.setAll. Older builds saved an SDL keycode (Left Alt was 1073742050) here.
     */
    private static final int MAX_KEYBOARD_KEY = 512;

    private Hael9Keys() {
    }

    /** Loads this class, which registers the mappings. Must run during client init. */
    public static void install() {
    }

    public static void bindKey(KeyMapping mapping, int key) {
        if (validKeyboardKey(key)) {
            bind(mapping, InputConstants.Type.KEYBOARD.getOrCreate(key));
        }
    }

    private static boolean validKeyboardKey(int key) {
        return key >= 0 && key < MAX_KEYBOARD_KEY;
    }

    /** -1 is how an unbound key is stored, and is left alone. */
    private static boolean validSavedKey(int key) {
        return key == InputConstants.UNKNOWN.getValue() || validKeyboardKey(key);
    }

    /** Resets any of our mappings whose saved keyboard key is out of range back to its default. */
    private static void repairInvalidKeys() {
        for (KeyMapping mapping : new KeyMapping[]{PEEK_CHAT, SLOT_LINK}) {
            InputConstants.Key key = KeyMappingHelper.getBoundKeyOf(mapping);
            if (key.getType() == InputConstants.Type.KEYBOARD && !validSavedKey(key.getValue())) {
                System.err.println("[hael9] Resetting " + mapping.getName() + ": saved key " + key.getValue() + " is not a valid key");
                bind(mapping, mapping.getDefaultKey());
            }
        }
    }

    public static void bindMouse(KeyMapping mapping, int button) {
        bind(mapping, InputConstants.Type.MOUSE.getOrCreate(button));
    }

    private static void bind(KeyMapping mapping, InputConstants.Key key) {
        mapping.setKey(key);
        KeyMapping.resetMapping();
        Minecraft.getInstance().options.save();
    }

    public static String label(KeyMapping mapping) {
        return mapping.getTranslatedKeyMessage().getString();
    }

    /**
     * Older versions kept these keys in hael9.properties. Once options.txt is loaded, a key found
     * there is moved onto its mapping (unless the player already changed the mapping) and removed.
     */
    public static void migrateLegacy() {
        repairInvalidKeys();
        Integer peek = VisualSettings.takeLegacyPeekKey();
        if (peek != null && PEEK_CHAT.isDefault()) {
            bindKey(PEEK_CHAT, peek);
        }
        Integer slot = SlotBinding.takeLegacyKey();
        if (slot != null && SLOT_LINK.isDefault()) {
            if (slot < 0) {
                bindMouse(SLOT_LINK, -slot);
            } else {
                bindKey(SLOT_LINK, slot);
            }
        }
    }
}
