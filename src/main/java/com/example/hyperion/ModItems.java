package com.example.hyperion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemLore;

public class ModItems {
    // Must stay above the item fields, which add to it
    public static final Map<Item, Tier> TIERS = new HashMap<>();
    private static final List<Item> EXTRAS = new ArrayList<>();

    public static final Item UNREFINED_WITHER_BLADE = register("unrefined_wither_blade", Item::new,
            new Item.Properties().sword(ToolMaterial.DIAMOND, 3f, -2.4f).fireResistant().rarity(Rarity.RARE));

    public static final Item HYPERION = register("hyperion", HyperionItem::new,
            new Item.Properties().sword(ToolMaterial.NETHERITE, 4f, -2.4f).fireResistant().rarity(Rarity.EPIC));

    public static final Item IMPLOSION_SCROLL = scroll("implosion_scroll", "Implosion",
            text("Deals ", ChatFormatting.GRAY).append(text("5 hearts", ChatFormatting.RED))
                    .append(text(" of damage to nearby", ChatFormatting.GRAY)),
            text("mobs in a 5 block radius.", ChatFormatting.GRAY));
    public static final Item WITHER_SHIELD_SCROLL = scroll("wither_shield_scroll", "Wither Shield",
            text("Reduces damage taken for ", ChatFormatting.GRAY).append(text("5 seconds", ChatFormatting.GREEN)),
            text("and grants an ", ChatFormatting.GRAY).append(text("Absorption", ChatFormatting.GOLD))
                    .append(text(" shield.", ChatFormatting.GRAY)));
    public static final Item SHADOW_WARP_SCROLL = scroll("shadow_warp_scroll", "Shadow Warp",
            text("Warps you up to ", ChatFormatting.GRAY).append(text("8 blocks", ChatFormatting.GREEN)),
            text("ahead of where you look.", ChatFormatting.GRAY));

    public static final Item NECRONS_HANDLE = extra("necrons_handle", Tier.LEGENDARY);
    public static final Item ASPECT_OF_THE_END = keep(register("aspect_of_the_end", AspectOfTheEndItem::new,
            new Item.Properties().sword(ToolMaterial.DIAMOND, 3f, -2.4f).rarity(Rarity.RARE)), Tier.RARE);

    static {
        tier(UNREFINED_WITHER_BLADE, Tier.EPIC);
        tier(HYPERION, Tier.LEGENDARY);
        tier(IMPLOSION_SCROLL, Tier.EPIC);
        tier(WITHER_SHIELD_SCROLL, Tier.EPIC);
        tier(SHADOW_WARP_SCROLL, Tier.EPIC);
        // These drop from the Tier 4 slayer bosses once slayers are added
        for (String name : new String[] {"wretched_brain", "primordial_eye", "everbone_marrow", "alien_core", "the_inferno"}) {
            extra(name, Tier.LEGENDARY);
        }
        for (String crop : DivineCrops.NAMES) extra("divine_" + crop, Tier.DIVINE);
    }

    static void tier(Item item, Tier tier) {
        TIERS.put(item, tier);
    }

    private static Item keep(Item item, Tier tier) {
        tier(item, tier);
        EXTRAS.add(item);
        return item;
    }

    private static Item extra(String name, Tier tier) {
        return keep(register(name, Item::new, new Item.Properties().fireResistant()), tier);
    }

    private static MutableComponent text(String value, ChatFormatting color) {
        return Component.literal(value).withStyle(style -> style.withColor(color).withItalic(false));
    }

    // SkyBlock-style tooltip. Scrolls are Epic there, which is dark purple
    private static Item scroll(String name, String ability, Component first, Component second) {
        List<Component> lore = List.of(
                text("Combinable in Anvil", ChatFormatting.GRAY),
                text("Applies the " + ability + " ability when", ChatFormatting.GRAY),
                text("combined with a Hyperion.", ChatFormatting.GRAY),
                Component.empty(),
                text("Ability: " + ability + " ", ChatFormatting.GOLD)
                        .append(text("RIGHT CLICK", ChatFormatting.YELLOW).withStyle(ChatFormatting.BOLD)),
                first,
                second,
                Component.empty(),
                text("EPIC ABILITY SCROLL", ChatFormatting.DARK_PURPLE).withStyle(ChatFormatting.BOLD));
        return register(name, Item::new, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)
                .component(DataComponents.LORE, new ItemLore(lore)));
    }

    static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(HyperionMod.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
    }

    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(tab -> {
            EXTRAS.forEach(tab::accept);
            tab.accept(UNREFINED_WITHER_BLADE);
            tab.accept(HYPERION);
            tab.accept(IMPLOSION_SCROLL);
            tab.accept(WITHER_SHIELD_SCROLL);
            tab.accept(SHADOW_WARP_SCROLL);
        });
    }
}
