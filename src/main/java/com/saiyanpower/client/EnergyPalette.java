package com.saiyanpower.client;

/** The four glow colors of an energy attack: white-hot core, bright middle, main color, soft halo. */
public final class EnergyPalette {
    public final float[] core;
    public final float[] mid;
    public final float[] outer;
    public final float[] halo;

    private EnergyPalette(float[] core, float[] mid, float[] outer, float[] halo) {
        this.core = core;
        this.mid = mid;
        this.outer = outer;
        this.halo = halo;
    }

    public static final EnergyPalette BLUE = new EnergyPalette(
            new float[]{1.0F, 1.0F, 1.0F}, new float[]{0.7F, 0.9F, 1.0F}, new float[]{0.25F, 0.55F, 1.0F}, new float[]{0.1F, 0.35F, 1.0F});
    public static final EnergyPalette RED = new EnergyPalette(
            new float[]{1.0F, 0.95F, 0.9F}, new float[]{1.0F, 0.6F, 0.45F}, new float[]{1.0F, 0.2F, 0.1F}, new float[]{0.9F, 0.05F, 0.02F});
    public static final EnergyPalette YELLOW = new EnergyPalette(
            new float[]{1.0F, 1.0F, 1.0F}, new float[]{1.0F, 0.95F, 0.4F}, new float[]{1.0F, 0.7F, 0.1F}, new float[]{1.0F, 0.5F, 0.0F});
    public static final EnergyPalette GOLD = new EnergyPalette(
            new float[]{1.0F, 1.0F, 0.85F}, new float[]{1.0F, 0.85F, 0.25F}, new float[]{1.0F, 0.5F, 0.05F}, new float[]{1.0F, 0.28F, 0.0F});
    public static final EnergyPalette FIRE = new EnergyPalette(
            new float[]{1.0F, 1.0F, 0.9F}, new float[]{1.0F, 0.8F, 0.2F}, new float[]{1.0F, 0.4F, 0.05F}, new float[]{0.8F, 0.1F, 0.0F});
}
