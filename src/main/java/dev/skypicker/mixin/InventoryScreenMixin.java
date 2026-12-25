package dev.skypicker.mixin;

import dev.skypicker.Hud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public class InventoryScreenMixin {
    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void skypicker$panel(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ContainerAccessor screen = (ContainerAccessor) this;
        Hud.inventory(graphics, screen.skypicker$left(), screen.skypicker$top());
    }

    // white title, so it can be read on the dark panel
    @Inject(method = "extractLabels", at = @At("HEAD"), cancellable = true)
    private void skypicker$title(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
        graphics.text(Minecraft.getInstance().font, "Crafting", 97, 8, 0xFFFFFFFF);
        ci.cancel();
    }
}
