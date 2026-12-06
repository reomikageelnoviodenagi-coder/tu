package com.saiyanpower.server;

import com.saiyanpower.entity.KamehamehaEntity;
import com.saiyanpower.entity.ModEntities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Keeps track of each player's Kamehameha so there is only ever one at a time. */
public final class Beams {
    public static final int DURATION = KamehamehaEntity.CHARGE_TICKS + KamehamehaEntity.DURATION;
    public static final float DAMAGE = KamehamehaEntity.DAMAGE;

    private static final Map<UUID, KamehamehaEntity> ACTIVE = new HashMap<>();

    private Beams() {}

    public static void start(ServerPlayer p, float damage, boolean red) {
        remove(p.getUUID());
        KamehamehaEntity k = new KamehamehaEntity(ModEntities.KAMEHAMEHA.get(), p.level());
        k.setOwner(p);
        k.setDamage(damage);
        k.setRed(red);
        Vec3 look = p.getLookAngle();
        Vec3 s = p.getEyePosition().add(look.scale(0.8));
        k.setPos(s.x, s.y, s.z);
        p.level().addFreshEntity(k);
        ACTIVE.put(p.getUUID(), k);
    }

    public static void remove(UUID id) {
        KamehamehaEntity k = ACTIVE.remove(id);
        if (k != null) k.discard();
    }
}
