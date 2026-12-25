package dev.skypicker;

import static dev.skypicker.Trails.*;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class Extras {
    private record Jump(Vec3 pos, float born) {}

    private static final List<Jump> JUMPS = new ArrayList<>();
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static boolean wasOnGround = true;

    private Extras() {}

    static void register() {
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            var mc = Minecraft.getInstance();
            var player = mc.player;
            if (player == null || mc.level == null) return;
            var on = SkyPicker.extras;

            float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            Vec3 camera = mc.gameRenderer.getMainCamera().position();
            Vec3 feet = player.getPosition(partial);
            float time = (System.nanoTime() % 3_600_000_000_000L) / 1.0e9f;
            int color = SkyPicker.aura.color(SkyPicker.current);

            if (on.contains(Extra.JUMP_RINGS) && player.onGround() != wasOnGround) {
                JUMPS.add(new Jump(feet, time));
            }
            wasOnGround = player.onGround();
            JUMPS.removeIf(j -> Math.abs(time - j.born()) > 0.8f);

            boolean showWorn = !mc.options.getCameraType().isFirstPerson() && !player.isInvisible();
            boolean overworld = mc.level.dimension() == Level.OVERWORLD;
            double yaw = Math.toRadians(player.yBodyRot);
            float reach = mc.options.getEffectiveRenderDistance() * 16f;

            context.submitNodeCollector().submitCustomGeometry(context.poseStack(), RenderTypes.lightning(), (pose, buffer) -> {
                Vec3 base = feet.subtract(camera);
                if (on.contains(Extra.SHOOTING_STARS) && overworld) shootingStars(pose, buffer, time, reach);
                if (on.contains(Extra.FIREFLIES)) fireflies(pose, buffer, base, time, color);
                for (Jump jump : JUMPS) {
                    float age = Math.abs(time - jump.born());
                    ring(pose, buffer, jump.pos().subtract(camera).add(0, 0.05, 0), new Vec3(1, 0, 0),
                            new Vec3(0, 0, 1), 0.4f + age * 2, 0.28f + age * 2, argb(200 * (1 - age / 0.8f), color));
                }
                if (showWorn) {
                    if (on.contains(Extra.HALO)) {
                        ring(pose, buffer, base.add(0, 2.15 + Math.sin(time * 2) * 0.03, 0), new Vec3(1, 0, 0),
                                new Vec3(0, 0, 1), 0.36f, 0.27f, argb(220, color));
                    }
                    if (on.contains(Extra.CROWN)) crown(pose, buffer, base.add(0, 1.88, 0), color);
                    if (on.contains(Extra.WINGS)) wings(pose, buffer, base, yaw, time, color);
                }
                for (Extra weather : Extra.values()) {
                    if (weather.isWeather() && on.contains(weather)) falling(pose, buffer, weather, camera, time);
                }
            });
        });
    }

    /** A number from 0 to 1 that is always the same for the same input. */
    private static double random(double seed) {
        double v = Math.sin(seed * 127.1) * 43758.5453;
        return v - Math.floor(v);
    }

    private static void shootingStars(PoseStack.Pose pose, VertexConsumer buffer, float time, float reach) {
        for (int n = 0; n < 2; n++) {
            float cycle = time / 3.5f + n * 0.47f;
            float progress = (cycle % 1) * 3.5f; // visible for the first second of each cycle
            if (progress > 1) continue;
            double seed = Math.floor(cycle) * 3 + n;
            double angle = random(seed) * Math.PI * 2;
            Vec3 start = new Vec3(Math.cos(angle) * reach * 0.6, reach * (0.35 + 0.2 * random(seed + 1)),
                    Math.sin(angle) * reach * 0.6);
            Vec3 way = new Vec3(-Math.sin(angle), -0.3, Math.cos(angle)).scale(reach * 0.5);
            Vec3 head = start.add(way.scale(progress));
            Vec3 tail = head.subtract(way.scale(0.25 * Math.sin(progress * Math.PI)));
            Vec3 side = head.cross(way).normalize().scale(reach * 0.003);
            int bright = argb(230 * (float) Math.sin(progress * Math.PI), 0xFFFFFF);
            quad(pose, buffer, tail, head.add(side), head.add(way.normalize().scale(reach * 0.006)),
                    head.subtract(side), bright);
        }
    }

    private static void fireflies(PoseStack.Pose pose, VertexConsumer buffer, Vec3 base, float time, int color) {
        for (int i = 0; i < 24; i++) {
            double angle = random(i) * 6.28 + time * (0.15 + random(i + 40) * 0.3);
            double radius = 1.5 + random(i + 80) * 3;
            Vec3 at = base.add(Math.cos(angle) * radius, 0.3 + random(i + 120) * 2 + Math.sin(time + i) * 0.3,
                    Math.sin(angle) * radius);
            float glow = (float) (0.55 + 0.45 * Math.sin(time * 3 + i * 1.7));
            dot(pose, buffer, at, circle(), 0.03f, 0, argb(230 * glow, color));
            dot(pose, buffer, at, circle(), 0.09f, 0, argb(50 * glow, color));
        }
    }

    /** A flat shape turned to face the camera (positions are relative to the camera). */
    private static void dot(PoseStack.Pose pose, VertexConsumer buffer, Vec3 at, float[][] outline,
                            float size, float spin, int color) {
        Vec3 right = at.cross(UP).normalize();
        shape(pose, buffer, at, right, right.cross(at).normalize(), size, spin, outline, color);
    }

    private static void crown(PoseStack.Pose pose, VertexConsumer buffer, Vec3 centre, int color) {
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI / 5, b = (i + 1) * Math.PI / 5;
            Vec3 p = centre.add(Math.cos(a) * 0.3, 0, Math.sin(a) * 0.3);
            Vec3 q = centre.add(Math.cos(b) * 0.3, 0, Math.sin(b) * 0.3);
            Vec3 tip = centre.add(Math.cos((a + b) / 2) * 0.33, 0.24, Math.sin((a + b) / 2) * 0.33);
            quad(pose, buffer, p, q, tip, tip, argb(190, color));
            quad(pose, buffer, p, q, q.add(0, 0.07, 0), p.add(0, 0.07, 0), argb(230, color));
        }
    }

    private static void wings(PoseStack.Pose pose, VertexConsumer buffer, Vec3 base, double yaw,
                              float time, int color) {
        Vec3 forward = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
        Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3 back = base.add(0, 1.3, 0).subtract(forward.scale(0.2));
        double flap = 0.35 + 0.25 * Math.sin(time * 2.5);
        for (int side = -1; side <= 1; side += 2) {
            Vec3 out = right.scale(side * Math.cos(flap)).subtract(forward.scale(Math.sin(flap)));
            for (int f = 0; f < 6; f++) {
                double length = 1.25 - f * 0.13, height = 0.55 - f * 0.22;
                Vec3 tip = back.add(out.scale(length)).add(0, height, 0);
                quad(pose, buffer, back.add(0, 0.12 - f * 0.05, 0), back.add(out.scale(length * 0.55)).add(0, height * 0.8 + 0.08, 0),
                        tip, back.add(out.scale(length * 0.45)).add(0, height * 0.45 - 0.14, 0), argb(150 - f * 12, color));
            }
        }
    }

    /** Petals, snow and embers in a box that follows you; each stays put in the world as you walk. */
    private static void falling(PoseStack.Pose pose, VertexConsumer buffer, Extra kind, Vec3 camera, float time) {
        double speed = kind == Extra.SNOWFALL ? 0.8 : kind == Extra.PETALS ? 0.6 : -0.7; // embers rise
        int rgb = kind == Extra.SNOWFALL ? 0xEAF6FF : kind == Extra.PETALS ? 0xFF9ECF : 0xFF7A1F;
        float size = kind == Extra.PETALS ? 0.07f : 0.04f;
        for (int i = 0; i < 140; i++) {
            double x = wrap(random(i + 1) * 20 + Math.sin(time * 0.6 + i) * 0.5 - camera.x, 20) - 10;
            double y = wrap(random(i + 200) * 12 - time * speed - camera.y, 12) - 5;
            double z = wrap(random(i + 400) * 20 + Math.cos(time * 0.5 + i) * 0.5 - camera.z, 20) - 10;
            Vec3 at = new Vec3(x, y, z);
            if (at.lengthSqr() < 2) continue;
            float[][] outline = kind == Extra.PETALS ? heart() : circle();
            dot(pose, buffer, at, outline, size, (float) (time + i), argb(200, rgb));
        }
    }

    private static double wrap(double value, double size) {
        return value - Math.floor(value / size) * size;
    }
}
