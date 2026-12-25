package com.example.hyperion;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class AspectOfTheEndItem extends Item {
    private static final int MAX_CHARGES = 15;
    private static final int RECHARGE_TICKS = 200; // 10 seconds per charge
    private static final int COOLDOWN_TICKS = 1;   // 0.05 seconds

    // Charges belong to the player, so carrying two swords gives no extra charges
    private static final Map<UUID, Charges> CHARGES = new HashMap<>();

    private static final class Charges {
        int used;
        long nextRefill;
    }

    public AspectOfTheEndItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;

        int rechargeTicks = Enchants.abilityTicks(player.getItemInHand(hand), RECHARGE_TICKS);
        long now = server.getServer().overworld().getGameTime();
        Charges charges = CHARGES.computeIfAbsent(player.getUUID(), id -> new Charges());
        // A time far in the future means another world was loaded, so start full
        if (charges.nextRefill > now + RECHARGE_TICKS) charges.used = 0;
        while (charges.used > 0 && now >= charges.nextRefill) {
            charges.used--;
            charges.nextRefill += rechargeTicks;
        }
        if (charges.used >= MAX_CHARGES) {
            player.sendOverlayMessage(Component.literal("No teleport charges left"));
            return InteractionResult.FAIL;
        }
        if (charges.used == 0) charges.nextRefill = now + rechargeTicks;
        charges.used++;

        Teleport.forward(server, player, 10.0);
        player.getCooldowns().addCooldown(player.getItemInHand(hand), COOLDOWN_TICKS);
        player.sendOverlayMessage(Component.literal("Charges: " + (MAX_CHARGES - charges.used) + "/" + MAX_CHARGES));
        return InteractionResult.SUCCESS;
    }
}
