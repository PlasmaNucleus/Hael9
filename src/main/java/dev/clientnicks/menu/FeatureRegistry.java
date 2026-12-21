package dev.clientnicks.menu;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.ContainerSizes;
import dev.clientnicks.HellstormTimer;
import dev.clientnicks.LbTickInput;
import dev.clientnicks.LbTimer;
import dev.clientnicks.LeapMenu;
import dev.clientnicks.LevelSettings;
import dev.clientnicks.NickManager;
import dev.clientnicks.RagAxe;
import dev.clientnicks.Hael9Keys;
import dev.clientnicks.SlotBinding;
import dev.clientnicks.VisualSettings;
import dev.clientnicks.menu.MenuOption.Button;
import dev.clientnicks.menu.MenuOption.HexColor;
import dev.clientnicks.menu.MenuOption.Info;
import dev.clientnicks.menu.MenuOption.Stepper;
import dev.clientnicks.menu.MenuOption.Toggle;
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
                new Column("MISC", misc(screen)));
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
                        new HexColor("pearlColor", "Hex Color", "Enter a hex color such as #FF5555, then press Enter.")));
    }

    private static List<MenuFeature> skyblock(ScreenActions screen) {
        return List.of(
                MenuFeature.of("commandKeybinds", "Cmd Keybinds", "Configure keys which execute custom commands.",
                        new Button(() -> "Open Keybind Editor", "Assign a key to a command.",
                                () -> screen.openKeybindEditor("commandKeybinds"))),
                MenuFeature.of("itemRarity", "Item Rarity", "Show item-rarity coloured backgrounds in inventory slots.",
                        flag("rarityHotbar", "Draw on Hotbar", "Include hotbar inventory slots"),
                        flag("rarityStyleOutline", "Outline Style", "Outlined or filled rarity backgrounds"),
                        new Stepper("Opacity", "Background opacity.",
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
                        new HexColor("slotBorderColor", "Border Color", "Enter a hex color such as #FF5555, then press Enter."),
                        new HexColor("slotLineColor", "Line Color", "Enter a hex color such as #FF5555, then press Enter.")),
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

    private static List<MenuFeature> dungeons() {
        return List.of(
                MenuFeature.of("lbTimer", "LB Timer",
                        "Tick timer for LB after storm's lightning. (Default is 96)",
                        new Button(() -> "LB Tick: " + (LbTickInput.isEditing() ? LbTickInput.typed() + "|" : Integer.toString(LbTimer.targetTick())),
                                "Click to type ticks; Enter saves, Esc cancels (1-1200).",
                                LbTickInput::begin)),
                MenuFeature.of(LeapMenu.FEATURE, "Leap Menu",
                        "Custom menu and keybinds for the Spirit Leap and Infinileap.",
                        extended("leapRainbowCorners", "Chroma Edge",
                                "Changes the edges of the leap buttons to be polychromatic"),
                        extended("leapShowClass", "Show Class", "Show each teammate's class on their leap button."),
                        ticks("leapScale", "Size %", 10, 50, 200, 100),
                        leapKey(0), leapKey(1), leapKey(2), leapKey(3)),
                MenuFeature.of("starMobHighlight", "Star Mob ESP",
                        "Box star mobs in dungeons.",
                        extended("starStarred", "Starred Mobs", "Highlight starred dungeon mobs."),
                        extended("starFel", "Fels", "Highlight Fels in dungeons."),
                        extended("starBat", "Bats", "Highlight dungeon bats."),
                        extended("starMiniboss", "Minibosses",
                                "Highlight Shadow Assassins, Lost Adventurers, Angry Archaeologists and King Midas."),
                        new Stepper("Opacity", "Box opacity (0 to 1).",
                                () -> String.format(Locale.ROOT, "%.2f", AddonOptions.decimal("starOpacity", 0.25)),
                                d -> {
                                    long steps = Math.round(AddonOptions.decimal("starOpacity", 0.25) * 20) + d;
                                    AddonOptions.set("starOpacity", String.format(Locale.ROOT, "%.2f", Math.clamp(steps, 0, 20) / 20.0));
                                }),
                        new HexColor("starColor", "Hex Color", "Enter a hex color such as #FF5555, then press Enter.")),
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
                        new HexColor("beamColor", "Hex Color", "Enter a hex color such as #FF5555, then press Enter.")));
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
                                "Click and press your preferred hold-to-peek key. Also under Options > Controls.", screen::capturePeekKey)),
                MenuFeature.of("hideFrontView", "Hide Front View",
                        "Cycle between first person and rear third person, skipping front view."),
                MenuFeature.of("leatherHexTooltip", "Leather Hex Tooltip", "Append a #RRGGBB dye code to dyed leather-armour lore."),
                MenuFeature.of("staticEnabledColor", "Static Color",
                        "Show active features in the column-accent cyan rather than animated polychromatic shading (enabled by default)."),
                MenuFeature.of("inventorySearch", "Inventory Search",
                        "Search item names and optionally lore while an inventory is open.",
                        extended("invLore", "Search item lore", "Include item lore when searching the inventory."),
                        extended("invMath", "Enable calculator", "Allow calculations in the inventory search bar."),
                        new HexColor("invColor", "Hex Color", "Enter a hex color such as #FF5555, then press Enter.")),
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
                        extended("healthFirstPerson", "First Person", "Also hide selected health lines while in first person.")));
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
