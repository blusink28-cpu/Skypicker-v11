package dev.skypicker.mixin;

import dev.skypicker.Sky;
import dev.skypicker.SkyPicker;
import net.minecraft.client.Minecraft;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnvironmentAttributeProbe.class)
public class EnvironmentAttributeProbeMixin {
    @Inject(method = "getValue", at = @At("RETURN"), cancellable = true)
    private void skypicker$recolor(EnvironmentAttribute<?> attribute, float partialTicks,
                                   CallbackInfoReturnable<Object> cir) {
        Sky sky = SkyPicker.current;
        var level = Minecraft.getInstance().level;
        if (level == null || level.dimension() != Level.OVERWORLD) return;

        // looks only: the world's real time is never changed
        if (SkyPicker.alwaysNight) {
            if (attribute == EnvironmentAttributes.SUN_ANGLE) cir.setReturnValue(180f);
            else if (attribute == EnvironmentAttributes.MOON_ANGLE) cir.setReturnValue(325f);
            else if (attribute == EnvironmentAttributes.STAR_ANGLE) cir.setReturnValue(180f);
            else if (attribute == EnvironmentAttributes.STAR_BRIGHTNESS) cir.setReturnValue(0.5f);
            else if (attribute == EnvironmentAttributes.SKY_LIGHT_FACTOR) cir.setReturnValue(0.45f);
            else if (attribute == EnvironmentAttributes.SUNRISE_SUNSET_COLOR) cir.setReturnValue(0);
            else if (sky == Sky.VANILLA) {
                if (attribute == EnvironmentAttributes.SKY_COLOR) cir.setReturnValue(0xFF03040C);
                else if (attribute == EnvironmentAttributes.FOG_COLOR) cir.setReturnValue(0xFF0B1024);
                else if (attribute == EnvironmentAttributes.CLOUD_COLOR) cir.setReturnValue(0x66202840);
            }
        }
        if (sky == Sky.VANILLA) return;

        if (attribute == EnvironmentAttributes.SKY_COLOR) cir.setReturnValue(sky.top);
        else if (attribute == EnvironmentAttributes.FOG_COLOR) cir.setReturnValue(sky.horizon);
        else if (attribute == EnvironmentAttributes.STAR_BRIGHTNESS) cir.setReturnValue(sky.stars);
    }
}
