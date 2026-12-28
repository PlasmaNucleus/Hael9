package dev.clientnicks;

import dev.clientnicks.terminals.TerminalSolver;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.resources.Identifier;

/** Registers every Fabric event listener the mod uses. Called once from {@link ClientNicksMod}. */
public final class Hael9Events {
    private static boolean installed;

    private Hael9Events() {
    }

    public static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            WorldChangeWatcher.tick();
            DungeonMapRooms.tick();
            RoomNotice.tick();
            InventorySearch.tick();
            MageBeamTracks.tick();
            VenomStacks.tick();
            ArchCrit.tick();
            LocalTime.apply();
        });
        ClientReceiveMessageEvents.ALLOW_GAME.register(RadioMessages::allow);
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            LbTimer.onChat(message);
            if (!overlay) {
                RagAxe.onChat(message);
                VenomStacks.onChat(message);
                LeapMenu.onChat(message);
                ArchCrit.onChat(message);
                TerminalSolver.onChat(message);
            }
        });
        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> LbTimer.onChat(message));
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            StarMobWorld.render(context);
            ArchCrit.render(context);
            MageBeamTracks.render(context);
            PearlTrajectory.render(context);
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("hael9", "lb_timer"),
                (graphics, deltaTracker) -> LbTimer.draw(graphics));
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("hael9", "movable"),
                (graphics, deltaTracker) -> HudLayout.draw(graphics));
    }
}
