package com.saiyanpower.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.NetworkHooks;
import org.joml.Vector3f;

/** One ki ball (drawn by KiBlastRenderer). 20 hearts of base damage to mobs AND players. Red in SSJ4. */
public class KiBlastEntity extends ThrowableProjectile {
    public static final float DAMAGE = 40.0F; // 20 hearts
    private static final DustParticleOptions YELLOW = new DustParticleOptions(new Vector3f(1.0F, 0.9F, 0.15F), 1.4F);
    private static final DustParticleOptions RED_DUST = new DustParticleOptions(new Vector3f(1.0F, 0.12F, 0.08F), 1.4F);
    private static final EntityDataAccessor<Boolean> RED =
            SynchedEntityData.defineId(KiBlastEntity.class, EntityDataSerializers.BOOLEAN);

    private float damage = DAMAGE;

    public KiBlastEntity(EntityType<? extends KiBlastEntity> type, Level level) {
        super(type, level);
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    public void setRed(boolean red) {
        this.entityData.set(RED, red);
    }

    public boolean isRed() {
        return this.entityData.get(RED);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(RED, false);
    }

    @Override
    protected float getGravity() {
        return 0.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addParticle(isRed() ? RED_DUST : YELLOW,
                    getX() + (random.nextDouble() - 0.5) * 0.2,
                    getY() + 0.2 + (random.nextDouble() - 0.5) * 0.2,
                    getZ() + (random.nextDouble() - 0.5) * 0.2,
                    0, 0, 0);
            if (random.nextInt(3) == 0) {
                level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.2, getZ(),
                        (random.nextDouble() - 0.5) * 0.1, (random.nextDouble() - 0.5) * 0.1, (random.nextDouble() - 0.5) * 0.1);
            }
        } else if (tickCount > 50) {
            discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide) return;
        Entity target = result.getEntity();
        Entity owner = getOwner();
        if (target == owner || !(target instanceof LivingEntity living)) return;
        living.invulnerableTime = 0;
        living.hurt(damageSources().thrown(this, owner), damage);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide) {
            ServerLevel sl = (ServerLevel) level();
            sl.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            sl.sendParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(), 10, 0.2, 0.2, 0.2, 0.15);
            sl.sendParticles(isRed() ? RED_DUST : YELLOW, getX(), getY(), getZ(), 12, 0.3, 0.3, 0.3, 0.0);
            sl.playSound(null, blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 0.6F, 1.4F);
            discard();
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
