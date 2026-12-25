package com.example.hyperion;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.functions.SetEnchantmentsFunction;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public class HyperionMod implements ModInitializer {
    public static final String MOD_ID = "hyperion";

    // Drop chances (1.0 = 100%)
    private static final float IMPLOSION_CHANCE = 0.10f;
    private static final float WITHER_SHIELD_CHANCE = 0.015f;
    private static final float SHADOW_WARP_CHANCE = 0.025f;

    private static final float ENERGIZER_CHANCE = 0.08f;

    @Override
    public void onInitialize() {
        ModItems.initialize();
        Enchanted.initialize();
        DivineCrops.initialize();
        ToolEnchants.initialize();
        CombatEnchants.initialize();

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity.getType() == EntityTypes.WITHER
                    && source.getEntity() instanceof Player
                    && entity.level() instanceof ServerLevel level
                    && level.getRandom().nextFloat() < IMPLOSION_CHANCE) {
                entity.spawnAtLocation(level, new ItemStack(ModItems.IMPLOSION_SCROLL));
            }
        });

        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            if (key.identifier().getPath().equals("chests/trial_chambers/reward_ominous")) {
                var energizer = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchants.ENERGIZER);
                table.withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(ENERGIZER_CHANCE))
                        .add(LootItem.lootTableItem(Items.BOOK).apply(new SetEnchantmentsFunction.Builder()
                                .withEnchantment(energizer, ConstantValue.exactly(1)))));
            }
            if (key.equals(BuiltInLootTables.END_CITY_TREASURE)) {
                table.withPool(rare(ModItems.WITHER_SHIELD_SCROLL, WITHER_SHIELD_CHANCE));
            } else if (key.equals(BuiltInLootTables.ANCIENT_CITY)
                    || key.equals(BuiltInLootTables.ANCIENT_CITY_ICE_BOX)) {
                table.withPool(rare(ModItems.SHADOW_WARP_SCROLL, SHADOW_WARP_CHANCE));
            }
        });
    }

    private static LootPool.Builder rare(Item item, float chance) {
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .when(LootItemRandomChanceCondition.randomChance(chance))
                .add(LootItem.lootTableItem(item));
    }
}
