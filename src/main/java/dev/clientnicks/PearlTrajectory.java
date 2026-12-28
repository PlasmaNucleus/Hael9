package dev.clientnicks;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Draws where a thrown ender pearl would fly and land while one is held.
 *
 * <p>The flight follows vanilla's thrown pearl: it leaves at eye height minus 0.1 with a speed of
 * 1.5 along the look direction plus the player's own motion, and every tick it loses 0.03 to gravity,
 * keeps 99% of its speed in air (80% in water) and then moves, stopping at the first block or entity
 * in its way. Only the drawn line is bent toward the holding hand over the first few blocks, so it
 * visibly comes out of the hand while the landing point stays where the pearl really goes.
 */
public final class PearlTrajectory {
    private static final double SPEED = 1.5;
    private static final double GRAVITY = 0.03;
    private static final double AIR_DRAG = 0.99;
    private static final double WATER_DRAG = 0.8;
    private static final int MAX_TICKS = 200;
    /** Ticks over which the drawn line moves from the hand onto the real path. */
    private static final int HAND_BLEND_TICKS = 4;
    /** Vanilla's margin around entity hitboxes for projectile hits. */
    private static final double ENTITY_MARGIN = 0.3;
    private static final double MARKER = 0.2;

    private PearlTrajectory() {
    }

    public static void render(LevelRenderContext context) {
        if (!VisualSettings.get("pearlTrajectory") || context == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null || player.isSpectator()) {
            return;
        }
        InteractionHand hand = pearlHand(player);
        if (hand == null) {
            return;
        }
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Path path = simulate(level, player, partial);
        if (path.points.size() < 2) {
            return;
        }

        int rgb = AddonOptions.color("pearlColor", 0xFFB266FF);
        float a = (rgb >>> 24) / 255.0f;
        float r = (rgb >> 16 & 0xFF) / 255.0f;
        float g = (rgb >> 8 & 0xFF) / 255.0f;
        float b = (rgb & 0xFF) / 255.0f;

        Vec3 offset = handPosition(mc, player, hand, partial).subtract(path.points.get(0));
        List<Vec3> drawn = new ArrayList<>(path.points.size());
        for (int i = 0; i < path.points.size(); i++) {
            double fade = Math.max(0.0, 1.0 - (double) i / HAND_BLEND_TICKS);
            drawn.add(path.points.get(i).add(offset.scale(fade)));
        }
        StandaloneBoxes.drawPath(context, drawn, new float[]{r, g, b, a}, 2.0f);

        if (path.landed) {
            Vec3 end = path.points.get(path.points.size() - 1);
            AABB marker = new AABB(end.x - MARKER, end.y - MARKER, end.z - MARKER,
                    end.x + MARKER, end.y + MARKER, end.z + MARKER);
            StandaloneBoxes.drawFilledBox(context, marker, new float[]{r, g, b, 0.45f * a}, true);
        }
    }

    private static InteractionHand pearlHand(LocalPlayer player) {
        if (player.getMainHandItem().is(Items.ENDER_PEARL)) {
            return InteractionHand.MAIN_HAND;
        }
        if (player.getOffhandItem().is(Items.ENDER_PEARL)) {
            return InteractionHand.OFF_HAND;
        }
        return null;
    }

    private record Path(List<Vec3> points, boolean landed) {
    }

    private static Path simulate(ClientLevel level, LocalPlayer player, float partial) {
        Vec3 eye = player.getEyePosition(partial);
        Vec3 pos = new Vec3(eye.x, eye.y - 0.1, eye.z);
        Vec3 motion = direction(player.getXRot(), player.getYRot()).scale(SPEED);
        Vec3 own = player.getDeltaMovement();
        motion = motion.add(own.x, player.onGround() ? 0.0 : own.y, own.z);

        List<Vec3> points = new ArrayList<>();
        points.add(pos);
        int minY = level.getMinY();
        for (int tick = 0; tick < MAX_TICKS; tick++) {
            motion = motion.add(0.0, -GRAVITY, 0.0);
            boolean inWater = level.getFluidState(BlockPos.containing(pos)).is(FluidTags.WATER);
            motion = motion.scale(inWater ? WATER_DRAG : AIR_DRAG);
            Vec3 next = pos.add(motion);

            Vec3 hit = null;
            BlockHitResult block = level.clip(new ClipContext(pos, next, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, player));
            if (block.getType() != HitResult.Type.MISS) {
                hit = block.getLocation();
            }
            Vec3 entityHit = entityHit(level, player, pos, hit != null ? hit : next, motion);
            if (entityHit != null) {
                hit = entityHit;
            }
            if (hit != null) {
                points.add(hit);
                return new Path(points, true);
            }
            pos = next;
            points.add(pos);
            if (pos.y < minY - 64) {
                break;
            }
        }
        return new Path(points, false);
    }

    private static Vec3 entityHit(ClientLevel level, LocalPlayer player, Vec3 from, Vec3 to, Vec3 motion) {
        AABB sweep = new AABB(from, to).expandTowards(motion).inflate(1.0);
        Vec3 best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : level.getEntities(player, sweep,
                e -> !e.isSpectator() && e.isPickable())) {
            Optional<Vec3> clip = entity.getBoundingBox().inflate(ENTITY_MARGIN).clip(from, to);
            if (clip.isPresent()) {
                double distance = from.distanceToSqr(clip.get());
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = clip.get();
                }
            }
        }
        return best;
    }

    /** Vanilla's look vector for a pitch and yaw in degrees. */
    private static Vec3 direction(float pitch, float yaw) {
        double p = Math.toRadians(pitch);
        double y = Math.toRadians(yaw);
        double horizontal = Math.cos(p);
        return new Vec3(-Math.sin(y) * horizontal, -Math.sin(p), Math.cos(y) * horizontal);
    }

    /** Roughly where the held pearl is drawn: in front of the camera in first person, at the arm in third. */
    private static Vec3 handPosition(Minecraft mc, LocalPlayer player, InteractionHand hand, float partial) {
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        double side = arm == HumanoidArm.RIGHT ? 1.0 : -1.0;
        float pitch = player.getXRot();
        float yaw = player.getYRot();
        Vec3 forward = direction(pitch, yaw);
        Vec3 right = direction(0.0f, yaw + 90.0f);
        Vec3 up = right.cross(forward).normalize();
        Vec3 eye = player.getEyePosition(partial);
        if (mc.options.getCameraType().isFirstPerson()) {
            return eye.add(right.scale(0.35 * side)).add(up.scale(-0.3)).add(forward.scale(0.6));
        }
        return eye.add(right.scale(0.35 * side)).add(0.0, -0.7, 0.0).add(direction(0.0f, yaw).scale(0.25));
    }
}
