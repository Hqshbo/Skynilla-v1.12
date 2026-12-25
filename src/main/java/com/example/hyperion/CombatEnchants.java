package com.example.hyperion;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;

/** Lifesteal: 0.5, 1 or 1.5 hearts per melee hit. */
public final class CombatEnchants {
    // One heal per tick, so sweeping attacks don't heal once per mob
    private static final Map<UUID, Long> LAST_HEAL = new HashMap<>();

    public static void initialize() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
            if (!blocked && taken > 0) heal(source);
        });
        // The killing blow does not fire AFTER_DAMAGE
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> heal(source));
    }

    private static void heal(DamageSource source) {
        if (!source.is(DamageTypes.PLAYER_ATTACK) || !(source.getEntity() instanceof Player player)) return;
        int level = Enchants.level(player.getMainHandItem(), Enchants.LIFESTEAL);
        if (level == 0) return;
        long now = player.level().getGameTime();
        Long last = LAST_HEAL.put(player.getUUID(), now);
        if (last != null && last == now) return;
        player.heal(level); // 1 health point is half a heart
    }
}
