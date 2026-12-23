package dev.clientnicks.terminals;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;

/**
 * Recognises the sound Hypixel plays for a correct click in a terminal, so that the chosen click
 * sound can take its place. The values are the ones Odin checks for (github.com/odtheking/Odin, BSD-3).
 */
final class ServerClickSound {
    private static final String PLING = "minecraft:block.note_block.pling";
    private static final float PLING_VOLUME = 8f;
    private static final float PLING_PITCH = 4.047619f;
    /** What the p3sim practice server plays instead. */
    private static final String ORB = "minecraft:entity.experience_orb.pickup";
    /** The sound of the last click can arrive after the terminal has closed. */
    private static final long AFTER_CLOSING_MS = 1000;

    // Sounds arrive on the network thread, so these are written and read by different threads.
    private static volatile long terminalSeenAt = -AFTER_CLOSING_MS;
    private static volatile boolean practiceServer;

    private ServerClickSound() {
    }

    /** Call when a terminal opens. */
    static void terminalOpened() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        ServerData server = connection == null ? null : connection.getServerData();
        practiceServer = server != null && server.ip != null && server.ip.toLowerCase(Locale.ROOT).contains("p3sim");
        terminalShown();
    }

    /** Call every frame while a terminal is on the screen. */
    static void terminalShown() {
        terminalSeenAt = TerminalView.now();
    }

    /** Whether a terminal is open, or was until a moment ago. */
    static boolean expected() {
        return TerminalView.now() - terminalSeenAt < AFTER_CLOSING_MS;
    }

    static boolean matches(ClientboundSoundPacket packet) {
        String sound = packet.getSound().value().location().toString();
        return practiceServer
                ? sound.equals(ORB) && packet.getVolume() == 1f && packet.getPitch() == 1f
                : sound.equals(PLING) && packet.getVolume() == PLING_VOLUME && packet.getPitch() == PLING_PITCH;
    }

    /** Plays a plain pling, for messages that use the same sound as terminal clicks. */
    static void playPling() {
        TerminalSound.play(PLING, 1f, 1f);
    }
}
