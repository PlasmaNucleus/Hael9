package dev.clientnicks;

import java.util.Locale;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/**
 * Works out where on Hypixel the player is from the sidebar.
 *
 * <p>Hypixel's sidebar lines are not score names: each line is a hidden placeholder owner such as
 * "§1", and the visible text sits in that owner's team prefix and suffix. So each line is read the
 * way the sidebar draws it, owner formatted through its team.
 */
public final class SkyblockContext {
    private static final Pattern FORMATTING = Pattern.compile("(?i)§[0-9a-fk-or]");
    private static final long CHECK_INTERVAL_MS = 1000L;

    private static long lastCheck;
    private static boolean dungeon;

    private SkyblockContext() {
    }

    public static boolean isDungeon() {
        long now = System.currentTimeMillis();
        if (now - lastCheck < CHECK_INTERVAL_MS) {
            return dungeon;
        }
        lastCheck = now;
        String sidebar = sidebarText();
        // "⏣ The Catacombs (F7)" inside a run; the queue line in the hub also names the floor.
        dungeon = sidebar.contains("the catacombs (") && !sidebar.contains("queue");
        return dungeon;
    }

    /** All sidebar lines, lower case and without colour codes, joined by newlines. */
    static String sidebarText() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return "";
        }
        Scoreboard scoreboard = level.getScoreboard();
        Objective objective = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (objective == null) {
            return "";
        }
        StringBuilder text = new StringBuilder(objective.getDisplayName().getString());
        for (PlayerScoreEntry entry : scoreboard.listPlayerScores(objective)) {
            PlayerTeam team = scoreboard.getPlayersTeam(entry.owner());
            text.append('\n').append(PlayerTeam.formatNameForTeam(team, Component.literal(entry.owner())).getString());
        }
        return FORMATTING.matcher(text).replaceAll("").toLowerCase(Locale.ROOT);
    }
}
