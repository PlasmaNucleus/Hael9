package dev.clientnicks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/**
 * Finds starred dungeon mobs and draws a box around them.
 *
 * <p>Hypixel gives every dungeon mob a separate name-tag armour stand, spawned right after the mob,
 * so the mob's entity id is usually the stand's id minus one (minus three for Withermancers, whose
 * two skulls sit in between). When no mob has that id, the closest living entity just below the
 * stand that isn't known to be another mob is used instead. Minibosses are players with known profile names.
 */
public final class StarMobWorld {
    private static final int STAR = 1;
    private static final int FEL = 2;
    private static final int BAT = 4;
    private static final int MINI = 8;
    private static final double RANGE_SQ = 64 * 64;
    private static final Set<String> MINIBOSSES =
            Set.of("Shadow Assassin", "Lost Adventurer", "Diamond Guy", "King Midas", "Angry Archaeologist");
    private static final Set<Float> BAT_HEALTH = Set.of(100f, 200f, 400f, 800f);
    private static final Pattern FEL_NAME = Pattern.compile("(?i)\\bFel\\b");

    private static Object world;
    private static long lastTick = Long.MIN_VALUE;
    private static List<Tracked> cached = List.of();
    private static final Map<Integer, Tracked> known = new HashMap<>();
    /** The mob that each star name tag belongs to, by the id of the tag. A tag never moves on to another mob. */
    private static final Map<Integer, Entity> tagged = new HashMap<>();
    /** The ids of mobs whose own name tag has no star. */
    private static final Set<Integer> unstarred = new HashSet<>();

    private record Tracked(Entity entity, int flags) {
    }

    private StarMobWorld() {
    }

    public static synchronized void resetIfWorldChanged(Object level) {
        if (level != world) {
            world = level;
            known.clear();
            tagged.clear();
            unstarred.clear();
            cached = List.of();
            lastTick = Long.MIN_VALUE;
        }
    }

    /** A name tag changed, so look again on the next frame instead of waiting for the next tick. */
    public static synchronized void onEntityDataChanged() {
        lastTick = Long.MIN_VALUE;
    }

    public static void render(LevelRenderContext context) {
        if (!VisualSettings.get("starMobHighlight") || StarMobRules.color() >>> 24 == 0 || !SkyblockContext.isDungeon()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if (level == null || player == null) {
            resetIfWorldChanged(null);
            return;
        }
        int rgb = StarMobRules.color();
        float[] rgba = {(rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f, (rgb >>> 24) / 255f};
        BoxStyle style = BoxStyle.of("starStyle");
        for (Tracked mob : collect(level, player)) {
            if (enabled(mob) && valid(mob.entity(), player)) {
                StandaloneBoxes.drawBox(context, mob.entity().getBoundingBox().inflate(0.04), rgba, style);
            }
        }
    }

    private static synchronized List<Tracked> collect(ClientLevel level, LocalPlayer player) {
        resetIfWorldChanged(level);
        long tick = level.getGameTime();
        if (tick == lastTick) {
            return cached;
        }
        lastTick = tick;
        List<Entity> bodies = new ArrayList<>();
        List<Entity> stands = new ArrayList<>();
        for (Entity entity : level.entitiesForRendering()) {
            if (entity == player || entity.distanceToSqr(player) > RANGE_SQ) {
                continue;
            }
            if (entity.getType() == EntityTypes.ARMOR_STAND) {
                stands.add(entity);
            } else if (valid(entity, player)) {
                bodies.add(entity);
            }
        }
        known.entrySet().removeIf(e -> level.getEntity(e.getKey()) != e.getValue().entity()
                || !valid(e.getValue().entity(), player));
        for (Entity body : bodies) {
            int flags = labelFlags(body, plain(body));
            if (body instanceof Player && MINIBOSSES.contains(profileName(body))) {
                flags |= MINI;
            }
            if (body.getType() == EntityTypes.BAT && body instanceof LivingEntity living
                    && BAT_HEALTH.contains(living.getMaxHealth())) {
                flags |= BAT;
            }
            mark(body, flags);
        }
        tagged.keySet().removeIf(id -> level.getEntity(id) == null);
        unstarred.removeIf(id -> level.getEntity(id) == null);
        List<Entity> starStands = new ArrayList<>();
        for (Entity stand : stands) {
            String name = plain(stand);
            if (!StarMobRules.isMobTag(name)) {
                continue; // A damage number or some other text.
            }
            if (starred(stand, name)) {
                starStands.add(stand);
                continue;
            }
            Entity owner = owner(level, stand, name);
            if (owner == null) {
                continue;
            }
            if (unstarred.add(owner.getId())) {
                removeStar(owner);
            }
            if (valid(owner, player)) {
                mark(owner, labelFlags(stand, name));
            }
        }
        for (Entity stand : starStands) {
            String name = plain(stand);
            Entity prior = tagged.get(stand.getId());
            Entity body = owner(level, stand, name);
            if (body == null) {
                body = prior != null ? prior : closestBelow(stand, bodies);
            } else if (prior != null && prior != body) {
                removeStar(prior); // Only a guess, from before the real mob was loaded.
            }
            if (body == null) {
                continue;
            }
            tagged.put(stand.getId(), body);
            if (valid(body, player) && level.getEntity(body.getId()) == body) {
                mark(body, labelFlags(stand, name) | (body.getType() == EntityTypes.ENDERMAN ? FEL : 0));
            }
        }
        cached = List.copyOf(known.values());
        return cached;
    }

    /** The mob that a name tag was spawned for, also while it is dying, or null when no mob has the expected id. */
    private static Entity owner(ClientLevel level, Entity stand, String name) {
        int offset = name.toUpperCase(Locale.ROOT).contains("WITHERMANCER") ? 3 : 1;
        Entity owner = level.getEntity(stand.getId() - offset);
        boolean mob = owner instanceof LivingEntity && owner.getType() != EntityTypes.ARMOR_STAND
                && (!(owner instanceof Player) || isNpc(owner));
        return mob && stand.distanceToSqr(owner) < 16 ? owner : null;
    }

    /** The closest mob just below a name tag that isn't already known to be another mob. */
    private static Entity closestBelow(Entity stand, List<Entity> bodies) {
        AABB below = stand.getBoundingBox().move(0, -1, 0);
        Entity best = null;
        double bestDistance = Double.POSITIVE_INFINITY;
        for (Entity entity : bodies) {
            if (!entity.getBoundingBox().intersects(below) || unstarred.contains(entity.getId()) || tagged.containsValue(entity)) {
                continue;
            }
            double distance = stand.distanceToSqr(entity);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = entity;
            }
        }
        return best;
    }

    private static void removeStar(Entity entity) {
        known.computeIfPresent(entity.getId(), (id, tracked) -> {
            int flags = tracked.flags() & ~(STAR | FEL);
            return flags == 0 ? null : new Tracked(entity, flags);
        });
    }

    private static void mark(Entity entity, int flags) {
        if (flags == 0) {
            return;
        }
        Tracked prior = known.get(entity.getId());
        int merged = flags | (prior != null && prior.entity() == entity ? prior.flags() : 0);
        known.put(entity.getId(), new Tracked(entity, merged));
    }

    private static boolean valid(Entity entity, LocalPlayer player) {
        if (!(entity instanceof LivingEntity living) || entity == player || entity.isRemoved() || !living.isAlive()
                || living.getHealth() <= 0 || living.deathTime > 0
                || entity.getType() == EntityTypes.ARMOR_STAND || entity.getType() == EntityTypes.WITHER) {
            return false;
        }
        if (entity instanceof Player) {
            return !entity.isInvisible() && isNpc(entity);
        }
        return true;
    }

    /** Real players have version 4 UUIDs; Hypixel's NPC mobs use version 2. */
    private static boolean isNpc(Entity player) {
        return player.getUUID().version() == 2 || MINIBOSSES.contains(profileName(player));
    }

    /** What a mob's name tag says about it. Other text above mobs, such as a damage number, says nothing. */
    private static int labelFlags(Entity entity, String name) {
        if (!StarMobRules.isMobTag(name)) {
            return 0;
        }
        int flags = 0;
        if (starred(entity, name)) {
            flags = FEL_NAME.matcher(name).find() ? STAR | FEL : STAR;
        }
        for (String miniboss : MINIBOSSES) {
            if (name.contains(miniboss)) {
                flags |= MINI;
                break;
            }
        }
        return flags;
    }

    /** Whether a mob's name tag has the star of a star mob. */
    private static boolean starred(Entity entity, String name) {
        if (StarMobRules.isStarTag(name)) {
            return true;
        }
        // Without the right font the gold star can arrive as a gold "?".
        Component custom = entity.getCustomName();
        if (custom != null) {
            for (Component part : custom.getSiblings()) {
                TextColor color = part.getStyle().getColor();
                if (color != null && color.getValue() == 0xFFAA00 && "?".equals(part.getString())) {
                    return true;
                }
            }
        }
        return false;
    }

    /** An entity's custom name without colour codes, or nothing when it has none. */
    private static String plain(Entity entity) {
        Component name = entity.getCustomName();
        return name == null ? "" : StarMobRules.plain(name.getString());
    }

    private static String profileName(Entity entity) {
        if (entity instanceof Player player) {
            return player.getGameProfile().name();
        }
        var connection = Minecraft.getInstance().getConnection();
        PlayerInfo info = connection == null ? null : connection.getPlayerInfo(entity.getUUID());
        return info == null ? "" : info.getProfile().name();
    }

    private static boolean enabled(Tracked mob) {
        int f = mob.flags();
        // Dedicated toggles win even if a miniboss or Fel also carries a star.
        if ((f & MINI) != 0) {
            return AddonOptions.yes("starMiniboss");
        }
        if ((f & FEL) != 0) {
            return AddonOptions.yes("starFel");
        }
        if ((f & BAT) != 0) {
            return AddonOptions.yes("starBat");
        }
        return (f & STAR) != 0 && AddonOptions.yes("starStarred");
    }
}
