package dev.clientnicks;

import dev.clientnicks.ChatFeatureLayout;
import dev.clientnicks.ClassicFeatureDispatcher;
import dev.clientnicks.CommandEditorScreen;
import dev.clientnicks.EnabledFeatureColors;
import dev.clientnicks.ExtendedFeatures;
import dev.clientnicks.FeatureFilters;
import dev.clientnicks.FeatureLayout;
import dev.clientnicks.FeatureLayout19;
import dev.clientnicks.FeatureStrip;
import dev.clientnicks.GuiEnhancer;
import dev.clientnicks.LbTickTyping;
import dev.clientnicks.LevelSettings;
import dev.clientnicks.NickEditorScreen;
import dev.clientnicks.NickManager;
import dev.clientnicks.Rainbow;
import dev.clientnicks.RankInput;
import dev.clientnicks.ScreenExtras;
import dev.clientnicks.SlotBinding;
import dev.clientnicks.VisualSettings;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class VisualsScreen
extends Screen {
    private static Feature[] VISUALS = new Feature[]{new Feature("customNames", "Custom Names", "Display your saved custom nicknames. Right-click to edit individual names."), new Feature("polychromatic", "Polychromatic", "Animated rainbow nicknames. Right-click for speed and saturation."), new Feature("skyblockLevels", "SkyBlock Levels", "Hide [level] badges in chat, tab and nametags independently."), new Feature("nametagTweaks", "Nametag Tweaks", "Show your nametag and remove the label's background."), new Feature("noHandSway", "No Hand Sway", "Remove camera-follow lag from first-person held items."), new Feature("oldRod", "Old Rod", "Classic fishing rod position."), new Feature("oldBow", "Old Bow", "Classic bow-drawing pose."), new Feature("fastCrouch", "Fast Crouch", "Instant local crouching camera transition."), new Feature("noItemPlace", "No Item Place", "Hide the block-place hand animation on Hypixel SkyBlock only; placing blocks still works."), new Feature("autoSprint", "Auto Sprint", "Automatically sprint while moving forward."), new Feature("renderOptimizer", "Render Optimizer", "Choose which optional world entities to hide from rendering. Right-click for switches."), new Feature("hidePlayers", "Hide Players", "Hide other player models within a chosen distance. Right-click to configure."), new Feature("swordBlock", "Sword Block", "Visual-only sword-blocking pose on right-click."), new Feature("hideDeadEntities", "Hide Dead Entities", "Hide entities during their death animation."), new Feature("disableGlowing", "Disable Glowing", "Remove the glowing outline from entities."), new Feature("oldPlayerHeadSize", "Old Player Head Size", "Classic player-head icon size in inventories."), new Feature("stopShovelSwing", "Stop Shovel Swinging", "Suppress client-side hand swing on flattening dirt."), new Feature("stopPearlSwing", "Stop Ender Pearl Swing", "Suppress the visual swing when throwing a pearl."), new Feature("compactDamage", "Compact Damage Numbers", "Abbreviate large floating damage numbers."), new Feature("recipeBook", "Recipe Book", "Disable the vanilla recipe book UI."), new Feature("hideOffhand", "Hide Offhand", "Hide the offhand inventory slot visually; does not change server inventory."), new Feature("centeredCrosshair", "Centered Crosshair", "Move the crosshair to the screen centre."), new Feature("fullbright", "Fullbright", "Brighten dark areas on this client."), new Feature("thirdPersonCrosshair", "Third Person Crosshair", "Show crosshair in third-person view."), new Feature("hotbarSize", "Container Size", "Adjust the hotbar, inventory and chest sizes independently."), new Feature("hideCooldowns", "Hide Cooldowns", "Hide visual item cooldown overlays, including ender pearls."), new Feature("disableAttachedArrows", "Disable Attached Arrows", "Hide arrows visibly stuck in living entities."), new Feature("itemAnimations", "Item Animations", "Customize held-item size, height, position and swing intensity.")};
    private static Feature[] SKYBLOCK = new Feature[]{new Feature("wardrobeKeybinds", "Wardrobe Keybinds", "Bind a key to a command that opens a wardrobe menu."), new Feature("commandKeybinds", "Command Keybinds", "Configure keys which execute custom commands."), new Feature("loadoutKeybinds", "Loadout Keybinds", "Bind a key to a command that opens a loadout menu."), new Feature("itemRarity", "Item Rarity Showcase", "Show item-rarity coloured backgrounds in inventory slots."), new Feature("oldSymbols", "Old Symbols", "Replaces the modern font private-use symbols with classic equivalents."), new Feature("disableEmblems", "Disable Emblems (WIP)", "Emblem stripping needs a safe text-rendering hook; not yet implemented.")};
    private static Feature[] MISC = new Feature[]{new Feature("noCursorReset", "No Cursor Reset", "Keep cursor position when opening inventories."), new Feature("borderlessFullscreen", "Borderless Fullscreen", "Use a borderless window instead of exclusive fullscreen (turns off Minecraft's Exclusive Fullscreen video option)."), new Feature("autoCopyScreenshot", "Auto Copy Screenshot", "Copy captured screenshots to the system clipboard."), new Feature("confirmDisconnect", "Confirm Disconnect (WIP)", "Disconnect confirmation is not yet connected to Minecraft menus."), new Feature("peekChat", "Peek Chat", "Allow temporarily viewing expanded chat using a configurable key."), new Feature("hideFrontView", "Hide Front View", "Cycle between first person and rear third person, skipping front view.")};
    private static final int TXT = -985608;
    private static final int DIM = -6179647;
    private static final int OFF = -384623580;
    private static final int OVER = -382645928;
    private final Set<String> expanded = new HashSet<String>();
    private final List<Hit> hits = new ArrayList<Hit>();
    private final int[] scroll = new int[]{0, 0, 0, 0};
    private final int[] scrollMax = new int[]{0, 0, 0, 0};
    private String tooltip;
    private boolean logged;
    private int hoverX;
    private int hoverY;
    private boolean capturingPeek;
    private static Feature[] DUNGEONS;

    public VisualsScreen() {
        super(Component.literal("hael9"));
    }

    public VisualsScreen(int n) {
        this();
    }

    private static int bound(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    private void rect(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, int n3, int n4, int n5) {
        if (n3 > 0 && n4 > 0) {
            guiGraphicsExtractor.fill(n, n2, n + n3, n2 + n4, n5);
        }
    }

    private void text(GuiGraphicsExtractor guiGraphicsExtractor, String string, int n, int n2, int n3) {
        guiGraphicsExtractor.text(this.font, string, n, n2, n3, true);
    }

    private void rainbow(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, int n3, int n4, boolean bl) {
        long l = System.currentTimeMillis();
        for (int i = 0; i < n3; i += 4) {
            int n5 = Rainbow.color(l, NickManager.speed, NickManager.saturation, (float)i * 0.85f + (float)n * 0.15f, 0);
            this.rect(guiGraphicsExtractor, n + i, n2, Math.min(4, n3 - i), n4, 0xEE000000 | n5);
        }
        if (bl) {
            this.rect(guiGraphicsExtractor, n, n2, n3, n4, 0x26000000);
        }
    }

    private void header(GuiGraphicsExtractor guiGraphicsExtractor, String string, int n, int n2, int n3) {
        this.rect(guiGraphicsExtractor, n, n2, n3, 24, -267644648);
        this.rect(guiGraphicsExtractor, n, n2, n3, 2, -10307362);
        this.text(guiGraphicsExtractor, string, n + (n3 - this.font.width(string)) / 2, n2 + 8, -985608);
    }

    private boolean enabled(String string) {
        if (ClassicFeatureDispatcher.handlesEnabled(string)) {
            return ClassicFeatureDispatcher.optionEnabled(string);
        }
        return switch (string) {
            case "skyblockLevels" -> {
                if (LevelSettings.hideChat || LevelSettings.hideTab || LevelSettings.hideNametag) {
                    yield true;
                }
                yield false;
            }
            case "nametagTweaks" -> {
                if (LevelSettings.showOwnNametag || LevelSettings.hideNametagBackground) {
                    yield true;
                }
                yield false;
            }
            case "hideChat" -> LevelSettings.hideChat;
            case "hideTab" -> LevelSettings.hideTab;
            case "hideNametag" -> LevelSettings.hideNametag;
            case "showOwnNametag" -> LevelSettings.showOwnNametag;
            case "hideNametagBackground" -> LevelSettings.hideNametagBackground;
            default -> VisualSettings.get(string);
        };
    }

    private void toggle(String string) {
        ScreenExtras.toggleSpecial(string);
        if (string.equals("disableEmblems") || string.equals("confirmDisconnect")) {
            return;
        }
        switch (string) {
            case "skyblockLevels": {
                boolean bl = !this.enabled(string);
                LevelSettings.setHideChat(bl);
                LevelSettings.setHideTab(bl);
                LevelSettings.setHideNametag(bl);
                break;
            }
            case "nametagTweaks": {
                boolean bl = !this.enabled(string);
                LevelSettings.setShowOwnNametag(bl);
                LevelSettings.setHideNametagBackground(bl);
                break;
            }
            case "hideChat": {
                LevelSettings.setHideChat(!LevelSettings.hideChat);
                break;
            }
            case "hideTab": {
                LevelSettings.setHideTab(!LevelSettings.hideTab);
                break;
            }
            case "hideNametag": {
                LevelSettings.setHideNametag(!LevelSettings.hideNametag);
                break;
            }
            case "showOwnNametag": {
                LevelSettings.setShowOwnNametag(!LevelSettings.showOwnNametag);
                break;
            }
            case "hideNametagBackground": {
                LevelSettings.setHideNametagBackground(!LevelSettings.hideNametagBackground);
                break;
            }
            case "hidePlayers": {
                boolean bl = !this.enabled(string);
                VisualSettings.set(string, bl);
                if (!bl || VisualSettings.get("hidePlayersDistance") || VisualSettings.get("hidePlayersDistance")) break;
                VisualSettings.set("hidePlayersDistance", true);
                break;
            }
            default: {
                VisualSettings.set(string, !VisualSettings.get(string));
            }
        }
    }

    private static boolean options(String string) {
        return switch (string) {
            case "customNames", "polychromatic", "skyblockLevels", "nametagTweaks", "hidePlayers", "renderOptimizer", "hotbarSize", "itemAnimations", "peekChat", "wardrobeKeybinds", "commandKeybinds", "loadoutKeybinds" -> true;
            default -> ScreenExtras.hasOptions(string);
        };
    }

    private int top() {
        return 66;
    }

    private int bottom() {
        return this.height - 8;
    }

    private void row(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, int n3, int n4, String string, String string2, int n5, String string3) {
        boolean bl;
        int n6 = 17;
        if (n3 + n6 < this.top() || n3 > this.bottom()) {
            return;
        }
        boolean bl2 = this.enabled(string);
        boolean bl3 = bl = this.hoverX >= n2 && this.hoverX < n2 + n4 && this.hoverY >= n3 && this.hoverY < n3 + n6;
        if (bl2) {
            this.hael9$enabledFill(guiGraphicsExtractor, n2, n3, n4, n6, bl);
        } else {
            this.rect(guiGraphicsExtractor, n2, n3, n4, n6, bl ? -382645928 : (n5 == 0 ? -384623580 : -316526277));
        }
        if (bl2) {
            this.rect(guiGraphicsExtractor, n2, n3, 2, n6, -655361);
        }
        String string4 = VisualsScreen.options(string) ? (this.expanded.contains(string) ? "v" : "+") : (bl2 ? "-" : "");
        int n7 = n4 - 17 - n5 * 5 - (string4.isEmpty() ? 0 : 10);
        Object object = string2;
        while (((String)object).length() > 3 && this.font.width((String)object) > n7) {
            object = ((String)object).substring(0, ((String)object).length() - 2) + "\u2026";
        }
        this.text(guiGraphicsExtractor, (String)object, n2 + 6 + n5 * 5, n3 + 4, EnabledFeatureColors.textColor(bl2));
        if (!string4.isEmpty()) {
            this.text(guiGraphicsExtractor, string4, n2 + n4 - 11, n3 + 4, EnabledFeatureColors.textColor(bl2));
        }
        this.hits.add(new Hit(n2, n3, n4, n6, string, 0, n));
        if (bl) {
            this.tooltip = string3 != null ? string3 : string2;
        }
    }

    private int sub(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, int n3, int n4, String string, String string2, String string3) {
        this.row(guiGraphicsExtractor, n, n2 + 6, n3, n4 - 6, string, string2, 1, string3);
        return n3 + 18;
    }

    private int action(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, int n3, int n4, String string, String string2, String string3) {
        if (n3 + 17 >= this.top() && n3 < this.bottom()) {
            boolean bl = this.hoverX >= n2 + 6 && this.hoverX < n2 + n4 && this.hoverY >= n3 && this.hoverY < n3 + 17;
            this.rect(guiGraphicsExtractor, n2 + 6, n3, n4 - 6, 17, bl ? -382645928 : -416596663);
            this.text(guiGraphicsExtractor, string2, n2 + 12, n3 + 4, -985608);
            this.hits.add(new Hit(n2 + 6, n3, n4 - 6, 17, string, 1, n));
            if (bl) {
                this.tooltip = string3;
            }
        }
        return n3 + 18;
    }

    private int adjust(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, int n3, int n4, String string, String string2, String string3, String string4) {
        if (n3 + 18 >= this.top() && n3 <= this.bottom()) {
            this.rect(guiGraphicsExtractor, n2 + 6, n3, n4 - 6, 18, -416860095);
            this.text(guiGraphicsExtractor, string + ": " + string2, n2 + 10, n3 + 5, -985608);
            this.text(guiGraphicsExtractor, "-", n2 + n4 - 34, n3 + 5, -985608);
            this.text(guiGraphicsExtractor, "+", n2 + n4 - 15, n3 + 5, -985608);
            this.hits.add(new Hit(n2 + n4 - 41, n3, 20, 18, string3, 1, n));
            this.hits.add(new Hit(n2 + n4 - 21, n3, 20, 18, string4, 1, n));
        }
        return n3 + 19;
    }

    private int slider(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, int n3, int n4, String string, String string2, float f, float f2, float f3) {
        if (n3 + 30 >= this.top() && n3 <= this.bottom()) {
            this.rect(guiGraphicsExtractor, n2 + 6, n3, n4 - 6, 30, -433637311);
            this.text(guiGraphicsExtractor, string + ": " + String.format(Locale.ROOT, "%.2f", Float.valueOf(f)), n2 + 10, n3 + 4, -985608);
            int n5 = n2 + 12;
            int n6 = n2 + n4 - 11;
            int n7 = n3 + 22;
            this.rect(guiGraphicsExtractor, n5, n7, n6 - n5, 3, -12955299);
            int n8 = n5 + Math.round((float)(n6 - n5) * (f - f2) / (f3 - f2));
            this.rect(guiGraphicsExtractor, n5, n7, Math.max(2, n8 - n5), 3, -10236434);
            this.rect(guiGraphicsExtractor, n8 - 2, n7 - 3, 4, 9, -1);
            this.hits.add(new Hit(n5, n3 + 14, n6 - n5, 16, string2, 2, n));
        }
        return n3 + 31;
    }

    private int feature(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, int n3, int n4, Feature feature) {
        if (!GuiEnhancer.display(this, feature)) {
            return GuiEnhancer.inline(n3, this, guiGraphicsExtractor, n, n2, n4, feature);
        }
        this.row(guiGraphicsExtractor, n, n2, n3, n4, feature.id(), feature.label(), 0, feature.help());
        n3 += 18;
        if (!this.expanded.contains(feature.id())) {
            return GuiEnhancer.inline(n3, this, guiGraphicsExtractor, n, n2, n4, feature);
        }
        switch (feature.id()) {
            case "customNames": {
                n3 = this.action(guiGraphicsExtractor, n, n2, n3, n4, "openNicks", "Open Nickname Editor", "Preview, save and remove nicknames and individual chroma settings.");
                break;
            }
            case "polychromatic": {
                n3 = this.adjust(guiGraphicsExtractor, n, n2, n3, n4, "Speed", String.format(Locale.ROOT, "%.1f", NickManager.speed), "speed-", "speed+");
                n3 = this.adjust(guiGraphicsExtractor, n, n2, n3, n4, "Saturation", String.format(Locale.ROOT, "%.2f", NickManager.saturation), "sat-", "sat+");
                break;
            }
            case "skyblockLevels": {
                n3 = this.sub(guiGraphicsExtractor, n, n2, n3, n4, "hideChat", "Chat", "Hide levels in chat.");
                n3 = this.sub(guiGraphicsExtractor, n, n2, n3, n4, "hideTab", "Tab", "Hide levels in the tab list.");
                n3 = this.sub(guiGraphicsExtractor, n, n2, n3, n4, "hideNametag", "Nametag", "Hide levels above players.");
                break;
            }
            case "nametagTweaks": {
                n3 = this.sub(guiGraphicsExtractor, n, n2, n3, n4, "showOwnNametag", "Own Nametag", "Show your nametag in third-person.");
                n3 = this.sub(guiGraphicsExtractor, n, n2, n3, n4, "hideNametagBackground", "Hide Background", "Remove nametag background rectangles.");
                break;
            }
            case "hidePlayers": {
                n3 = this.sub(guiGraphicsExtractor, n, n2, n3, n4, "hidePlayersDistance", "By Distance", "Hide other players within the configured range.");
                n3 = ScreenExtras.distanceControl(this, guiGraphicsExtractor, n, n2, n3, n4, "Distance", "distance", VisualSettings.playerDistance(), 1.0f, 64.0f);
                break;
            }
            default: {
                n3 = this.adjust(guiGraphicsExtractor, n, n2, n3, n4, "Size", String.format(Locale.ROOT, "%.2fx", Float.valueOf(VisualSettings.value("hotbarScale", 1.0f))), "hotbarScale-", "hotbarScale+");
                break;
            }
            case "itemAnimations": {
                n3 = this.adjust(guiGraphicsExtractor, n, n2, n3, n4, "Scale", String.format(Locale.ROOT, "%.2f", Float.valueOf(VisualSettings.value("itemScale", 1.0f))), "itemScale-", "itemScale+");
                n3 = this.adjust(guiGraphicsExtractor, n, n2, n3, n4, "Height", String.format(Locale.ROOT, "%.2f", Float.valueOf(VisualSettings.value("itemHeight", 0.0f))), "itemHeight-", "itemHeight+");
                n3 = this.adjust(guiGraphicsExtractor, n, n2, n3, n4, "Item X", String.format(Locale.ROOT, "%.2f", Float.valueOf(VisualSettings.value("itemX", 0.0f))), "itemX-", "itemX+");
                n3 = this.adjust(guiGraphicsExtractor, n, n2, n3, n4, "Swing", String.format(Locale.ROOT, "%.2f", Float.valueOf(VisualSettings.value("swingIntensity", 1.0f))), "swingIntensity-", "swingIntensity+");
                break;
            }
            case "renderOptimizer": {
                n3 = this.sub(guiGraphicsExtractor, n, n2, n3, n4, "optimizerArmorStands", "Armor Stands 32m+", "Skip distant armour stands beyond 32 blocks.");
                n3 = this.sub(guiGraphicsExtractor, n, n2, n3, n4, "optimizerFallingBlocks", "Falling Blocks", "Hide falling-block visuals only.");
                n3 = this.sub(guiGraphicsExtractor, n, n2, n3, n4, "optimizerExperienceOrbs", "Experience Orbs", "Hide experience orbs visually.");
                n3 = this.sub(guiGraphicsExtractor, n, n2, n3, n4, "optimizerLightning", "Lightning Bolts", "Hide lightning visual entities.");
                break;
            }
            case "peekChat": {
                n3 = this.action(guiGraphicsExtractor, n, n2, n3, n4, "capturePeek", "Peek Key: " + VisualSettings.peekKeyLabel(), "Click and press your preferred hold-to-peek key.");
                break;
            }
            case "wardrobeKeybinds": 
            case "commandKeybinds": 
            case "loadoutKeybinds": {
                n3 = this.action(guiGraphicsExtractor, n, n2, n3, n4, "editor:" + feature.id(), "Open Keybind Editor", "Assign a key to a command.");
            }
        }
        int n5 = n3;
        return GuiEnhancer.inline(ScreenExtras.render(this, guiGraphicsExtractor, n, n2, n5, n4, feature), this, guiGraphicsExtractor, n, n2, n4, feature);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f) {
        try {
            this.draw(guiGraphicsExtractor, n, n2);
        }
        catch (Throwable throwable) {
            if (!this.logged) {
                this.logged = true;
                System.err.println("[hael9] GUI render failed");
                throwable.printStackTrace();
            }
            this.hits.clear();
        }
    }

    private void draw(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2) {
        int n3;
        int n4;
        int n5;
        int n6;
        GuiEnhancer.beginFrame(this);
        this.hoverX = n;
        this.hoverY = n2;
        this.tooltip = null;
        this.hits.clear();
        this.rect(guiGraphicsExtractor, 0, 0, this.width, this.height, 0x65000000);
        String string = "hael9";
        int n7 = (this.width - this.font.width(string)) / 2;
        long l = System.currentTimeMillis();
        for (n6 = 0; n6 < string.length(); ++n6) {
            String string2 = string.substring(n6, n6 + 1);
            this.text(guiGraphicsExtractor, string2, n7, 12, 0xFF000000 | Rainbow.color(l, NickManager.speed, NickManager.saturation, n6 * 7, 0));
            n7 += this.font.width(string2);
        }
        n6 = this.width >= 0 ? 1 : 0;
        int n8 = n6 != 0 ? 4 : 3;
        int n9 = 8;
        int n10 = 7;
        int n11 = (this.width - n9 * 2 - n10 * (n8 - 1)) / n8;
        Feature[][] featureArrayArray = new Feature[][]{VISUALS, SKYBLOCK, DUNGEONS, MISC};
        String[] stringArray = new String[]{"VISUALS", "SKYBLOCK", "DUNGEONS", "MISC"};
        for (n5 = 0; n5 < n8; ++n5) {
            int n12 = n9 + n5 * (n11 + n10);
            int n13 = 38;
            this.header(guiGraphicsExtractor, stringArray[n5], n12, n13, n11);
            n4 = this.top() - this.scroll[n5];
            Feature[] featureArray = featureArrayArray[n5];
            int n14 = featureArray.length;
            for (n3 = 0; n3 < n14; ++n3) {
                Feature feature = featureArray[n3];
                n4 = this.feature(guiGraphicsExtractor, n5, n12, n4, n11, feature);
            }
            this.scrollMax[n5] = Math.max(0, n4 + this.scroll[n5] - this.bottom() + 4);
            if (this.scrollMax[n5] <= 0) continue;
            int n15 = this.height - this.top() - 8;
            n14 = Math.max(12, n15 * n15 / (n15 + this.scrollMax[n5]));
            n3 = this.top() + (n15 - n14) * this.scroll[n5] / this.scrollMax[n5];
            this.rect(guiGraphicsExtractor, n12 + n11 - 3, n3, 2, n14, -9582616);
        }
        if (this.tooltip != null) {
            n5 = Math.min(this.width - 12, Math.max(120, Math.min(340, this.font.width(this.tooltip) + 14)));
            ArrayList<String> arrayList = new ArrayList<String>();
            String string3 = this.tooltip;
            while (this.font.width(string3) > n5 - 13 && string3.contains(" ")) {
                for (n4 = string3.length(); n4 > 1 && this.font.width(string3.substring(0, n4)) > n5 - 13; --n4) {
                }
                int n16 = string3.lastIndexOf(32, n4);
                if (n16 <= 0) {
                    n16 = n4;
                }
                arrayList.add(string3.substring(0, n16));
                string3 = string3.substring(Math.min(string3.length(), n16 + 1));
            }
            arrayList.add(string3);
            n4 = 0;
            for (String string4 : arrayList) {
                n4 = Math.max(n4, this.font.width(string4));
            }
            int n17 = VisualsScreen.bound(n + 12, 2, Math.max(2, this.width - (n4 += 12) - 2));
            int n18 = VisualsScreen.bound(n2 + 10, 2, Math.max(2, this.height - (arrayList.size() * 12 + 8) - 2));
            this.rect(guiGraphicsExtractor, n17, n18, n4, arrayList.size() * 12 + 8, -66449127);
            this.rect(guiGraphicsExtractor, n17, n18, n4, 1, -10831912);
            for (n3 = 0; n3 < arrayList.size(); ++n3) {
                this.text(guiGraphicsExtractor, (String)arrayList.get(n3), n17 + 6, n18 + 4 + n3 * 12, -985608);
            }
        }
        GuiEnhancer.draw(this, guiGraphicsExtractor);
    }

    private void action(String string, Hit hit, double d) {
        if (RankInput.clicked(string)) {
            return;
        }
        if (LbTickTyping.clicked(string)) {
            return;
        }
        ScreenExtras.clicked(string);
        if (string.equals("capturePeek")) {
            this.capturingPeek = true;
            return;
        }
        if (string.equals("openNicks")) {
            Minecraft.getInstance().gui.setScreen(new NickEditorScreen());
            return;
        }
        if (string.startsWith("editor:")) {
            Minecraft.getInstance().gui.setScreen(new CommandEditorScreen(string.substring(7)));
            return;
        }
        switch (string) {
            case "speed-": {
                NickManager.setSpeed(NickManager.speed - 0.1);
                break;
            }
            case "speed+": {
                NickManager.setSpeed(NickManager.speed + 0.1);
                break;
            }
            case "sat-": {
                NickManager.setSaturation(NickManager.saturation - 0.05);
                break;
            }
            case "sat+": {
                NickManager.setSaturation(NickManager.saturation + 0.05);
                break;
            }
            case "distance": {
                VisualSettings.setDistance(1.0f + 63.0f * (float)(d - (double)hit.x()) / (float)hit.w());
                break;
            }
            case "hitboxSize": {
                VisualSettings.setHitboxScale(0.15f + 0.85f * (float)(d - (double)hit.x()) / (float)hit.w());
                break;
            }
            case "hotbarScale-": {
                this.changeNumber("hotbarScale", -0.25f, 1.0f, 4.0f, 1.0f);
                break;
            }
            case "hotbarScale+": {
                this.changeNumber("hotbarScale", 0.25f, 1.0f, 4.0f, 1.0f);
                break;
            }
            case "itemScale-": {
                this.changeNumber("itemScale", -0.05f, 0.25f, 3.0f, 1.0f);
                break;
            }
            case "itemScale+": {
                this.changeNumber("itemScale", 0.05f, 0.25f, 3.0f, 1.0f);
                break;
            }
            case "itemHeight-": {
                this.changeNumber("itemHeight", -0.05f, -2.0f, 2.0f, 0.0f);
                break;
            }
            case "itemHeight+": {
                this.changeNumber("itemHeight", 0.05f, -2.0f, 2.0f, 0.0f);
                break;
            }
            case "itemX-": {
                this.changeNumber("itemX", -0.05f, -2.0f, 2.0f, 0.0f);
                break;
            }
            case "itemX+": {
                this.changeNumber("itemX", 0.05f, -2.0f, 2.0f, 0.0f);
                break;
            }
            case "swingIntensity-": {
                this.changeNumber("swingIntensity", -0.05f, 0.0f, 3.0f, 1.0f);
                break;
            }
            case "swingIntensity+": {
                this.changeNumber("swingIntensity", 0.05f, 0.0f, 3.0f, 1.0f);
                break;
            }
            case "itemScale": {
                VisualSettings.setValue("itemScale", 0.25f + 1.75f * (float)(d - (double)hit.x()) / (float)hit.w());
                break;
            }
            case "itemHeight": {
                VisualSettings.setValue("itemHeight", -0.8f + 1.6f * (float)(d - (double)hit.x()) / (float)hit.w());
                break;
            }
            case "itemX": {
                VisualSettings.setValue("itemX", -0.8f + 1.6f * (float)(d - (double)hit.x()) / (float)hit.w());
                break;
            }
            case "swingIntensity": {
                VisualSettings.setValue("swingIntensity", 2.0f * (float)(d - (double)hit.x()) / (float)hit.w());
                break;
            }
            default: {
                this.toggle(string);
            }
        }
    }

    private void changeNumber(String string, float f, float f2, float f3, float f4) {
        float f5 = VisualSettings.value(string, f4);
        float f6 = Math.min(f3, Math.max(f2, (float)Math.round((f5 + f) * 20.0f) / 20.0f));
        if (string.equals("hotbarScale")) {
            f6 = (float)Math.round(f6 * 4.0f) / 4.0f;
        }
        VisualSettings.setValue(string, f6);
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        if (SlotBinding.captureKey(keyEvent)) {
            return true;
        }
        if (GuiEnhancer.hexKey(this, keyEvent)) {
            return true;
        }
        if (GuiEnhancer.key(this, keyEvent.shortcutKey())) {
            return true;
        }
        if (RankInput.key(keyEvent.key())) {
            return true;
        }
        if (LbTickTyping.key(keyEvent.shortcutKey())) {
            return true;
        }
        if (this.capturingPeek) {
            if (keyEvent.key() > 0) {
                VisualSettings.setPeekKey(keyEvent.key());
                this.capturingPeek = false;
            }
            return true;
        }
        return super.keyPressed(keyEvent);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean bl) {
        if (SlotBinding.captureMouse(mouseButtonEvent)) {
            return true;
        }
        if (GuiEnhancer.mouse(this, mouseButtonEvent)) {
            return true;
        }
        if (mouseButtonEvent.button() != 1 && mouseButtonEvent.button() != 3) {
            return super.mouseClicked(mouseButtonEvent, bl);
        }
        for (int i = this.hits.size() - 1; i >= 0; --i) {
            Hit hit = this.hits.get(i);
            if (!hit.inside(mouseButtonEvent.x(), mouseButtonEvent.y())) continue;
            try {
                if (mouseButtonEvent.button() == 3 && hit.kind() == 0 && VisualsScreen.options(hit.id())) {
                    if (!this.expanded.add(hit.id())) {
                        this.expanded.remove(hit.id());
                    }
                } else if (mouseButtonEvent.button() == 1) {
                    this.action(hit.id(), hit, mouseButtonEvent.x());
                }
            }
            catch (Throwable throwable) {
                System.err.println("[hael9] Menu action error: " + hit.id());
                throwable.printStackTrace();
            }
            return true;
        }
        return super.mouseClicked(mouseButtonEvent, bl);
    }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        int n = this.width >= 570 ? 4 : 3;
        int n2 = (this.width - 16 - 7 * (n - 1)) / n;
        for (int i = 0; i < n; ++i) {
            int n3 = 8 + i * (n2 + 7);
            if (!(d >= (double)n3) || !(d < (double)(n3 + n2))) continue;
            this.scroll[i] = VisualsScreen.bound(this.scroll[i] - (int)Math.signum(d4) * 25, 0, this.scrollMax[i]);
            return true;
        }
        return super.mouseScrolled(d, d2, d3, d4);
    }

    static {
        VISUALS = (Feature[])ScreenExtras.extend(VISUALS, false);
        SKYBLOCK = (Feature[])ScreenExtras.extend(SKYBLOCK, true);
        SKYBLOCK = (Feature[])FeatureFilters.stripDeprecated(SKYBLOCK);
        SKYBLOCK = (Feature[])FeatureLayout.skyblock(SKYBLOCK, VISUALS);
        VISUALS = (Feature[])FeatureLayout.visuals(VISUALS);
        DUNGEONS = (Feature[])FeatureLayout19.dungeons(VISUALS);
        MISC = (Feature[])FeatureLayout19.misc(MISC);
        VISUALS = (Feature[])FeatureLayout19.without(VISUALS, "oldPlayerHeadSize");
        VISUALS = (Feature[])ChatFeatureLayout.add(VISUALS);
        DUNGEONS = (Feature[])ExtendedFeatures.dungeons(DUNGEONS);
        MISC = (Feature[])ExtendedFeatures.misc(MISC);
        VISUALS = (Feature[])ExtendedFeatures.visuals(VISUALS);
        SKYBLOCK = (Feature[])ExtendedFeatures.skyblock(SKYBLOCK);
        VISUALS = (Feature[])FeatureStrip.remove(VISUALS);
        SKYBLOCK = (Feature[])FeatureStrip.remove(SKYBLOCK);
        MISC = (Feature[])FeatureStrip.remove(MISC);
        DUNGEONS = (Feature[])FeatureStrip.remove(DUNGEONS);
    }

    private void hael9$enabledFill(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, int n3, int n4, boolean bl) {
        if (VisualSettings.get("staticEnabledColor")) {
            this.rect(guiGraphicsExtractor, n, n2, n3, n4, -1340328124);
            if (bl) {
                this.rect(guiGraphicsExtractor, n, n2, n3, n4, 1432533214);
            }
        } else {
            this.rainbow(guiGraphicsExtractor, n, n2, n3, n4, bl);
        }
    }

    @Override
    public boolean charTyped(CharacterEvent characterEvent) {
        if (LbTickTyping.character(characterEvent)) {
            return true;
        }
        if (GuiEnhancer.character(this, characterEvent)) {
            return true;
        }
        if (RankInput.character(characterEvent)) {
            return true;
        }
        return super.charTyped(characterEvent);
    }

    @Override
    public void removed() {
        GuiEnhancer.closeScreen(this);
        super.removed();
    }

    private record Hit(int x, int y, int w, int h, String id, int kind, int column) {
        boolean inside(double d, double d2) {
            return d >= (double)this.x && d < (double)(this.x + this.w) && d2 >= (double)this.y && d2 < (double)(this.y + this.h);
        }
    }

    private record Feature(String id, String label, String help) {
    }
}

