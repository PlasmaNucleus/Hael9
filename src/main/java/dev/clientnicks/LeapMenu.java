package dev.clientnicks;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A custom screen for the Spirit Leap and Infinileap menu. When the leap chest opens, the vanilla
 * chest is hidden and each teammate gets a card in one corner of the screen: Slot 1 top left,
 * Slot 2 top right, Slot 3 bottom left, Slot 4 bottom right. Each quarter of the screen is one
 * button. Teammates go to the corner of their class (Archer top left, Berserk top right, Healer
 * bottom left, Mage and Tank bottom right), and anyone left over fills the empty corners.
 *
 * <p>Classes and deaths come from the tab list ("[312] Name (Mage L)"). Leaping clicks that
 * player's head in the real chest, so the server does the teleport as usual.
 */
public final class LeapMenu {
    public static final String FEATURE = "leapMenu";
    public static final int SLOTS = 4;

    // Card size before the Size setting is applied.
    private static final int CARD_WIDTH = 156;
    private static final int HEADER = 14;
    private static final int BODY = 36;
    private static final int FOOTER = 4;
    private static final int CARD_HEIGHT = HEADER + BODY + FOOTER;
    private static final int HEAD = 24;
    /** Distance from the screen centre to the nearest card edge. */
    private static final int CENTER_GAP = 14;
    private static final float HOVER_GROW = 0.04f;
    private static final int CORNER = 6;
    private static final int CORNER_HOVER = 10;

    // The /hael9 menu palette.
    private static final int SURFACE = 0xF2101416;
    private static final int BODY_COLOR = 0xD8101416;
    private static final int HOVER = 0x16FFFFFF;
    private static final int ACCENT = 0xFF4FD8E0;
    private static final int TEXT = 0xFFE0E3E3;
    private static final int TEXT_DIM = 0xFFA9B4B5;
    private static final int OUTLINE = 0xFF4A5557;
    private static final int SHADOW = 0x18000000;
    private static final int DEAD = 0xFFFF5555;

    private static final Pattern FORMATTING = Pattern.compile("(?i)§[0-9a-fk-or]");
    /** A dungeon tab entry: "[312] [MVP+] Name ♲ (Mage L)", "(DEAD)" or "(EMPTY)". */
    private static final Pattern TAB_ENTRY =
            Pattern.compile("^\\[\\d+] (?:\\[[^\\]]+] )*(\\w{1,16})\\b.*?\\((\\w+)(?: ([IVXLC]+))?\\)$");
    private static final Pattern WORD = Pattern.compile("\\w{1,16}");

    /** Class and level remembered per player, since a dead player's entry shows "(DEAD)" instead. */
    private static final Map<String, Teammate> KNOWN = new LinkedHashMap<>();

    private static int capturing = -1;
    private static int hovered = -1;

    private LeapMenu() {
    }

    // ---- Classes and teammates ----------------------------------------------------------

    public enum DungeonClass {
        ARCHER("Archer", 0xFFFFAA00, 0, 2),
        BERSERK("Berserk", 0xFFAA0000, 1, 0),
        HEALER("Healer", 0xFFFF55FF, 2, 2),
        MAGE("Mage", 0xFF55FFFF, 3, 2),
        TANK("Tank", 0xFF00AA00, 3, 1),
        UNKNOWN("Unknown", 0xFFA9B4B5, -1, 3);

        final String label;
        final int color;
        /** The corner this class goes to first, 0 to 3. */
        final int corner;
        /** Lower goes first when two classes want the same corner. */
        final int priority;

        DungeonClass(String label, int color, int corner, int priority) {
            this.label = label;
            this.color = color;
            this.corner = corner;
            this.priority = priority;
        }

        static DungeonClass of(String name) {
            for (DungeonClass value : values()) {
                if (value != UNKNOWN && value.label.equalsIgnoreCase(name)) {
                    return value;
                }
            }
            return UNKNOWN;
        }
    }

    public record Teammate(String name, DungeonClass type, String level, boolean dead) {
    }

    private static String plain(String text) {
        return FORMATTING.matcher(text).replaceAll("").trim();
    }

    /** Reads every other player's class from the tab list, keeping the last class seen for dead players. */
    private static List<Teammate> tabTeammates(Minecraft mc) {
        ClientPacketListener connection = mc.getConnection();
        if (connection == null) {
            return List.of();
        }
        String self = mc.getUser().getName();
        List<Teammate> found = new ArrayList<>();
        Collection<PlayerInfo> players = connection.getOnlinePlayers();
        for (PlayerInfo info : players) {
            Component display = info.getTabListDisplayName();
            if (display == null) {
                continue;
            }
            Matcher matcher = TAB_ENTRY.matcher(plain(display.getString()));
            if (!matcher.find()) {
                continue;
            }
            String name = matcher.group(1);
            String state = matcher.group(2);
            if (name.equalsIgnoreCase(self) || state.equalsIgnoreCase("EMPTY")) {
                continue;
            }
            boolean dead = state.equalsIgnoreCase("DEAD");
            String key = name.toLowerCase(Locale.ROOT);
            Teammate known = KNOWN.get(key);
            Teammate teammate;
            if (dead) {
                teammate = known == null ? new Teammate(name, DungeonClass.UNKNOWN, "", true)
                        : new Teammate(name, known.type(), known.level(), true);
            } else {
                String level = matcher.group(3) == null ? "" : matcher.group(3);
                teammate = new Teammate(name, DungeonClass.of(state), level, false);
                KNOWN.put(key, teammate);
            }
            found.add(teammate);
        }
        return found;
    }

    /** The last word of a head's name, which is the player name ("[MVP+] Name" gives "Name"). */
    private static String headName(ItemStack stack) {
        String name = plain(stack.getHoverName().getString());
        int space = name.lastIndexOf(' ');
        String last = space < 0 ? name : name.substring(space + 1);
        return WORD.matcher(last).matches() ? last : null;
    }

    /** Player heads in the chest part of the menu, by lower-case player name. */
    private static Map<String, Slot> heads(AbstractContainerMenu menu) {
        Map<String, Slot> heads = new LinkedHashMap<>();
        int chestSlots = Math.max(0, menu.slots.size() - 36);
        for (int i = 0; i < chestSlots; i++) {
            Slot slot = menu.slots.get(i);
            ItemStack stack = slot.getItem();
            if (stack.isEmpty() || !stack.is(Items.PLAYER_HEAD)) {
                continue;
            }
            String name = headName(stack);
            if (name != null) {
                heads.putIfAbsent(name.toLowerCase(Locale.ROOT), slot);
            }
        }
        return heads;
    }

    /**
     * Teammates by corner (index 0 to 3, null when empty). Tab-list teammates come first; any head
     * in the chest that the tab list did not name is added as an unknown class.
     */
    static Teammate[] corners(List<Teammate> teammates) {
        List<Teammate> sorted = new ArrayList<>(teammates);
        sorted.sort((a, b) -> Integer.compare(a.type().priority, b.type().priority));
        Teammate[] result = new Teammate[SLOTS];
        List<Teammate> leftover = new ArrayList<>();
        for (Teammate teammate : sorted) {
            int corner = teammate.type().corner;
            if (corner >= 0 && result[corner] == null) {
                result[corner] = teammate;
            } else {
                leftover.add(teammate);
            }
        }
        for (int i = 0; i < SLOTS && !leftover.isEmpty(); i++) {
            if (result[i] == null) {
                result[i] = leftover.removeFirst();
            }
        }
        return result;
    }

    private static Teammate[] corners(Minecraft mc, AbstractContainerMenu menu) {
        List<Teammate> teammates = new ArrayList<>(tabTeammates(mc));
        for (Map.Entry<String, Slot> head : heads(menu).entrySet()) {
            boolean listed = teammates.stream().anyMatch(t -> t.name().equalsIgnoreCase(head.getKey()));
            if (!listed) {
                String name = headName(head.getValue().getItem());
                Teammate known = KNOWN.get(head.getKey());
                teammates.add(known != null ? known : new Teammate(name, DungeonClass.UNKNOWN, "", false));
            }
        }
        return corners(teammates);
    }

    // ---- When it is shown ---------------------------------------------------------------

    /** True when the screen is the leap chest and the feature is on. */
    public static boolean active(Object screen) {
        if (!VisualSettings.get(FEATURE) || !(screen instanceof AbstractContainerScreen<?> container)) {
            return false;
        }
        String title = plain(container.getTitle().getString());
        return title.equals("Spirit Leap") || title.equals("Teleport to Player");
    }

    // ---- Layout -------------------------------------------------------------------------

    private static float scale() {
        return AddonOptions.num("leapScale", 100, 50, 200) / 100f;
    }

    /** The quarter of the screen under a point: 0 top left, 1 top right, 2 bottom left, 3 bottom right. */
    private static int quadrant(Screen screen, double x, double y) {
        if (x < 0 || y < 0 || x >= screen.width || y >= screen.height) {
            return -1;
        }
        int column = x < screen.width / 2.0 ? 0 : 1;
        int row = y < screen.height / 2.0 ? 0 : 1;
        return row * 2 + column;
    }

    // ---- Drawing ------------------------------------------------------------------------

    /** Draws the leap menu in place of the chest. Returns false when the screen is not a leap menu. */
    public static boolean render(Screen screen, GuiGraphicsExtractor g, int mouseX, int mouseY) {
        if (!active(screen)) {
            hovered = -1;
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        AbstractContainerScreen<?> container = (AbstractContainerScreen<?>) screen;
        try {
            Teammate[] slots = corners(mc, container.getMenu());
            int w = screen.width;
            int h = screen.height;
            fill(g, 0, 0, w, h, 0x60000000);
            hovered = quadrant(screen, mouseX, mouseY);
            boolean any = false;
            for (int i = 0; i < SLOTS; i++) {
                if (slots[i] != null) {
                    any = true;
                    drawCard(g, mc, slots[i], i, w / 2, h / 2, i == hovered);
                }
            }
            if (!any) {
                drawEmpty(g, mc.font, w / 2, h / 2);
            }
        } catch (RuntimeException exception) {
            System.err.println("[hael9] Leap menu render failed");
            exception.printStackTrace();
            return false;
        }
        return true;
    }

    private static void fill(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        if (w > 0 && h > 0) {
            g.fill(x, y, x + w, y + h, color);
        }
    }

    /** A rectangle with 2px rounded corners on the top, the bottom or both, like the menu panels. */
    private static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color, boolean top, boolean bottom) {
        if (h < 4) {
            fill(g, x, y, w, h, color);
            return;
        }
        int inner = h;
        int innerY = y;
        if (top) {
            fill(g, x + 2, y, w - 4, 1, color);
            fill(g, x + 1, y + 1, w - 2, 1, color);
            inner -= 2;
            innerY += 2;
        }
        if (bottom) {
            fill(g, x + 1, y + h - 2, w - 2, 1, color);
            fill(g, x + 2, y + h - 1, w - 4, 1, color);
            inner -= 2;
        }
        fill(g, x, innerY, w, inner, color);
    }

    private static void drawCard(GuiGraphicsExtractor g, Minecraft mc, Teammate teammate, int slot, int centerX, int centerY,
                                 boolean hover) {
        boolean left = slot % 2 == 0;
        boolean top = slot < 2;
        float scale = scale() * (hover ? 1 + HOVER_GROW : 1);
        // Anchor at the card corner nearest the screen centre and grow away from it.
        float anchorX = left ? centerX - CENTER_GAP : centerX + CENTER_GAP;
        float anchorY = top ? centerY - CENTER_GAP : centerY + CENTER_GAP;
        int x = left ? -CARD_WIDTH : 0;
        int y = top ? -CARD_HEIGHT : 0;
        Font font = mc.font;

        g.pose().pushMatrix();
        try {
            g.pose().translate(anchorX, anchorY);
            g.pose().scale(scale, scale);

            for (int s = 1; s <= 3; s++) {
                rounded(g, x - s, y - s + 1, CARD_WIDTH + s * 2, CARD_HEIGHT + s * 2, SHADOW, true, true);
            }

            // Header: class name and the slot's key, like a menu panel title.
            rounded(g, x, y, CARD_WIDTH, HEADER, SURFACE, true, false);
            String title = teammate.type() == DungeonClass.UNKNOWN ? "PLAYER" : teammate.type().label.toUpperCase(Locale.ROOT);
            g.text(font, title, x + (CARD_WIDTH - font.width(title)) / 2, y + 3, teammate.dead() ? TEXT_DIM : TEXT, false);
            String key = "S" + (slot + 1);
            String bound = keyLabel(slot);
            if (!bound.isEmpty()) {
                key = bound;
            }
            g.text(font, key, x + CARD_WIDTH - 6 - font.width(key), y + 3, TEXT_DIM, false);

            // Body: head, name and class line.
            int bodyY = y + HEADER;
            fill(g, x, bodyY, CARD_WIDTH, BODY, BODY_COLOR);
            if (hover) {
                fill(g, x, bodyY, CARD_WIDTH, BODY, HOVER);
            }
            fill(g, x, bodyY, 1, BODY, teammate.dead() ? DEAD : teammate.type().color);

            int headX = x + 7;
            int headY = bodyY + (BODY - HEAD) / 2;
            drawFace(g, mc, teammate.name(), headX, headY);
            if (teammate.dead()) {
                fill(g, headX, headY, HEAD, HEAD, 0x90300000);
            }

            int textX = headX + HEAD + 7;
            int maxText = CARD_WIDTH - (textX - x) - 6;
            g.text(font, fit(font, teammate.name(), maxText), textX, bodyY + 8, teammate.dead() ? TEXT_DIM : TEXT, false);
            String line;
            int lineColor;
            if (teammate.dead()) {
                line = "DEAD";
                lineColor = DEAD;
            } else if (teammate.type() == DungeonClass.UNKNOWN) {
                line = "Class unknown";
                lineColor = TEXT_DIM;
            } else {
                line = teammate.type().label + (teammate.level().isEmpty() ? "" : " " + teammate.level());
                lineColor = teammate.type().color;
            }
            g.text(font, fit(font, line, maxText), textX, bodyY + 20, lineColor, false);

            rounded(g, x, bodyY + BODY, CARD_WIDTH, FOOTER, SURFACE, false, true);

            drawCorners(g, x, y, CARD_WIDTH, CARD_HEIGHT, hover);
        } finally {
            g.pose().popMatrix();
        }
    }

    private static void drawFace(GuiGraphicsExtractor g, Minecraft mc, String name, int x, int y) {
        ClientPacketListener connection = mc.getConnection();
        PlayerInfo info = connection == null ? null : connection.getPlayerInfo(name);
        if (info == null) {
            fill(g, x, y, HEAD, HEAD, 0xFF1C2123);
            fill(g, x, y, HEAD, 1, OUTLINE);
            fill(g, x, y + HEAD - 1, HEAD, 1, OUTLINE);
            fill(g, x, y, 1, HEAD, OUTLINE);
            fill(g, x + HEAD - 1, y, 1, HEAD, OUTLINE);
            String mark = "?";
            g.text(mc.font, mark, x + (HEAD - mc.font.width(mark)) / 2, y + (HEAD - 8) / 2, TEXT_DIM, false);
            return;
        }
        PlayerFaceExtractor.extractRenderState(g, info.getSkin(), x, y, HEAD);
    }

    /**
     * Corner brackets just outside the card, in the menu's cyan, or animated rainbow when
     * Polychromatic Corners is on. They grow a little on the hovered card.
     */
    private static void drawCorners(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean hover) {
        int length = hover ? CORNER_HOVER : CORNER;
        int left = x - 2;
        int top = y - 2;
        int right = x + w + 1;
        int bottom = y + h + 1;
        boolean rainbow = AddonOptions.yes("leapRainbowCorners");
        long now = System.currentTimeMillis();
        // Walk each bracket pixel by pixel so the rainbow flows around the card.
        int perimeter = 2 * (w + h + 6);
        int[][] corners = {{left, top, 1, 1}, {right, top, -1, 1}, {left, bottom, 1, -1}, {right, bottom, -1, -1}};
        for (int[] corner : corners) {
            int cx = corner[0];
            int cy = corner[1];
            for (int i = 0; i < length; i++) {
                int hx = cx + corner[2] * i;
                int vy = cy + corner[3] * i;
                fill(g, hx, cy, 1, 1, cornerColor(rainbow, now, hx - left + (cy - top), perimeter, hover));
                if (i > 0) {
                    fill(g, cx, vy, 1, 1, cornerColor(rainbow, now, cx - left + (vy - top), perimeter, hover));
                }
            }
        }
    }

    private static int cornerColor(boolean rainbow, long now, int position, int perimeter, boolean hover) {
        if (!rainbow) {
            return hover ? 0xFFFFFFFF : ACCENT;
        }
        // One full colour cycle around the card (the cycle is 4000 ms and each offset unit is 15 ms).
        float offset = position * (Rainbow.CYCLE_MS / 15f) / Math.max(1, perimeter);
        return 0xFF000000 | Rainbow.color(now, NickManager.speed, NickManager.saturation, offset, 0);
    }

    private static void drawEmpty(GuiGraphicsExtractor g, Font font, int centerX, int centerY) {
        String text = "No teammates to leap to";
        int w = font.width(text) + 16;
        int h = 20;
        int x = centerX - w / 2;
        int y = centerY - h / 2;
        rounded(g, x, y, w, h, SURFACE, true, true);
        g.text(font, text, x + 8, y + 6, TEXT_DIM, false);
    }

    private static String fit(Font font, String text, int maxWidth) {
        String out = text;
        while (out.length() > 3 && font.width(out) > maxWidth) {
            out = out.substring(0, out.length() - 2) + "…";
        }
        return out;
    }

    // ---- Leaping ------------------------------------------------------------------------

    /** Leaps to the teammate in a corner by clicking their head in the real chest. */
    private static void leap(AbstractContainerScreen<?> screen, int corner) {
        Minecraft mc = Minecraft.getInstance();
        if (corner < 0 || corner >= SLOTS || mc.player == null || mc.gameMode == null) {
            return;
        }
        AbstractContainerMenu menu = screen.getMenu();
        Teammate teammate = corners(mc, menu)[corner];
        if (teammate == null || teammate.dead()) {
            return;
        }
        Slot slot = heads(menu).get(teammate.name().toLowerCase(Locale.ROOT));
        if (slot == null) {
            return;
        }
        mc.gameMode.handleContainerInput(menu.containerId, slot.index, 0, ContainerInput.PICKUP, mc.player);
    }

    /** Any click on the leap menu leaps to the teammate in that quarter of the screen. */
    public static boolean mouse(Object screen, MouseButtonEvent event) {
        if (!active(screen)) {
            return false;
        }
        AbstractContainerScreen<?> container = (AbstractContainerScreen<?>) screen;
        leap(container, quadrant(container, event.x(), event.y()));
        return true;
    }

    /**
     * Slot keys leap to that corner. Escape and the inventory key still close the menu; every
     * other key is swallowed so it can't act on the hidden chest slots.
     */
    public static boolean key(Object screen, KeyEvent event) {
        if (!active(screen)) {
            return false;
        }
        int pressed = event.key();
        for (int i = 0; i < SLOTS; i++) {
            if (pressed > 0 && pressed == boundKey(i)) {
                leap((AbstractContainerScreen<?>) screen, i);
                return true;
            }
        }
        if (UiTextInput.escape(event.shortcutKey()) || Minecraft.getInstance().options.keyInventory.matches(event)) {
            return false;
        }
        return true;
    }

    // ---- Slot keys ----------------------------------------------------------------------

    private static String keyOption(int slot) {
        return "leapKey" + (slot + 1);
    }

    /** The key code for a slot, or -1 when unbound. */
    public static int boundKey(int slot) {
        return AddonOptions.num(keyOption(slot), InputConstants.KEY_1 + slot, -1, 511);
    }

    public static String keyLabel(int slot) {
        int key = boundKey(slot);
        return key < 0 ? "" : InputConstants.Type.KEYBOARD.getOrCreate(key).getDisplayName().getString();
    }

    /** The corner a slot sits in, for tooltips. */
    public static String cornerName(int slot) {
        return switch (slot) {
            case 0 -> "top left";
            case 1 -> "top right";
            case 2 -> "bottom left";
            default -> "bottom right";
        };
    }

    /** The text of a slot's key button in the /hael9 menu. */
    public static String buttonText(int slot) {
        String key = capturing == slot ? "Press a key..." : keyLabel(slot).isEmpty() ? "None" : keyLabel(slot);
        return "Slot " + (slot + 1) + ": " + key;
    }

    public static void beginCapture(int slot) {
        capturing = slot;
    }

    public static void cancelCapture() {
        capturing = -1;
    }

    /** Sets the key being captured. Escape cancels; Backspace or Delete unbinds the slot. */
    public static boolean captureKey(KeyEvent event) {
        if (capturing < 0) {
            return false;
        }
        int logical = event.shortcutKey();
        if (UiTextInput.backspace(logical) || UiTextInput.delete(logical)) {
            AddonOptions.set(keyOption(capturing), "-1");
        } else if (!UiTextInput.escape(logical) && event.key() > 0 && event.key() < 512) {
            AddonOptions.set(keyOption(capturing), Integer.toString(event.key()));
        }
        capturing = -1;
        return true;
    }

    /** Forgets remembered classes, for a new dungeon run. */
    public static void reset() {
        KNOWN.clear();
        hovered = -1;
    }
}
