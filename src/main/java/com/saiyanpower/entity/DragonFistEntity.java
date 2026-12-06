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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * DRAGON FIST (SSJ4, key N): you dash forward inside a golden energy dragon that
 * smashes everything it touches for 70 hearts (140 HP) of base damage.
 */
public class DragonFistEntity extends net.minecraft.world.entity.Entity {
    public static final int DASH_TICKS = 16;
    public static final int LIFE = DASH_TICKS + 10;
    public static final float DAMAGE = 140.0F; // 70 hearts

    private static final EntityDataAccessor<Integer> OWNER_ID =
            SynchedEntityData.defineId(DragonFistEntity.class, EntityDataSerializers.INT);

    private ServerPlayer owner;
    private float damage = DAMAGE;
    private final Set<Integer> alreadyHit = new HashSet<>();
    /** Client only: where the dragon's head has been (newest first). The renderer draws the body along it. */
    private final List<Vec3> trail = new ArrayList<>();

    public DragonFistEntity(EntityType<? extends DragonFistEntity> type, Level level) {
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

    public List<Vec3> getTrail() {
        return trail;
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
            clientTick();
            return;
        }

        if (owner == null || owner.isRemoved() || !owner.isAlive()
                || PlayerStats.getForm(owner) != PlayerStats.FORM_SSJ4 || tickCount > LIFE) {
            discard();
            return;
        }
        if (tickCount > DASH_TICKS) return;

        ServerLevel level = (ServerLevel) level();
        Vec3 look = owner.getLookAngle();

        // the player rockets forward inside the dragon
        owner.setDeltaMovement(look.scale(1.6));
        owner.hurtMarked = true;
        owner.fallDistance = 0.0F;

        Vec3 head = owner.getEyePosition().add(look.scale(2.2)).add(0.0, -0.3, 0.0);
        setPos(head.x, head.y, head.z);

        level.sendParticles(ParticleTypes.FLAME, head.x, head.y, head.z, 8, 0.6, 0.6, 0.6, 0.08);
        level.sendParticles(ParticleTypes.END_ROD, head.x, head.y, head.z, 4, 0.5, 0.5, 0.5, 0.1);

        AABB box = new AABB(head, head).inflate(3.0);
        List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, box,
                t -> t != owner && t.isAlive() && !t.isSpectator());
        for (LivingEntity e : list) {
            if (!alreadyHit.add(e.getId())) continue;
            e.invulnerableTime = 0;
            e.hurt(level.damageSources().playerAttack(owner), damage);
            e.setDeltaMovement(look.scale(1.8).add(0.0, 0.4, 0.0));
            e.hurtMarked = true;
            level.sendParticles(ParticleTypes.EXPLOSION, e.getX(), e.getY() + e.getBbHeight() / 2.0, e.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            level.playSound(null, e.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.5F, 1.2F);
        }
    }

    private void clientTick() {
        if (tickCount <= DASH_TICKS) {
            trail.add(0, position());
            while (trail.size() > 24) trail.remove(trail.size() - 1);
        }
        if (tickCount <= LIFE - 6) {
            for (int i = 0; i < 3; i++) {
                level().addParticle(ParticleTypes.FLAME,
                        getX() + random.nextGaussian() * 0.5, getY() + random.nextGaussian() * 0.5, getZ() + random.nextGaussian() * 0.5,
                        0.0, 0.02, 0.0);
            }
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
