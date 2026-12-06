package com.saiyanpower.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Draws glowing energy shapes (spheres and beams) with colored, see-through quads.
 * Use it with RenderType.lightning(), which adds the colors together so overlapping layers glow.
 * Draw the INNER layers first and the OUTER layers last.
 */
public final class EnergyRender {
    private static final float TWO_PI = (float) (Math.PI * 2.0);

    private EnergyRender() {}

    private static void v(VertexConsumer vc, Matrix4f m, float x, float y, float z, float r, float g, float b, float a) {
        vc.vertex(m, x, y, z).color(r, g, b, a).endVertex();
    }

    /** A quad drawn from both sides so it never disappears because of culling. */
    private static void quad(VertexConsumer vc, Matrix4f m, float r, float g, float b,
                             float x1, float y1, float z1, float a1,
                             float x2, float y2, float z2, float a2,
                             float x3, float y3, float z3, float a3,
                             float x4, float y4, float z4, float a4) {
        v(vc, m, x1, y1, z1, r, g, b, a1);
        v(vc, m, x2, y2, z2, r, g, b, a2);
        v(vc, m, x3, y3, z3, r, g, b, a3);
        v(vc, m, x4, y4, z4, r, g, b, a4);
        v(vc, m, x4, y4, z4, r, g, b, a4);
        v(vc, m, x3, y3, z3, r, g, b, a3);
        v(vc, m, x2, y2, z2, r, g, b, a2);
        v(vc, m, x1, y1, z1, r, g, b, a1);
    }

    public static void sphere(PoseStack pose, VertexConsumer vc, float radius, float r, float g, float b, float a) {
        sphere(pose, vc, radius, r, g, b, a, 8, 14);
    }

    public static void sphere(PoseStack pose, VertexConsumer vc, float radius, float r, float g, float b, float a,
                              int stacks, int slices) {
        Matrix4f m = pose.last().pose();
        for (int i = 0; i < stacks; i++) {
            float lat0 = (float) Math.PI * (-0.5F + (float) i / stacks);
            float lat1 = (float) Math.PI * (-0.5F + (float) (i + 1) / stacks);
            float y0 = Mth.sin(lat0) * radius;
            float y1 = Mth.sin(lat1) * radius;
            float r0 = Mth.cos(lat0) * radius;
            float r1 = Mth.cos(lat1) * radius;
            for (int j = 0; j < slices; j++) {
                float lon0 = TWO_PI * j / slices;
                float lon1 = TWO_PI * (j + 1) / slices;
                float c0 = Mth.cos(lon0);
                float s0 = Mth.sin(lon0);
                float c1 = Mth.cos(lon1);
                float s1 = Mth.sin(lon1);
                quad(vc, m, r, g, b,
                        r0 * c0, y0, r0 * s0, a,
                        r0 * c1, y0, r0 * s1, a,
                        r1 * c1, y1, r1 * s1, a,
                        r1 * c0, y1, r1 * s0, a);
            }
        }
    }

    /** A beam along +Z. Its brightness ripples along its length so it looks like flowing energy. */
    public static void beam(PoseStack pose, VertexConsumer vc, float length, float radius,
                            float r, float g, float b, float a, float age) {
        Matrix4f m = pose.last().pose();
        int rings = Math.max(2, (int) length);
        int sides = 10;
        for (int i = 0; i < rings; i++) {
            float z0 = length * i / rings;
            float z1 = length * (i + 1) / rings;
            float w0 = 0.65F + 0.35F * Mth.sin(z0 * 1.2F - age * 0.9F);
            float w1 = 0.65F + 0.35F * Mth.sin(z1 * 1.2F - age * 0.9F);
            float rad0 = radius * (1.0F + 0.07F * Mth.sin(z0 * 0.8F + age * 1.3F));
            float rad1 = radius * (1.0F + 0.07F * Mth.sin(z1 * 0.8F + age * 1.3F));
            for (int j = 0; j < sides; j++) {
                float a0 = TWO_PI * j / sides;
                float a1 = TWO_PI * (j + 1) / sides;
                quad(vc, m, r, g, b,
                        Mth.cos(a0) * rad0, Mth.sin(a0) * rad0, z0, a * w0,
                        Mth.cos(a1) * rad0, Mth.sin(a1) * rad0, z0, a * w0,
                        Mth.cos(a1) * rad1, Mth.sin(a1) * rad1, z1, a * w1,
                        Mth.cos(a0) * rad1, Mth.sin(a0) * rad1, z1, a * w1);
            }
        }
    }

    /** A glowing sphere made of four stacked layers (core, middle, main color, halo). */
    public static void glowSphere(PoseStack pose, VertexConsumer vc, EnergyPalette p, float radius, float alpha,
                                  int stacks, int slices) {
        sphere(pose, vc, radius * 0.45F, p.core[0], p.core[1], p.core[2], 0.95F * alpha, stacks, slices);
        sphere(pose, vc, radius * 0.7F, p.mid[0], p.mid[1], p.mid[2], 0.6F * alpha, stacks, slices);
        sphere(pose, vc, radius, p.outer[0], p.outer[1], p.outer[2], 0.35F * alpha, stacks, slices);
        sphere(pose, vc, radius * 1.4F, p.halo[0], p.halo[1], p.halo[2], 0.15F * alpha, stacks, slices);
    }

    /** A glowing beam along +Z made of four stacked layers. */
    public static void glowBeam(PoseStack pose, VertexConsumer vc, EnergyPalette p, float length, float radius,
                                float alpha, float age) {
        beam(pose, vc, length, radius * 0.35F, p.core[0], p.core[1], p.core[2], 0.95F * alpha, age);
        beam(pose, vc, length, radius * 0.6F, p.mid[0], p.mid[1], p.mid[2], 0.6F * alpha, age);
        beam(pose, vc, length, radius, p.outer[0], p.outer[1], p.outer[2], 0.4F * alpha, age);
        beam(pose, vc, length, radius * 1.4F, p.halo[0], p.halo[1], p.halo[2], 0.18F * alpha, age);
    }

    /** A glowing, stretched ball placed at (x, y, z). Used to build shapes like the dragon's head. */
    public static void blob(PoseStack pose, VertexConsumer vc, EnergyPalette p, float x, float y, float z,
                            float sx, float sy, float sz, float radius, float alpha) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.scale(sx, sy, sz);
        glowSphere(pose, vc, p, radius, alpha, 5, 8);
        pose.popPose();
    }

    /** A flat ring lying on the ground (y = 0). */
    public static void ring(PoseStack pose, VertexConsumer vc, float inner, float outer,
                            float r, float g, float b, float a, int segments) {
        Matrix4f m = pose.last().pose();
        for (int i = 0; i < segments; i++) {
            float a0 = TWO_PI * i / segments;
            float a1 = TWO_PI * (i + 1) / segments;
            quad(vc, m, r, g, b,
                    Mth.cos(a0) * inner, 0.0F, Mth.sin(a0) * inner, a,
                    Mth.cos(a1) * inner, 0.0F, Mth.sin(a1) * inner, a,
                    Mth.cos(a1) * outer, 0.0F, Mth.sin(a1) * outer, a,
                    Mth.cos(a0) * outer, 0.0F, Mth.sin(a0) * outer, a);
        }
    }

    /** Tall flickering flame blades around a point (+Y is up). Used for the transformation auras. */
    public static void flames(PoseStack pose, VertexConsumer vc, int count, float radius, float height,
                              float r, float g, float b, float a, float age) {
        Matrix4f m = pose.last().pose();
        for (int i = 0; i < count; i++) {
            float ang = TWO_PI * i / count + age * 0.04F;
            float flick = 0.75F + 0.25F * Mth.sin(age * 0.9F + i * 1.7F);
            float h = height * flick * (0.7F + 0.3F * Mth.sin(i * 2.3F));
            float bx = Mth.cos(ang) * radius;
            float bz = Mth.sin(ang) * radius;
            float sway = Mth.sin(age * 0.5F + i) * 0.12F;
            float tx = bx * 0.7F + sway;
            float tz = bz * 0.7F;
            float wx = -Mth.sin(ang) * radius * 0.22F;
            float wz = Mth.cos(ang) * radius * 0.22F;
            quad(vc, m, r, g, b,
                    bx - wx, 0.0F, bz - wz, a,
                    bx + wx, 0.0F, bz + wz, a,
                    tx, h, tz, 0.0F,
                    tx, h, tz, 0.0F);
        }
    }

    /** Glowing ribbons that spiral around a beam along +Z. */
    public static void helix(PoseStack pose, VertexConsumer vc, float length, float radius, int strands,
                             float r, float g, float b, float a, float age) {
        Matrix4f m = pose.last().pose();
        int steps = Math.max(8, (int) (length * 2.0F));
        float width = 0.09F;
        for (int s = 0; s < strands; s++) {
            float phase = TWO_PI * s / strands;
            for (int i = 0; i < steps; i++) {
                float z0 = length * i / steps;
                float z1 = length * (i + 1) / steps;
                float a0 = phase + z0 * 1.4F - age * 0.7F;
                float a1 = phase + z1 * 1.4F - age * 0.7F;
                float f0 = 1.0F - 0.6F * i / steps;
                float f1 = 1.0F - 0.6F * (i + 1) / steps;
                float x0 = Mth.cos(a0) * radius;
                float y0 = Mth.sin(a0) * radius;
                float x1 = Mth.cos(a1) * radius;
                float y1 = Mth.sin(a1) * radius;
                quad(vc, m, r, g, b,
                        x0 - Mth.sin(a0) * width, y0 + Mth.cos(a0) * width, z0, a * f0,
                        x0 + Mth.sin(a0) * width, y0 - Mth.cos(a0) * width, z0, a * f0,
                        x1 + Mth.sin(a1) * width, y1 - Mth.cos(a1) * width, z1, a * f1,
                        x1 - Mth.sin(a1) * width, y1 + Mth.cos(a1) * width, z1, a * f1);
            }
        }
    }

    /** A jagged lightning bolt going up (+Y) from the origin. The same seed always gives the same shape. */
    public static void bolt(PoseStack pose, VertexConsumer vc, long seed, float height, float spread, float width,
                            float r, float g, float b, float a) {
        Matrix4f m = pose.last().pose();
        java.util.Random rnd = new java.util.Random(seed);
        int segs = 7;
        float px = 0.0F;
        float pz = 0.0F;
        for (int i = 0; i < segs; i++) {
            float y0 = height * i / segs;
            float y1 = height * (i + 1) / segs;
            float nx = (rnd.nextFloat() - 0.5F) * spread * 2.0F;
            float nz = (rnd.nextFloat() - 0.5F) * spread * 2.0F;
            quad(vc, m, r, g, b,
                    px - width, y0, pz, a, px + width, y0, pz, a,
                    nx + width, y1, nz, a, nx - width, y1, nz, a);
            quad(vc, m, r, g, b,
                    px, y0, pz - width, a, px, y0, pz + width, a,
                    nx, y1, nz + width, a, nx, y1, nz - width, a);
            px = nx;
            pz = nz;
        }
    }
}
