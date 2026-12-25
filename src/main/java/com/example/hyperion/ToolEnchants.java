package com.example.hyperion;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Smelting Touch, Harvesting and Replenish. They act at the end of the tick, once drops exist. */
public final class ToolEnchants {
    private record Broken(ServerLevel level, Player player, BlockPos pos, BlockState state,
                          boolean smelt, int harvesting, boolean replenish) {}

    private static final List<Broken> PENDING = new ArrayList<>();

    public static void initialize() {
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (!(level instanceof ServerLevel server)) return;
            ItemStack tool = player.getMainHandItem();
            boolean smelt = Enchants.level(tool, Enchants.SMELTING_TOUCH) > 0;
            int harvesting = Enchants.level(tool, Enchants.HARVESTING);
            boolean replenish = Enchants.level(tool, Enchants.REPLENISH) > 0;
            if (smelt || harvesting > 0 || replenish) {
                PENDING.add(new Broken(server, player, pos.immutable(), state, smelt, harvesting, replenish));
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(minecraftServer -> {
            Set<ItemEntity> done = new HashSet<>();
            for (Broken broken : PENDING) handle(broken, done);
            PENDING.clear();
        });
    }

    private static void handle(Broken b, Set<ItemEntity> done) {
        boolean ripe = isRipe(b.state());
        for (ItemEntity entity : b.level().getEntitiesOfClass(ItemEntity.class,
                new AABB(b.pos()).inflate(0.5), e -> e.tickCount <= 2)) {
            if (!done.add(entity)) continue;
            ItemStack stack = entity.getItem();
            if (b.smelt()) {
                Item ingot = stack.is(Items.RAW_IRON) ? Items.IRON_INGOT
                        : stack.is(Items.RAW_COPPER) ? Items.COPPER_INGOT
                        : stack.is(Items.RAW_GOLD) ? Items.GOLD_INGOT : null;
                if (ingot != null) entity.setItem(new ItemStack(ingot, stack.getCount()));
            }
            // Only ripe crops, and only vanilla drops, so Divine crops are never multiplied
            if (b.harvesting() > 0 && ripe
                    && BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("minecraft")) {
                float multiplier = b.harvesting() == 1 ? 2.0f : b.harvesting() == 2 ? 3.0f : 3.5f;
                float total = stack.getCount() * multiplier;
                int count = (int) total;
                if (b.level().getRandom().nextFloat() < total - count) count++;
                ItemStack more = stack.copy();
                more.setCount(Math.min(count, more.getMaxStackSize()));
                entity.setItem(more);
            }
        }
        if (b.replenish()) replant(b);
    }

    private static boolean isRipe(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof CropBlock crop) return crop.isMaxAge(state);
        if (block instanceof CocoaBlock) return state.getValue(CocoaBlock.AGE) == 2;
        if (block instanceof NetherWartBlock) return state.getValue(NetherWartBlock.AGE) == 3;
        return false;
    }

    private static void replant(Broken b) {
        Item seed = switch (BuiltInRegistries.BLOCK.getKey(b.state().getBlock()).getPath()) {
            case "wheat" -> Items.WHEAT_SEEDS;
            case "carrots" -> Items.CARROT;
            case "potatoes" -> Items.POTATO;
            case "beetroots" -> Items.BEETROOT_SEEDS;
            case "cocoa" -> Items.COCOA_BEANS;
            case "nether_wart" -> Items.NETHER_WART;
            default -> null;
        };
        if (seed == null || !b.level().getBlockState(b.pos()).isAir()) return;

        // Cocoa keeps the side of the log it was on
        BlockState young = b.state().getBlock() instanceof CocoaBlock
                ? b.state().setValue(CocoaBlock.AGE, 0)
                : b.state().getBlock().defaultBlockState();
        if (!young.canSurvive(b.level(), b.pos())) return;

        if (!b.player().isCreative()) {
            ItemStack found = null;
            for (int slot = 0; slot < b.player().getInventory().getContainerSize(); slot++) {
                ItemStack stack = b.player().getInventory().getItem(slot);
                if (stack.is(seed)) {
                    found = stack;
                    break;
                }
            }
            if (found == null) return;
            found.shrink(1);
        }
        b.level().setBlockAndUpdate(b.pos(), young);
    }
}
