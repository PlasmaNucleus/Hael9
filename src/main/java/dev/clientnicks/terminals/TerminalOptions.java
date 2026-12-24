package dev.clientnicks.terminals;

import dev.clientnicks.AddonOptions;
import java.util.HashMap;
import java.util.Map;

/** The keys of the Terminal Solver's options and their starting values. Stored with the other {@link AddonOptions}. */
public final class TerminalOptions {
    // The card and its buttons.
    public static final String CHROMA_EDGE = "termChromaEdge";
    public static final String SHOW_NAME = "termShowName";
    public static final String SMOOTHNESS = "termSmoothness";
    public static final String SIZE = "termSize";
    public static final String GAP = "termGap";
    public static final String PADDING = "termPadding";
    public static final String SLOT_STYLE = "termSlotStyle";
    public static final String EMPTY_SLOTS = "termEmptySlots";
    public static final String BACKGROUND_OPACITY = "termBackgroundOpacity";

    // Colours. AddonOptions treats every key that ends in "Color" as a #RRGGBB value.
    public static final String PANES = "termPanesColor";
    public static final String COLORS = "termColorsColor";
    public static final String STARTS_WITH = "termStartsWithColor";
    public static final String BACKGROUND = "termBackgroundColor";
    public static final String EDGE = "termEdgeColor";
    public static final String TITLE = "termTitleColor";
    public static final String TEXT = "termTextColor";
    /** Picks dark or light text for each button instead of {@link #TEXT}. */
    public static final String AUTO_TEXT = "termAutoText";

    public static final String NUMBER_1 = "termNumber1Color";
    public static final String NUMBER_2 = "termNumber2Color";
    public static final String NUMBER_3 = "termNumber3Color";
    public static final String NUMBER_4 = "termNumber4Color";
    /** How many of the next numbers get a colour. */
    public static final String NUMBERS_COLORED = "termNumbersColored";
    public static final String NUMBERS_SHOWN = "termNumbersShown";

    public static final String RUBIX_LEFT_1 = "termRubixLeft1Color";
    public static final String RUBIX_LEFT_2 = "termRubixLeft2Color";
    public static final String RUBIX_RIGHT_1 = "termRubixRight1Color";
    public static final String RUBIX_RIGHT_2 = "termRubixRight2Color";
    public static final String RUBIX_LEFT_ONLY = "termRubixLeftOnly";
    /** Lets any mouse button send the click a pane needs. */
    public static final String RUBIX_ANY_BUTTON = "termRubixAnyButton";

    public static final String MELODY_COLUMN = "termMelodyColumnColor";
    public static final String MELODY_POINTER = "termMelodyPointerColor";
    public static final String MELODY_READY = "termMelodyReadyColor";
    public static final String MELODY_WAIT = "termMelodyWaitColor";
    public static final String MELODY_SIZE = "termMelodySize";

    // Sounds.
    public static final String CLICK_SOUND_ON = "termClickSoundOn";
    public static final String CLICK_SOUND = "termClickSound";
    public static final String CLICK_VOLUME = "termClickVolume";
    public static final String CLICK_PITCH = "termClickPitch";
    public static final String FINISH_SOUND_ON = "termFinishSoundOn";
    public static final String FINISH_SOUND = "termFinishSound";
    public static final String FINISH_VOLUME = "termFinishVolume";
    public static final String FINISH_PITCH = "termFinishPitch";

    // Clicks.
    public static final String PREDICTION = "termPrediction";
    public static final String RESYNC_DELAY = "termResyncDelay";
    public static final String FIRST_CLICK_DELAY = "termFirstClickDelay";
    public static final String LAST_CLICK_DELAY = "termLastClickDelay";
    public static final String KEY_CPS = "termKeyCps";

    // Extras.
    public static final String TIMES = "termTimes";
    public static final String SIM_PING = "termSimPing";
    public static final String SIM_AUTO_NEXT = "termSimAutoNext";

    private static final Map<String, String> VALUES = Map.ofEntries(
            Map.entry(CHROMA_EDGE, "false"),
            Map.entry(SHOW_NAME, "true"),
            Map.entry(SMOOTHNESS, "6"),
            Map.entry(SIZE, "100"),
            Map.entry(GAP, "4"),
            Map.entry(PADDING, "8"),
            Map.entry(SLOT_STYLE, "0"),
            Map.entry(EMPTY_SLOTS, "true"),
            Map.entry(BACKGROUND_OPACITY, "85"),
            Map.entry(PANES, "#55FF55"),
            Map.entry(COLORS, "#55FF55"),
            Map.entry(STARTS_WITH, "#55FF55"),
            Map.entry(BACKGROUND, "#101416"),
            Map.entry(EDGE, "#4A5557"),
            Map.entry(TITLE, "#E0E3E3"),
            Map.entry(TEXT, "#FFFFFF"),
            Map.entry(AUTO_TEXT, "true"),
            Map.entry(NUMBER_1, "#55FF55"),
            Map.entry(NUMBER_2, "#FFFF55"),
            Map.entry(NUMBER_3, "#FF5555"),
            Map.entry(NUMBER_4, "#AA0000"),
            Map.entry(NUMBERS_COLORED, "3"),
            Map.entry(NUMBERS_SHOWN, "true"),
            Map.entry(RUBIX_LEFT_1, "#5599FF"),
            Map.entry(RUBIX_LEFT_2, "#2255BB"),
            Map.entry(RUBIX_RIGHT_1, "#FF5555"),
            Map.entry(RUBIX_RIGHT_2, "#AA2222"),
            Map.entry(RUBIX_LEFT_ONLY, "false"),
            Map.entry(RUBIX_ANY_BUTTON, "false"),
            Map.entry(MELODY_COLUMN, "#FF55FF"),
            Map.entry(MELODY_POINTER, "#FFAA00"),
            Map.entry(MELODY_READY, "#55FF55"),
            Map.entry(MELODY_WAIT, "#FF5555"),
            Map.entry(MELODY_SIZE, "100"),
            Map.entry(CLICK_SOUND_ON, "true"),
            Map.entry(CLICK_SOUND, "minecraft:block.note_block.xylophone"),
            Map.entry(CLICK_VOLUME, "50"),
            Map.entry(CLICK_PITCH, "100"),
            Map.entry(FINISH_SOUND_ON, "false"),
            Map.entry(FINISH_SOUND, "minecraft:block.note_block.pling"),
            Map.entry(FINISH_VOLUME, "50"),
            Map.entry(FINISH_PITCH, "100"),
            Map.entry(PREDICTION, "true"),
            Map.entry(RESYNC_DELAY, "600"),
            Map.entry(FIRST_CLICK_DELAY, "350"),
            Map.entry(LAST_CLICK_DELAY, "350"),
            Map.entry(KEY_CPS, "15"),
            Map.entry(TIMES, "false"),
            Map.entry(SIM_PING, "0"),
            Map.entry(SIM_AUTO_NEXT, "false"));

    private TerminalOptions() {
    }

    /** The switch that turns the custom screen on for one terminal. */
    public static String enabledKey(TerminalType type) {
        return "termSolve" + type.name();
    }

    /** The starting value of every option. */
    public static Map<String, String> defaults() {
        Map<String, String> all = new HashMap<>(VALUES);
        for (TerminalType type : TerminalType.values()) {
            all.put(enabledKey(type), "true");
        }
        return all;
    }
}
