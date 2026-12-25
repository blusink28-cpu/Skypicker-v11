package dev.skypicker;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.level.Level;

/** Slowly waving northern lights curtains, drawn around the camera. */
public final class Aurora {
    private static final int SEGMENTS = 64;

    private Aurora() {}

    static void register() {
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            Sky sky = SkyPicker.current;
            var mc = Minecraft.getInstance();
            if (sky.aurora == 0 || mc.level == null || mc.level.dimension() != Level.OVERWORLD) return;

            // stay inside the render distance so fog doesn't hide the lights
            float reach = mc.options.getEffectiveRenderDistance() * 16f;
            float time = (System.nanoTime() % 3_600_000_000_000L) / 1.0e9f;

            context.submitNodeCollector().submitCustomGeometry(context.poseStack(), RenderTypes.lightning(), (pose, buffer) -> {
                for (int band = 0; band < 3; band++) {
                    boolean matching = SkyPicker.aura == AuraColor.MATCH;
                    int main = matching ? sky.aurora : SkyPicker.aura.color(sky);
                    int upper = matching ? sky.auroraTop : main;
                    int color = band == 1 ? upper : main;
                    for (int i = 0; i < SEGMENTS; i++) {
                        float[] a = column(band, i, time, reach);
                        float[] b = column(band, i + 1, time, reach);
                        // bright lower part, then a long fade upwards; a short soft edge underneath
                        for (int face = 0; face < 2; face++) {
                            float[] p = face == 0 ? a : b;
                            float[] q = face == 0 ? b : a;
                            buffer.addVertex(pose, p[0], p[1], p[2]).setColor(alpha(color, p[4]));
                            buffer.addVertex(pose, q[0], q[1], q[2]).setColor(alpha(color, q[4]));
                            buffer.addVertex(pose, q[0], q[3], q[2]).setColor(alpha(upper, 0));
                            buffer.addVertex(pose, p[0], p[3], p[2]).setColor(alpha(upper, 0));

                            buffer.addVertex(pose, p[0], p[1] - reach * 0.03f, p[2]).setColor(alpha(color, 0));
                            buffer.addVertex(pose, q[0], q[1] - reach * 0.03f, q[2]).setColor(alpha(color, 0));
                            buffer.addVertex(pose, q[0], q[1], q[2]).setColor(alpha(color, q[4]));
                            buffer.addVertex(pose, p[0], p[1], p[2]).setColor(alpha(color, p[4]));
                        }
                    }
                }
            });
        });
    }

    /** Returns x, bottom y, z, top y and brightness for one slice of a curtain. */
    private static float[] column(int band, int i, float time, float reach) {
        float f = i / (float) SEGMENTS;
        float angle = f * 4.4f + band * 2.1f + time * 0.008f;
        float radius = reach * (0.75f - band * 0.1f) * (1f + 0.08f * (float) Math.sin(angle * 5 + time * 0.45f + band));
        float bottom = reach * (0.22f + band * 0.08f + 0.05f * (float) Math.sin(angle * 3 - time * 0.6f + band));
        float height = reach * (0.24f + 0.08f * (float) Math.sin(angle * 9 + time * 0.9f));
        float ends = (float) Math.sin(f * Math.PI); // fade out at both ends
        float shimmer = 0.65f + 0.35f * (float) Math.sin(angle * 23 - time * 2.2f + band * 2);
        return new float[] {
                (float) Math.cos(angle) * radius, bottom, (float) Math.sin(angle) * radius,
                bottom + height, ends * shimmer
        };
    }

    private static int alpha(int rgb, float strength) {
        return ((int) (strength * 120) << 24) | (rgb & 0xFFFFFF);
    }
}
