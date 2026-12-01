package dev.clientnicks;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/**
 * Works out where on Hypixel the player is from the sidebar.
 *
 * <p>Hypixel's sidebar lines are not score names: each line's owner is a hidden placeholder, and
 * the visible text sits in that owner's team prefix and suffix. So each line is read as prefix
 * plus suffix.
 */
public final class SkyblockContext {
    private static final Pattern FORMATTING = Pattern.compile("(?i)§[0-9a-fk-or]");
    private static final long CHECK_INTERVAL_MS = 1000L;
    private static final Pattern FLOOR = Pattern.compile("the catacombs \\((e|[fm][1-7])\\)");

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
        boolean inDungeon = sidebar.contains("the catacombs (") && !sidebar.contains("queue");
        if (inDungeon != dungeon) {
            System.out.println("[hael9] " + (inDungeon ? "Entered a dungeon" : "Left the dungeon"));
        }
        dungeon = inDungeon;
        return dungeon;
    }

    /**
     * The dungeon floor from the sidebar's "The Catacombs (F3)" line: 0 for the Entrance, 1 to 7
     * for F1 to F7 or M1 to M7, or -1 when it can't be read.
     */
    public static int dungeonFloor() {
        Matcher matcher = FLOOR.matcher(sidebarText());
        if (!matcher.find()) {
            return -1;
        }
        String floor = matcher.group(1);
        return floor.equals("e") ? 0 : Integer.parseInt(floor.substring(1));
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
            // The owner is a hidden filler name (often an emoji plus a colour code) that the
            // sidebar draws between prefix and suffix, splitting words like "The Catac|ombs".
            // Leave it out and join prefix and suffix directly.
            PlayerTeam team = scoreboard.getPlayersTeam(entry.owner());
            text.append('\n');
            if (team == null) {
                text.append(entry.owner());
            } else {
                text.append(team.getPlayerPrefix().getString()).append(team.getPlayerSuffix().getString());
            }
        }
        return FORMATTING.matcher(text).replaceAll("").toLowerCase(Locale.ROOT);
    }
}
