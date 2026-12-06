package com.saiyanpower.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** The big blue Genkidama: 50 hearts (100 HP) base damage to mobs AND players, and it disintegrates blocks in front of it. */
public class GenkidamaEntity extends Entity {
    public static final float DAMAGE = 100.0F; // 50 hearts
    public static final int MAX_AGE = 100;
    private static final int BLOCK_RADIUS = 3;
    private static final DustParticleOptions BLUE = new DustParticleOptions(new Vector3f(0.35F, 0.65F, 1.0F), 4.0F);

    private static final EntityDataAccessor<Boolean> RED =
            SynchedEntityData.defineId(GenkidamaEntity.class, EntityDataSerializers.BOOLEAN);

    private float damage = DAMAGE;
    private UUID ownerId;
    private final Set<Integer> alreadyHit = new HashSet<>();

    public GenkidamaEntity(EntityType<? extends GenkidamaEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    public void setOwner(Player p) {
        this.ownerId = p.getUUID();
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
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public void tick() {
        super.tick();

        if (level().isClientSide) {
            for (int i = 0; i < 6; i++) {
                Vec3 d = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian());
                if (d.lengthSqr() < 1.0E-4) continue;
                d = d.normalize().scale(3.0 + random.nextDouble());
                level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX() + d.x, getY() + 0.5 + d.y, getZ() + d.z,
                        -d.x * 0.05, -d.y * 0.05, -d.z * 0.05);
            }
            return;
        }

        if (tickCount > MAX_AGE) {
            ServerLevel sl = (ServerLevel) level();
            sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
            for (int i = 0; i < 48; i++) {
                double ang = Math.PI * 2.0 * i / 48.0;
                sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.5, getZ(), 0, Math.cos(ang), 0.02, Math.sin(ang), 0.8);
            }
            sl.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 4.0F, 0.6F);
            discard();
            return;
        }

        Vec3 m = getDeltaMovement();
        setPos(getX() + m.x, getY() + m.y, getZ() + m.z);

        Player owner = ownerId == null ? null : level().getPlayerByUUID(ownerId);
        destroyBlocks(owner);
        damageMobs(owner);

        if (tickCount % 10 == 0) {
            level().playSound(null, blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 3.0F, 0.5F);
        }
    }

    private void destroyBlocks(Player owner) {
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

    private void damageMobs(Player owner) {
        AABB box = new AABB(getX() - 4, getY() - 4, getZ() - 4, getX() + 4, getY() + 4, getZ() + 4);
        List<LivingEntity> list = level().getEntitiesOfClass(LivingEntity.class, box, e -> e != owner && e.isAlive() && !e.isSpectator());
        for (LivingEntity e : list) {
            if (!alreadyHit.add(e.getId())) continue;
            DamageSource src = owner != null ? damageSources().playerAttack(owner) : damageSources().magic();
            e.invulnerableTime = 0;
            e.hurt(src, damage);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
