package dev.clientnicks;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.phys.Vec3;

/**
 * Turns the firework particles of a Mage beam into one solid line.
 *
 * <p>The server sends a beam's particles within a tick or two, spaced about half a block apart
 * along a straight line. Particles are grouped into a beam while they keep arriving on consecutive
 * ticks, stay on the line, and continue from its end. Other firework particles, such as the trail
 * of the Mage sheep, arrive spread over many ticks, so they only ever form short groups, and
 * those are not drawn.
 */
public final class MageBeamTracks {
    /** Ticks after its first particle during which a beam still accepts more. */
    private static final int BUILD_TICKS = 2;
    private static final int MIN_POINTS = 6;
    private static final double MIN_LENGTH = 3.0;
    private static final double MAX_LENGTH = 60.0;
    /** Largest gap between neighbouring particles of one beam, squared. */
    private static final double STEP_SQ = 1.0;
    private static final int MAX_BEAMS = 512;

    private static final List<Beam> beams = new ArrayList<>();
    private static long ticks;
    private static Object world;

    private MageBeamTracks() {
    }

    /** Called from the network thread for every incoming packet. */
    public static synchronized void onParticlePacket(Object packet) {
        if (!(packet instanceof ClientboundLevelParticlesPacket particles) || !VisualSettings.get("mageBeam")
                || particles.particle().getType() != ParticleTypes.FIREWORK) {
            return;
        }
        Vec3 point = new Vec3(particles.x(), particles.y(), particles.z());
        Beam best = null;
        double bestDistance = Double.POSITIVE_INFINITY;
        for (Beam beam : beams) {
            if (beam.contains(point)) {
                return; // Hypixel sends each beam twice.
            }
            if (beam.accepts(point, ticks)) {
                double distance = beam.last().distanceToSqr(point);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = beam;
                }
            }
        }
        if (best != null) {
            best.add(point, ticks);
            return;
        }
        if (beams.size() >= MAX_BEAMS) {
            beams.removeIf(beam -> ticks >= beam.expiry);
            if (beams.size() >= MAX_BEAMS) {
                beams.remove(0);
            }
        }
        beams.add(new Beam(point, ticks, ticks + duration()));
    }

    public static synchronized void tick() {
        Object level = Minecraft.getInstance().level;
        if (level != world) {
            world = level;
            beams.clear();
        }
        ++ticks;
        beams.removeIf(beam -> ticks >= beam.expiry);
    }

    public static synchronized void clear() {
        beams.clear();
    }

    public static synchronized int size() {
        int count = 0;
        for (Beam beam : beams) {
            if (beam.drawable() && ticks < beam.expiry) {
                ++count;
            }
        }
        return count;
    }

    public static synchronized void render(LevelRenderContext context) {
        if (!VisualSettings.get("mageBeam") || context == null) {
            return;
        }
        int color = beamColor();
        float[] rgba = {(color >> 16 & 0xFF) / 255.0f, (color >> 8 & 0xFF) / 255.0f, (color & 0xFF) / 255.0f, (color >>> 24) / 255.0f};
        float width = AddonOptions.num("beamWidth", 3, 1, 10);
        for (Beam beam : beams) {
            if (beam.drawable() && ticks < beam.expiry) {
                StandaloneBoxes.drawLine(context, beam.first(), beam.last(), rgba, width);
            }
        }
    }

    private static int duration() {
        return AddonOptions.num("beamDuration", 50, 1, 1200);
    }

    private static int beamColor() {
        int color = AddonOptions.color("beamColor", -1);
        // The rainbow only replaces the colour, not its opacity.
        return AddonOptions.yes("beamRainbow")
                ? color & 0xFF000000 | Color.HSBtoRGB((System.currentTimeMillis() % 3300L) / 3300.0f, 0.8f, 1.0f) & 0xFFFFFF
                : color;
    }

    private static final class Beam {
        private final List<Vec3> points = new ArrayList<>();
        private final long created;
        private final long expiry;
        private long touched;

        Beam(Vec3 point, long tick, long expiry) {
            points.add(point);
            created = tick;
            touched = tick;
            this.expiry = expiry;
        }

        Vec3 first() {
            return points.get(0);
        }

        Vec3 last() {
            return points.get(points.size() - 1);
        }

        boolean contains(Vec3 point) {
            for (Vec3 p : points) {
                if (p.distanceToSqr(point) < 1.0E-6) {
                    return true;
                }
            }
            return false;
        }

        boolean accepts(Vec3 point, long tick) {
            if (tick - created > BUILD_TICKS || tick - touched > 1 || last().distanceToSqr(point) > STEP_SQ) {
                return false;
            }
            if (points.size() < 2) {
                return true;
            }
            Vec3 direction = last().subtract(first()).normalize();
            Vec3 step = point.subtract(last()).normalize();
            return direction.dot(step) > 0.99;
        }

        void add(Vec3 point, long tick) {
            points.add(point);
            touched = tick;
        }

        boolean drawable() {
            if (points.size() < MIN_POINTS) {
                return false;
            }
            double length = first().distanceTo(last());
            return length >= MIN_LENGTH && length <= MAX_LENGTH;
        }
    }
}
