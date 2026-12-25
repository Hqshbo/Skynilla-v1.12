package com.example.hyperion.mixin;

import com.example.hyperion.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderDragon.class)
public abstract class EnderDragonMixin {
    @Unique private boolean hyperion$handleGiven;

    // Given straight to the nearest player, so it can't fall into the exit portal
    @Inject(method = "tickDeath", at = @At("HEAD"))
    private void hyperion$giveHandle(CallbackInfo ci) {
        EnderDragon dragon = (EnderDragon) (Object) this;
        if (hyperion$handleGiven || !(dragon.level() instanceof ServerLevel level)) return;
        Player player = level.getNearestPlayer(dragon, 512.0);
        if (player == null) return;
        hyperion$handleGiven = true;
        ItemStack handle = new ItemStack(ModItems.NECRONS_HANDLE);
        if (!player.getInventory().add(handle)) player.drop(handle, false);
    }
}
