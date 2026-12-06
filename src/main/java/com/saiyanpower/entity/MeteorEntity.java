package com.saiyanpower.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.List;
import java.util.UUID;

/**
 * METEOR SMASH (SSJ4, key B): a giant flaming meteor crashes down where you aim.
 * A red ring on the ground warns where it will land. 36 hearts (72 HP) of base damage in a 7 block radius.
 */
public class MeteorEntity extends Entity {
    public static final float DAMAGE = 72.0F; // 36 hearts
    public static final double RADIUS = 7.0;

    private static final EntityDataAccessor<BlockPos> TARGET =
            SynchedEntityData.defineId(MeteorEntity.class, EntityDataSerializers.BLOCK_POS);

    private UUID ownerId;
    private float damage = DAMAGE;

    public MeteorEntity(EntityType<? extends MeteorEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setOwner(Player p) {
        this.ownerId = p.getUUID();
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    public BlockPos getTarget() {
        return this.entityData.get(TARGET);
    }

    /** Places the meteor high above the target and aims it. `away` points from the target back toward the player. */
    public void launch(Vec3 target, Vec3 away) {
        ServerLevel level = (ServerLevel) level();
        double up = 36.0;
        BlockHitResult ceiling = level.clip(new ClipContext(target, target.add(0.0, up, 0.0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (ceiling.getType() != HitResult.Type.MISS) {
            up = Math.max(8.0, target.distanceTo(ceiling.getLocation()) - 2.0);
        }
        Vec3 start = target.add(away.x * up * 0.35, up, away.z * up * 0.35);
        setPos(start.x, start.y, start.z);
        setDeltaMovement(target.subtract(start).normalize().scale(2.4));
        this.entityData.set(TARGET, BlockPos.containing(target));
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(TARGET, BlockPos.ZERO);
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
            for (int i = 0; i < 6; i++) {
                level().addParticle(ParticleTypes.FLAME,
                        getX() + random.nextGaussian() * 0.9, getY() + random.nextGaussian() * 0.9, getZ() + random.nextGaussian() * 0.9,
                        0.0, 0.0, 0.0);
            }
            for (int i = 0; i < 2; i++) {
                level().addParticle(ParticleTypes.LARGE_SMOKE,
                        getX() + random.nextGaussian() * 0.9, getY() + random.nextGaussian() * 0.9, getZ() + random.nextGaussian() * 0.9,
                        0.0, 0.0, 0.0);
            }
            return;
        }

        ServerLevel level = (ServerLevel) level();
        if (tickCount > 120) {
            discard();
            return;
        }

        Vec3 pos = position();
        Vec3 next = pos.add(getDeltaMovement());
        BlockHitResult hit = level.clip(new ClipContext(pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit.getType() != HitResult.Type.MISS) {
            Vec3 at = hit.getLocation();
            setPos(at.x, at.y, at.z);
            explode(level);
            return;
        }
        setPos(next.x, next.y, next.z);
        if (next.y <= getTarget().getY() + 0.5) {
            explode(level);
            return;
        }
        if (tickCount % 6 == 0) {
            level.playSound(null, blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 3.0F, 0.5F);
        }
    }

    private void explode(ServerLevel level) {
        Vec3 c = position();
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 3, 2.0, 1.0, 2.0, 0.0);
        level.sendParticles(ParticleTypes.FLAME, c.x, c.y + 0.5, c.z, 120, 3.0, 1.5, 3.0, 0.2);
        level.sendParticles(ParticleTypes.LAVA, c.x, c.y + 0.5, c.z, 40, 3.0, 1.0, 3.0, 0.0);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y + 1.0, c.z, 60, 3.0, 2.0, 3.0, 0.1);
        for (int i = 0; i < 48; i++) { // expanding shockwave rings
            double ang = Math.PI * 2.0 * i / 48.0;
            double dx = Math.cos(ang);
            double dz = Math.sin(ang);
            level.sendParticles(ParticleTypes.FLAME, c.x, c.y + 0.3, c.z, 0, dx, 0.05, dz, 0.7);
            level.sendParticles(ParticleTypes.CLOUD, c.x, c.y + 0.3, c.z, 0, dx, 0.03, dz, 0.4);
            if (i % 2 == 0) level.sendParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y + 0.3, c.z, 0, dx, 0.02, dz, 0.25);
        }
        level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 6.0F, 0.5F);

        Player owner = ownerId == null ? null : level.getPlayerByUUID(ownerId);
        AABB box = new AABB(c, c).inflate(RADIUS);
        List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != owner && e.isAlive() && !e.isSpectator());
        for (LivingEntity e : list) {
            if (e.distanceToSqr(c) > RADIUS * RADIUS) continue;
            DamageSource src = owner != null ? level.damageSources().playerAttack(owner) : level.damageSources().magic();
            e.invulnerableTime = 0;
            e.hurt(src, damage);
            Vec3 push = e.position().subtract(c).normalize().scale(1.5).add(0.0, 0.6, 0.0);
            e.setDeltaMovement(e.getDeltaMovement().add(push));
            e.hurtMarked = true;
        }
        discard();
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
