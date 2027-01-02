package dev.clientnicks.menu;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.ChatPeekState;
import dev.clientnicks.ArchCrit;
import dev.clientnicks.BoxStyle;
import dev.clientnicks.ContainerSizes;
import dev.clientnicks.HellstormTimer;
import dev.clientnicks.LbTickInput;
import dev.clientnicks.LbTimer;
import dev.clientnicks.LeapMenu;
import dev.clientnicks.LevelSettings;
import dev.clientnicks.NickManager;
import dev.clientnicks.OldSkulls;
import dev.clientnicks.RagAxe;
import dev.clientnicks.RarityStyle;
import dev.clientnicks.Hael9Keys;
import dev.clientnicks.SlotBinding;
import dev.clientnicks.VenomStacks;
import dev.clientnicks.VisualSettings;
import dev.clientnicks.menu.MenuOption.Button;
import dev.clientnicks.menu.MenuOption.Choice;
import dev.clientnicks.menu.MenuOption.ColorBox;
import dev.clientnicks.menu.MenuOption.Info;
import dev.clientnicks.menu.MenuOption.Section;
import dev.clientnicks.menu.MenuOption.Stepper;
import dev.clientnicks.menu.MenuOption.Toggle;
import dev.clientnicks.terminals.MelodyKeys;
import dev.clientnicks.terminals.SlotStyle;
import dev.clientnicks.terminals.TerminalOptions;
import dev.clientnicks.terminals.TerminalSolver;
import dev.clientnicks.terminals.TerminalSound;
import dev.clientnicks.terminals.TerminalTimes;
import dev.clientnicks.terminals.TerminalType;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Every feature in the /hael9 menu, by column, in display order. To add a feature, add one entry
 * here; the menu draws and handles it from this list.
 *
 * <p>The screen-specific actions (open a sub-screen, capture a key) are passed in by the screen,
 * because they need to change which screen is open.
 */
public final class FeatureRegistry {
    /** Actions the registry asks the menu screen to perform. */
    public interface ScreenActions {
        void openNicknameEditor();

        void openKeybindEditor(String group);

        void openSoundPicker(TerminalSound sound);

        void openTerminalSimulator();

        void capturePeekKey();

        boolean capturingPeekKey();
    }

    public record Column(String title, List<MenuFeature> features) {
    }

    private FeatureRegistry() {
    }

    public static List<Column> columns(ScreenActions screen) {
        return List.of(
                new Column("VISUALS", visuals(screen)),
                new Column("SKYBLOCK", skyblock(screen)),
                new Column("DUNGEONS", dungeons()),
                new Column("MISC", misc(screen)),
                new Column("FLOOR 7", floor7(screen)));
    }

    private static List<MenuFeature> visuals(ScreenActions screen) {
        return List.of(
                MenuFeature.of("customNames", "Custom Names",
                        "Add and remove custom nicks for players.",
                        new Button(() -> "Open Nickname Editor",
                                "Preview, save and remove nicknames and individual chroma settings.",
                                screen::openNicknameEditor)),
                MenuFeature.of("polychromatic", "Polychromatic",
                        "Separate toggle to enable/disable polychromatic on names which are nicked to have one.",
                        new Stepper("Speed", "Rainbow cycle speed.",
                                () -> String.format(Locale.ROOT, "%.1f", NickManager.speed),
                                d -> NickManager.setSpeed(NickManager.speed + 0.1 * d)),
                        new Stepper("Saturation", "Rainbow colour strength.",
                                () -> String.format(Locale.ROOT, "%.2f", NickManager.saturation),
                                d -> NickManager.setSaturation(NickManager.saturation + 0.05 * d))),
                new MenuFeature("nametagTweaks", "Nametag Tweaks", "Nametag options.",
                        () -> LevelSettings.showOwnNametag || LevelSettings.hideNametagBackground,
                        () -> {
                            boolean on = !(LevelSettings.showOwnNametag || LevelSettings.hideNametagBackground);
                            LevelSettings.setShowOwnNametag(on);
                            LevelSettings.setHideNametagBackground(on);
                        },
                        List.of(
                                new Toggle("Own Nametag", "Show your nametag in third-person.",
                                        () -> LevelSettings.showOwnNametag,
                                        () -> LevelSettings.setShowOwnNametag(!LevelSettings.showOwnNametag)),
                                new Toggle("Hide Background", "Remove nametag background rectangles.",
                                        () -> LevelSettings.hideNametagBackground,
                                        () -> LevelSettings.setHideNametagBackground(!LevelSettings.hideNametagBackground)))),
                MenuFeature.of("noHandSway", "No Hand Sway", "Remove camera-follow from first-person held items."),
                MenuFeature.of("oldRod", "Old Rod", "Classic fishing rod position."),
                MenuFeature.of("oldBow", "Old Bow", "Classic bow-drawing pose."),
                MenuFeature.of("fastCrouch", "Fast Crouch", "Instant local crouching camera transition."),
                MenuFeature.of("noItemPlace", "No Item Place",
                        "Hides the hand animation when placing blocks."),
                MenuFeature.of("renderOptimizer", "Render Optimizer",
                        "Hide certain world entities from rendering.",
                        flag("optimizerArmorStands", "Armor Stands 32m+", "Skip distant armour stands beyond 32 blocks."),
                        flag("optimizerFallingBlocks", "Falling Blocks", "Hide falling-block visuals only."),
                        flag("optimizerExperienceOrbs", "Experience Orbs", "Hide experience orbs visually."),
                        flag("optimizerLightning", "Lightning Bolts", "Hide lightning visual entities."),
                        flag("optimizerExplosion", "Explosion Particles", "Hide explosion particles"),
                        flag("optimizerArcher", "Archer Passive", "Hide dungeon archer passive effects"),
                        flag("optimizerHealer", "Healer Fairy", "Hide dungeon healer fairy effects"),
                        flag("optimizerSoul", "Soul Weaver", "Hide dungeon soul-weaver effects"),
                        flag("optimizerFire", "Fire Overlay", "Hide the first-person fire overlay")),
                new MenuFeature("hidePlayers", "Hide Players",
                        "Hide other players within a certain distance.",
                        () -> VisualSettings.get("hidePlayers"),
                        () -> {
                            boolean on = !VisualSettings.get("hidePlayers");
                            VisualSettings.set("hidePlayers", on);
                            if (on && !VisualSettings.get("hidePlayersDistance")) {
                                VisualSettings.set("hidePlayersDistance", true);
                            }
                        },
                        List.of(
                                flag("hidePlayersDistance", "By Distance", "Only hide players within the range. Off hides every player."),
                                new Stepper("Distance", "Range in blocks (1 to 64).",
                                        () -> String.format(Locale.ROOT, "%.0f", VisualSettings.playerDistance()),
                                        d -> VisualSettings.setDistance(Math.round(VisualSettings.playerDistance()) + d)))),
                MenuFeature.of("swordBlock", "Sword Block", "Allows you to play the sword block animation when holding right click.",
                        extended("swordBlockRagnarok", "Ragnarok", "Skip the Sword Block animation while holding Ragnarok."),
                        extended("swordBlockHalberd", "Halberd",
                                "Skip the Sword Block animation while holding the Halberd of the Shredded."),
                        extended("swordBlockDaedalus", "Daedalus",
                                "Skip the Sword Block animation while holding the Daedalus Axe (fragged or not).")),
                MenuFeature.of("hideDeadEntities", "Hide Dead Entities", "Hide entities during their death animation."),
                MenuFeature.of("disableGlowing", "Disable Glowing", "Remove the glowing outline from entities."),
                MenuFeature.of("stopShovelSwing", "Shovel Swing", "Suppress client-side hand swing on flattening dirt."),
                MenuFeature.of("stopPearlSwing", "Epearl Swing", "Suppress the visual swing when throwing a pearl."),
                MenuFeature.of("recipeBook", "Recipe Book", "Removes the recipe book button."),
                MenuFeature.of("hideOffhand", "Hide Offhand Icon",
                        "Hides the offhand icon from your inventory."),
                MenuFeature.of("centeredCrosshair", "Centered Crosshair", "Move the crosshair to the screen centre."),
                MenuFeature.of("fullbright", "Fullbright", "Brighten dark areas."),
                MenuFeature.of("thirdPersonCrosshair", "3P Crosshair", "Show crosshair in third-person view."),
                MenuFeature.of("hotbarSize", "Container Size", "Adjust hotbar, inventory and chest size.",
                        containerSize("hotbarScale", "Hotbar Size"),
                        new Info(() -> "Stats Size: " + ContainerSizes.label("hotbarScale"), "Follows Hotbar Size."),
                        containerSize("inventoryScale", "Inventory Size"),
                        containerSize("chestScale", "Chest UI Size"),
                        containerSize("tooltipScale", "Item Tooltip Size")),
                MenuFeature.of("hideCooldowns", "Hide Cooldowns", "Hide visual item cooldown overlays, including ender pearls."),
                MenuFeature.of("disableAttachedArrows", "Attached Arrows", "Hide arrows visibly stuck in living entities."),
                MenuFeature.of("itemAnimations", "Item Animations",
                        "Customize held-item size, height, position and swing intensity.",
                        number("itemScale", "Scale", 0.25f, 3.0f, 1.0f),
                        number("itemHeight", "Height", -2.0f, 2.0f, 0.0f),
                        number("itemX", "Item X", -2.0f, 2.0f, 0.0f),
                        number("swingIntensity", "Swing", 0.0f, 3.0f, 1.0f)),
                MenuFeature.of("disableEnchantmentGlint", "Enchant Shimmer",
                        "Hide the enchanted shimmer on items."),
                MenuFeature.of("pearlTrajectory", "Epearl Trajectory",
                        "Show where a thrown ender pearl will fly and land while holding one.",
                        color("pearlColor", "Color", "The line and the box where the pearl lands.")));
    }

    private static List<MenuFeature> skyblock(ScreenActions screen) {
        return List.of(
                MenuFeature.of("commandKeybinds", "Cmd Keybinds", "Configure keys which execute custom commands.",
                        new Button(() -> "Open Keybind Editor", "Assign a key to a command.",
                                () -> screen.openKeybindEditor("commandKeybinds"))),
                MenuFeature.of("itemRarity", "Item Rarity", "Show item-rarity coloured backgrounds in inventory slots.",
                        flag("rarityHotbar", "Draw on Hotbar", "Include hotbar inventory slots"),
                        new Choice(RarityStyle.KEY, "Style", "How the rarity is drawn: a filled square, only its outline, both, "
                                + "or a circle. Click to pick one.", RarityStyle.labels()),
                        new Stepper("Opacity", "Background opacity. The outline of Filled Outline always stays solid.",
                                () -> String.format(Locale.ROOT, "%.2f", VisualSettings.value("rarityOpacity", 0.45f)),
                                d -> VisualSettings.setValue("rarityOpacity",
                                        clamp(round20(VisualSettings.value("rarityOpacity", 0.45f) + 0.05f * d), 0f, 1f)))),
                MenuFeature.of("oldSymbols", "Old Symbols", "Replaces the modern font private-use symbols with classic equivalents."),
                MenuFeature.of("compactDamage", "Compact Damage", "Abbreviate large floating damage numbers."),
                new MenuFeature("skyblockLevels", "SkyBlock Levels", "Configure skyblock levels viewing.",
                        () -> LevelSettings.hideChat || LevelSettings.hideTab || LevelSettings.hideNametag,
                        () -> {
                            boolean on = !(LevelSettings.hideChat || LevelSettings.hideTab || LevelSettings.hideNametag);
                            LevelSettings.setHideChat(on);
                            LevelSettings.setHideTab(on);
                            LevelSettings.setHideNametag(on);
                        },
                        List.of(
                                new Toggle("Chat", "Hide levels in chat.",
                                        () -> LevelSettings.hideChat, () -> LevelSettings.setHideChat(!LevelSettings.hideChat)),
                                new Toggle("Tab", "Hide levels in the tab list.",
                                        () -> LevelSettings.hideTab, () -> LevelSettings.setHideTab(!LevelSettings.hideTab)),
                                new Toggle("Nametag", "Hide levels above players.",
                                        () -> LevelSettings.hideNametag, () -> LevelSettings.setHideNametag(!LevelSettings.hideNametag)))),
                MenuFeature.of("oldMasterStar", "Old Master Star", "Replace the master-star numeral with the old icon."),
                MenuFeature.of("slotBinding", "Slot Binding",
                        "Allows you to bind slots.",
                        new Button(() -> "Binding Key: " + SlotBinding.keyLabel(),
                                "Click, then press a keyboard key or mouse button. Escape cancels. Also under Options > Controls.",
                                SlotBinding::beginCapture),
                        extended("slotShowBound", "Show Bound Slots", "Show links and borders for bound inventory slots."),
                        extended("slotHoverOnly", "Hover Only", "Show a pair when hovering either linked slot."),
                        extended("slotDrawBorders", "Draw Borders", "Draw borders around linked slots."),
                        extended("slotDrawLines", "Draw Lines", "Draw a line between linked slots."),
                        color("slotBorderColor", "Border Color", "The borders around linked slots."),
                        color("slotLineColor", "Line Color", "The line between linked slots.")),
                MenuFeature.of("legacyAxes", "Legacy Axes",
                        "Convert certain items back to their original axe textures.",
                        extended("legacyRagAxe", "Rag Axe", "Show Ragnarok as a golden axe."),
                        extended("legacyAots", "Aots", "Show the Halberd of the Shredded as a diamond axe."),
                        extended("legacyDaeAxe", "Dae Axe", "Show the Daedalus Axe (fragged or not) as a golden axe.")),
                MenuFeature.of("hideRadio", "Hide Radio MSG", "Hide Blazetekk Ham Radio messages in chat.",
                        extended("radioHideWeak", "Hide Radio Is Weak", "Hide \"Your radio is weak. Find another enjoyer to boost it.\""),
                        extended("radioHideStrong", "Hide Radio Strong", "Hide \"Your radio signal is strong!\""),
                        extended("radioHideEnjoyers", "Hide Too Many Enjoyers",
                                "Hide \"Your radio lost signal. There's too many enjoyers on this channel.\"")),
                MenuFeature.of("hellstormTimer", "Hellstorm Timer", "Show a ready alert 30 seconds after using the Hellstorm Wand.",
                        extended("hellstormRainbow", "Polychromatic", "Give the HELLSTORM alert animated rainbow colors."),
                        new Stepper("Alert Ticks", "How long the alert stays on screen (5 to 1200 ticks).",
                                () -> Integer.toString(HellstormTimer.alertDuration()),
                                d -> AddonOptions.set("hellstormDuration",
                                        Integer.toString(Math.clamp(HellstormTimer.alertDuration() + 5L * d, 5, 1200))))),
                MenuFeature.of(RagAxe.FEATURE, "Rag Axe", "Alerts when your Ragnarock Axe ability fails or is cast.",
                        extended("ragFailAlert", "Fail Alert", "Show \"Rag Failed\" in the centre of the screen when the cast is cancelled."),
                        extended("ragCastAlert", "Cast Alert", "Show \"Rag Casted\" in the centre of the screen when the cast completes."),
                        extended("ragRainbow", "Polychromatic", "Give both alerts animated rainbow colours."),
                        ticks("ragSize", "Size %", 50, 100, 400, 200),
                        extended("ragStrength", "Strength Gained", "Tell you in chat (only you see it) how much Strength the cast gave."),
                        extended("ragAnnounce", "Announce Strength", "Send the Strength gained to party chat.")));
    }

    private static List<MenuFeature> floor7(ScreenActions screen) {
        return List.of(
                MenuFeature.of("lbTimer", "LB Timer",
                        "Tick timer for LB after storm's lightning. (Default is 96)",
                        new Button(() -> "LB Tick: " + (LbTickInput.isEditing() ? LbTickInput.typed() + "|" : Integer.toString(LbTimer.targetTick())),
                                "Click to type ticks; Enter saves, Esc cancels (1-1200).",
                                LbTickInput::begin)),
                terminalSolver(screen),
                MenuFeature.of(MelodyKeys.FEATURE, "Melody Keys", "use buttons 1-3 to click melody terminal buttons."),
                MenuFeature.of(VenomStacks.FEATURE, "Venom Stacks", "Shows a counter for Venomous stacks onto Storm."),
                MenuFeature.of(ArchCrit.FEATURE, "Arch Crit",
                        "Highlights Wither Skeletons that are hit with TWAP when in Phase 1 and or 2 of the f7/m7 bossfight.",
                        new Choice(ArchCrit.PHASE, "Phase", "When to highlight: in P1 (Maxor), P2 (Storm) or Both. Only works as Archer. "
                                + "Click to pick one.", ArchCrit.phases()),
                        color(ArchCrit.COLOR, "Color", "The boxes around the poisoned Wither Skeletons.")));
    }

    private static MenuFeature terminalSolver(ScreenActions screen) {
        return MenuFeature.of(TerminalSolver.FEATURE, "Terminal Solver", "Renders a custom gui for F7 terminals",
                extended(TerminalOptions.CHROMA_EDGE, "Chroma Edge", "Make the edge of the terminal gui polychromatic."),
                extended(TerminalOptions.SHOW_NAME, "Show Name", "Write the terminal's name above its buttons, such as \"COLORS: RED\". "
                        + "With this off the gui also gets smaller."),
                whole(TerminalOptions.SMOOTHNESS, "Smoothness", "How round the corners of the gui and its buttons are (0 to 15).", 1, 0, 15),
                whole(TerminalOptions.SIZE, "UI Size %", "Size of the terminal gui (50 to 300). It shrinks by itself when it would not fit your screen.", 10, 50, 300),
                whole(TerminalOptions.GAP, "Slot Gap", "Space between the solution buttons (0 to 12).", 1, 0, 12),
                section("Solution Colors", "Colors of the slots to click in Panes, Starts With and Colors.",
                        color(TerminalOptions.PANES, "Panes", "The panes to click in \"Correct all the panes!\"."),
                        color(TerminalOptions.STARTS_WITH, "Starts With", "The items to click in \"What starts with\"."),
                        color(TerminalOptions.COLORS, "Colors", "The items to click in \"Select all the items\".")),
                section("Numbers", "Colors for \"Click in order!\". They move along: after a correct click the 2nd number gets the 1st color, and so on.",
                        color(TerminalOptions.NUMBER_1, "1st", "The number to click now."),
                        color(TerminalOptions.NUMBER_2, "2nd", "The number to click after that."),
                        color(TerminalOptions.NUMBER_3, "3rd", "The third number from now."),
                        color(TerminalOptions.NUMBER_4, "4th", "The fourth number from now, when Colored is 4."),
                        whole(TerminalOptions.NUMBERS_COLORED, "Colored", "How many of the next numbers get a color (1 to 4).", 1, 1, 4),
                        extended(TerminalOptions.NUMBERS_SHOWN, "Show Numbers", "Write each slot's number on it.")),
                section("Rubix", "Colors and clicks for \"Change all to same color!\".",
                        color(TerminalOptions.RUBIX_LEFT_1, "Left 1", "Panes that need one left click."),
                        color(TerminalOptions.RUBIX_LEFT_2, "Left 2", "Panes that need two or more left clicks."),
                        color(TerminalOptions.RUBIX_RIGHT_1, "Right 1", "Panes that need one right click, shown as -1."),
                        color(TerminalOptions.RUBIX_RIGHT_2, "Right 2", "Panes that need two right clicks, shown as -2."),
                        extended(TerminalOptions.RUBIX_ANY_BUTTON, "Any Button", "Any mouse button sends the click a pane needs. "
                                + "With this off, -1 and -2 need a right click, or Ctrl with your drop key."),
                        extended(TerminalOptions.RUBIX_LEFT_ONLY, "Left Clicks Only", "Solve it without right clicks, which takes more clicks.")),
                section("Melody", "Colors and size for \"Click the button on time!\".",
                        color(TerminalOptions.MELODY_COLUMN, "Column", "The column to stop the moving pane in."),
                        color(TerminalOptions.MELODY_POINTER, "Pointer", "The moving pane."),
                        color(TerminalOptions.MELODY_READY, "Ready", "The button when the moving pane is in the column."),
                        color(TerminalOptions.MELODY_WAIT, "Wait", "The button while the moving pane is somewhere else."),
                        whole(TerminalOptions.MELODY_SIZE, "Size %", "Size of the gui for Melody (50 to 300).", 10, 50, 300)),
                section("Gui Style", "Colors and shape of the terminal gui.",
                        new Choice(TerminalOptions.SLOT_STYLE, "Style", "How solution buttons are drawn: filled, only an outline, "
                                + "or like a raised button. Click to pick one.", SlotStyle.labels()),
                        extended(TerminalOptions.HOVER_HIGHLIGHT, "Hover Highlight", "Brighten the button under your mouse."),
                        color(TerminalOptions.BACKGROUND, "Background", "The background."),
                        color(TerminalOptions.EDGE, "Edge", "The edge, when Chroma Edge is off."),
                        color(TerminalOptions.TITLE, "Title", "The name of the terminal, when Show Name is on."),
                        extended(TerminalOptions.AUTO_TEXT, "Auto Text Color", "Write dark numbers on bright buttons and white ones on dark buttons."),
                        color(TerminalOptions.TEXT, "Text", "The numbers on solution buttons, when Auto Text Color is off."),
                        whole(TerminalOptions.PADDING, "Padding", "Space between the buttons and the edge (0 to 20).", 1, 0, 20),
                        extended(TerminalOptions.EMPTY_SLOTS, "Empty Slots", "Show a faint square for slots that need no click.")),
                section("Sounds", "The sounds for clicking a correct solution and for finishing a terminal.",
                        extended(TerminalSound.CLICK.onKey, "Click Sound", "Play your click sound instead of Hypixel's. Off keeps Hypixel's sound."),
                        soundButton(TerminalSound.CLICK, "The sound for clicking a correct solution", screen),
                        whole(TerminalSound.CLICK.volumeKey, "Volume %", "Volume of the click sound (0 to 100).", 5, 0, 100),
                        whole(TerminalSound.CLICK.pitchKey, "Pitch %", "Pitch of the click sound (50 to 200).", 10, 50, 200),
                        extended(TerminalSound.FINISH.onKey, "Finish Sound", "Play a sound when you finish a terminal."),
                        soundButton(TerminalSound.FINISH, "The sound for finishing a terminal", screen),
                        whole(TerminalSound.FINISH.volumeKey, "Volume %", "Volume of the finish sound (0 to 100).", 5, 0, 100),
                        whole(TerminalSound.FINISH.pitchKey, "Pitch %", "Pitch of the finish sound (50 to 200).", 10, 50, 200)),
                section("Clicking", "How clicks are sent.",
                        extended(TerminalOptions.PREDICTION, "Prediction", "Show each click right away instead of waiting for the server."),
                        whole(TerminalOptions.RESYNC_DELAY, "Resync", "Milliseconds without an answer before a click counts as lost and its slot comes back (300 to 1200).", 50, 300, 1200),
                        whole(TerminalOptions.FIRST_CLICK_DELAY, "First Delay", "Milliseconds after opening a terminal before clicks are sent, because the server ignores earlier ones (0 to 600).", 10, 0, 600),
                        whole(TerminalOptions.LAST_CLICK_DELAY, "Last Delay", "Milliseconds after opening a terminal before the last click is sent (0 to 600).", 10, 0, 600),
                        whole(TerminalOptions.KEY_CPS, "Key CPS", "Clicks per second when holding your drop key or a hotbar key over a slot (1 to 20).", 1, 1, 20)),
                section("Terminals", "Which terminals get the custom gui.",
                        Arrays.stream(TerminalType.values())
                                .map(type -> extended(TerminalOptions.enabledKey(type), type.label, "Use the custom gui for " + type.label + "."))
                                .toArray(MenuOption[]::new)),
                section("Times", "How long your terminals take.",
                        extended(TerminalOptions.TIMES, "Announce Time", "Tell you in chat (only you see it) how long each terminal took, also in the simulator."),
                        new Button(TerminalTimes::resetText, TerminalTimes::resetHelp, TerminalTimes::pressReset)),
                new Button(() -> "Open Simulator", "Practice all six terminals without a dungeon. Also opens with /hael9 termsim.",
                        screen::openTerminalSimulator));
    }

    private static Section section(String label, String help, MenuOption... options) {
        return new Section(TerminalSolver.FEATURE + "." + label, label, help, List.of(options));
    }

    private static ColorBox color(String key, String label, String help) {
        return new ColorBox(key, label, help + " Click to pick the color and its opacity.");
    }

    /** A button that shows the chosen sound and opens the list of sounds. */
    private static Button soundButton(TerminalSound sound, String help, ScreenActions screen) {
        return new Button(sound::buttonText, () -> help + ": " + sound.chosenName() + ". Click to pick another Minecraft sound.",
                () -> screen.openSoundPicker(sound));
    }

    private static List<MenuFeature> dungeons() {
        return List.of(
                MenuFeature.of(LeapMenu.FEATURE, "Leap Menu",
                        "Custom menu and keybinds for the Spirit Leap and Infinileap.",
                        extended("leapRainbowCorners", "Chroma Edge",
                                "Changes the edges of the leap buttons to be polychromatic"),
                        extended("leapShowClass", "Show Class", "Show each teammate's class on their leap button."),
                        whole("leapSmoothness", "Smoothness", "How round the corners of the leap boxes are (0 to 15).", 1, 0, 15),
                        color("leapBoxColor", "Color", "The leap boxes."),
                        extended("leapUniform", "One Color", "Give the middle of the leap boxes the same color as the top and bottom."),
                        whole("leapScale", "Menu Scale", "Size of the leap menu in percent (50 to 200). It stops growing when it would not fit your screen.", 10, 50, 200),
                        extended("leapAnnounce", "Announce Leap", "Tell your party who you leaped to: /pc Leaped To (name)."),
                        leapKey(0), leapKey(1), leapKey(2), leapKey(3)),
                MenuFeature.of("starMobHighlight", "Star Mob ESP",
                        "Box star mobs in dungeons.",
                        extended("starStarred", "Starred Mobs", "Highlight starred dungeon mobs."),
                        extended("starFel", "Fels", "Highlight starred Fels."),
                        extended("starBat", "Bats", "Highlight dungeon bats."),
                        extended("starMiniboss", "Minibosses",
                                "Highlight Shadow Assassins, Lost Adventurers, Angry Archaeologists and King Midas."),
                        new Choice("starStyle", "Style", "How the boxes are drawn: filled, filled with lines on the edges, "
                                + "or only the lines. Click to pick one.", BoxStyle.labels()),
                        color("starColor", "Fill Color", "The inside of the boxes, for the styles Fill and Filled Outline."),
                        color("starOutlineColor", "Outline Color", "The lines on the edges of the boxes, for the styles Filled Outline and Outline.")),
                MenuFeature.of("roomAlerts", "Room Alerts",
                        "Room clear and secret completion alerts.",
                        extended("alertClear", "Cleared", "Show a white check when a dungeon room is cleared."),
                        extended("alertGreen", "Secrets Done", "Show a green check when room secrets are completed."),
                        ticks("alertDuration", "Ticks", 5, 5, 1200, 40),
                        number("alertScale", "Text Size", 0.25f, 2.0f, 1.0f)),
                MenuFeature.of("mageBeam", "Mage Beam", "Replace the default Left Click mage beam particles with a straight line.",
                        extended("beamRainbow", "Polychromatic beam", "Render beam with animated rainbow colours."),
                        extended("beamHideSheep", "Hide Mage Sheep", "Hide the Mage Sheep entity client-side."),
                        ticks("beamWidth", "Width", 1, 1, 10, 3),
                        ticks("beamDuration", "Duration", 5, 1, 1200, 50),
                        color("beamColor", "Color", "The beam. Its opacity also counts for the polychromatic beam.")));
    }

    private static List<MenuFeature> misc(ScreenActions screen) {
        return List.of(
                MenuFeature.of("autoSprint", "Auto Sprint", "Automatically sprint while moving forward."),
                MenuFeature.of("noCursorReset", "No Cursor Reset", "Keep cursor position when opening inventories."),
                MenuFeature.of("borderlessFullscreen", "Borderless",
                        "Use a borderless window instead of exclusive fullscreen (turns off Minecraft's Exclusive Fullscreen video option)."),
                MenuFeature.of("autoCopyScreenshot", "Copy Screenshot", "Copy captured screenshots to the system clipboard."),
                MenuFeature.of("peekChat", "Peek Chat", "Allows peeking at chat while holding a keybind.",
                        new Button(() -> "Peek Key: " + (screen.capturingPeekKey() ? "Press a key..." : Hael9Keys.label(Hael9Keys.PEEK_CHAT)),
                                "Click and press your preferred hold-to-peek key. Also under Options > Controls.", screen::capturePeekKey),
                        new Stepper("Height", "Height of the chat while peeking, in pixels. A line of chat is 9 pixels high.",
                                () -> Integer.toString(ChatPeekState.height()), ChatPeekState::stepHeight)),
                MenuFeature.of("hideFrontView", "Hide Front View",
                        "Cycle between first person and rear third person, skipping front view."),
                MenuFeature.of("leatherHexTooltip", "Leather Hex Tooltip", "Append a #RRGGBB dye code to dyed leather-armour lore."),
                MenuFeature.of("staticEnabledColor", "Static Color",
                        "Show active features in the column-accent cyan rather than animated polychromatic shading (enabled by default)."),
                MenuFeature.of("inventorySearch", "Inventory Search",
                        "Search item names and optionally lore while an inventory is open.",
                        extended("invLore", "Search item lore", "Include item lore when searching the inventory."),
                        extended("invMath", "Enable calculator", "Allow calculations in the inventory search bar."),
                        color("invColor", "Color", "The highlight on items that match your search.")),
                MenuFeature.of("timeChanger", "Time Changer", "Freeze the visual world time locally.",
                        new Stepper("Time", "Visual time of day, in half-hour steps.",
                                () -> {
                                    double hour = AddonOptions.decimal("timeHour", 12.0);
                                    int whole = (int) hour;
                                    return String.format(Locale.ROOT, "%02d:%02d", whole, (int) Math.round((hour - whole) * 60));
                                },
                                d -> {
                                    long halfHours = Math.round(AddonOptions.decimal("timeHour", 12.0) * 2) + d;
                                    AddonOptions.set("timeHour", Double.toString(Math.floorMod(halfHours, 48) / 2.0));
                                })),
                MenuFeature.of("hideNametagHealth", "Hide Health", "Hide the health line under player names in third person",
                        extended("healthSelf", "Your Health", "Hide your health line."),
                        extended("healthOthers", "Other Players", "Hide health lines on other players."),
                        extended("healthFirstPerson", "First Person", "Also hide selected health lines while in first person.")),
                MenuFeature.of(OldSkulls.FEATURE, "Skulls", "Make skulls and player heads look like they did in 1.8.9.",
                        extended(OldSkulls.SIZE, "Old Skull Size", "Makes the skulls in your inventory the size that they were in 1.8.9"),
                        extended(OldSkulls.HOLD, "Old Skull Hold", "Makes you hold skulls the way you did in 1.8.9, at the size they had in your hand")));
    }

    /** A button that captures the key which leaps to one corner of the leap menu. */
    private static Button leapKey(int slot) {
        return new Button(() -> LeapMenu.buttonText(slot),
                "Leaps to the teammate in the " + LeapMenu.cornerName(slot) + " corner of your screen. "
                        + "Click, then press a key. Escape cancels; Backspace or Delete clears it.",
                () -> LeapMenu.beginCapture(slot));
    }

    /** A sub-switch stored as {@code feature.<key>} in the main settings. */
    private static Toggle flag(String key, String label, String help) {
        return new Toggle(label, help, () -> VisualSettings.get(key), () -> VisualSettings.set(key, !VisualSettings.get(key)));
    }

    /** A sub-switch stored in the extended options. */
    private static Toggle extended(String key, String label, String help) {
        return new Toggle(label, help, () -> AddonOptions.yes(key),
                () -> AddonOptions.set(key, Boolean.toString(!AddonOptions.yes(key))));
    }

    private static Stepper containerSize(String key, String label) {
        return new Stepper(label, "Size from 0.5x to 2x in quarter steps.", () -> ContainerSizes.label(key),
                d -> ContainerSizes.adjust(key, d));
    }

    /** A whole-number extended option with its own tooltip. */
    private static Stepper whole(String key, String label, String help, int step, int min, int max) {
        return new Stepper(label, help, () -> Integer.toString(AddonOptions.num(key, min, min, max)),
                d -> AddonOptions.set(key, Integer.toString(Math.clamp(AddonOptions.num(key, min, min, max) + (long) step * d, min, max))));
    }

    /** A whole-number extended option such as a duration in ticks. */
    private static Stepper ticks(String key, String label, int step, int min, int max, int fallback) {
        return new Stepper(label, label + " (" + min + " to " + max + ").",
                () -> Integer.toString(AddonOptions.num(key, fallback, min, max)),
                d -> AddonOptions.set(key, Integer.toString(Math.clamp(AddonOptions.num(key, fallback, min, max) + (long) step * d, min, max))));
    }

    /** A decimal setting in the main settings, changed in steps of 0.05. */
    private static Stepper number(String key, String label, float min, float max, float fallback) {
        return new Stepper(label, label + " (" + min + " to " + max + ").",
                () -> String.format(Locale.ROOT, "%.2f", VisualSettings.value(key, fallback)),
                d -> VisualSettings.setValue(key, clamp(round20(VisualSettings.value(key, fallback) + 0.05f * d), min, max)));
    }

    private static float round20(float value) {
        return Math.round(value * 20f) / 20f;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
