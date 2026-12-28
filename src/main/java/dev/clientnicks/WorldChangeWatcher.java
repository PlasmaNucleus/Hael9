package dev.clientnicks;

import dev.clientnicks.terminals.TerminalSolver;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

/** Clears per-world dungeon state whenever the client switches to a different world. */
public final class WorldChangeWatcher {
    private static ClientLevel trackedLevel;

    private WorldChangeWatcher() {
    }

    public static void tick() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == trackedLevel) {
            return;
        }
        trackedLevel = level;
        RoomNotice.reset();
        DungeonMapRooms.reset();
        LbTimer.reset();
        VenomStacks.reset();
        ArchCrit.reset();
        LeapMenu.reset();
        TerminalSolver.reset();
        StarMobWorld.resetIfWorldChanged(level);
    }
}
