package com.example.hyperion.mixin;

import com.example.hyperion.Enchanted;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResultSlot.class)
public abstract class ResultSlotMixin {
    @Shadow @Final private CraftingContainer craftSlots;

    // Vanilla takes 1 item per slot; these recipes can take more
    @Inject(method = "onTake", at = @At("HEAD"), cancellable = true)
    private void hyperion$consumeStacks(Player player, ItemStack carried, CallbackInfo ci) {
        Enchanted.Match recipe = Enchanted.match(craftSlots);
        if (recipe == null) return;

        for (int slot = 0; slot < 9; slot++) {
            if (recipe.counts()[slot] > 0) craftSlots.removeItem(slot, recipe.counts()[slot]);
        }
        ci.cancel();
    }
}
