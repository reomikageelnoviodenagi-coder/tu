package com.saiyanpower.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;

/** All saved player data (stored inside the player's persistent NBT). */
public final class PlayerStats {
    public static final int STRENGTH = 0, RESISTANCE = 1, SPEED = 2, HEALTH = 3;
    public static final int STAT_COUNT = 4;
    public static final String[] NAMES = {"Strength", "Resistance", "Speed", "Health"};

    public static final int MAX_LEVEL = 50;
    public static final int FLY_LEVEL = 20;      // Speed level that unlocks flying
    public static final int KAIOKEN_LEVEL = 10; // all stats
    public static final int SSJ_LEVEL = 20;      // all stats
    public static final int SSJ4_LEVEL = 40;     // all stats
    public static final int SSJ3_LEVEL = 35;     // all stats

    public static final int FORM_NONE = 0, FORM_KAIOKEN = 1, FORM_SSJ = 2, FORM_SSJ4 = 3, FORM_SSJ3 = 4;
    public static final float MAX_KI = 100.0F;

    private static final String KEY = "saiyanpower_data";

    private PlayerStats() {}

    public static CompoundTag tag(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(KEY, Tag.TAG_COMPOUND)) {
            root.put(KEY, new CompoundTag());
        }
        return root.getCompound(KEY);
    }

    public static int getLevel(Player p, int stat) { return tag(p).getInt("lvl" + stat); }
    public static void setLevel(Player p, int stat, int v) { tag(p).putInt("lvl" + stat, v); }

    public static int getExp(Player p) { return tag(p).getInt("exp"); }
    public static void setExp(Player p, int v) { tag(p).putInt("exp", v); }

    public static int getForm(Player p) { return tag(p).getInt("form"); }
    public static void setForm(Player p, int v) { tag(p).putInt("form", v); }

    public static float getKi(Player p) {
        CompoundTag t = tag(p);
        return t.contains("ki") ? t.getFloat("ki") : MAX_KI;
    }
    public static void setKi(Player p, float v) { tag(p).putFloat("ki", v); }

    public static int minLevel(Player p) {
        int m = MAX_LEVEL;
        for (int i = 0; i < STAT_COUNT; i++) m = Math.min(m, getLevel(p, i));
        return m;
    }

    /** Points needed to go from `level` to `level + 1`. */
    public static int upgradeCost(int level) { return 2 + level; }


    /** Skills get +2% damage per Strength level above 20 (so up to +60% at level 50). */
    public static final int SKILL_BONUS_START = 20;

    public static double skillMult(int strengthLevel) {
        return 1.0 + Math.max(0, strengthLevel - SKILL_BONUS_START) * 0.02;
    }

    public static double skillMultFor(Player p) { return skillMult(getLevel(p, STRENGTH)); }

    public static boolean isSuper(int form) { return form == FORM_SSJ || form == FORM_SSJ4 || form == FORM_SSJ3; }

    public static double strengthMult(int form) {
        return form == FORM_SSJ4 ? 8.0 : form == FORM_SSJ3 ? 6.0 : form == FORM_SSJ ? 4.0 : form == FORM_KAIOKEN ? 2.0 : 1.0;
    }

    public static double speedMult(int form) {
        return form == FORM_SSJ4 ? 8.0 : form == FORM_SSJ3 ? 6.0 : form == FORM_SSJ ? 4.0 : form == FORM_KAIOKEN ? 2.0 : 1.0;
    }

    public static double resistanceMult(int form) {
        return form == FORM_SSJ4 ? 4.0 : form == FORM_SSJ3 ? 3.0 : form == FORM_SSJ ? 2.0 : form == FORM_KAIOKEN ? 2.0 : 1.0;
    }

    public static double healthMult(int form) {
        return form == FORM_SSJ4 ? 8.0 : form == FORM_SSJ3 ? 4.0 : form == FORM_SSJ ? 2.0 : form == FORM_KAIOKEN ? 2.0 : 1.0;
    }

    /** Damage multiplier of the shared attacks (Kamehameha, ki balls, Genkidama): SSJ1 < SSJ3 < SSJ4. */
    public static double attackMult(int form) {
        return form == FORM_SSJ4 ? 2.0 : form == FORM_SSJ3 ? 1.5 : 1.0;
    }

    public static void copyData(Player from, Player to, boolean death) {
        CompoundTag copy = from.getPersistentData().getCompound(KEY).copy();
        if (death) copy.putInt("form", FORM_NONE);
        to.getPersistentData().put(KEY, copy);
    }
}
