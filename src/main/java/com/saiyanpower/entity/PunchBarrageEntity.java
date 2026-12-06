package com.saiyanpower.entity;

import com.saiyanpower.data.PlayerStats;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.List;

/**
 * PUNCHES BARRAGE (Super Saiyan 3, key Z): you lunge at the nearest enemy in front of you and
 * throw 18 lightning-fast punches. 18 hearts (36 HP) of base damage in total to everything in front of you.
 */
public class PunchBarrageEntity extends Entity {
    public static final int DURATION = 36;
    public static final float DAMAGE = 36.0F; // 18 hearts in total
    private static final int HITS = DURATION / 2;

    private static final EntityDataAccessor<Integer> OWNER_ID =
            SynchedEntityData.defineId(PunchBarrageEntity.class, EntityDataSerializers.INT);

    private ServerPlayer owner;
    private float damage = DAMAGE;
    private LivingEntity lungeTarget;

    public PunchBarrageEntity(EntityType<? extends PunchBarrageEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setOwner(ServerPlayer p) {
        this.owner = p;
        this.entityData.set(OWNER_ID, p.getId());
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    public int getOwnerEntityId() {
        return this.entityData.get(OWNER_ID);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(OWNER_ID, -1);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    public void tick() {
        super.tick();

        if (level().isClientSide) {
            Entity o = level().getEntity(getOwnerEntityId());
            if (o != null) {
                Vec3 look = o.getLookAngle();
                Vec3 c = o.getEyePosition().add(look.scale(2.4));
                for (int i = 0; i < 3; i++) {
                    level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                            c.x + random.nextGaussian() * 0.6, c.y + random.nextGaussian() * 0.5, c.z + random.nextGaussian() * 0.6,
                            look.x * 0.1, look.y * 0.1, look.z * 0.1);
                }
            }
            return;
        }

        if (owner == null || owner.isRemoved() || !owner.isAlive()
                || PlayerStats.getForm(owner) != PlayerStats.FORM_SSJ3 || tickCount > DURATION) {
            discard();
            return;
        }
        ServerLevel level = (ServerLevel) level();
        Vec3 look = owner.getLookAngle();
        Vec3 eye = owner.getEyePosition();
        setPos(eye.x, eye.y, eye.z);

        // lunge at the nearest enemy in front of you
        if (tickCount == 0) {
            double best = Double.MAX_VALUE;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(eye, eye).inflate(10.0),
                    t -> t != owner && t.isAlive() && !t.isSpectator())) {
                Vec3 to = e.position().add(0.0, e.getBbHeight() / 2.0, 0.0).subtract(eye);
                if (to.lengthSqr() < 1.0E-4 || to.normalize().dot(look) < 0.4) continue;
                if (to.lengthSqr() < best) {
                    best = to.lengthSqr();
                    lungeTarget = e;
                }
            }
        }
        if (lungeTarget != null && lungeTarget.isAlive() && tickCount < 10 && owner.distanceTo(lungeTarget) > 2.0F) {
            Vec3 dir = lungeTarget.position().add(0.0, lungeTarget.getBbHeight() / 2.0, 0.0).subtract(eye).normalize();
            owner.setDeltaMovement(dir.scale(1.6));
            owner.hurtMarked = true;
        }

        // 18 punches, one every 2 ticks
        if (tickCount > 0 && tickCount % 2 == 0) {
            owner.swing((tickCount / 2) % 2 == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, true);
            Vec3 center = eye.add(look.scale(2.2));
            AABB box = new AABB(center, center).inflate(2.4);
            List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, box,
                    t -> t != owner && t.isAlive() && !t.isSpectator());
            boolean last = tickCount >= DURATION;
            for (LivingEntity e : list) {
                e.invulnerableTime = 0;
                e.hurt(level.damageSources().playerAttack(owner), damage / HITS);
                if (last) {
                    e.setDeltaMovement(look.scale(2.2).add(0.0, 0.5, 0.0)); // the final punch sends them flying
                } else {
                    e.setDeltaMovement(look.scale(0.12)); // keeps them in the barrage
                }
                e.hurtMarked = true;
                level.sendParticles(ParticleTypes.CRIT, e.getX(), e.getY() + e.getBbHeight() / 2.0, e.getZ(), 6, 0.3, 0.3, 0.3, 0.3);
            }
            level.playSound(null, owner.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.2F, 0.8F + 0.4F * level.random.nextFloat());
            if (last) {
                level.playSound(null, owner.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.5F, 1.1F);
            }
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
