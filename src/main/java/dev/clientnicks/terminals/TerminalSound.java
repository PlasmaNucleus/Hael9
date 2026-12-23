package dev.clientnicks.terminals;

import dev.clientnicks.AddonOptions;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** The sounds the player can choose for terminals. Any Minecraft sound can be used. */
public enum TerminalSound {
    /** Played for every correct click, in place of Hypixel's own sound. */
    CLICK("Click Sound", TerminalOptions.CLICK_SOUND_ON, TerminalOptions.CLICK_SOUND,
            TerminalOptions.CLICK_VOLUME, TerminalOptions.CLICK_PITCH),
    /** Played when the player finishes a terminal. */
    FINISH("Finish Sound", TerminalOptions.FINISH_SOUND_ON, TerminalOptions.FINISH_SOUND,
            TerminalOptions.FINISH_VOLUME, TerminalOptions.FINISH_PITCH);

    public final String label;
    /** The keys of this sound's options. Volume and pitch are in percent. */
    public final String onKey;
    public final String soundKey;
    public final String volumeKey;
    public final String pitchKey;

    TerminalSound(String label, String onKey, String soundKey, String volumeKey, String pitchKey) {
        this.label = label;
        this.onKey = onKey;
        this.soundKey = soundKey;
        this.volumeKey = volumeKey;
        this.pitchKey = pitchKey;
    }

    boolean on() {
        return AddonOptions.yes(onKey);
    }

    /** Plays the chosen sound, if this sound is switched on. */
    void play() {
        if (on()) {
            play(chosen());
        }
    }

    /** Plays any sound at this sound's volume and pitch. */
    void play(String sound) {
        play(sound, AddonOptions.num(volumeKey, 50, 0, 100) / 100f, AddonOptions.num(pitchKey, 100, 50, 200) / 100f);
    }

    static void play(String sound, float volume, float pitch) {
        Identifier id = Identifier.tryParse(sound);
        if (id != null && volume > 0) {
            Minecraft.getInstance().getSoundManager().play(
                    SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(id), pitch, volume));
        }
    }

    /** The id of the chosen sound, such as "minecraft:block.note_block.xylophone". */
    String chosen() {
        return AddonOptions.get(soundKey);
    }

    void choose(String sound) {
        AddonOptions.set(soundKey, sound);
    }

    /** The chosen sound's short name, such as "NOTE_BLOCK_XYLOPHONE". */
    public String chosenName() {
        return name(chosen());
    }

    /** The text of the narrow button that changes this sound. Note blocks are shortened to fit: "Sound: XYLOPHONE". */
    public String buttonText() {
        return "Sound: " + chosenName().replaceFirst("^NOTE_BLOCK_", "");
    }

    /** A sound's short name, written like Minecraft's own list of sounds: "NOTE_BLOCK_XYLOPHONE". */
    static String name(String sound) {
        String path = sound.startsWith("minecraft:") ? sound.substring("minecraft:".length()) : sound;
        return path.replaceFirst("^(block|entity|item)\\.", "").replace('.', '_').toUpperCase(Locale.ROOT);
    }
}
