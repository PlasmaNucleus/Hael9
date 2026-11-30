package dev.clientnicks;

import dev.clientnicks.AddonOptions;
import dev.clientnicks.MageInputGate;
import dev.clientnicks.NoammRoomBridge;
import dev.clientnicks.VisualSettings;
import java.awt.Color;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public final class MageBeamTracks {
    private static final ArrayList<Beam> beams = new ArrayList();
    private static long ticks;
    private static Object world;
    private static boolean warned;
    private static long lastWorldTick;
    private static volatile List<Point> sheepLocations;
    private static final ArrayDeque<SheepTrace> sheepTrail;

    private MageBeamTracks() {
    }

    private static void trackSheepSpawn(Object object) {
        if (!object.getClass().getName().endsWith("ClientboundAddEntityPacket")) {
            return;
        }
        try {
            Object object2 = object.getClass().getMethod("getType", new Class[0]).invoke(object, new Object[0]);
            Object object3 = Class.forName("net.minecraft.world.entity.EntityTypes").getField("SHEEP").get(null);
            if (object2 == object3) {
                Point point = new Point(MageBeamTracks.number(object, "getX"), MageBeamTracks.number(object, "getY"), MageBeamTracks.number(object, "getZ"));
                sheepTrail.addLast(new SheepTrace(point, ticks));
                MageBeamTracks.trimSheep();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void trimSheep() {
        while (!(sheepTrail.isEmpty() || ticks - MageBeamTracks.sheepTrail.peekFirst().seen <= 35L && sheepTrail.size() <= 200)) {
            sheepTrail.pollFirst();
        }
    }

    private static boolean fromSheep(Point point) {
        for (Point record : sheepLocations) {
            if (!(record.distance2(point) < 10.0)) continue;
            return true;
        }
        for (SheepTrace sheepTrace : sheepTrail) {
            if (!(sheepTrace.pos.distance2(point) < 11.0)) continue;
            return true;
        }
        return false;
    }

    private static int duration() {
        return AddonOptions.num("beamDuration", 50, 1, 1200);
    }

    private static boolean firework(Object object) throws Exception {
        Object object2;
        if (!object.getClass().getName().endsWith("ClientboundLevelParticlesPacket")) {
            return false;
        }
        Object object3 = object.getClass().getMethod("particle", new Class[0]).invoke(object, new Object[0]);
        Object object4 = object3.getClass().getMethod("getType", new Class[0]).invoke(object3, new Object[0]);
        return object4 == (object2 = Class.forName("net.minecraft.core.particles.ParticleTypes").getField("FIREWORK").get(null));
    }

    public static synchronized void onParticlePacket(Object object) {
        block9: {
            if (!VisualSettings.get("mageBeam") || object == null) {
                return;
            }
            try {
                MageBeamTracks.trackSheepSpawn(object);
                if (!MageBeamTracks.firework(object) || !MageInputGate.allowBeamParticle()) {
                    return;
                }
                Point point = new Point(MageBeamTracks.number(object, "x"), MageBeamTracks.number(object, "y"), MageBeamTracks.number(object, "z"));
                if (MageBeamTracks.fromSheep(point)) {
                    return;
                }
                Beam beam = null;
                double d = Double.POSITIVE_INFINITY;
                boolean bl = AddonOptions.yes("beamRainbow");
                for (Beam beam2 : beams) {
                    double d2;
                    if (!(bl ? beam2.fitsRainbow(point, ticks) : beam2.fits(point, ticks)) || !((d2 = beam2.last().distance2(point)) < d)) continue;
                    d = d2;
                    beam = beam2;
                }
                if (beam != null) {
                    beam.add(point, ticks);
                } else {
                    if (beams.size() >= 48) {
                        beams.remove(0);
                    }
                    beams.add(new Beam(point, ticks, MageBeamTracks.duration()));
                }
            }
            catch (Throwable throwable) {
                if (warned) break block9;
                warned = true;
                System.err.println("[hael9] Mage beam packet: " + String.valueOf(throwable));
            }
        }
    }

    private static double number(Object object, String string) throws Exception {
        return ((Number)object.getClass().getMethod(string, new Class[0]).invoke(object, new Object[0])).doubleValue();
    }

    public static synchronized void tick() {
        block10: {
            try {
                Object object = Class.forName("net.minecraft.client.Minecraft").getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
                Object object2 = object.getClass().getField("level").get(object);
                if (object2 != world) {
                    world = object2;
                    beams.clear();
                    lastWorldTick = Long.MIN_VALUE;
                    sheepLocations = List.of();
                    sheepTrail.clear();
                    MageInputGate.reset();
                }
                if (object2 == null) {
                    return;
                }
                long l = ((Number)object2.getClass().getMethod("getGameTime", new Class[0]).invoke(object2, new Object[0])).longValue();
                if (l == lastWorldTick) {
                    return;
                }
                lastWorldTick = l;
                beams.removeIf(beam -> ticks >= beam.expiry);
                MageBeamTracks.trimSheep();
                if (++ticks % 2L != 0L) break block10;
                ArrayList<Point> arrayList = new ArrayList<Point>();
                Object object3 = object2.getClass().getMethod("entitiesForRendering", new Class[0]).invoke(object2, new Object[0]);
                if (object3 instanceof Iterable) {
                    Iterable iterable = (Iterable)object3;
                    for (Object t : iterable) {
                        if (t.getClass().getName().endsWith(".Sheep")) {
                            try {
                                Point point = new Point(MageBeamTracks.number(t, "getX"), MageBeamTracks.number(t, "getY"), MageBeamTracks.number(t, "getZ"));
                                arrayList.add(point);
                                sheepTrail.addLast(new SheepTrace(point, ticks));
                            }
                            catch (Throwable throwable) {
                                // empty catch block
                            }
                        }
                        if (arrayList.size() < 64) continue;
                        break;
                    }
                }
                sheepLocations = List.copyOf(arrayList);
            }
            catch (Throwable throwable) {
                ++ticks;
                beams.removeIf(beam -> ticks >= beam.expiry);
            }
        }
    }

    public static synchronized int size() {
        int n = 0;
        for (Beam beam : beams) {
            if (beam.points.size() < 2 || ticks > beam.expiry) continue;
            ++n;
        }
        return n;
    }

    public static synchronized void clear() {
        beams.clear();
    }

    public static synchronized void render(Object object) {
        block5: {
            if (NoammRoomBridge.nativeRenderAvailable() || !VisualSettings.get("mageBeam") || object == null) {
                return;
            }
            try {
                Class<?> clazz = Class.forName("net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext");
                Class<?> clazz2 = Class.forName("net.minecraft.world.phys.AABB");
                Method method = Class.forName("dev.clientnicks.StandaloneBoxes").getMethod("drawFilledBox", clazz, clazz2, float[].class, Boolean.TYPE);
                Constructor<?> constructor = clazz2.getConstructor(Double.TYPE, Double.TYPE, Double.TYPE, Double.TYPE, Double.TYPE, Double.TYPE);
                int n = MageBeamTracks.beamColor();
                int n2 = MageBeamTracks.duration();
                double d = (double)AddonOptions.num("beamWidth", 3, 1, 30) * 0.012;
                for (Beam beam : beams) {
                    Point point;
                    if (beam.points.size() < 2 || ticks >= beam.expiry) continue;
                    float f = Math.min(1.0f, ((float)(beam.expiry - ticks) + 1.0f) / (float)Math.max(1, n2));
                    float[] fArray = new float[]{(float)(n >> 16 & 0xFF) / 255.0f, (float)(n >> 8 & 0xFF) / 255.0f, (float)(n & 0xFF) / 255.0f, 0.8f * f};
                    Point point2 = beam.first();
                    double d2 = Math.sqrt(point2.distance2(point = beam.last()));
                    if (d2 > 60.0) continue;
                    int n3 = Math.min(64, Math.max(2, (int)(d2 / Math.max(0.1, d))));
                    for (int i = 0; i <= n3; ++i) {
                        double d3 = (double)i / (double)n3;
                        double d4 = point2.x + (point.x - point2.x) * d3;
                        double d5 = point2.y + (point.y - point2.y) * d3;
                        double d6 = point2.z + (point.z - point2.z) * d3;
                        method.invoke(null, object, constructor.newInstance(d4 - d, d5 - d, d6 - d, d4 + d, d5 + d, d6 + d), fArray, true);
                    }
                }
            }
            catch (Throwable throwable) {
                if (warned) break block5;
                warned = true;
                System.err.println("[hael9] Mage beam Fabric renderer: " + String.valueOf(throwable));
            }
        }
    }

    private static Point[] straightLine(Beam beam) {
        ArrayList<Point> arrayList = beam.points;
        if (arrayList.size() < 2) {
            return null;
        }
        Point point = (Point)arrayList.get(0);
        Point point2 = null;
        for (int i = 1; i < arrayList.size(); ++i) {
            if (!(point.distance2((Point)arrayList.get(i)) > 1.0E-5)) continue;
            point2 = (Point)arrayList.get(i);
            break;
        }
        if (point2 == null) {
            return null;
        }
        double d = point2.x - point.x;
        double d2 = point2.y - point.y;
        double d3 = point2.z - point.z;
        double d4 = Math.sqrt(d * d + d2 * d2 + d3 * d3);
        d /= d4;
        d2 /= d4;
        d3 /= d4;
        double d5 = 0.0;
        double d6 = 0.0;
        int n = 0;
        for (Point point3 : arrayList) {
            double d7 = point3.x - point.x;
            double d8 = point3.y - point.y;
            double d9 = point3.z - point.z;
            double d10 = d7 * d + d8 * d2 + d9 * d3;
            double d11 = d7 - d10 * d;
            double d12 = d8 - d10 * d2;
            double d13 = d9 - d10 * d3;
            if (d11 * d11 + d12 * d12 + d13 * d13 > 0.025) continue;
            ++n;
            d5 = Math.min(d5, d10);
            d6 = Math.max(d6, d10);
        }
        if (n < 2 || d6 - d5 < 0.01) {
            return null;
        }
        return new Point[]{new Point(point.x + d5 * d, point.y + d5 * d2, point.z + d5 * d3), new Point(point.x + d6 * d, point.y + d6 * d2, point.z + d6 * d3)};
    }

    private static void appendRainbowLine(List<Point[]> list, Point[] pointArray) {
        Point[] pointArray2 = pointArray;
        boolean bl = true;
        block0: while (bl) {
            bl = false;
            for (int i = 0; i < list.size(); ++i) {
                Point[] pointArray3 = MageBeamTracks.join(list.get(i), pointArray2);
                if (pointArray3 == null) continue;
                list.remove(i);
                pointArray2 = pointArray3;
                bl = true;
                continue block0;
            }
        }
        list.add(pointArray2);
    }

    private static Point[] join(Point[] pointArray, Point[] pointArray2) {
        double d;
        double d2;
        Point point = pointArray[0];
        Point point2 = pointArray[1];
        Point point3 = pointArray2[0];
        Point point4 = pointArray2[1];
        double d3 = point2.x - point.x;
        double d4 = point2.y - point.y;
        double d5 = point2.z - point.z;
        double d6 = Math.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
        if (d6 < 0.01) {
            return null;
        }
        double d7 = (point3.x - point.x) * (d3 /= d6) + (point3.y - point.y) * (d4 /= d6) + (point3.z - point.z) * (d5 /= d6);
        double d8 = (point4.x - point.x) * d3 + (point4.y - point.y) * d4 + (point4.z - point.z) * d5;
        for (Point point5 : pointArray2) {
            d2 = (point5.x - point.x) * d3 + (point5.y - point.y) * d4 + (point5.z - point.z) * d5;
            d = point5.x - point.x - d2 * d3;
            double d9 = point5.y - point.y - d2 * d4;
            double d10 = point5.z - point.z - d2 * d5;
            if (!(d * d + d9 * d9 + d10 * d10 > 0.012)) continue;
            return null;
        }
        double d11 = Math.min(d7, d8);
        double d12 = Math.max(d7, d8);
        if (d11 > d6 + 0.6 || d12 < -0.6) {
            return null;
        }
        d2 = Math.min(0.0, d11);
        d = Math.max(d6, d12);
        return new Point[]{new Point(point.x + d3 * d2, point.y + d4 * d2, point.z + d5 * d2), new Point(point.x + d3 * d, point.y + d4 * d, point.z + d5 * d)};
    }

    private static int beamColor() {
        return AddonOptions.yes("beamRainbow") ? 0xFF000000 | Color.HSBtoRGB((float)(System.currentTimeMillis() % 3300L) / 3300.0f, 0.8f, 1.0f) : AddonOptions.color("beamColor", -1);
    }

    public static synchronized void renderNoamm(Object object) {
        block8: {
            if (!VisualSettings.get("mageBeam") || beams.isEmpty() || object == null) {
                return;
            }
            try {
                Object object2 = object.getClass().getMethod("getEvent", new Class[0]).invoke(object, new Object[0]);
                Object object3 = object2.getClass().getMethod("getCtx", new Class[0]).invoke(object2, new Object[0]);
                Class<?> clazz = Class.forName("com.github.noamm9.utils.render.world.RenderContext");
                Class<?> clazz2 = Class.forName("net.minecraft.world.phys.Vec3");
                Object object4 = Class.forName("com.github.noamm9.utils.render.world.Render3D").getField("INSTANCE").get(null);
                Constructor<?> constructor = clazz2.getConstructor(Double.TYPE, Double.TYPE, Double.TYPE);
                Method method = object4.getClass().getMethod("renderRainbowLine", clazz, clazz2, clazz2, Number.class, Float.TYPE);
                Method method2 = object4.getClass().getMethod("renderLine", clazz, clazz2, clazz2, Color.class, Number.class, Boolean.TYPE);
                int n = AddonOptions.color("beamColor", -1);
                int n2 = AddonOptions.num("beamWidth", 3, 1, 30);
                int n3 = MageBeamTracks.duration();
                boolean bl = AddonOptions.yes("beamRainbow");
                if (bl) {
                    Point[] object5;
                    ArrayList<Point[]> arrayList = new ArrayList<Point[]>();
                    for (Beam pointArray : beams) {
                        if (pointArray.points.size() < 2 || ticks >= pointArray.expiry || (object5 = MageBeamTracks.straightLine(pointArray)) == null || !(object5[0].distance2(object5[1]) <= 3600.0)) continue;
                        MageBeamTracks.appendRainbowLine(arrayList, object5);
                    }
                    for (Point[] pointArray : arrayList) {
                        Object start = constructor.newInstance(pointArray[0].x, pointArray[0].y, pointArray[0].z);
                        Object obj = constructor.newInstance(pointArray[1].x, pointArray[1].y, pointArray[1].z);
                        method.invoke(object4, object3, start, obj, n2, Float.valueOf(1.0f));
                    }
                } else {
                    for (Beam beam : beams) {
                        Point point;
                        Point point2;
                        if (beam.points.size() < 2 || ticks >= beam.expiry || (point2 = beam.first()).distance2(point = beam.last()) > 3600.0) continue;
                        Object obj = constructor.newInstance(point2.x, point2.y, point2.z);
                        Object obj2 = constructor.newInstance(point.x, point.y, point.z);
                        float f = Math.max(0.06f, Math.min(1.0f, ((float)(beam.expiry - ticks) + 1.0f) / (float)Math.max(1, n3)));
                        Color color = new Color(n >> 16 & 0xFF, n >> 8 & 0xFF, n & 0xFF, Math.min(255, (int)(f * 255.0f)));
                        method2.invoke(object4, object3, obj, obj2, color, n2, false);
                    }
                }
            }
            catch (Throwable throwable) {
                if (warned) break block8;
                warned = true;
                System.err.println("[hael9] Mage beam Noamm renderer: " + String.valueOf(throwable));
            }
        }
    }

    static {
        lastWorldTick = Long.MIN_VALUE;
        sheepLocations = List.of();
        sheepTrail = new ArrayDeque();
    }

    private record Point(double x, double y, double z) {
        double distance2(Point point) {
            double d = this.x - point.x;
            double d2 = this.y - point.y;
            double d3 = this.z - point.z;
            return d * d + d2 * d2 + d3 * d3;
        }
    }

    private record SheepTrace(Point pos, long seen) {
    }

    private static final class Beam {
        final ArrayList<Point> points = new ArrayList();
        long touched;
        long expiry;

        Beam(Point point, long l, int n) {
            this.points.add(point);
            this.touched = l;
            this.expiry = l + (long)n;
        }

        Point first() {
            return this.points.get(0);
        }

        Point last() {
            return this.points.get(this.points.size() - 1);
        }

        boolean fits(Point point, long l) {
            if (l - this.touched > 1L || this.points.size() > 128) {
                return false;
            }
            Point point2 = this.last();
            if (point2.distance2(point) < 1.0E-5) {
                return true;
            }
            if (this.points.size() < 2) {
                return point2.distance2(point) < 0.25;
            }
            Point point3 = this.first();
            double d = point2.x - point3.x;
            double d2 = point2.y - point3.y;
            double d3 = point2.z - point3.z;
            double d4 = point.x - point2.x;
            double d5 = point.y - point2.y;
            double d6 = point.z - point2.z;
            double d7 = Math.sqrt(d * d + d2 * d2 + d3 * d3);
            double d8 = Math.sqrt(d4 * d4 + d5 * d5 + d6 * d6);
            return d7 < 1.0E-5 || point2.distance2(point) < 0.25 && d8 > 0.0 && Math.abs((d * d4 + d2 * d5 + d3 * d6) / (d7 * d8)) > 0.99;
        }

        boolean fitsRainbow(Point point, long l) {
            if (!this.fits(point, l)) {
                return false;
            }
            if (this.points.size() < 2) {
                return true;
            }
            Point point2 = this.first();
            Point point3 = this.last();
            double d = point3.x - point2.x;
            double d2 = point3.y - point2.y;
            double d3 = point3.z - point2.z;
            double d4 = point.x - point3.x;
            double d5 = point.y - point3.y;
            double d6 = point.z - point3.z;
            double d7 = d * d + d2 * d2 + d3 * d3;
            double d8 = d4 * d4 + d5 * d5 + d6 * d6;
            if (d8 < 1.0E-6) {
                return true;
            }
            if (d7 < 1.0E-6) {
                return true;
            }
            double d9 = d * d4 + d2 * d5 + d3 * d6;
            if (d9 <= 0.0 || d9 * d9 < 0.990025 * d7 * d8) {
                return false;
            }
            double d10 = ((point.x - point2.x) * d + (point.y - point2.y) * d2 + (point.z - point2.z) * d3) / d7;
            double d11 = point.x - point2.x - d10 * d;
            double d12 = point.y - point2.y - d10 * d2;
            double d13 = point.z - point2.z - d10 * d3;
            return d11 * d11 + d12 * d12 + d13 * d13 < 0.025;
        }

        void add(Point point, long l) {
            if (this.last().distance2(point) > 1.0E-5) {
                this.points.add(point);
            }
            this.touched = l;
        }
    }
}

