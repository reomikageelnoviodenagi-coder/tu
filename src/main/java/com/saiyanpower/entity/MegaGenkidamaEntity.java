package com.saiyanpower.entity;

import com.saiyanpower.data.PlayerStats;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The SUPER SAIYAN 3 GENKIDAMA. It hangs above the player and slowly grows while the 36 second cutscene plays,
 * then it is thrown where the player looks. It hits everything for 200 hearts (400 HP) of base damage
 * and disintegrates a wide tunnel of blocks.
 */
public class MegaGenkidamaEntity extends Entity {
    public static final int LAUNCH_TICK = 640;      // the throw happens at 32 seconds
    public static final int FLIGHT_TICKS = 120;
    public static final float DAMAGE = 400.0F;      // 200 hearts
    public static final float MAX_SIZE = 7.0F;
    private static final int BLOCK_RADIUS = 5;
    private static final double DAMAGE_RADIUS = 11.0;

    private static final EntityDataAccessor<Float> SIZE =
            SynchedEntityData.defineId(MegaGenkidamaEntity.class, EntityDataSerializers.FLOAT);

    private ServerPlayer owner;
    private float damage = DAMAGE;
    private final Set<Integer> alreadyHit = new HashSet<>();

    public MegaGenkidamaEntity(EntityType<? extends MegaGenkidamaEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setOwner(ServerPlayer p) {
        this.owner = p;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    public float getSize() {
        return this.entityData.get(SIZE);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(SIZE, 0.4F);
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
            clientParticles();
            return;
        }

        if (owner == null || owner.isRemoved() || !owner.isAlive()
                || PlayerStats.getForm(owner) != PlayerStats.FORM_SSJ3) {
            discard();
            return;
        }
        ServerLevel level = (ServerLevel) level();

        if (tickCount < LAUNCH_TICK) {
            // charging: hangs above the player and grows
            float t = tickCount / (float) LAUNCH_TICK;
            float eased = t * t * (3.0F - 2.0F * t);
            float size = 0.4F + (MAX_SIZE - 0.4F) * eased;
            this.entityData.set(SIZE, size);
            setPos(owner.getX(), owner.getY() + 9.0 + size * 0.5, owner.getZ());
            if (tickCount % 30 == 0) {
                level.playSound(null, owner.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 3.0F, 0.5F + eased);
            }
            return;
        }

        if (tickCount == LAUNCH_TICK) {
            Vec3 aim = owner.getEyePosition().add(owner.getLookAngle().scale(60.0));
            setDeltaMovement(aim.subtract(position()).normalize().scale(1.3));
            level.playSound(null, owner.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 4.0F, 0.6F);
        }
        if (tickCount > LAUNCH_TICK + FLIGHT_TICKS) {
            explode(level);
            return;
        }

        Vec3 m = getDeltaMovement();
        setPos(getX() + m.x, getY() + m.y, getZ() + m.z);
        if (tickCount % 2 == 0) destroyBlocks();
        damageEntities(level);
        if (tickCount % 10 == 0) {
            level.playSound(null, blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 4.0F, 0.4F);
        }
    }

    private void destroyBlocks() {
        BlockPos center = blockPosition();
        int r = BLOCK_RADIUS;
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dy * dy + dz * dz > r * r) continue;
                    BlockPos pos = center.offset(dx, dy, dz);
                    BlockState state = level().getBlockState(pos);
                    if (state.isAir() || state.getDestroySpeed(level(), pos) < 0) continue; // keep bedrock etc.
                    if (owner != null && !level().mayInteract(owner, pos)) continue;
                    level().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }

    private void damageEntities(ServerLevel level) {
        AABB box = new AABB(getX() - DAMAGE_RADIUS, getY() - DAMAGE_RADIUS, getZ() - DAMAGE_RADIUS,
                getX() + DAMAGE_RADIUS, getY() + DAMAGE_RADIUS, getZ() + DAMAGE_RADIUS);
        List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != owner && e.isAlive() && !e.isSpectator());
        for (LivingEntity e : list) {
            if (!alreadyHit.add(e.getId())) continue;
            e.invulnerableTime = 0;
            e.hurt(level.damageSources().playerAttack(owner), damage);
        }
    }

    private void explode(ServerLevel level) {
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 6, 4.0, 3.0, 4.0, 0.0);
        for (int i = 0; i < 64; i++) {
            double ang = Math.PI * 2.0 * i / 64.0;
            level.sendParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(), 0, Math.cos(ang), 0.02, Math.sin(ang), 1.0);
        }
        level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 8.0F, 0.4F);
        discard();
    }

    private void clientParticles() {
        float size = getSize();
        for (int i = 0; i < 6; i++) {
            Vec3 d = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian());
            if (d.lengthSqr() < 1.0E-4) continue;
            d = d.normalize().scale(size * (1.4 + random.nextDouble()));
            level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX() + d.x, getY() + d.y, getZ() + d.z,
                    -d.x * 0.06, -d.y * 0.06, -d.z * 0.06);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
