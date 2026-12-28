package dev.clientnicks;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

/**
 * Arch Crit: boxes the wither skeletons that have Twilight Arrow Poison on them in phase 1 (Maxor) and
 * 2 (Storm) of Floor 7, as Archer.
 *
 * <p>Hypixel writes a dark purple ᛤ in a mob's name tag for as long as the poison lasts, so a mob has its
 * box exactly while its tag has that emblem.
 */
public final class ArchCrit {
    public static final String FEATURE = "archCrit";
    public static final String COLOR = "archCritColor";
    private static final String PHASE = "archCritPhase";
    static final String EMBLEM = "ᛤ";

    private static final String MAXOR_STARTED = "[BOSS] Maxor: WELL! WELL! WELL! LOOK WHO'S HERE!";
    private static final String GOLDOR_STARTED = "[BOSS] Goldor: Who dares trespass into my domain?";
    private static final Pattern FORMATTING = Pattern.compile("(?i)§[0-9a-fk-or]");
    private static final int CLASS_TICKS = 20;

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

    // Chat, ticks and drawing all run on the client thread.
    /** 1 or 2 during those phases, otherwise 0. */
    private static int phase;
    private static boolean archer;
    private static int ticks;
    private static Set<Entity> poisoned = Set.of();
    /** The symbols already written to the game log in this phase. */
    private static final Set<Integer> loggedSymbols = new HashSet<>();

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
        switch (plain(message).strip()) {
            case MAXOR_STARTED -> start(1);
            case VenomStacks.STARTED -> start(2);
            case VenomStacks.ENDED, GOLDOR_STARTED -> reset();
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
        poisoned = Set.of();
        loggedSymbols.clear();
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

    // ---- Name tags -----------------------------------------------------------------------

    public static void tick() {
        if (phase == 0) {
            return;
        }
        ticks++;
        if (ticks % CLASS_TICKS == 0) {
            readClass();
        }
        ClientLevel level = Minecraft.getInstance().level;
        poisoned = active() && level != null ? findPoisoned(level) : Set.of();
    }

    private static Set<Entity> findPoisoned(ClientLevel level) {
        Set<Entity> found = new HashSet<>();
        List<Entity> mobs = new ArrayList<>();
        // Mobs whose own name tag is known.
        Set<Entity> named = new HashSet<>();
        List<Entity> strayTags = new ArrayList<>();
        for (Entity entity : level.entitiesForRendering()) {
            boolean mob = target(entity);
            if (mob) {
                mobs.add(entity);
            } else if (entity.getType() != EntityTypes.ARMOR_STAND) {
                continue;
            }
            Component name = entity.getCustomName();
            if (name == null) {
                continue;
            }
            String text = plain(name);
            // The tag is normally a stand that was spawned right after its mob.
            Entity owner = mob ? entity : StarMobRules.isMobTag(text) ? StarMobWorld.owner(level, entity, text) : null;
            if (owner != null) {
                named.add(owner);
                if (target(owner)) {
                    logSymbols(text);
                    if (text.contains(EMBLEM)) {
                        found.add(owner);
                    }
                }
            } else if (text.contains(EMBLEM)) {
                strayTags.add(entity);
            }
        }
        for (Entity tag : strayTags) {
            AABB below = tag.getBoundingBox().move(0, -1, 0).inflate(0.3, 0, 0.3);
            Entity closest = null;
            for (Entity mob : mobs) {
                if (!named.contains(mob) && mob.getBoundingBox().intersects(below)
                        && (closest == null || tag.distanceToSqr(mob) < tag.distanceToSqr(closest))) {
                    closest = mob;
                }
            }
            if (closest != null) {
                found.add(closest);
            }
        }
        return found;
    }

    private static boolean target(Entity entity) {
        return entity instanceof LivingEntity living && entity.getType() == EntityTypes.WITHER_SKELETON
                && !entity.isRemoved() && living.isAlive() && living.deathTime == 0;
    }

    /** Writes each new symbol in a wither skeleton's name to the game log, in case Hypixel changes the emblem. */
    private static void logSymbols(String name) {
        name.codePoints().filter(symbol -> symbol > 0x7F && loggedSymbols.add(symbol)).forEach(symbol ->
                System.out.println("[hael9] Arch Crit: symbol " + Character.toString(symbol)
                        + String.format(Locale.ROOT, " (U+%04X)", symbol) + " in \"" + name + "\""));
    }

    private static String plain(Component text) {
        return FORMATTING.matcher(text.getString()).replaceAll("");
    }

    // ---- Drawing -------------------------------------------------------------------------

    public static void render(LevelRenderContext context) {
        if (poisoned.isEmpty() || !active()) {
            return;
        }
        int color = AddonOptions.color(COLOR, 0x40FF5555);
        float[] rgba = {(color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, (color >>> 24) / 255f};
        for (Entity mob : poisoned) {
            if (target(mob)) {
                StandaloneBoxes.drawFilledBox(context, mob.getBoundingBox().inflate(0.04), rgba, true);
            }
        }
    }
}
