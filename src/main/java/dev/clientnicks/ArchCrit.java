package dev.clientnicks;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Arch Crit: boxes the wither skeletons your arrows hit in phase 1 (Maxor) and 2 (Storm) of Floor 7, as Archer.
 *
 * <p>A mob takes damage when the server says so, or when one of Hypixel's damage numbers (a name-tag armour
 * stand such as "✧1,234✧") appears at it. Neither reliably says who did it, so damage counts as yours when
 * you aimed at the mob with a bow shortly before. Archer's arrows bounce, so mobs damaged at about the same
 * time close to one of those count too, and so do mobs close to them. A box stays until its mob dies.
 */
public final class ArchCrit {
    public static final String FEATURE = "archCrit";
    public static final String COLOR = "archCritColor";
    private static final String PHASE = "archCritPhase";

    private static final String MAXOR_STARTED = "[BOSS] Maxor: WELL! WELL! WELL! LOOK WHO'S HERE!";
    private static final String GOLDOR_STARTED = "[BOSS] Goldor: Who dares trespass into my domain?";
    private static final Pattern FORMATTING = Pattern.compile("(?i)§[0-9a-fk-or]");
    /** A damage number, also when another mod has shortened it to something like 1.2M. */
    private static final Pattern DAMAGE = Pattern.compile("[^\\w\\s]*\\d[\\d.,]*[kKmMbB]?[^\\w\\s]*");

    /** How long after a shot its arrows can still hit: their flight plus the ping. */
    private static final int SHOT_TICKS = 30;
    /** How far apart in time the hits of one bouncing arrow can be. */
    private static final int BOUNCE_TICKS = 10;
    private static final double BOUNCE_BLOCKS = 3;
    /** How far a mob may be from your aim: a little up close, more far away because arrows spread and drop. */
    private static final double AIM_MARGIN = 1.5;
    private static final double AIM_SPREAD = 0.1;
    /** How far from a mob its damage numbers appear. */
    private static final double NUMBER_BLOCKS = 1.5;
    private static final int CLASS_TICKS = 20;
    private static final int MAX_LOG_LINES = 200;

    /** The phases to choose from. */
    private enum Choice {
        BOTH("Both"), P1("P1"), P2("P2");

        final String label;

        Choice(String label) {
            this.label = label;
        }

        static Choice chosen() {
            String saved = AddonOptions.get(PHASE);
            for (Choice choice : values()) {
                if (choice.label.equals(saved)) {
                    return choice;
                }
            }
            return BOTH;
        }
    }

    private record Shot(int tick, Vec3 eye, Vec3 look) {
    }

    /** Damage a mob took. {@code cause} is the entity the server blames, or -1 if it did not say. */
    private record Damage(Entity mob, int tick, int cause, String source) {
    }

    /** A boxed mob, with the tick of the aimed hit that it, or the arrow that bounced to it, came from. */
    private record Hit(Entity mob, int tick) {
    }

    // Chat, packets, clicks, ticks and drawing all run on the client thread.
    /** 1 or 2 during those phases, otherwise 0. */
    private static int phase;
    private static boolean archer;
    private static int ticks;
    private static int logLines;
    private static final Deque<Shot> shots = new ArrayDeque<>();
    /** Damage from packets that the next tick looks at. */
    private static final List<Damage> incoming = new ArrayList<>();
    /** Recent damage that is not known to be yours, because an arrow's first hit can be heard of after its bounce. */
    private static final List<Damage> unclaimed = new ArrayList<>();
    private static final Map<Integer, Hit> hits = new HashMap<>();
    private static Set<Integer> seenNumbers = new HashSet<>();

    private ArchCrit() {
    }

    // ---- Options -------------------------------------------------------------------------

    public static String phaseLabel() {
        return Choice.chosen().label;
    }

    public static void stepPhase(int step) {
        Choice[] all = Choice.values();
        AddonOptions.set(PHASE, all[Math.floorMod(Choice.chosen().ordinal() + step, all.length)].label);
    }

    // ---- Phase ---------------------------------------------------------------------------

    public static void onChat(Component message) {
        String text = FORMATTING.matcher(message.getString()).replaceAll("").strip();
        switch (text) {
            case MAXOR_STARTED -> start(1);
            case VenomStacks.STARTED -> start(2);
            case VenomStacks.ENDED, GOLDOR_STARTED -> {
                if (phase != 0) {
                    reset();
                }
            }
            default -> {
            }
        }
    }

    private static void start(int next) {
        reset();
        phase = next;
        readClass();
        System.out.println("[hael9] Arch Crit: phase " + next + " started, you are " + (archer ? "" : "not ") + "Archer");
    }

    public static void reset() {
        phase = 0;
        archer = false;
        ticks = 0;
        logLines = 0;
        clearMobs();
    }

    private static void clearMobs() {
        shots.clear();
        incoming.clear();
        unclaimed.clear();
        hits.clear();
        seenNumbers.clear();
    }

    private static void readClass() {
        LeapMenu.DungeonClass own = LeapMenu.ownClass();
        if (own != LeapMenu.DungeonClass.UNKNOWN) {
            archer = own == LeapMenu.DungeonClass.ARCHER;
        }
    }

    private static boolean active() {
        if (phase == 0 || !archer || !VisualSettings.get(FEATURE)) {
            return false;
        }
        return switch (Choice.chosen()) {
            case P1 -> phase == 1;
            case P2 -> phase == 2;
            case BOTH -> true;
        };
    }

    // ---- Shots and damage ----------------------------------------------------------------

    /** Called for every left and right click in the world. Shortbows shoot with both. */
    public static void onClick() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (!active() || player == null || !(player.getMainHandItem().getItem() instanceof BowItem)) {
            return;
        }
        shots.addLast(new Shot(ticks, player.getEyePosition(), player.getLookAngle()));
    }

    /** Called on the client thread for every incoming packet. */
    public static void onPacket(Packet<?> raw) {
        if (raw instanceof ClientboundDamageEventPacket packet) {
            onDamage(packet.entityId(), packet.sourceCauseId());
        } else if (raw instanceof ClientboundHurtAnimationPacket packet) {
            onDamage(packet.id(), -1);
        }
    }

    private static void onDamage(int id, int cause) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null && active() && target(level.getEntity(id))) {
            incoming.add(new Damage(level.getEntity(id), ticks, cause, "hurt"));
        }
    }

    public static void tick() {
        if (phase == 0) {
            return;
        }
        ticks++;
        if (ticks % CLASS_TICKS == 0) {
            readClass();
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if (!active() || level == null || player == null) {
            clearMobs();
            return;
        }
        // Holding a button keeps shooting, and a drawn bow shoots when it is let go.
        if (mc.gui.screen() == null && (mc.options.keyAttack.isDown() || mc.options.keyUse.isDown())) {
            onClick();
        }
        while (!shots.isEmpty() && ticks - shots.peekFirst().tick() > SHOT_TICKS) {
            shots.removeFirst();
        }
        hits.values().removeIf(hit -> !target(hit.mob()) || level.getEntity(hit.mob().getId()) != hit.mob());

        findNumbers(level);
        for (Damage damage : incoming) {
            if (yours(level, player, damage)) {
                hit(damage, damage.tick(), "aimed at");
            } else {
                unclaimed.add(damage);
            }
        }
        incoming.clear();
        findBounces();
        unclaimed.removeIf(damage -> ticks - damage.tick() > BOUNCE_TICKS || !target(damage.mob()));
    }

    private static boolean target(Entity entity) {
        return entity instanceof LivingEntity living && entity.getType() == EntityTypes.WITHER_SKELETON
                && !entity.isRemoved() && living.isAlive() && living.deathTime == 0;
    }

    /** Finds damage numbers that were not there before, and the mob that each belongs to. */
    private static void findNumbers(ClientLevel level) {
        List<Entity> mobs = new ArrayList<>();
        List<Entity> numbers = new ArrayList<>();
        Set<Integer> present = new HashSet<>();
        for (Entity entity : level.entitiesForRendering()) {
            if (target(entity)) {
                mobs.add(entity);
            } else if (entity.getType() == EntityTypes.ARMOR_STAND && isNumber(entity.getCustomName())) {
                present.add(entity.getId());
                if (!seenNumbers.contains(entity.getId())) {
                    numbers.add(entity);
                }
            }
        }
        seenNumbers = present;
        for (Entity number : numbers) {
            Entity closest = null;
            double best = Double.POSITIVE_INFINITY;
            for (Entity mob : mobs) {
                AABB box = mob.getBoundingBox();
                double distance = box.getCenter().distanceToSqr(number.position());
                if (distance < best && box.inflate(NUMBER_BLOCKS).contains(number.position())) {
                    best = distance;
                    closest = mob;
                }
            }
            if (closest != null) {
                incoming.add(new Damage(closest, ticks, -1, "number"));
            }
        }
    }

    static boolean isNumber(Component name) {
        return name != null && DAMAGE.matcher(FORMATTING.matcher(name.getString()).replaceAll("").strip()).matches();
    }

    private static boolean yours(ClientLevel level, LocalPlayer player, Damage damage) {
        if (damage.cause() == player.getId()) {
            return true;
        }
        if (damage.cause() >= 0 && level.getEntity(damage.cause()) instanceof Player) {
            return false;
        }
        Vec3 middle = damage.mob().getBoundingBox().getCenter();
        for (Shot shot : shots) {
            Vec3 toMob = middle.subtract(shot.eye());
            double along = Math.max(0, toMob.dot(shot.look()));
            if (toMob.distanceTo(shot.look().scale(along)) <= AIM_MARGIN + AIM_SPREAD * along) {
                return true;
            }
        }
        return false;
    }

    /** Claims damage close to a hit, then damage close to that, until there is none left. */
    private static void findBounces() {
        boolean found = true;
        while (found) {
            found = false;
            for (Damage damage : List.copyOf(unclaimed)) {
                int from = Integer.MIN_VALUE;
                for (Hit hit : hits.values()) {
                    if (hit.mob() != damage.mob() && Math.abs(damage.tick() - hit.tick()) <= BOUNCE_TICKS
                            && hit.mob().distanceToSqr(damage.mob()) <= BOUNCE_BLOCKS * BOUNCE_BLOCKS) {
                        from = Math.max(from, hit.tick());
                    }
                }
                if (from != Integer.MIN_VALUE) {
                    unclaimed.remove(damage);
                    // Keeps the time of the aimed hit, so other players can't stretch one shot forever.
                    hit(damage, from, "bounced to");
                    found = true;
                }
            }
        }
    }

    private static void hit(Damage damage, int tick, String how) {
        int id = damage.mob().getId();
        Hit before = hits.get(id);
        hits.put(id, new Hit(damage.mob(), before == null ? tick : Math.max(before.tick(), tick)));
        if (before == null && logLines++ < MAX_LOG_LINES) {
            System.out.println("[hael9] Arch Crit: " + how + " wither skeleton " + id + " (" + damage.source() + ", tick " + ticks + ")");
        }
    }

    // ---- Drawing -------------------------------------------------------------------------

    public static void render(LevelRenderContext context) {
        if (hits.isEmpty() || !active()) {
            return;
        }
        int color = AddonOptions.color(COLOR, 0x40FF5555);
        float[] rgba = {(color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, (color >>> 24) / 255f};
        for (Hit hit : hits.values()) {
            if (target(hit.mob())) {
                StandaloneBoxes.drawFilledBox(context, hit.mob().getBoundingBox().inflate(0.04), rgba, true);
            }
        }
    }
}
