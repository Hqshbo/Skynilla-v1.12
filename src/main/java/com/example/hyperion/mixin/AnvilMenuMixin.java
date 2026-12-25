package com.example.hyperion.mixin;

import com.example.hyperion.Scrolls;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
    @Shadow @Final private DataSlot cost;

    // RETURN catches every exit of the vanilla method, including early ones
    @Inject(method = "createResult", at = @At("RETURN"))
    private void hyperion$applyScroll(CallbackInfo ci) {
        AnvilMenu menu = (AnvilMenu) (Object) this;
        ItemStack sword = menu.getSlot(0).getItem();
        ItemStack scroll = menu.getSlot(1).getItem();
        if (!Scrolls.canApply(sword, scroll)) return;

        menu.getSlot(2).set(Scrolls.apply(sword, scroll));
        cost.set(50);
        menu.broadcastChanges();
    }
}
