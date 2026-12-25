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

/** Glossy crystals circling your own player, each leaving a fading trail. Seen in third person (F5). */
public final class Aura {
    private static final int CRYSTALS = 7;
    private static final int TRAIL = 24;           // points kept per crystal
    private static final float SAMPLE = 0.018f;    // seconds between points
    private static final List<ArrayDeque<Vec3>> TRAILS = new ArrayList<>();
    private static float lastSample;

    static {
        for (int i = 0; i < CRYSTALS; i++) TRAILS.add(new ArrayDeque<>());
    }

    private Aura() {}

    static void register() {
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            var mc = Minecraft.getInstance();
            var player = mc.player;
            if (!SkyPicker.crystals || player == null || player.isInvisible()
                    || mc.options.getCameraType().isFirstPerson()) {
                TRAILS.forEach(ArrayDeque::clear);
                return;
            }

            float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            Vec3 feet = player.getPosition(partial);
            Vec3 camera = mc.gameRenderer.getMainCamera().position();
            float time = (System.nanoTime() % 3_600_000_000_000L) / 1.0e9f;
            int color = SkyPicker.aura.color(SkyPicker.current);

            Vec3[] now = new Vec3[CRYSTALS];
            boolean sample = Math.abs(time - lastSample) >= SAMPLE;
            if (sample) lastSample = time;

            for (int i = 0; i < CRYSTALS; i++) {
                double angle = time * 1.3 + i * Math.PI * 2 / CRYSTALS;
                now[i] = feet.add(Math.cos(angle) * 0.85,
                        1.0 + Math.sin(time * 1.7 + i * 2.3) * 0.55,
                        Math.sin(angle) * 0.85);
                var trail = TRAILS.get(i);
                // after a teleport, start over instead of drawing a long streak
                if (!trail.isEmpty() && trail.peekFirst().distanceToSqr(now[i]) > 16) trail.clear();
                if (sample) {
                    trail.addFirst(now[i]);
                    while (trail.size() > TRAIL) trail.removeLast();
                }
            }

            context.submitNodeCollector().submitCustomGeometry(context.poseStack(), RenderTypes.lightning(), (pose, buffer) -> {
                for (int i = 0; i < CRYSTALS; i++) {
                    drawTrail(pose, buffer, now[i], TRAILS.get(i), camera, color);
                    Vec3 p = now[i].subtract(camera);
                    float x = (float) p.x, y = (float) p.y, z = (float) p.z;
                    float spin = time * 2.0f + i;
                    crystal(pose, buffer, x, y, z, 0.07f, 0.19f, spin, color, 220);   // glossy core
                    crystal(pose, buffer, x, y, z, 0.11f, 0.27f, spin, color, 60);    // soft glow
                    crystal(pose, buffer, x, y, z, 0.17f, 0.38f, spin, color, 22);    // outer haze
                }
            });
        });
    }

    /** A ribbon through the recent positions that gets thinner and fainter towards the end. */
    private static void drawTrail(PoseStack.Pose pose, VertexConsumer buffer, Vec3 head,
                                  ArrayDeque<Vec3> trail, Vec3 camera, int color) {
        Vec3 previous = head.subtract(camera);
        int i = 0;
        for (Vec3 point : trail) {
            Vec3 next = point.subtract(camera);
            float a = 1f - i / (float) TRAIL;
            float b = 1f - (i + 1) / (float) TRAIL;
            float ax = (float) previous.x, ay = (float) previous.y, az = (float) previous.z;
            float bx = (float) next.x, by = (float) next.y, bz = (float) next.z;
            int ca = argb((int) (150 * a * a), color), cb = argb((int) (150 * b * b), color);
            float wa = 0.09f * a, wb = 0.09f * b;

            buffer.addVertex(pose, ax, ay - wa, az).setColor(ca);
            buffer.addVertex(pose, bx, by - wb, bz).setColor(cb);
            buffer.addVertex(pose, bx, by + wb, bz).setColor(cb);
            buffer.addVertex(pose, ax, ay + wa, az).setColor(ca);

            buffer.addVertex(pose, ax, ay + wa, az).setColor(ca);
            buffer.addVertex(pose, bx, by + wb, bz).setColor(cb);
            buffer.addVertex(pose, bx, by - wb, bz).setColor(cb);
            buffer.addVertex(pose, ax, ay - wa, az).setColor(ca);

            previous = next;
            i++;
        }
    }

    /** A spinning diamond whose faces catch the light differently, which gives the shine. */
    private static void crystal(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z,
                                float w, float h, float spin, int color, int alpha) {
        for (int i = 0; i < 6; i++) {
            double a = spin + i * Math.PI / 3, b = spin + (i + 1) * Math.PI / 3;
            float ax = x + (float) Math.cos(a) * w, az = z + (float) Math.sin(a) * w;
            float bx = x + (float) Math.cos(b) * w, bz = z + (float) Math.sin(b) * w;
            float light = (float) Math.max(0, Math.cos((a + b) / 2 - 0.8));
            float shine = (float) Math.pow(light, 8);   // sharp white glint

            for (int half = 0; half < 2; half++) {
                float tip = half == 0 ? h : -h;
                float level = (half == 0 ? 0.55f : 0.35f) + 0.45f * light;
                int edge = argb((int) (alpha * level), color);
                int point = argb((int) (alpha * level), whiten(color, 0.25f + 0.75f * shine));
                for (int face = 0; face < 2; face++) {
                    float px = face == 0 ? ax : bx, pz = face == 0 ? az : bz;
                    float qx = face == 0 ? bx : ax, qz = face == 0 ? bz : az;
                    buffer.addVertex(pose, px, y, pz).setColor(edge);
                    buffer.addVertex(pose, qx, y, qz).setColor(edge);
                    buffer.addVertex(pose, x, y + tip, z).setColor(point);
                    buffer.addVertex(pose, x, y + tip, z).setColor(point);
                }
            }
        }
    }

    private static int argb(int alpha, int rgb) {
        return (alpha << 24) | (rgb & 0xFFFFFF);
    }

    private static int whiten(int rgb, float amount) {
        int out = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int c = (rgb >> shift) & 0xFF;
            out |= (int) (c + (255 - c) * amount) << shift;
        }
        return out;
    }
}
