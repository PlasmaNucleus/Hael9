package dev.clientnicks;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/**
 * Tracks dungeon room completion from the Hypixel dungeon map (the filled map in hotbar slot 9),
 * so Room Alerts works without any other mod.
 *
 * <p>The map draws each 32x32-block room as a square tile of {@code tileSize} pixels with a
 * 4-pixel gap between tiles. Tiles of one large room are joined by connector pixels in the room
 * colour; doors between different rooms only fill the middle of a gap. A completed room shows a
 * white checkmark (cleared) or a green one (all secrets found) on top of its tile.
 */
public final class DungeonMapRooms {
    private static final int MAP_SIZE = 128;
    private static final int GAP = 4;
    private static final int GRID = 6;
    /** World coordinate of the north-west corner of the dungeon room grid. */
    private static final int WORLD_ORIGIN = -200;
    private static final int ROOM_BLOCKS = 32;
    private static final int MAP_SLOT = 8;

    // Hypixel dungeon map palette indices.
    private static final int ENTRANCE = 30;
    private static final int NORMAL = 63;
    private static final int TRAP = 62;
    private static final int MINIBOSS = 74;
    private static final int CHECK_WHITE = 34;
    private static final int CHECK_GREEN = 30;
    private static final int CHECK_FAILED = 18;
    /** A checkmark icon covers several pixels; fewer than this is treated as noise. */
    private static final int MIN_CHECK_PIXELS = 3;

    private static int tileSize;
    private static int originX;
    private static int originY;
    private static boolean calibrated;
    private static String currentRoom = "";
    private static final Map<String, String> lastStates = new HashMap<>();

    private DungeonMapRooms() {
    }

    public static synchronized void reset() {
        calibrated = false;
        currentRoom = "";
        lastStates.clear();
    }

    public static synchronized void tick() {
        if (!VisualSettings.get("roomAlerts") || !SkyblockContext.isDungeon()) {
            if (!currentRoom.isEmpty()) {
                reset();
                RoomNotice.reset();
            }
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        ItemStack stack = player.getInventory().getItem(MAP_SLOT);
        if (!(stack.getItem() instanceof MapItem)) {
            return;
        }
        MapItemSavedData data = MapItem.getSavedData(stack, mc.level);
        if (data == null || data.colors == null || data.colors.length < MAP_SIZE * MAP_SIZE) {
            return;
        }
        byte[] colors = data.colors;
        if (!calibrated && !calibrate(colors)) {
            return;
        }
        int cellX = Math.floorDiv((int) Math.floor(player.getX()) - WORLD_ORIGIN, ROOM_BLOCKS);
        int cellZ = Math.floorDiv((int) Math.floor(player.getZ()) - WORLD_ORIGIN, ROOM_BLOCKS);
        if (cellX < 0 || cellZ < 0 || cellX >= GRID || cellZ >= GRID) {
            return;
        }
        int roomColor = color(colors, tileX(cellX) + 1, tileY(cellZ) + 1);
        if (roomColor != NORMAL && roomColor != TRAP && roomColor != MINIBOSS) {
            leaveRoom();
            return;
        }
        Room room = flood(colors, cellX, cellZ, roomColor);
        String state = room.state(colors);
        String previous = lastStates.put(room.key, state);
        if (!room.key.equals(currentRoom)) {
            currentRoom = room.key;
            RoomNotice.enter(room.key, state);
            return;
        }
        if (previous != null && !previous.equals(state)) {
            // The map has no secret count. A room that skips the white check and turns green
            // straight away is reported as cleared, which is also what happens with no secrets.
            int secrets = previous.equals("CLEARED") ? 1 : 0;
            RoomNotice.transition(room.key, previous, state, secrets);
        }
    }

    private static void leaveRoom() {
        if (!currentRoom.isEmpty()) {
            currentRoom = "";
            RoomNotice.reset();
        }
    }

    /**
     * Finds the green entrance tile to learn the tile size, then works out where room (0, 0) sits on
     * the map. The column and row of world cell 0 are fixed for the Entrance and F1 to F3.
     */
    private static boolean calibrate(byte[] colors) {
        for (int y = 0; y < MAP_SIZE; y++) {
            for (int x = 0; x < MAP_SIZE; x++) {
                if (color(colors, x, y) != ENTRANCE || (x > 0 && color(colors, x - 1, y) == ENTRANCE)) {
                    continue;
                }
                int run = 0;
                while (x + run < MAP_SIZE && color(colors, x + run, y) == ENTRANCE) {
                    run++;
                }
                if (run == 16 || run == 18) {
                    int floor = SkyblockContext.dungeonFloor();
                    if (floor < 0) {
                        return false; // The sidebar hasn't named the floor yet; try again next tick.
                    }
                    tileSize = run;
                    // Small dungeons are centred on the map, so their first column and row are
                    // not where the entrance's position alone suggests.
                    switch (floor) {
                        case 0 -> { originX = 22; originY = 22; }
                        case 1 -> { originX = 22; originY = 11; }
                        case 2, 3 -> { originX = 11; originY = 11; }
                        default -> { originX = x % (run + GAP); originY = y % (run + GAP); }
                    }
                    calibrated = true;
                    return true;
                }
            }
        }
        return false;
    }

    private static int tileX(int cell) {
        return originX + cell * (tileSize + GAP);
    }

    private static int tileY(int cell) {
        return originY + cell * (tileSize + GAP);
    }

    private static int color(byte[] colors, int x, int y) {
        if (x < 0 || y < 0 || x >= MAP_SIZE || y >= MAP_SIZE) {
            return 0;
        }
        return colors[x + y * MAP_SIZE] & 0xFF;
    }

    /**
     * Collects every tile joined to the start tile. A connector fills the gap near the tile's edge,
     * so the gap is sampled one pixel in from a corner, away from where doors sit.
     */
    private static Room flood(byte[] colors, int startX, int startZ, int roomColor) {
        boolean[][] seen = new boolean[GRID][GRID];
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{startX, startZ});
        seen[startX][startZ] = true;
        Room room = new Room();
        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            room.add(cell[0], cell[1]);
            int left = tileX(cell[0]);
            int top = tileY(cell[1]);
            int[][] steps = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] step : steps) {
                int nx = cell[0] + step[0];
                int nz = cell[1] + step[1];
                if (nx < 0 || nz < 0 || nx >= GRID || nz >= GRID || seen[nx][nz]) {
                    continue;
                }
                int gapX = step[0] == 1 ? left + tileSize + 1 : step[0] == -1 ? left - 2 : left + 1;
                int gapY = step[1] == 1 ? top + tileSize + 1 : step[1] == -1 ? top - 2 : top + 1;
                if (color(colors, gapX, gapY) == roomColor) {
                    seen[nx][nz] = true;
                    queue.add(new int[]{nx, nz});
                }
            }
        }
        return room;
    }

    private static final class Room {
        private final boolean[][] cells = new boolean[GRID][GRID];
        private int minX = GRID;
        private int minZ = GRID;
        private String key = "";

        void add(int x, int z) {
            cells[x][z] = true;
            minX = Math.min(minX, x);
            minZ = Math.min(minZ, z);
            key = "room@" + minX + "," + minZ;
        }

        private boolean has(int x, int z) {
            return x >= 0 && z >= 0 && x < GRID && z < GRID && cells[x][z];
        }

        /**
         * Counts checkmark pixels on the room's own tiles and the connectors between them, so a
         * neighbouring room's checkmark inside an L-shaped room's bounding box is never counted.
         */
        String state(byte[] colors) {
            int[] counts = new int[3];
            for (int x = 0; x < GRID; x++) {
                for (int z = 0; z < GRID; z++) {
                    if (!cells[x][z]) {
                        continue;
                    }
                    int left = tileX(x);
                    int top = tileY(z);
                    count(colors, counts, left, top, tileSize, tileSize);
                    if (has(x + 1, z)) {
                        count(colors, counts, left + tileSize, top, GAP, tileSize);
                    }
                    if (has(x, z + 1)) {
                        count(colors, counts, left, top + tileSize, tileSize, GAP);
                    }
                    if (has(x + 1, z) && has(x, z + 1) && has(x + 1, z + 1)) {
                        count(colors, counts, left + tileSize, top + tileSize, GAP, GAP);
                    }
                }
            }
            if (counts[2] >= MIN_CHECK_PIXELS) {
                return "FAILED";
            }
            if (counts[1] >= MIN_CHECK_PIXELS) {
                return "GREEN";
            }
            if (counts[0] >= MIN_CHECK_PIXELS) {
                return "CLEARED";
            }
            return "DISCOVERED";
        }

        private static void count(byte[] colors, int[] counts, int left, int top, int width, int height) {
            for (int y = top; y < top + height; y++) {
                for (int x = left; x < left + width; x++) {
                    switch (color(colors, x, y)) {
                        case CHECK_WHITE -> counts[0]++;
                        case CHECK_GREEN -> counts[1]++;
                        case CHECK_FAILED -> counts[2]++;
                        default -> {
                        }
                    }
                }
            }
        }
    }
}
