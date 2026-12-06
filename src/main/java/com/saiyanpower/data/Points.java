package com.saiyanpower.data;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

/**
 * The point system. Every mob gives at least 10 points, and tougher mobs give more:
 * normally 1 point per heart (a 20-heart mob = 20, a 50-heart Ravager = 50),
 * and bosses have their own big rewards (Warden 250, Ender Dragon 500, ...).
 */
public final class Points {
    public static final int BASE = 10;

    private static final Map<EntityType<?>, Integer> SPECIAL = new HashMap<>();

    static {
        SPECIAL.put(EntityType.ENDER_DRAGON, 500);
        SPECIAL.put(EntityType.WITHER, 350);
        SPECIAL.put(EntityType.WARDEN, 250);
        SPECIAL.put(EntityType.ELDER_GUARDIAN, 100);
    }

    private Points() {}

    public static int forMob(LivingEntity victim) {
        Integer fixed = SPECIAL.get(victim.getType());
        if (fixed != null) return fixed;
        int hearts = Math.round(victim.getMaxHealth() / 2.0F);
        return Math.max(BASE, hearts);
    }
}
