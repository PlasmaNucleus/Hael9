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

    /** Left Alt. */
    public static final KeyMapping PEEK_CHAT = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.hael9.peek_chat", InputConstants.Type.KEYBOARD, 1073742050, CATEGORY));
    /** R. */
    public static final KeyMapping SLOT_LINK = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.hael9.slot_link", InputConstants.Type.KEYBOARD, 21, CATEGORY));

    private Hael9Keys() {
    }

    /** Loads this class, which registers the mappings. Must run during client init. */
    public static void install() {
    }

    public static void bindKey(KeyMapping mapping, int key) {
        bind(mapping, InputConstants.Type.KEYBOARD.getOrCreate(key));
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
