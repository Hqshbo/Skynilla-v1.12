package com.example.hyperion;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

/** Stores which scrolls a Hyperion has, as bit flags in the item's custom data. */
public final class Scrolls {
    public static final int IMPLOSION = 1, WITHER_SHIELD = 2, SHADOW_WARP = 4, ALL = 7;
    private static final String KEY = "hyperion_scrolls";

    public static int get(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntOr(KEY, 0);
    }

    public static int flagOf(ItemStack scroll) {
        if (scroll.is(ModItems.IMPLOSION_SCROLL)) return IMPLOSION;
        if (scroll.is(ModItems.WITHER_SHIELD_SCROLL)) return WITHER_SHIELD;
        if (scroll.is(ModItems.SHADOW_WARP_SCROLL)) return SHADOW_WARP;
        return 0;
    }

    public static boolean canApply(ItemStack sword, ItemStack scroll) {
        int flag = flagOf(scroll);
        return flag != 0 && sword.is(ModItems.HYPERION) && (get(sword) & flag) == 0;
    }

    public static ItemStack apply(ItemStack sword, ItemStack scroll) {
        ItemStack result = sword.copy();
        int flags = get(sword) | flagOf(scroll);
        CompoundTag tag = result.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putInt(KEY, flags);
        result.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));

        List<Component> lore = new ArrayList<>();
        if (flags == ALL) {
            lore.add(line("Ability: Wither Impact (right click)", ChatFormatting.GOLD));
        } else {
            if ((flags & IMPLOSION) != 0) lore.add(line("Implosion", ChatFormatting.DARK_PURPLE));
            if ((flags & WITHER_SHIELD) != 0) lore.add(line("Wither Shield", ChatFormatting.DARK_PURPLE));
            if ((flags & SHADOW_WARP) != 0) lore.add(line("Shadow Warp", ChatFormatting.DARK_PURPLE));
        }
        result.set(DataComponents.LORE, new ItemLore(lore));
        return result;
    }

    private static Component line(String text, ChatFormatting color) {
        return Component.literal(text).withStyle(color);
    }
}
