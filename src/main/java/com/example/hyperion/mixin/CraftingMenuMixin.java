package com.example.hyperion.mixin;

import com.example.hyperion.Enchanted;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CraftingMenu.class)
public abstract class CraftingMenuMixin {
    @Inject(method = "slotsChanged", at = @At("TAIL"))
    private void hyperion$enchantedResult(Container container, CallbackInfo ci) {
        if (!(container instanceof CraftingContainer grid)) return;
        Enchanted.Match recipe = Enchanted.match(grid);
        if (recipe == null) return;

        CraftingMenu menu = (CraftingMenu) (Object) this;
        // Slot 10 is the first player inventory slot
        if (!(menu.getSlot(10).container instanceof Inventory inventory)) return;
        menu.getSlot(0).set(recipe.result(inventory.player.level().registryAccess()));
        menu.broadcastChanges();
    }
}
