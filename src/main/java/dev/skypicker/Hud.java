package dev.skypicker;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.HumanoidArm;

/** Rounded hotbar and inventory in the colors of the chosen sky. */
public final class Hud {
    private Hud() {}

    private static int accent() { return SkyPicker.current.horizon; }
    private static int panel() { return SkyScreen.mix(SkyPicker.current.top, 0xFF07070C, 0.6f); }
    private static int slot() { return SkyScreen.mix(panel(), accent(), 0.18f); }

    public static void hotbar(GuiGraphicsExtractor g) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - 22;

        SkyScreen.neonBox(g, x, y, 182, 21, accent(), panel());
        int selected = player.getInventory().getSelectedSlot();
        for (int i = 0; i < 9; i++) {
            int sx = x + 2 + i * 20;
            if (i == selected) SkyScreen.neonBox(g, sx, y + 2, 18, 18, 0xFFFFFFFF, slot());
            else SkyScreen.rounded(g, sx, y + 2, 18, 18, slot());
        }
        if (!player.getOffhandItem().isEmpty()) {
            int ox = player.getMainArm() == HumanoidArm.RIGHT ? x - 28 : x + 188;
            SkyScreen.neonBox(g, ox, y, 22, 21, accent(), panel());
        }
    }

    public static void inventory(GuiGraphicsExtractor g, int x, int y) {
        // drawn in four strips so the window with your player model stays clear
        int[][] strips = {
                {x - 4, y - 4, x + 180, y + 8},
                {x - 4, y + 78, x + 180, y + 170},
                {x - 4, y + 8, x + 26, y + 78},
                {x + 75, y + 8, x + 180, y + 78}
        };
        for (int[] s : strips) {
            g.enableScissor(s[0], s[1], s[2], s[3]);
            SkyScreen.neonBox(g, x, y, 176, 166, accent(), panel());
            g.disableScissor();
        }
        for (int i = 0; i < 4; i++) box(g, x + 8, y + 8 + i * 18);        // armor
        box(g, x + 77, y + 62);                                           // offhand
        for (int i = 0; i < 4; i++) box(g, x + 98 + (i % 2) * 18, y + 18 + (i / 2) * 18); // crafting
        box(g, x + 154, y + 28);                                          // result
        for (int column = 0; column < 9; column++) {
            for (int row = 0; row < 3; row++) box(g, x + 8 + column * 18, y + 84 + row * 18);
            box(g, x + 8 + column * 18, y + 142);
        }
        g.fill(x + 137, y + 35, x + 149, y + 37, accent());               // crafting arrow
    }

    private static void box(GuiGraphicsExtractor g, int x, int y) {
        SkyScreen.rounded(g, x - 1, y - 1, 18, 18, slot());
    }
}
