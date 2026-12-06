package com.saiyanpower.server;

import com.saiyanpower.data.Points;
import com.saiyanpower.data.PlayerStats;
import com.saiyanpower.entity.DragonFistEntity;
import com.saiyanpower.entity.GenkidamaEntity;
import com.saiyanpower.entity.KiBlastEntity;
import com.saiyanpower.entity.MegaGenkidamaEntity;
import com.saiyanpower.entity.MeteorEntity;
import com.saiyanpower.entity.ModEntities;
import com.saiyanpower.entity.PunchBarrageEntity;
import com.saiyanpower.network.FormPacket;
import com.saiyanpower.network.Network;
import com.saiyanpower.network.SyncPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Everything the server does: upgrades, transformations, skills, attributes, flight, syncing. */
public final class ServerLogic {
    private static final UUID STR_ID = UUID.fromString("5b3e0a46-6f7a-4c0e-9d54-0a1b2c3d4e01");
    private static final UUID SPD_ID = UUID.fromString("5b3e0a46-6f7a-4c0e-9d54-0a1b2c3d4e02");
    private static final UUID HP_ID = UUID.fromString("5b3e0a46-6f7a-4c0e-9d54-0a1b2c3d4e03");

    /** Length of the Super Saiyan 4 cutscene (the client has the same number). */
    public static final int SSJ4_CUTSCENE_TICKS = 130;
    public static final int SSJ3_CUTSCENE_TICKS = 100;
    /** The Genkidama cutscene is 36 seconds long (the client has the same number). */
    public static final int GENKI_CUTSCENE_TICKS = 720;

    private static final Map<UUID, long[]> COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Float> LAST_KI = new HashMap<>();
    private static final Map<UUID, Integer> SSJ4_TIMERS = new HashMap<>();
    private static final Map<UUID, Integer> SSJ3_TIMERS = new HashMap<>();
    private static final Map<UUID, Integer> GENKI_TIMERS = new HashMap<>();

    private ServerLogic() {}

    // ------------------------------------------------------------------ actions

    public static void handleAction(ServerPlayer p, int action) {
        if (action >= 0 && action < PlayerStats.STAT_COUNT) {
            upgrade(p, action);
        } else if (action == Network.ACTION_SSJ) {
            toggleSsj(p);
        } else if (action == Network.ACTION_SSJ4) {
            toggleSsj4(p);
        } else if (action == Network.ACTION_SSJ3) {
            toggleSsj3(p);
        } else if (action == Network.ACTION_KAIOKEN) {
            toggleKaioken(p);
        } else if (action == Network.ACTION_KAMEHAMEHA || action == Network.ACTION_KI_BLAST
                || action == Network.ACTION_GENKIDAMA || action == Network.ACTION_DRAGON_FIST
                || action == Network.ACTION_METEOR || action == Network.ACTION_BARRAGE) {
            useSkill(p, action);
        }
    }

    private static void upgrade(ServerPlayer p, int stat) {
        int lvl = PlayerStats.getLevel(p, stat);
        if (lvl >= PlayerStats.MAX_LEVEL) return;
        int cost = PlayerStats.upgradeCost(lvl);
        int points = PlayerStats.getExp(p);
        if (points < cost) {
            bar(p, "Not enough points! You need " + cost, ChatFormatting.RED);
            return;
        }
        int before = PlayerStats.minLevel(p);
        PlayerStats.setExp(p, points - cost);
        PlayerStats.setLevel(p, stat, lvl + 1);
        int after = PlayerStats.minLevel(p);

        applyStats(p);
        sync(p, 0);
        p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 1.2F);

        if (before < PlayerStats.KAIOKEN_LEVEL && after >= PlayerStats.KAIOKEN_LEVEL) {
            p.sendSystemMessage(Component.literal("KAIOKEN unlocked! Press K to use it.").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
        }
        if (before < PlayerStats.SSJ_LEVEL && after >= PlayerStats.SSJ_LEVEL) {
            p.sendSystemMessage(Component.literal("SUPER SAIYAN unlocked! Press O to transform.").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        }
        if (before < PlayerStats.SSJ3_LEVEL && after >= PlayerStats.SSJ3_LEVEL) {
            p.sendSystemMessage(Component.literal("SUPER SAIYAN 3 unlocked! Press X to transform.").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
        }
        if (before < PlayerStats.SSJ4_LEVEL && after >= PlayerStats.SSJ4_LEVEL) {
            p.sendSystemMessage(Component.literal("SUPER SAIYAN 4 unlocked! Press R to transform.").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
        }
    }

    private static void toggleSsj(ServerPlayer p) {
        int form = PlayerStats.getForm(p);
        if (PlayerStats.isSuper(form)) {
            changeForm(p, PlayerStats.FORM_NONE, false);
            bar(p, "You powered down.", ChatFormatting.GRAY);
            return;
        }
        if (PlayerStats.minLevel(p) < PlayerStats.SSJ_LEVEL) {
            bar(p, "You need level " + PlayerStats.SSJ_LEVEL + " in ALL stats to become a Super Saiyan!", ChatFormatting.RED);
            return;
        }
        changeForm(p, PlayerStats.FORM_SSJ, true);
        PlayerStats.setKi(p, PlayerStats.MAX_KI);
        sync(p, 1);

        strike(p.serverLevel(), p);
        p.level().playSound(null, p.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.5F, 0.8F);
        // Invulnerable and rooted during the cutscene
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 4, false, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 6, false, false, false));
    }

    private static void toggleSsj4(ServerPlayer p) {
        int form = PlayerStats.getForm(p);
        if (form == PlayerStats.FORM_SSJ4) {
            changeForm(p, PlayerStats.FORM_NONE, false);
            bar(p, "You powered down.", ChatFormatting.GRAY);
            return;
        }
        if (PlayerStats.minLevel(p) < PlayerStats.SSJ4_LEVEL) {
            bar(p, "You need level " + PlayerStats.SSJ4_LEVEL + " in ALL stats to become a Super Saiyan 4!", ChatFormatting.RED);
            return;
        }
        changeForm(p, PlayerStats.FORM_SSJ4, true);
        PlayerStats.setKi(p, PlayerStats.MAX_KI);
        sync(p, 3);
        SSJ4_TIMERS.put(p.getUUID(), 0);
        // Invulnerable and rooted during the whole cutscene
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, SSJ4_CUTSCENE_TICKS + 20, 4, false, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SSJ4_CUTSCENE_TICKS + 2, 6, false, false, false));
    }

    private static void toggleSsj3(ServerPlayer p) {
        int form = PlayerStats.getForm(p);
        if (form == PlayerStats.FORM_SSJ3) {
            changeForm(p, PlayerStats.FORM_NONE, false);
            bar(p, "You powered down.", ChatFormatting.GRAY);
            return;
        }
        if (PlayerStats.minLevel(p) < PlayerStats.SSJ3_LEVEL) {
            bar(p, "You need level " + PlayerStats.SSJ3_LEVEL + " in ALL stats to become a Super Saiyan 3!", ChatFormatting.RED);
            return;
        }
        changeForm(p, PlayerStats.FORM_SSJ3, true);
        PlayerStats.setKi(p, PlayerStats.MAX_KI);
        sync(p, 4);
        SSJ3_TIMERS.put(p.getUUID(), 0);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, SSJ3_CUTSCENE_TICKS + 20, 4, false, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SSJ3_CUTSCENE_TICKS + 2, 6, false, false, false));
    }

    private static void toggleKaioken(ServerPlayer p) {
        int form = PlayerStats.getForm(p);
        if (form == PlayerStats.FORM_KAIOKEN) {
            changeForm(p, PlayerStats.FORM_NONE, false);
            bar(p, "Kaioken released.", ChatFormatting.GRAY);
            return;
        }
        if (PlayerStats.isSuper(form)) {
            bar(p, "Power down from your Super Saiyan form first (press O).", ChatFormatting.RED);
            return;
        }
        if (PlayerStats.minLevel(p) < PlayerStats.KAIOKEN_LEVEL) {
            bar(p, "You need level " + PlayerStats.KAIOKEN_LEVEL + " in ALL stats to use Kaioken!", ChatFormatting.RED);
            return;
        }
        changeForm(p, PlayerStats.FORM_KAIOKEN, true);
        sync(p, 2);
        p.level().playSound(null, p.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0F, 0.6F);
        p.level().playSound(null, p.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.8F, 1.5F);
        // short, safe cutscene: invulnerable and rooted for 2 seconds
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 45, 4, false, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 6, false, false, false));
    }

    private static void changeForm(ServerPlayer p, int form, boolean delaySync) {
        PlayerStats.setForm(p, form);
        applyStats(p);
        if (!delaySync) sync(p, 0);
        broadcastForm(p);
    }

    private static void strike(ServerLevel level, ServerPlayer p) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(p.getX(), p.getY(), p.getZ());
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
    }

    /** Server side of the SSJ4 cutscene: roars, lightning and the big blast at the moment of transformation. */
    public static void tickCutscene(ServerPlayer p) {
        tickSsj3Cutscene(p);
        tickGenkiCutscene(p);
        Integer t = SSJ4_TIMERS.get(p.getUUID());
        if (t == null) return;
        ServerLevel level = p.serverLevel();

        if (t == 0) {
            level.playSound(null, p.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 2.0F, 0.6F);
        }
        if (t == 18 || t == 40) {
            strike(level, p);
        }
        if (t < 62 && t % 6 == 0) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 0.2, p.getZ(), 8, 1.0, 0.1, 1.0, 0.02);
        }
        if (t == 62) {
            strike(level, p);
            level.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 3.0F, 0.5F);
            level.playSound(null, p.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 3.0F, 0.6F);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, p.getX(), p.getY() + 1.0, p.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 80, 1.2, 1.2, 1.2, 0.4);
            level.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 0.5, p.getZ(), 80, 1.0, 0.6, 1.0, 0.25);
        }
        if (t >= SSJ4_CUTSCENE_TICKS || !p.isAlive()) {
            SSJ4_TIMERS.remove(p.getUUID());
        } else {
            SSJ4_TIMERS.put(p.getUUID(), t + 1);
        }
    }

    private static void tickSsj3Cutscene(ServerPlayer p) {
        Integer t = SSJ3_TIMERS.get(p.getUUID());
        if (t == null) return;
        ServerLevel level = p.serverLevel();
        if (t == 0) {
            level.playSound(null, p.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 2.0F, 0.8F);
        }
        if (t == 10 || t == 28) {
            strike(level, p);
        }
        if (t < 45 && t % 5 == 0) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 0.2, p.getZ(), 8, 1.0, 0.1, 1.0, 0.02);
        }
        if (t == 45) {
            strike(level, p);
            level.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 3.0F, 0.6F);
            level.playSound(null, p.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 3.0F, 0.7F);
            level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 70, 1.2, 1.2, 1.2, 0.4);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1.0, p.getZ(), 70, 1.2, 1.2, 1.2, 0.5);
        }
        if (t >= SSJ3_CUTSCENE_TICKS || !p.isAlive()) {
            SSJ3_TIMERS.remove(p.getUUID());
        } else {
            SSJ3_TIMERS.put(p.getUUID(), t + 1);
        }
    }

    private static void tickGenkiCutscene(ServerPlayer p) {
        Integer t = GENKI_TIMERS.get(p.getUUID());
        if (t == null) return;
        ServerLevel level = p.serverLevel();
        if (t == 0) {
            level.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 3.0F, 0.6F);
        }
        if (t == 480) {
            level.playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 3.0F, 0.5F);
        }
        if (t >= GENKI_CUTSCENE_TICKS || !p.isAlive()) {
            GENKI_TIMERS.remove(p.getUUID());
        } else {
            GENKI_TIMERS.put(p.getUUID(), t + 1);
        }
    }

    private static void startMegaGenkidama(ServerPlayer p, double mult) {
        ServerLevel level = p.serverLevel();
        MegaGenkidamaEntity m = new MegaGenkidamaEntity(ModEntities.MEGA_GENKIDAMA.get(), level);
        m.setOwner(p);
        m.setDamage((float) (MegaGenkidamaEntity.DAMAGE * mult));
        m.setPos(p.getX(), p.getY() + 9.0, p.getZ());
        level.addFreshEntity(m);
        GENKI_TIMERS.put(p.getUUID(), 0);
        sync(p, 5);
        // safe and rooted while the cutscene plays
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, GENKI_CUTSCENE_TICKS + 40, 4, false, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, MegaGenkidamaEntity.LAUNCH_TICK + 60, 6, false, false, false));
    }

    // ------------------------------------------------------------------ skills

    private static void useSkill(ServerPlayer p, int action) {
        int form = PlayerStats.getForm(p);
        boolean ssj4Skill = action == Network.ACTION_DRAGON_FIST || action == Network.ACTION_METEOR;
        boolean ssj3Skill = action == Network.ACTION_BARRAGE;
        if (ssj4Skill && form != PlayerStats.FORM_SSJ4) {
            bar(p, "This attack needs Super Saiyan 4 (press R).", ChatFormatting.RED);
            return;
        }
        if (ssj3Skill && form != PlayerStats.FORM_SSJ3) {
            bar(p, "This attack needs Super Saiyan 3 (press X).", ChatFormatting.RED);
            return;
        }
        if (!ssj4Skill && !ssj3Skill && !PlayerStats.isSuper(form)) {
            bar(p, "Skills only work as a Super Saiyan (press O).", ChatFormatting.RED);
            return;
        }
        boolean red = form == PlayerStats.FORM_SSJ4;
        boolean megaGenki = action == Network.ACTION_GENKIDAMA && form == PlayerStats.FORM_SSJ3;

        int skill;
        float cost;
        int cooldown;
        if (action == Network.ACTION_KAMEHAMEHA) {
            skill = 0; cost = 30.0F; cooldown = Beams.DURATION + 40;
        } else if (action == Network.ACTION_GENKIDAMA) {
            skill = 1; cost = megaGenki ? 100.0F : 60.0F; cooldown = megaGenki ? 1400 : 240;
        } else if (action == Network.ACTION_DRAGON_FIST) {
            skill = 3; cost = 50.0F; cooldown = 160;
        } else if (action == Network.ACTION_METEOR) {
            skill = 4; cost = 70.0F; cooldown = 300;
        } else if (action == Network.ACTION_BARRAGE) {
            skill = 5; cost = 40.0F; cooldown = 140;
        } else {
            skill = 2; cost = 6.0F; cooldown = 6;
        }

        float ki = PlayerStats.getKi(p);
        if (ki < cost) {
            bar(p, "Not enough ki!", ChatFormatting.RED);
            return;
        }
        if (!ready(p, skill, cooldown)) return;
        PlayerStats.setKi(p, ki - cost);
        syncKiIfChanged(p);

        ServerLevel level = p.serverLevel();
        double baseMult = PlayerStats.skillMultFor(p);
        double skillMult = baseMult * PlayerStats.attackMult(form);
        Vec3 look = p.getLookAngle();
        Vec3 eye = p.getEyePosition();

        if (action == Network.ACTION_KAMEHAMEHA) {
            Beams.start(p, (float) (Beams.DAMAGE * skillMult), red);
            level.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 2.0F, 1.5F);
            bar(p, "KA-ME-HA-ME-HAAAA!!!", red ? ChatFormatting.RED : ChatFormatting.AQUA);
        } else if (megaGenki) {
            startMegaGenkidama(p, baseMult);
            bar(p, "GENKIDAMA!!", ChatFormatting.AQUA);
        } else if (action == Network.ACTION_GENKIDAMA) {
            GenkidamaEntity g = new GenkidamaEntity(ModEntities.GENKIDAMA.get(), level);
            Vec3 pos = eye.add(look.scale(4.0));
            g.setPos(pos.x, pos.y - 0.5, pos.z);
            g.setOwner(p);
            g.setRed(red);
            g.setDamage((float) (GenkidamaEntity.DAMAGE * skillMult));
            g.setDeltaMovement(look.scale(0.9));
            level.addFreshEntity(g);
            level.playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 3.0F, 0.5F);
            bar(p, "GENKIDAMA!", red ? ChatFormatting.RED : ChatFormatting.BLUE);
        } else if (action == Network.ACTION_DRAGON_FIST) {
            DragonFistEntity d = new DragonFistEntity(ModEntities.DRAGON_FIST.get(), level);
            Vec3 head = eye.add(look.scale(2.2)).add(0.0, -0.3, 0.0);
            d.setPos(head.x, head.y, head.z);
            d.setOwner(p);
            d.setDamage((float) (DragonFistEntity.DAMAGE * baseMult));
            level.addFreshEntity(d);
            level.playSound(null, p.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 2.0F, 1.3F);
            bar(p, "DRAGON FIST!!", ChatFormatting.GOLD);
        } else if (action == Network.ACTION_METEOR) {
            BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(60.0)),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            Vec3 target = hit.getType() == HitResult.Type.MISS ? eye.add(look.scale(40.0)) : hit.getLocation();
            Vec3 away = new Vec3(-look.x, 0.0, -look.z);
            if (away.lengthSqr() > 1.0E-4) away = away.normalize();
            MeteorEntity m = new MeteorEntity(ModEntities.METEOR.get(), level);
            m.setOwner(p);
            m.setDamage((float) (MeteorEntity.DAMAGE * baseMult));
            m.launch(target, away);
            level.addFreshEntity(m);
            level.playSound(null, p.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.5F, 0.7F);
            bar(p, "METEOR SMASH!!", ChatFormatting.DARK_RED);
        } else if (action == Network.ACTION_BARRAGE) {
            PunchBarrageEntity pb = new PunchBarrageEntity(ModEntities.PUNCH_BARRAGE.get(), level);
            pb.setOwner(p);
            pb.setDamage((float) (PunchBarrageEntity.DAMAGE * baseMult));
            pb.setPos(eye.x, eye.y, eye.z);
            level.addFreshEntity(pb);
            level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.5F, 0.6F);
            bar(p, "PUNCHES BARRAGE!!", ChatFormatting.YELLOW);
        } else {
            for (int i = 0; i < 5; i++) {
                KiBlastEntity b = new KiBlastEntity(ModEntities.KI_BLAST.get(), level);
                b.setOwner(p);
                b.setRed(red);
                b.setDamage((float) (KiBlastEntity.DAMAGE * skillMult));
                b.setPos(eye.x + look.x * 0.8, eye.y - 0.3 + look.y * 0.8, eye.z + look.z * 0.8);
                b.shootFromRotation(p, p.getXRot(), p.getYRot(), 0.0F, 2.2F, 6.0F);
                level.addFreshEntity(b);
            }
            level.playSound(null, p.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.8F, 1.6F);
        }
    }

    private static boolean ready(ServerPlayer p, int skill, int cooldownTicks) {
        long now = p.level().getGameTime();
        long[] c = COOLDOWNS.computeIfAbsent(p.getUUID(), k -> new long[6]);
        if (now < c[skill]) return false;
        c[skill] = now + cooldownTicks;
        return true;
    }

    // ------------------------------------------------------------------ stats / flight

    public static void applyStats(ServerPlayer p) {
        int form = PlayerStats.getForm(p);

        double str = (1.0 + PlayerStats.getLevel(p, PlayerStats.STRENGTH) * 0.5) * PlayerStats.strengthMult(form);
        setModifier(p, Attributes.ATTACK_DAMAGE, STR_ID, "Saiyan strength", str - 1.0, AttributeModifier.Operation.ADDITION);

        double spd = (1.0 + PlayerStats.getLevel(p, PlayerStats.SPEED) * 0.01) * PlayerStats.speedMult(form);
        setModifier(p, Attributes.MOVEMENT_SPEED, SPD_ID, "Saiyan speed", spd - 1.0, AttributeModifier.Operation.MULTIPLY_BASE);

        double hp = (20.0 + PlayerStats.getLevel(p, PlayerStats.HEALTH)) * PlayerStats.healthMult(form);
        setModifier(p, Attributes.MAX_HEALTH, HP_ID, "Saiyan health", hp - 20.0, AttributeModifier.Operation.ADDITION);

        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
        updateFlight(p);
    }

    private static void setModifier(ServerPlayer p, Attribute attr, UUID id, String name, double amount, AttributeModifier.Operation op) {
        AttributeInstance inst = p.getAttribute(attr);
        if (inst == null) return;
        inst.removeModifier(id);
        if (amount != 0.0) inst.addTransientModifier(new AttributeModifier(id, name, amount, op));
    }

    /** Speed level 20 = flight (double-tap jump, like creative). */
    public static void updateFlight(ServerPlayer p) {
        if (p.isCreative() || p.isSpectator()) return;
        Abilities a = p.getAbilities();
        int speedLevel = PlayerStats.getLevel(p, PlayerStats.SPEED);
        int form = PlayerStats.getForm(p);
        boolean changed = false;

        if (speedLevel >= PlayerStats.FLY_LEVEL) {
            if (!a.mayfly) {
                a.mayfly = true;
                changed = true;
            }
            PlayerStats.tag(p).putBoolean("flyGranted", true);
            float formMult = form == PlayerStats.FORM_SSJ4 ? 4.0F
                    : form == PlayerStats.FORM_SSJ3 ? 3.5F
                    : form == PlayerStats.FORM_SSJ ? 3.0F
                    : form == PlayerStats.FORM_KAIOKEN ? 1.8F : 1.0F;
            float target = (0.05F + 0.0015F * speedLevel) * formMult;
            if (Math.abs(a.getFlyingSpeed() - target) > 0.0005F) {
                a.setFlyingSpeed(target);
                changed = true;
            }
        } else if (PlayerStats.tag(p).getBoolean("flyGranted")) {
            a.mayfly = false;
            a.flying = false;
            a.setFlyingSpeed(0.05F);
            PlayerStats.tag(p).putBoolean("flyGranted", false);
            changed = true;
        }
        if (changed) p.onUpdateAbilities();
    }

    // ------------------------------------------------------------------ points

    public static void onMobKilled(ServerPlayer p, LivingEntity victim) {
        int gain = Points.forMob(victim);
        PlayerStats.setExp(p, Math.min(1_000_000, PlayerStats.getExp(p) + gain));
        sync(p, 0);
        bar(p, "+" + gain + " points", ChatFormatting.GOLD);
    }

    // ------------------------------------------------------------------ syncing

    /** cutsceneType: 0 = none, 1 = Super Saiyan, 2 = Kaioken, 3 = Super Saiyan 4, 4 = Super Saiyan 3, 5 = Genkidama. */
    public static void sync(ServerPlayer p, int cutsceneType) {
        int[] lv = new int[PlayerStats.STAT_COUNT];
        for (int i = 0; i < lv.length; i++) lv[i] = PlayerStats.getLevel(p, i);
        float ki = PlayerStats.getKi(p);
        LAST_KI.put(p.getUUID(), ki);
        Network.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p),
                new SyncPacket(lv, PlayerStats.getExp(p), PlayerStats.getForm(p), ki, cutsceneType));
    }

    public static void syncKiIfChanged(ServerPlayer p) {
        Float last = LAST_KI.get(p.getUUID());
        float now = PlayerStats.getKi(p);
        if (last == null || Math.abs(last - now) > 0.01F) sync(p, 0);
    }

    public static void broadcastForm(ServerPlayer p) {
        Network.CHANNEL.send(PacketDistributor.ALL.noArg(), new FormPacket(p.getUUID(), PlayerStats.getForm(p)));
    }

    public static void sendFormTo(ServerPlayer receiver, ServerPlayer other) {
        Network.CHANNEL.send(PacketDistributor.PLAYER.with(() -> receiver),
                new FormPacket(other.getUUID(), PlayerStats.getForm(other)));
    }

    public static void forget(UUID id) {
        COOLDOWNS.remove(id);
        LAST_KI.remove(id);
        SSJ4_TIMERS.remove(id);
        SSJ3_TIMERS.remove(id);
        GENKI_TIMERS.remove(id);
        Beams.remove(id);
    }

    private static void bar(ServerPlayer p, String text, ChatFormatting color) {
        p.displayClientMessage(Component.literal(text).withStyle(color), true);
    }
}
