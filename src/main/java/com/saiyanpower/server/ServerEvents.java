package com.saiyanpower.server;

import com.saiyanpower.SaiyanMod;
import com.saiyanpower.data.PlayerStats;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = SaiyanMod.MODID)
public final class ServerEvents {
    private static final float KI_REGEN_PER_TICK = 0.5F; // 10 ki per second

    private ServerEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.side != LogicalSide.SERVER) return;
        if (!(e.player instanceof ServerPlayer p)) return;

        float ki = PlayerStats.getKi(p);
        if (ki < PlayerStats.MAX_KI) {
            PlayerStats.setKi(p, Math.min(PlayerStats.MAX_KI, ki + KI_REGEN_PER_TICK));
        }

        ServerLogic.tickCutscene(p);
        if (p.tickCount % 10 == 0) ServerLogic.updateFlight(p);
        if (p.tickCount % 5 == 0) ServerLogic.syncKiIfChanged(p);

        int form = PlayerStats.getForm(p);
        if (form != PlayerStats.FORM_NONE && p.tickCount % 2 == 0) {
            ServerLevel level = p.serverLevel();
            boolean gold = form == PlayerStats.FORM_SSJ || form == PlayerStats.FORM_SSJ3;
            Vector3f color = gold ? new Vector3f(1.0F, 0.85F, 0.1F) : new Vector3f(1.0F, 0.1F, 0.05F);
            level.sendParticles(new DustParticleOptions(color, 1.6F), p.getX(), p.getY() + 1.0, p.getZ(), 6, 0.35, 0.8, 0.35, 0.0);
            if (PlayerStats.isSuper(form) && p.tickCount % 6 == 0) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1.0, p.getZ(), 2, 0.4, 0.8, 0.4, 0.2);
            }
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        int form = PlayerStats.getForm(p);
        double div = (1.0 + PlayerStats.getLevel(p, PlayerStats.RESISTANCE) * 0.04) * PlayerStats.resistanceMult(form);
        if (div > 1.0) e.setAmount((float) (e.getAmount() / div));
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && PlayerStats.getLevel(p, PlayerStats.SPEED) >= PlayerStats.FLY_LEVEL) {
            e.setDistance(0.0F);
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof Mob victim)) return;
        if (e.getSource().getEntity() instanceof ServerPlayer p) {
            ServerLogic.onMobKilled(p, victim);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone e) {
        PlayerStats.copyData(e.getOriginal(), e.getEntity(), e.isWasDeath());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        ServerLogic.applyStats(p);
        ServerLogic.sync(p, 0);
        ServerLogic.broadcastForm(p);
        for (ServerPlayer other : p.server.getPlayerList().getPlayers()) {
            if (other != p) ServerLogic.sendFormTo(p, other);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        ServerLogic.applyStats(p);
        ServerLogic.sync(p, 0);
        ServerLogic.broadcastForm(p);
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        ServerLogic.applyStats(p);
        ServerLogic.sync(p, 0);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        ServerLogic.forget(e.getEntity().getUUID());
    }
}
