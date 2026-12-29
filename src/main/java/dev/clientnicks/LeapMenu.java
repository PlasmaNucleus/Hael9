package dev.clientnicks;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Arrays;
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
 * chest is hidden and each teammate gets a button in one corner of the screen: Slot 1 top left,
 * Slot 2 top right, Slot 3 bottom left, Slot 4 bottom right. Each quarter of the screen is one
 * button. Teammates go to the corner of their class (Archer top left, Berserk top right, Healer
 * bottom left, Mage and Tank bottom right), and anyone left over fills the empty corners.
 *
 * <p>Classes and deaths come from the tab list ("[312] Name (Mage L)"). Leaping clicks that
 * player's head in the real chest, so the server does the teleport as usual.
 *
 * <p>The buttons' shapes are drawn with {@link PixelShapes} at real pixel size so their rounded
 * corners stay smooth. Text is always drawn at the game's normal size, never scaled.
 */
public final class LeapMenu {
    public static final String FEATURE = "leapMenu";
    public static final int SLOTS = 4;
    /** Chroma Edge. Saved under the name of the option it replaced, Polychromatic Corners. */
    private static final String CHROMA_EDGE = "leapRainbowCorners";
    private static final String SHOW_CLASS = "leapShowClass";

    // Button size at 100%, in GUI pixels.
    private static final int CARD_WIDTH = 200;
    private static final int HEADER = MenuCard.HEADER;
    private static final int BODY = 46;
    private static final int FACE = 32;
    private static final int PADDING = MenuCard.PADDING;
    /** Distance from the screen centre to the nearest button edge. */
    private static final int CENTER_GAP = 12;
    private static final int SCREEN_MARGIN = 4;
    /** How far a hovered button grows outwards, in GUI pixels. */
    private static final float HOVER_GROW = 2f;
    private static final float HOVER_MS = 140f;

    private static final int TEXT = MenuCard.TEXT;
    private static final int TEXT_DIM = MenuCard.TEXT_DIM;
    private static final int OUTLINE = MenuCard.OUTLINE;
    private static final int DEAD = 0xFFFF5555;

    private static final Pattern FORMATTING = Pattern.compile("(?i)§[0-9a-fk-or]");
    /** A dungeon tab entry: "[312] [MVP+] Name ♲ (Mage L)", "(DEAD)" or "(EMPTY)". */
    private static final Pattern TAB_ENTRY =
            Pattern.compile("^\\[\\d+] (?:\\[[^\\]]+] )*(\\w{1,16})\\b.*?\\((\\w+)(?: [IVXLC]+)?\\)$");
    /** Hypixel's answer to a leap that worked. */
    private static final Pattern LEAPED = Pattern.compile("^You have teleported to (\\w{1,16})!$");
    /** How long after a click its leap can still be confirmed. */
    private static final long LEAP_NANOS = 5_000_000_000L;
    private static final Pattern WORD = Pattern.compile("\\w{1,16}");

    /** Class remembered per player (lower-case name), since a dead player's entry shows "(DEAD)" instead. */
    private static final Map<String, DungeonClass> KNOWN = new LinkedHashMap<>();

    private static final float[] HOVER_PROGRESS = new float[SLOTS];
    private static Object animatedScreen;
    private static long lastFrame;
    /** Who was last clicked, until the server confirms the leap, and when that was. */
    private static String leapingTo;
    private static long leapedAt;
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

    public record Teammate(String name, DungeonClass type, boolean dead) {
    }

    private static String plain(String text) {
        return FORMATTING.matcher(text).replaceAll("").trim();
    }

    /** Your own class from the tab list. While you are dead this is the last one seen, or UNKNOWN. */
    public static DungeonClass ownClass() {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener connection = mc.getConnection();
        if (connection == null) {
            return DungeonClass.UNKNOWN;
        }
        String self = mc.getUser().getName();
        String key = self.toLowerCase(Locale.ROOT);
        for (PlayerInfo info : connection.getOnlinePlayers()) {
            Component display = info.getTabListDisplayName();
            Matcher matcher = display == null ? null : TAB_ENTRY.matcher(plain(display.getString()));
            if (matcher != null && matcher.find() && matcher.group(1).equalsIgnoreCase(self)) {
                DungeonClass type = DungeonClass.of(matcher.group(2));
                if (type != DungeonClass.UNKNOWN) {
                    KNOWN.put(key, type);
                }
                break;
            }
        }
        return KNOWN.getOrDefault(key, DungeonClass.UNKNOWN);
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
            String key = name.toLowerCase(Locale.ROOT);
            if (state.equalsIgnoreCase("DEAD")) {
                found.add(new Teammate(name, KNOWN.getOrDefault(key, DungeonClass.UNKNOWN), true));
            } else {
                DungeonClass type = DungeonClass.of(state);
                KNOWN.put(key, type);
                found.add(new Teammate(name, type, false));
            }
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

    /** Teammates by corner (index 0 to 3, null when empty), placed by class as described above. */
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

    /**
     * Tab-list teammates, plus any head in the chest that the tab list did not name (with the
     * class remembered for it, if any), by corner.
     */
    private static Teammate[] corners(Minecraft mc, AbstractContainerMenu menu) {
        List<Teammate> teammates = new ArrayList<>(tabTeammates(mc));
        for (Map.Entry<String, Slot> head : heads(menu).entrySet()) {
            boolean listed = teammates.stream().anyMatch(t -> t.name().equalsIgnoreCase(head.getKey()));
            if (!listed) {
                String name = headName(head.getValue().getItem());
                teammates.add(new Teammate(name, KNOWN.getOrDefault(head.getKey(), DungeonClass.UNKNOWN), false));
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

    /** A button's size in GUI pixels: its width, the height of its middle part and footer, its corner radius, and the face size. */
    private record Layout(int width, int body, int footer, int radius, int face) {
        int height() {
            return HEADER + body + footer;
        }
    }

    /** How round the corners are, in GUI pixels. */
    private static int radius() {
        return AddonOptions.num("leapSmoothness", MenuCard.RADIUS, 0, 15);
    }

    private static int boxColor() {
        return AddonOptions.color("leapBoxColor", MenuCard.BODY);
    }

    /** The button size from the Menu Scale setting, shrunk if needed so four buttons fit on screen. */
    private static Layout layout(int screenWidth, int screenHeight) {
        float size = AddonOptions.num("leapScale", 100, 50, 200) / 100f;
        int width = Math.round(CARD_WIDTH * size);
        int radius = radius();
        // Tall enough for the whole curve of its corners.
        int footer = Math.max(MenuCard.FOOTER, radius);
        int body = Math.max(26, Math.round(BODY * size));
        int maxWidth = screenWidth / 2 - CENTER_GAP - SCREEN_MARGIN;
        int maxBody = screenHeight / 2 - CENTER_GAP - SCREEN_MARGIN - HEADER - footer;
        width = Math.max(60, Math.min(width, maxWidth));
        body = Math.max(18, Math.min(body, maxBody));
        int face = Math.max(8, Math.min(body - 10, Math.round(FACE * size)));
        return new Layout(width, body, footer, radius, face);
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

    /** Eases each button's hover amount towards 1 while hovered and back to 0 after. */
    private static void animateHover(Object screen) {
        long now = System.currentTimeMillis();
        if (screen != animatedScreen) {
            animatedScreen = screen;
            Arrays.fill(HOVER_PROGRESS, 0f);
            lastFrame = now;
        }
        float step = Math.min(1f, (now - lastFrame) / HOVER_MS);
        lastFrame = now;
        for (int i = 0; i < SLOTS; i++) {
            float target = i == hovered ? 1f : 0f;
            float value = HOVER_PROGRESS[i];
            HOVER_PROGRESS[i] = value < target ? Math.min(target, value + step) : Math.max(target, value - step);
        }
    }

    private static float hoverAmount(int slot) {
        float value = HOVER_PROGRESS[slot];
        return value * value * (3 - 2 * value);
    }

    // ---- Drawing ------------------------------------------------------------------------

    /** Draws the leap menu in place of the chest. Returns false when the screen is not a leap menu. */
    public static boolean render(Screen screen, GuiGraphicsExtractor g, int mouseX, int mouseY) {
        if (!active(screen)) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        AbstractContainerScreen<?> container = (AbstractContainerScreen<?>) screen;
        try {
            Teammate[] slots = corners(mc, container.getMenu());
            int w = screen.width;
            int h = screen.height;
            g.fill(0, 0, w, h, 0x60000000);
            hovered = quadrant(screen, mouseX, mouseY);
            animateHover(screen);
            Layout layout = layout(w, h);
            int scale = PixelShapes.scale();
            boolean any = false;
            for (int i = 0; i < SLOTS; i++) {
                if (slots[i] != null) {
                    any = true;
                    drawCard(g, mc, slots[i], i, layout, w / 2, h / 2, hoverAmount(i), scale);
                }
            }
            if (!any) {
                drawEmpty(g, mc.font, w / 2, h / 2, scale);
            }
        } catch (RuntimeException exception) {
            System.err.println("[hael9] Leap menu render failed");
            exception.printStackTrace();
            return false;
        }
        return true;
    }

    private static void drawCard(GuiGraphicsExtractor g, Minecraft mc, Teammate teammate, int slot, Layout layout,
                                 int centerX, int centerY, float hover, int scale) {
        boolean left = slot % 2 == 0;
        boolean top = slot < 2;
        int w = layout.width();
        int x0 = left ? centerX - CENTER_GAP - w : centerX + CENTER_GAP;
        int y0 = top ? centerY - CENTER_GAP - layout.height() : centerY + CENTER_GAP;
        int x1 = x0 + w;
        int y1 = y0 + layout.height();
        int bodyTop = (y0 + HEADER) * scale;
        int bodyBottom = (y1 - layout.footer()) * scale;

        // The button, in real pixels. It grows away from the screen centre while hovered.
        int grow = Math.round(hover * HOVER_GROW * scale);
        int px0 = x0 * scale - (left ? grow : 0);
        int px1 = x1 * scale + (left ? 0 : grow);
        int py0 = y0 * scale - (top ? grow : 0);
        int py1 = y1 * scale + (top ? 0 : grow);
        // The edge is an animated rainbow with Chroma Edge, otherwise grey turning cyan on hover.
        boolean chroma = AddonOptions.yes(CHROMA_EDGE);
        int color = boxColor();
        int surface = MenuCard.surface(color);
        if (AddonOptions.yes("leapUniform")) {
            // Without a header and footer the body fills the whole button, and lights up as a whole too.
            color = surface;
            bodyTop = py0;
            bodyBottom = py1;
        }
        MenuCard.Look look = new MenuCard.Look(surface, color,
                MenuCard.edge(chroma, PixelShapes.blend(OUTLINE, MenuCard.ACCENT, hover)), chroma);
        PixelShapes.begin(g, scale);
        try {
            MenuCard.draw(g::fill, new MenuCard.Box(px0, py0, px1, py1, bodyTop, bodyBottom, layout.radius() * scale), look, hover, scale);
        } finally {
            PixelShapes.end(g);
        }

        // Text and face at normal GUI size.
        Font font = mc.font;
        boolean showClass = AddonOptions.yes(SHOW_CLASS) && teammate.type() != DungeonClass.UNKNOWN;
        boolean dead = teammate.dead();
        int titleY = y0 + (HEADER - 8) / 2 + 1;
        String key = keyLabel(slot);
        int keyWidth = key.isEmpty() ? 0 : font.width(key) + PADDING;
        String title = fit(font, showClass ? teammate.type().label.toUpperCase(Locale.ROOT) : "SLOT " + (slot + 1),
                w - 2 * keyWidth - 2 * PADDING);
        g.text(font, title, x0 + (w - font.width(title)) / 2, titleY, dead ? TEXT_DIM : TEXT, false);
        if (!key.isEmpty()) {
            g.text(font, key, x1 - PADDING - font.width(key), titleY, TEXT_DIM, false);
        }

        int face = layout.face();
        int faceX = x0 + PADDING;
        int faceY = y0 + HEADER + (layout.body() - face) / 2;
        drawFace(g, mc, teammate.name(), faceX, faceY, face);
        if (dead) {
            g.fill(faceX, faceY, faceX + face, faceY + face, 0x90300000);
        }

        int textX = faceX + face + PADDING;
        int maxText = x1 - PADDING - textX;
        String second = dead ? "DEAD" : showClass ? teammate.type().label : null;
        int textY = y0 + HEADER + (layout.body() - (second == null ? 8 : 20)) / 2;
        g.text(font, fit(font, teammate.name(), maxText), textX, textY, dead ? TEXT_DIM : TEXT, false);
        if (second != null) {
            g.text(font, fit(font, second, maxText), textX, textY + 12, dead ? DEAD : teammate.type().color, false);
        }
    }

    private static void drawFace(GuiGraphicsExtractor g, Minecraft mc, String name, int x, int y, int size) {
        ClientPacketListener connection = mc.getConnection();
        PlayerInfo info = connection == null ? null : connection.getPlayerInfo(name);
        if (info == null) {
            g.fill(x, y, x + size, y + size, 0xFF1C2123);
            g.fill(x, y, x + size, y + 1, OUTLINE);
            g.fill(x, y + size - 1, x + size, y + size, OUTLINE);
            g.fill(x, y, x + 1, y + size, OUTLINE);
            g.fill(x + size - 1, y, x + size, y + size, OUTLINE);
            String mark = "?";
            g.text(mc.font, mark, x + (size - mc.font.width(mark)) / 2, y + (size - 8) / 2, TEXT_DIM, false);
            return;
        }
        PlayerFaceExtractor.extractRenderState(g, info.getSkin(), x, y, size);
    }

    private static void drawEmpty(GuiGraphicsExtractor g, Font font, int centerX, int centerY, int scale) {
        String text = "No teammates to leap to";
        int w = font.width(text) + 2 * PADDING + 4;
        int h = 22;
        int radius = radius() * scale;
        int x = centerX - w / 2;
        int y = centerY - h / 2;
        PixelShapes.begin(g, scale);
        try {
            PixelShapes.fill(g::fill, x * scale, y * scale, (x + w) * scale, (y + h) * scale, radius, true, true, MenuCard.surface(boxColor()), 1);
            PixelShapes.outline(g::fill, x * scale, y * scale, (x + w) * scale, (y + h) * scale, radius, scale,
                    position -> OUTLINE, Integer.MAX_VALUE);
        } finally {
            PixelShapes.end(g);
        }
        g.text(font, text, x + (w - font.width(text)) / 2, y + (h - 8) / 2, TEXT_DIM, false);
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
        leapingTo = teammate.name();
        leapedAt = System.nanoTime();
    }

    /** Announce Leap: tells the party who you leaped to, once Hypixel says that the leap worked. */
    public static void onChat(Component message) {
        if (leapingTo == null) {
            return;
        }
        Matcher matcher = LEAPED.matcher(plain(message.getString()));
        if (!matcher.matches() || !matcher.group(1).equalsIgnoreCase(leapingTo)) {
            return;
        }
        leapingTo = null;
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null && System.nanoTime() - leapedAt < LEAP_NANOS && AddonOptions.yes("leapAnnounce")) {
            connection.sendCommand("pc Leaped To " + matcher.group(1));
        }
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

    /** The key code for a slot, or -1 when unbound. A slot that was never set has no saved code and uses 1 to 4. */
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
        leapingTo = null;
        hovered = -1;
        animatedScreen = null;
    }
}
