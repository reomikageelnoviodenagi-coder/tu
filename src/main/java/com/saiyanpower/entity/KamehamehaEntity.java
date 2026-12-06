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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * The Kamehameha. A short charge (blue ball in front of the player), then a 5 second beam.
 * The server does the damage, the client draws the glowing beam (see KamehamehaRenderer).
 */
public class KamehamehaEntity extends Entity {
    public static final int CHARGE_TICKS = 14;
    public static final int DURATION = 100;      // beam lasts 5 seconds
    public static final int HIT_INTERVAL = 20;   // damages mobs in the beam once per second
    public static final float DAMAGE = 24.0F;    // 12 hearts per hit
    public static final double RANGE = 32.0;

    private static final EntityDataAccessor<Integer> OWNER_ID =
            SynchedEntityData.defineId(KamehamehaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> LENGTH =
            SynchedEntityData.defineId(KamehamehaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> RED =
            SynchedEntityData.defineId(KamehamehaEntity.class, EntityDataSerializers.BOOLEAN);

    private ServerPlayer owner;
    private float damage = DAMAGE;

    public KamehamehaEntity(EntityType<? extends KamehamehaEntity> type, Level level) {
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

    public float getBeamLength() {
        return this.entityData.get(LENGTH);
    }

    public void setRed(boolean red) {
        this.entityData.set(RED, red);
    }

    public boolean isRed() {
        return this.entityData.get(RED);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(OWNER_ID, -1);
        this.entityData.define(LENGTH, 0.0F);
        this.entityData.define(RED, false);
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
                || !PlayerStats.isSuper(PlayerStats.getForm(owner))
                || tickCount > CHARGE_TICKS + DURATION) {
            discard();
            return;
        }

        ServerLevel level = (ServerLevel) level();
        Vec3 look = owner.getLookAngle();
        Vec3 start = owner.getEyePosition().add(0.0, -0.25, 0.0).add(look.scale(0.8));
        setPos(start.x, start.y, start.z);

        if (tickCount < CHARGE_TICKS) {
            this.entityData.set(LENGTH, 0.0F);
            return;
        }

        Vec3 end = start.add(look.scale(RANGE));
        BlockHitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
        double length = hit.getType() == HitResult.Type.MISS ? RANGE : start.distanceTo(hit.getLocation());
        this.entityData.set(LENGTH, (float) length);

        Vec3 tip = start.add(look.scale(length));
        level.sendParticles(ParticleTypes.END_ROD, tip.x, tip.y, tip.z, 3, 0.4, 0.4, 0.4, 0.15);
        if (tickCount % 10 == 0) {
            level.playSound(null, blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 2.0F, 1.8F);
        }

        if ((tickCount - CHARGE_TICKS) % HIT_INTERVAL == 0) {
            Set<LivingEntity> targets = new LinkedHashSet<>();
            for (double d = 0.5; d <= length; d += 1.5) {
                Vec3 pt = start.add(look.scale(d));
                AABB box = new AABB(pt.x - 1.3, pt.y - 1.3, pt.z - 1.3, pt.x + 1.3, pt.y + 1.3, pt.z + 1.3);
                targets.addAll(level.getEntitiesOfClass(LivingEntity.class, box, e -> e instanceof Mob && e.isAlive()));
            }
            for (LivingEntity e : targets) {
                e.invulnerableTime = 0;
                e.hurt(level.damageSources().playerAttack(owner), damage);
            }
        }
    }

    private void clientParticles() {
        Entity o = level().getEntity(getOwnerEntityId());
        if (o == null) return;
        Vec3 look = o.getLookAngle();
        Vec3 start = o.getEyePosition().add(0.0, -0.25, 0.0).add(look.scale(0.8));

        if (tickCount < CHARGE_TICKS) {
            // energy gets sucked into the charging ball
            for (int i = 0; i < 4; i++) {
                Vec3 off = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize().scale(1.8);
                level().addParticle(ParticleTypes.END_ROD, start.x + off.x, start.y + off.y, start.z + off.z,
                        -off.x * 0.08, -off.y * 0.08, -off.z * 0.08);
            }
            return;
        }

        float len = getBeamLength();
        for (int i = 0; i < 6; i++) {
            double d = random.nextDouble() * len;
            Vec3 p = start.add(look.scale(d));
            level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                    p.x + (random.nextDouble() - 0.5), p.y + (random.nextDouble() - 0.5), p.z + (random.nextDouble() - 0.5),
                    0.0, 0.0, 0.0);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
