package com.example.hyperion.mixin;

import com.example.hyperion.ModItems;
import com.example.hyperion.Tier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "getHoverName", at = @At("RETURN"), cancellable = true)
    private void hyperion$tierColor(CallbackInfoReturnable<Component> cir) {
        Tier tier = ModItems.TIERS.get(((ItemStack) (Object) this).getItem());
        if (tier != null) {
            cir.setReturnValue(Component.empty().append(cir.getReturnValue())
                    .withStyle(style -> style.withColor(tier.color())));
        }
    }
}
