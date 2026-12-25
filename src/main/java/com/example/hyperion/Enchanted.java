package com.example.hyperion;

import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.Rarity;

/** Enchanted materials and other recipes that need more than one item in a slot. */
public final class Enchanted {
    private static final int SLOTS = 5;
    private static final int ORE_PER_SLOT = 5;
    private static final int DROP_PER_SLOT = 10;
    private static final int CROP_PER_SLOT = 15;

    private static final String[] ORES = {"coal", "iron_ingot", "copper_ingot", "gold_ingot", "redstone", "lapis_lazuli", "diamond", "emerald", "quartz", "netherite_scrap"};
    private static final String[] DROPS = {"bone", "rotten_flesh", "ender_pearl", "string", "spider_eye", "gunpowder", "slime_ball", "magma_cream", "blaze_rod", "breeze_rod", "ghast_tear", "phantom_membrane", "prismarine_shard", "feather", "leather"};

    private static final String[] CROPS = {"wheat", "carrot", "potato", "beetroot", "melon_slice", "pumpkin",
            "cocoa_beans", "sugar_cane", "nether_wart"};
    private static final String[] BLOCKS = {"diamond", "emerald", "gold", "redstone", "lapis", "quartz",
            "iron", "copper", "netherite"};

    /** A result and how many items it takes from each of the nine slots. */
    public record Match(Item output, ResourceKey<Enchantment> enchantment, int[] counts) {
        public ItemStack result(RegistryAccess registries) {
            ItemStack stack = new ItemStack(output);
            if (enchantment != null) {
                stack.enchant(registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment), 1);
            }
            return stack;
        }
    }

    private record Recipe(Item output, int perSlot) {}

    private static final Map<Item, Recipe> RECIPES = new LinkedHashMap<>();

    public static void initialize() {
        for (String name : ORES) add(name, ORE_PER_SLOT);
        for (String name : DROPS) add(name, DROP_PER_SLOT);
        for (String name : CROPS) add(name, CROP_PER_SLOT);
        // Plain items rather than BlockItems, so they can't be placed
        for (String name : BLOCKS) {
            Item block = create("enchanted_" + name + "_block", Tier.EPIC);
            CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(tab -> tab.accept(block));
        }
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(tab -> {
            for (Recipe recipe : RECIPES.values()) tab.accept(recipe.output());
        });
    }

    private static void add(String vanillaName, int perSlot) {
        Item input = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("minecraft", vanillaName));
        RECIPES.put(input, new Recipe(create("enchanted_" + vanillaName, Tier.RARE), perSlot));
    }

    private static Item create(String name, Tier tier) {
        Item item = ModItems.register(name, Item::new, new Item.Properties()
                .rarity(Rarity.UNCOMMON)
                .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
        ModItems.tier(item, tier);
        return item;
    }

    private static Item mod(String name) {
        return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(HyperionMod.MOD_ID, name));
    }

    /** Returns the matching stacked recipe for a 3x3 grid, or null. */
    public static Match match(CraftingContainer grid) {
        if (grid.getWidth() != 3 || grid.getHeight() != 3) return null;

        // Enchanted materials: the first five slots
        Item first = grid.getItem(0).getItem();
        Recipe recipe = RECIPES.get(first);
        if (recipe != null) {
            Item[] items = new Item[9];
            int[] counts = new int[9];
            for (int slot = 0; slot < SLOTS; slot++) {
                items[slot] = first;
                counts[slot] = recipe.perSlot();
            }
            if (fits(grid, items, counts)) return new Match(recipe.output(), null, counts);
        }

        // Replenish book: 16 Enchanted Potatoes with paper above, below, left and right
        Item[] book = new Item[9];
        int[] amounts = new int[9];
        for (int slot : new int[] {1, 3, 5, 7}) {
            book[slot] = Items.PAPER;
            amounts[slot] = 1;
        }
        book[4] = mod("enchanted_potato");
        amounts[4] = 16;
        if (fits(grid, book, amounts)) return new Match(Items.ENCHANTED_BOOK, Enchants.REPLENISH, amounts);

        // Aspect of the End: a sword shape in any column
        for (int column = 0; column < 3; column++) {
            Item[] items = new Item[9];
            int[] counts = new int[9];
            items[column] = items[column + 3] = mod("enchanted_ender_pearl");
            counts[column] = counts[column + 3] = 4;
            items[column + 6] = mod("enchanted_diamond");
            counts[column + 6] = 1;
            if (fits(grid, items, counts)) return new Match(ModItems.ASPECT_OF_THE_END, null, counts);
        }
        return null;
    }

    private static boolean fits(CraftingContainer grid, Item[] items, int[] counts) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = grid.getItem(slot);
            if (items[slot] == null) {
                if (!stack.isEmpty()) return false;
            } else if (!stack.is(items[slot]) || stack.getCount() < counts[slot]) {
                return false;
            }
        }
        return true;
    }
}
