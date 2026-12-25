package dev.skypicker;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class SkyScreen extends Screen {
    // top bar, a three column grid on the left and a side list on the right
    private static final int COLS = 3, W = 82, GAP = 3;
    private static final int PANEL_W = 386, PANEL_H = 224;
    private static final int SIDE_X = 270, SIDE_W = 108, SIDE_H = 26;
    private static final String[] TABS = {"Skies", "Aura", "Trails", "Extras", "Themes", "Close"};
    private static int tab; // stays the same when the menu is reopened

    public SkyScreen() {
        super(Component.literal("Sky Picker"));
    }

    private int left() { return (width - PANEL_W) / 2; }
    private int top() { return (height - PANEL_H) / 2; }
    private int cardH() { return tab == 2 ? 32 : tab == 4 ? 42 : 20; }
    private int cardX(int i) { return left() + 8 + (i % COLS) * (W + 4); }
    private int cardY(int i) { return top() + 34 + (i / COLS) * (cardH() + GAP); }
    private int tabX(int t) { return left() + 8 + t * 62; }
    private int sideY(int i) { return top() + 34 + i * 30; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private int count() {
        return switch (tab) {
            case 0 -> Sky.values().length;
            case 1 -> AuraColor.values().length;
            case 2 -> Trail.values().length;
            case 3 -> Extra.values().length;
            default -> Theme.values().length;
        };
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int accent = SkyPicker.current.horizon;
        neonBox(g, left(), top(), PANEL_W, PANEL_H, accent, 0xF00B0B14);
        g.fill(left() + 8, top() + 28, left() + PANEL_W - 8, top() + 29, accent);
        g.fill(left() + SIDE_X - 6, top() + 29, left() + SIDE_X - 5, top() + PANEL_H - 8, accent);

        for (int t = 0; t < TABS.length; t++) {
            if (tab == t || inside(mouseX, mouseY, tabX(t), top() + 7, 58, 16)) {
                neonBox(g, tabX(t), top() + 7, 58, 16, accent, 0xFF23233A);
            } else {
                rounded(g, tabX(t), top() + 7, 58, 16, 0xFF17172A);
            }
            g.centeredText(font, TABS[t], tabX(t) + 29, top() + 11, 0xFFFFFFFF);
        }

        int auraColor = 0xFF000000 | SkyPicker.aura.color(SkyPicker.current);
        for (int i = 0; i < count(); i++) {
            int x = cardX(i), y = cardY(i), h = cardH();
            boolean hover = inside(mouseX, mouseY, x, y, W, h);
            switch (tab) {
                case 0 -> {
                    Sky sky = Sky.values()[i];
                    outline(g, x, y, h, sky == SkyPicker.current, hover, sky.horizon);
                    skyPreview(g, x, y, W, h, sky);
                    g.centeredText(font, sky.label, x + W / 2, y + 6, 0xFFFFFFFF);
                }
                case 1 -> {
                    AuraColor c = AuraColor.values()[i];
                    int rgb = 0xFF000000 | c.color(SkyPicker.current);
                    outline(g, x, y, h, c == SkyPicker.aura, hover, rgb);
                    fade(g, x, y, W, h, rgb, mix(rgb, 0xFF000000, 0.7f));
                    g.centeredText(font, c.label, x + W / 2, y + 6, 0xFFFFFFFF);
                }
                case 2 -> {
                    Trail trail = Trail.values()[i];
                    outline(g, x, y, h, trail == SkyPicker.trail, hover, auraColor);
                    rounded(g, x, y, W, h, 0xFF101022);
                    g.centeredText(font, trail.label, x + W / 2, y + 4, 0xFFFFFFFF);
                    trailPreview(g, x + 6, y + 23, W - 12, trail, auraColor);
                }
                case 3 -> {
                    Extra extra = Extra.values()[i];
                    boolean on = SkyPicker.extras.contains(extra);
                    outline(g, x, y, h, on, hover, auraColor);
                    rounded(g, x, y, W, h, on ? mix(auraColor, 0xFF101022, 0.6f) : 0xFF17172A);
                    g.centeredText(font, extra.label, x + W / 2, y + 6, on ? 0xFFFFFFFF : 0xFF9A9AB0);
                }
                default -> {
                    Theme theme = Theme.values()[i];
                    outline(g, x, y, h, false, hover, theme.sky.horizon);
                    skyPreview(g, x, y, W, h, theme.sky);
                    g.centeredText(font, theme.label.replace("Theme: ", ""), x + W / 2, y + 5, 0xFFFFFFFF);
                    trailPreview(g, x + 6, y + 32, W - 12, theme.trail, 0xFFFFFFFF);
                }
            }
        }

        String[][] side = {
                {"SKY", SkyPicker.current.label},
                {"AURA", SkyPicker.aura.label},
                {"TRAIL", SkyPicker.trail.label},
                {"NIGHT", SkyPicker.alwaysNight ? "ON" : "OFF"},
                {"CRYSTALS", SkyPicker.crystals ? "ON" : "OFF"},
                {"RESET", "Back to normal"}
        };
        for (int i = 0; i < side.length; i++) {
            int x = left() + SIDE_X, y = sideY(i);
            if (inside(mouseX, mouseY, x, y, SIDE_W, SIDE_H)) neonBox(g, x, y, SIDE_W, SIDE_H, accent, 0xFF23233A);
            else rounded(g, x, y, SIDE_W, SIDE_H, 0xFF17172A);
            g.centeredText(font, side[i][0], x + SIDE_W / 2, y + 4, 0xFF9A9AB0);
            g.centeredText(font, side[i][1], x + SIDE_W / 2, y + 15, 0xFFFFFFFF);
        }
    }

    private void outline(GuiGraphicsExtractor g, int x, int y, int h, boolean selected, boolean hover, int color) {
        if (selected || hover) {
            int rgb = color & 0xFFFFFF;
            rounded(g, x - 2, y - 2, W + 4, h + 4, 0x60000000 | rgb);
            rounded(g, x - 1, y - 1, W + 2, h + 2, selected ? 0xFFFFFFFF : 0xFF000000 | rgb);
        }
    }

    /** A small picture of the sky: its colors, stars and northern lights. */
    private static void skyPreview(GuiGraphicsExtractor g, int x, int y, int w, int h, Sky sky) {
        fade(g, x, y, w, h, sky.top, sky.horizon);
        if (sky.aurora != 0) {
            long now = System.currentTimeMillis();
            for (int i = 4; i < w - 4; i += 2) {
                int wave = (int) (Math.sin(i * 0.12 + now / 600.0) * h * 0.12);
                int from = y + h / 4 + wave;
                g.fill(x + i, from, x + i + 1, from + h / 3, 0x70000000 | sky.aurora);
                g.fill(x + i, from - h / 6, x + i + 1, from, 0x50000000 | sky.auroraTop);
            }
        }
        if (sky.stars > 0) {
            for (int i = 0; i < 14; i++) {
                int sx = x + 4 + (i * 29) % (w - 8), sy = y + 2 + (i * 13) % (h - 4);
                g.fill(sx, sy, sx + 1, sy + 1, ((int) (sky.stars * 220) << 24) | 0xFFFFFF);
            }
        }
    }

    /** A small picture of a trail, fading in from left to right. */
    private static void trailPreview(GuiGraphicsExtractor g, int x, int cy, int w, Trail trail, int color) {
        float scale = (float) Minecraft.getInstance().getWindow().getGuiScale();
        g.pose().pushMatrix();
        g.pose().scale(1f / scale, 1f / scale);
        int rgb = color & 0xFFFFFF;
        if (trail == Trail.OFF) {
            g.fill((int) (x * scale), (int) (cy * scale), (int) ((x + w) * scale), (int) (cy * scale) + 1, 0x60FFFFFF);
        } else if (trail == Trail.RIBBON || trail == Trail.RAINBOW) {
            int[] colors = trail == Trail.RIBBON ? new int[] {rgb}
                    : new int[] {0xFF3B3B, 0xFF9B2F, 0xFFE83B, 0x3BFF6A, 0x3BA8FF, 0xA64DFF};
            int width = (int) (w * scale);
            float thick = 6 * scale / colors.length;
            for (int i = 0; i < width; i++) {
                double wave = Math.sin(i / (scale * 9.0)) * 2 * scale;
                int alpha = 40 + 215 * i / width;
                for (int c = 0; c < colors.length; c++) {
                    int top = (int) (cy * scale + wave - 3 * scale + c * thick);
                    g.fill((int) (x * scale) + i, top, (int) (x * scale) + i + 1, (int) (top + thick + 1),
                            (alpha << 24) | colors[c]);
                }
            }
        } else {
            for (int i = 0; i < 6; i++) {
                float px = (x + 4 + i * (w - 8) / 5f) * scale;
                float py = (float) (cy + Math.sin(i * 1.7) * 2) * scale;
                float size = (2f + i * 0.45f) * scale;
                int a = (70 + i * 37) << 24;
                switch (trail) {
                    case STARS -> stamp(g, px, py, size, Trails.star(5, 0.45f), 0, a | rgb);
                    case SPARKLES -> stamp(g, px, py, size, Trails.star(4, 0.18f), 0, a | rgb);
                    case SNOW -> stamp(g, px, py, size, Trails.star(6, 0.25f), 0, a | 0xEAF6FF);
                    case HEARTS -> stamp(g, px, py, size, Trails.heart(), 0, a | rgb);
                    case DIAMONDS -> stamp(g, px, py, size,
                            new float[][] {{0, 1.3f}, {0.8f, 0}, {0, -1.3f}, {-0.8f, 0}}, 0, a | rgb);
                    case BUBBLES, RINGS -> stamp(g, px, py, size, Trails.circle(), 0.7f, a | rgb);
                    case FIRE -> stamp(g, px, py, size, Trails.circle(), 0,
                            a | (i > 3 ? 0xFFE25A : i > 1 ? 0xFF8A1F : 0xE0301E));
                    case COMET -> stamp(g, px, py, size * (0.3f + i * 0.14f), Trails.circle(), 0,
                            a | (i == 5 ? 0xFFFFFF : rgb));
                    case HELIX -> {
                        float off = (float) Math.sin(i * 1.3) * 4 * scale;
                        stamp(g, px, cy * scale + off, size * 0.5f, Trails.circle(), 0, a | rgb);
                        stamp(g, px, cy * scale - off, size * 0.5f, Trails.circle(), 0, a | 0xFFFFFF);
                    }
                    default -> { }
                }
            }
        }
        g.pose().popMatrix();
    }

    /** Fills a shape row by row in screen pixels. A hole above 0 turns it into a ring. */
    private static void stamp(GuiGraphicsExtractor g, float cx, float cy, float size,
                              float[][] shape, float hole, int color) {
        int reach = (int) Math.ceil(size * 1.3f);
        for (int dy = -reach; dy <= reach; dy++) {
            for (int dx = -reach; dx <= reach; dx++) {
                float px = dx / size, py = -dy / size;
                if (contains(shape, px, py) && (hole == 0 || !contains(shape, px / hole, py / hole))) {
                    int x = (int) cx + dx, y = (int) cy + dy;
                    g.fill(x, y, x + 1, y + 1, color);
                }
            }
        }
    }

    private static boolean contains(float[][] shape, float x, float y) {
        boolean in = false;
        for (int i = 0, j = shape.length - 1; i < shape.length; j = i++) {
            if ((shape[i][1] > y) != (shape[j][1] > y)
                    && x < (shape[j][0] - shape[i][0]) * (y - shape[i][1]) / (shape[j][1] - shape[i][1]) + shape[i][0]) {
                in = !in;
            }
        }
        return in;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            double mx = event.x(), my = event.y();
            for (int t = 0; t < TABS.length; t++) {
                if (inside(mx, my, tabX(t), top() + 7, 58, 16)) {
                    if (t == TABS.length - 1) minecraft.setScreen(null);
                    else tab = t;
                    return true;
                }
            }
            for (int i = 0; i < count(); i++) {
                if (!inside(mx, my, cardX(i), cardY(i), W, cardH())) continue;
                switch (tab) {
                    case 0 -> SkyPicker.current = Sky.values()[i];
                    case 1 -> SkyPicker.aura = AuraColor.values()[i];
                    case 2 -> SkyPicker.trail = Trail.values()[i];
                    case 3 -> toggle(Extra.values()[i]);
                    default -> Theme.values()[i].apply();
                }
                SkyPicker.save();
                return true;
            }
            for (int i = 0; i < 6; i++) {
                if (!inside(mx, my, left() + SIDE_X, sideY(i), SIDE_W, SIDE_H)) continue;
                if (i < 3) tab = i;
                else if (i == 3) SkyPicker.alwaysNight = !SkyPicker.alwaysNight;
                else if (i == 4) SkyPicker.crystals = !SkyPicker.crystals;
                else {
                    SkyPicker.current = Sky.VANILLA;
                    SkyPicker.aura = AuraColor.MATCH;
                    SkyPicker.trail = Trail.OFF;
                    SkyPicker.alwaysNight = false;
                    SkyPicker.crystals = false;
                    SkyPicker.extras.clear();
                }
                SkyPicker.save();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private static void toggle(Extra extra) {
        if (SkyPicker.extras.remove(extra)) return;
        if (extra.isWeather()) SkyPicker.extras.removeIf(Extra::isWeather); // one falling effect at a time
        SkyPicker.extras.add(extra);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        // one press of Esc or the menu key goes straight back to the game
        if (event.key() == GLFW.GLFW_KEY_ESCAPE || SkyPicker.openKey.matches(event)) {
            minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Rounded rectangle with a neon outline and soft glow. */
    static void neonBox(GuiGraphicsExtractor g, int x, int y, int w, int h, int color, int inside) {
        int rgb = color & 0xFFFFFF;
        rounded(g, x - 3, y - 3, w + 6, h + 6, 0x18000000 | rgb);
        rounded(g, x - 2, y - 2, w + 4, h + 4, 0x30000000 | rgb);
        rounded(g, x - 1, y - 1, w + 2, h + 2, 0xFF000000 | rgb);
        rounded(g, x, y, w, h, inside);
    }

    static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        fade(g, x, y, w, h, color, color);
    }

    /** Rounded rectangle drawn in real screen pixels, blending from the top color to the bottom color. */
    private static void fade(GuiGraphicsExtractor g, int x, int y, int w, int h, int top, int bottom) {
        float scale = (float) Minecraft.getInstance().getWindow().getGuiScale();
        int px = Math.round(x * scale), py = Math.round(y * scale);
        int pw = Math.round(w * scale), ph = Math.round(h * scale);
        int r = Math.min(Math.round(6 * scale), Math.min(pw, ph) / 2);

        g.pose().pushMatrix();
        g.pose().scale(1f / scale, 1f / scale);
        for (int row = 0; row < ph; row++) {
            int color = top == bottom ? top : mix(top, bottom, row / (float) Math.max(1, ph - 1));
            int edgeRow = Math.min(row, ph - 1 - row);
            double inset = 0;
            if (edgeRow < r) {
                double dy = r - edgeRow - 0.5;
                inset = r - Math.sqrt(r * (double) r - dy * dy);
            }
            int solid = (int) Math.ceil(inset);
            g.fill(px + solid, py + row, px + pw - solid, py + row + 1, color);
            if (solid > 0) {
                int soft = ((int) ((color >>> 24) * (solid - inset)) << 24) | (color & 0xFFFFFF);
                g.fill(px + solid - 1, py + row, px + solid, py + row + 1, soft);
                g.fill(px + pw - solid, py + row, px + pw - solid + 1, py + row + 1, soft);
            }
        }
        g.pose().popMatrix();
    }

    static int mix(int a, int b, float t) {
        int out = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int from = (a >> shift) & 0xFF, to = (b >> shift) & 0xFF;
            out |= (int) (from + (to - from) * t) << shift;
        }
        return out;
    }
}
