package dev.skypicker;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

/** The trail your own player leaves while moving. */
public final class Trails {
    private record Point(Vec3 pos, float born, int id) {}

    private static final float LIFE = 1.6f;
    private static final ArrayDeque<Point> POINTS = new ArrayDeque<>();
    private static int nextId;

    private Trails() {}

    static void register() {
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            var mc = Minecraft.getInstance();
            var player = mc.player;
            Trail style = SkyPicker.trail;
            if (style == Trail.OFF || player == null || player.isInvisible()) {
                POINTS.clear();
                return;
            }
            float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            Vec3 body = player.getPosition(partial).add(0, 0.6, 0);
            Vec3 camera = mc.gameRenderer.getMainCamera().position();
            float time = (System.nanoTime() % 3_600_000_000_000L) / 1.0e9f;

            var newest = POINTS.peekFirst();
            if (newest != null && newest.pos().distanceToSqr(body) > 16) POINTS.clear(); // teleported
            newest = POINTS.peekFirst();
            if (newest == null || newest.pos().distanceToSqr(body) > 0.05) {
                POINTS.addFirst(new Point(body, time, nextId++));
            }
            POINTS.removeIf(p -> Math.abs(time - p.born()) > LIFE);

            List<Point> points = new ArrayList<>(POINTS);
            int color = SkyPicker.aura.color(SkyPicker.current);
            context.submitNodeCollector().submitCustomGeometry(context.poseStack(), RenderTypes.lightning(),
                    (pose, buffer) -> draw(pose, buffer, style, points, camera, time, color));
        });
    }

    private static void draw(PoseStack.Pose pose, VertexConsumer buffer, Trail style, List<Point> points,
                             Vec3 camera, float time, int color) {
        for (int i = 0; i < points.size(); i++) {
            Point point = points.get(i);
            float age = Math.abs(time - point.born());
            float fade = Math.max(0, 1 - age / LIFE);
            Vec3 p = point.pos().subtract(camera);
            if (p.lengthSqr() < 0.8) continue; // don't cover the screen in first person

            if (style == Trail.RIBBON || style == Trail.RAINBOW) {
                if (i + 1 >= points.size()) continue;
                Vec3 q = points.get(i + 1).pos().subtract(camera);
                if (style == Trail.RIBBON) {
                    band(pose, buffer, p, q, -0.25, 0.25, argb(170 * fade, color));
                } else {
                    int[] rainbow = {0xFF3B3B, 0xFF9B2F, 0xFFE83B, 0x3BFF6A, 0x3BA8FF, 0xA64DFF};
                    for (int c = 0; c < 6; c++) {
                        double top = 0.36 - c * 0.12;
                        band(pose, buffer, p, q, top - 0.12, top, argb(150 * fade, rainbow[c]));
                    }
                }
                continue;
            }

            // facing the camera
            Vec3 right = p.cross(new Vec3(0, 1, 0)).normalize();
            Vec3 up = right.cross(p).normalize();
            int id = point.id();
            // a steady random-looking offset for each point
            Vec3 spot = p.add(Math.sin(id * 12.9) * 0.25, Math.sin(id * 78.2) * 0.35, Math.cos(id * 37.7) * 0.25);
            float size = 0.11f * (0.4f + 0.6f * fade);
            int c = argb(220 * fade, color);
            float spin = time * 2 + id;

            switch (style) {
                case STARS -> shape(pose, buffer, spot, right, up, size, spin, star(5, 0.45f), c);
                case SPARKLES -> shape(pose, buffer, spot, right, up,
                        size * (0.6f + 0.6f * (float) Math.abs(Math.sin(time * 8 + id))), 0, star(4, 0.18f), c);
                case SNOW -> shape(pose, buffer, spot.add(0, -age * 0.35, 0), right, up, size, spin * 0.4f,
                        star(6, 0.25f), argb(220 * fade, 0xEAF6FF));
                case HEARTS -> shape(pose, buffer, spot.add(0, age * 0.3, 0), right, up, size, 0, heart(), c);
                case DIAMONDS -> shape(pose, buffer, spot, right, up, size, 0,
                        new float[][] {{0, 1.3f}, {0.8f, 0}, {0, -1.3f}, {-0.8f, 0}}, c);
                case BUBBLES -> ring(pose, buffer, spot.add(0, age * 0.5, 0), right, up, size, size * 0.75f, c);
                case RINGS -> {
                    if (id % 3 == 0) ring(pose, buffer, p, right, up, 0.15f + age * 0.35f, 0.11f + age * 0.35f, c);
                }
                case FIRE -> {
                    int flame = age < 0.35f ? 0xFFE25A : age < 0.8f ? 0xFF8A1F : 0xE0301E;
                    shape(pose, buffer, spot.add(0, age * 0.8 - 0.2, 0), right, up, size * 1.2f, spin,
                            circle(), argb(170 * fade, flame));
                }
                case COMET -> {
                    shape(pose, buffer, p, right, up, 0.3f * fade, 0, circle(), argb(90 * fade, color));
                    shape(pose, buffer, p, right, up, 0.13f * fade, 0, circle(), argb(200 * fade, 0xFFFFFF));
                }
                case HELIX -> {
                    for (int side = 0; side < 2; side++) {
                        double angle = id * 0.55 + side * Math.PI;
                        Vec3 at = p.add(right.scale(Math.cos(angle) * 0.4)).add(0, Math.sin(angle) * 0.4, 0);
                        shape(pose, buffer, at, right, up, size * 0.65f, 0, circle(),
                                side == 0 ? c : argb(220 * fade, 0xFFFFFF));
                    }
                }
                default -> { }
            }
        }
    }

    static float[][] star(int tips, float inner) {
        float[][] out = new float[tips * 2][];
        for (int i = 0; i < out.length; i++) {
            double a = Math.PI / 2 + i * Math.PI / tips;
            float r = i % 2 == 0 ? 1.3f : 1.3f * inner;
            out[i] = new float[] {(float) Math.cos(a) * r, (float) Math.sin(a) * r};
        }
        return out;
    }

    static float[][] circle() {
        float[][] out = new float[16][];
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            out[i] = new float[] {(float) Math.cos(a), (float) Math.sin(a)};
        }
        return out;
    }

    static float[][] heart() {
        float[][] out = new float[24][];
        for (int i = 0; i < 24; i++) {
            double t = i * Math.PI / 12;
            double s = Math.sin(t);
            double y = 13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t);
            out[i] = new float[] {(float) (s * s * s * 1.2), (float) (y / 13)};
        }
        return out;
    }

    /** A flat filled shape around a centre point. */
    static void shape(PoseStack.Pose pose, VertexConsumer buffer, Vec3 centre, Vec3 right, Vec3 up,
                              float size, float spin, float[][] outline, int color) {
        double cos = Math.cos(spin), sin = Math.sin(spin);
        Vec3[] v = new Vec3[outline.length];
        for (int i = 0; i < v.length; i++) {
            double x = (outline[i][0] * cos - outline[i][1] * sin) * size;
            double y = (outline[i][0] * sin + outline[i][1] * cos) * size;
            v[i] = centre.add(right.scale(x)).add(up.scale(y));
        }
        for (int i = 0; i < v.length; i++) {
            quad(pose, buffer, centre, v[i], v[(i + 1) % v.length], v[(i + 1) % v.length], color);
        }
    }

    static void ring(PoseStack.Pose pose, VertexConsumer buffer, Vec3 centre, Vec3 right, Vec3 up,
                             float outer, float inner, int color) {
        float[][] c = circle();
        for (int i = 0; i < c.length; i++) {
            float[] a = c[i], b = c[(i + 1) % c.length];
            Vec3 da = right.scale(a[0]).add(up.scale(a[1]));
            Vec3 db = right.scale(b[0]).add(up.scale(b[1]));
            quad(pose, buffer, centre.add(da.scale(inner)), centre.add(da.scale(outer)),
                    centre.add(db.scale(outer)), centre.add(db.scale(inner)), color);
        }
    }

    private static void band(PoseStack.Pose pose, VertexConsumer buffer, Vec3 a, Vec3 b,
                             double low, double high, int color) {
        quad(pose, buffer, a.add(0, low, 0), b.add(0, low, 0), b.add(0, high, 0), a.add(0, high, 0), color);
    }

    /** Sent with both windings so it shows from either side. */
    static void quad(PoseStack.Pose pose, VertexConsumer buffer, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color) {
        for (Vec3 v : new Vec3[] {a, b, c, d, d, c, b, a}) {
            buffer.addVertex(pose, (float) v.x, (float) v.y, (float) v.z).setColor(color);
        }
    }

    static int argb(float alpha, int rgb) {
        return ((int) alpha << 24) | (rgb & 0xFFFFFF);
    }
}
