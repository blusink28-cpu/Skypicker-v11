package dev.skypicker.mixin;

import dev.skypicker.Hud;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Inject(method = "extractItemHotbar", at = @At("HEAD"))
    private void skypicker$hotbar(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        Hud.hotbar(graphics);
    }
}
