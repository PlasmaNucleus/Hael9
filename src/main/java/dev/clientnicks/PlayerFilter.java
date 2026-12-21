package dev.clientnicks;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public final class PlayerFilter {
    private PlayerFilter() {
    }

    /**
     * True for another real player (not you, not an NPC). Hypixel NPCs and other
     * fake player entities use non-v4 UUIDs, so a v4 UUID marks a real account.
     * Real players are not listed in Hypixel's custom tab list, so the tab list
     * must not be used to tell them apart.
     */
    public static boolean realPlayer(Object object) {
        if (!(object instanceof Player player)) {
            return false;
        }
        Player self = Minecraft.getInstance().player;
        if (self == null || player == self) {
            return false;
        }
        return player.getUUID().version() == 4;
    }
}
