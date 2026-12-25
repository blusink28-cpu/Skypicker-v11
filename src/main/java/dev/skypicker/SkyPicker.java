package dev.skypicker;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class SkyPicker implements ClientModInitializer {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("skypicker.txt");
    public static Sky current = Sky.VANILLA;
    public static AuraColor aura = AuraColor.MATCH;
    public static boolean alwaysNight = true;
    public static boolean crystals = true;
    public static Trail trail = Trail.STARS;
    public static final EnumSet<Extra> extras = EnumSet.noneOf(Extra.class);
    static KeyMapping openKey;

    @Override
    public void onInitializeClient() {
        try {
            var lines = Files.readAllLines(FILE);
            current = Sky.valueOf(lines.get(0).trim());
            aura = AuraColor.valueOf(lines.get(1).trim());
            alwaysNight = Boolean.parseBoolean(lines.get(2).trim());
            trail = Trail.valueOf(lines.get(3).trim());
            crystals = Boolean.parseBoolean(lines.get(4).trim());
            for (String name : lines.get(5).split(",")) extras.add(Extra.valueOf(name.trim()));
        } catch (Exception ignored) {
            // first launch or an older file: keep the defaults for the rest
        }
        Aurora.register();
        Aura.register();
        Trails.register();
        Extras.register();
        openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skypicker.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new SkyScreen());
            }
        });
    }

    public static void select(Sky sky) {
        current = sky;
        save();
    }

    public static void save() {
        try {
            Files.writeString(FILE, current.name() + "\n" + aura.name() + "\n" + alwaysNight
                    + "\n" + trail.name() + "\n" + crystals
                    + "\n" + String.join(",", extras.stream().map(Enum::name).toList()));
        } catch (Exception e) {
            System.err.println("[Sky Picker] Could not save: " + e);
        }
    }
}
