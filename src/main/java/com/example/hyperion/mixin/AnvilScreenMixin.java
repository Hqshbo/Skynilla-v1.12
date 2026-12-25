package com.example.hyperion.mixin;

import com.example.hyperion.Scrolls;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin {
    // Stops the "Too Expensive!" label for the 50 level scroll upgrade
    @ModifyConstant(method = "extractLabels", constant = @Constant(intValue = 40), require = 0)
    private int hyperion$allowScrollCost(int limit) {
        AnvilMenu menu = (AnvilMenu) ((AbstractContainerScreen<?>) (Object) this).getMenu();
        return Scrolls.canApply(menu.getSlot(0).getItem(), menu.getSlot(1).getItem()) ? Integer.MAX_VALUE : limit;
    }
}
