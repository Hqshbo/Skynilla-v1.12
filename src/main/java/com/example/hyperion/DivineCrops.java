package com.example.hyperion;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class DivineCrops {
    public static final String[] NAMES = {"carrot", "wheat", "melon", "cocoa_bean", "pumpkin", "beetroot", "potato"};
    private static final int ONE_IN = 10; // TEST VALUE for this build only. Normal value: 100_000

    public static void initialize() {
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (level.isClientSide() || player.isCreative()) return;
            String crop = ripeCrop(state);
            if (crop == null || level.getRandom().nextInt(ONE_IN) != 0) return;
            Block.popResource(level, pos, new ItemStack(BuiltInRegistries.ITEM.getValue(
                    Identifier.fromNamespaceAndPath(HyperionMod.MOD_ID, "divine_" + crop))));
        });
    }

    /** The divine crop this block can drop, or null if it is not a ripe crop. */
    private static String ripeCrop(BlockState state) {
        String block = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (block.equals("melon") || block.equals("pumpkin")) return block;
        if (state.getBlock() instanceof CocoaBlock) {
            return state.getValue(CocoaBlock.AGE) == 2 ? "cocoa_bean" : null;
        }
        if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
            return switch (block) {
                case "wheat" -> "wheat";
                case "carrots" -> "carrot";
                case "potatoes" -> "potato";
                case "beetroots" -> "beetroot";
                default -> null;
            };
        }
        return null;
    }
}
