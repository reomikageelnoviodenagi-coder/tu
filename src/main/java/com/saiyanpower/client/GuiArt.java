package com.saiyanpower.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** Small drawing toolbox for the cutscenes: circles, glows, the Earth, people and Mr. Satan, all drawn with plain rectangles. */
public final class GuiArt {
    private GuiArt() {}

    public static int argb(float a, int rgb) {
        return (Mth.clamp((int) (a * 255.0F), 0, 255) << 24) | (rgb & 0xFFFFFF);
    }

    public static float ease(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    /** A solid circle, drawn row by row. */
    public static void fillCircle(GuiGraphics g, float cx, float cy, float r, int color) {
        if (r < 1.0F) return;
        int ri = (int) Math.ceil(r);
        int step = r > 60.0F ? 2 : 1;
        for (int dy = -ri; dy < ri; dy += step) {
            float yy = dy + step * 0.5F;
            float hw2 = r * r - yy * yy;
            if (hw2 <= 0.0F) continue;
            int hw = (int) Math.sqrt(hw2);
            g.fill((int) (cx - hw), (int) (cy + dy), (int) (cx + hw), (int) (cy + dy + step), color);
        }
    }

    /** A soft glowing ball made of stacked translucent circles. */
    public static void glowCircle(GuiGraphics g, float cx, float cy, float r, int rgb, float alpha) {
        fillCircle(g, cx, cy, r * 2.0F, argb(alpha * 0.06F, rgb));
        fillCircle(g, cx, cy, r * 1.5F, argb(alpha * 0.10F, rgb));
        fillCircle(g, cx, cy, r * 1.2F, argb(alpha * 0.18F, rgb));
        fillCircle(g, cx, cy, r, argb(alpha * 0.45F, rgb));
        fillCircle(g, cx, cy, r * 0.6F, argb(alpha * 0.8F, rgb));
    }

    /** A rectangle given in "units" (scaled by s) around the origin point (ox, oy). */
    public static void rect(GuiGraphics g, float ox, float oy, float s, float x0, float y0, float x1, float y1, int color) {
        g.fill((int) (ox + x0 * s), (int) (oy + y0 * s), (int) (ox + x1 * s) + 1, (int) (oy + y1 * s) + 1, color);
    }

    /** A straight line with thickness, drawn as a rotated rectangle. */
    public static void line(GuiGraphics g, float x0, float y0, float x1, float y1, float thickness, int color) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len < 1.0F) return;
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x0, y0, 0.0F);
        pose.mulPose(Axis.ZP.rotation((float) Math.atan2(dy, dx)));
        g.fill(0, (int) (-thickness / 2.0F), (int) len, (int) (thickness / 2.0F) + 1, color);
        pose.popPose();
    }

    public static void stars(GuiGraphics g, int w, int h, float t, float alpha) {
        RandomSource r = RandomSource.create(4242L);
        for (int i = 0; i < 140; i++) {
            float x = r.nextFloat() * w;
            float y = r.nextFloat() * h;
            float tw = 0.5F + 0.5F * Mth.sin(t * 0.1F + i);
            int sz = r.nextInt(5) == 0 ? 2 : 1;
            g.fill((int) x, (int) y, (int) x + sz, (int) y + sz, argb(alpha * (0.4F + 0.6F * tw), 0xFFFFFF));
        }
    }

    private static float noise(float lon, float lat) {
        return Mth.sin(lon * 2.3F + 1.1F) * Mth.cos(lat * 3.1F)
                + Mth.sin(lon * 5.1F + lat * 2.7F) * 0.5F
                + Mth.sin(lon * 9.3F - lat * 4.1F) * 0.25F;
    }

    /** A spinning planet Earth: oceans, continents, clouds, day/night shading and an atmosphere glow. */
    public static void drawEarth(GuiGraphics g, float cx, float cy, float r, float rot, float alpha) {
        for (int k = 5; k >= 1; k--) {
            fillCircle(g, cx, cy, r + k * 5.0F, argb(alpha * 0.07F, 0x6AB4FF));
        }
        float cell = Math.max(3.0F, r / 30.0F);
        int n = (int) (r / cell) + 1;
        for (int gy = -n; gy <= n; gy++) {
            for (int gx = -n; gx <= n; gx++) {
                float dx = gx * cell;
                float dy = gy * cell;
                if (dx * dx + dy * dy > r * r) continue;
                float xn = dx / r;
                float yn = dy / r;
                float zn = Mth.sqrt(Math.max(0.0F, 1.0F - xn * xn - yn * yn));
                float lon = (float) Math.atan2(xn, zn) + rot;
                float lat = (float) Math.asin(yn);
                float land = noise(lon, lat);
                float cloud = Mth.sin(lon * 7.0F + rot * 2.0F) * Mth.cos(lat * 6.0F) + Mth.sin(lon * 13.0F - lat * 5.0F) * 0.5F;
                float light = Mth.clamp(0.22F + 0.95F * (-0.45F * xn - 0.35F * yn + 0.8F * zn), 0.0F, 1.0F);
                float cr;
                float cg;
                float cb;
                if (cloud > 0.95F) {
                    cr = 245.0F; cg = 248.0F; cb = 255.0F;
                } else if (land > 0.62F) {
                    cr = 70.0F; cg = 150.0F; cb = 70.0F;
                    if (land > 1.0F) { cr = 150.0F; cg = 125.0F; cb = 80.0F; }
                } else {
                    cr = 25.0F; cg = 90.0F; cb = 200.0F;
                }
                int rgb = ((int) (cr * light) << 16) | ((int) (cg * light) << 8) | (int) (cb * light);
                g.fill((int) (cx + dx - cell / 2.0F), (int) (cy + dy - cell / 2.0F),
                        (int) (cx + dx + cell / 2.0F) + 1, (int) (cy + dy + cell / 2.0F) + 1, argb(alpha, rgb));
            }
        }
    }

    public static void skyline(GuiGraphics g, int w, int baseY, long seed, int color, float alpha, int minH, int maxH) {
        RandomSource r = RandomSource.create(seed);
        int x = 0;
        while (x < w) {
            int bw = 24 + r.nextInt(40);
            int bh = minH + r.nextInt(Math.max(1, maxH - minH));
            g.fill(x, baseY - bh, x + bw, baseY, argb(alpha, color));
            for (int wy = baseY - bh + 6; wy < baseY - 6; wy += 10) {
                for (int wx = x + 4; wx < x + bw - 5; wx += 8) {
                    if (r.nextInt(3) == 0) g.fill(wx, wy, wx + 3, wy + 4, argb(alpha * 0.8F, 0xFFD98A));
                }
            }
            x += bw;
        }
    }

    /** A person with their feet at (x, y). raise = 0 arms down ... 170 arms straight up. */
    public static void person(GuiGraphics g, float x, float y, float s, int shirt, int skin, int pants, float raise, float alpha) {
        int cs = argb(alpha, shirt);
        int ck = argb(alpha, skin);
        int cp = argb(alpha, pants);
        rect(g, x, y, s, -2.0F, -6.0F, -0.3F, 0.0F, cp);
        rect(g, x, y, s, 0.3F, -6.0F, 2.0F, 0.0F, cp);
        rect(g, x, y, s, -2.5F, -11.0F, 2.5F, -6.0F, cs);
        fillCircle(g, x, y - 13.2F * s, 2.2F * s, ck);
        PoseStack pose = g.pose();
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(x + side * 2.5F * s, y - 10.5F * s, 0.0F);
            pose.mulPose(Axis.ZP.rotationDegrees(-side * raise));
            g.fill((int) (-0.8F * s), 0, (int) (0.8F * s) + 1, (int) (4.0F * s), cs);
            g.fill((int) (-0.8F * s), (int) (4.0F * s), (int) (0.8F * s) + 1, (int) (6.0F * s), ck);
            pose.popPose();
        }
    }

    /** Mr. Satan, in the look of the reference picture: big black afro, mustache and goatee, open maroon gi, white belt, white pants, blue boots. */
    public static void mrSatan(GuiGraphics g, float x, float y, float s, float armRaise, boolean talking, float t, float alpha) {
        int skin = argb(alpha, 0xC98B5A);
        int skinDark = argb(alpha, 0xA06A3E);
        int maroon = argb(alpha, 0x7A2A2A);
        int maroonDark = argb(alpha, 0x5C1E1E);
        int white = argb(alpha, 0xF0F0F0);
        int grey = argb(alpha, 0xC8C8C8);
        int black = argb(alpha, 0x101010);
        int boot = argb(alpha, 0x1B2550);

        // boots and white laces
        rect(g, x, y, s, -17.0F, -14.0F, -3.0F, 0.0F, boot);
        rect(g, x, y, s, 3.0F, -14.0F, 17.0F, 0.0F, boot);
        rect(g, x, y, s, -13.0F, -13.0F, -7.0F, -4.0F, white);
        rect(g, x, y, s, 7.0F, -13.0F, 13.0F, -4.0F, white);
        for (int i = 0; i < 4; i++) {
            rect(g, x, y, s, -13.0F, -12.0F + i * 2.2F, -7.0F, -11.4F + i * 2.2F, boot);
            rect(g, x, y, s, 7.0F, -12.0F + i * 2.2F, 13.0F, -11.4F + i * 2.2F, boot);
        }
        // baggy white pants
        rect(g, x, y, s, -19.0F, -34.0F, -0.5F, -12.0F, white);
        rect(g, x, y, s, 0.5F, -34.0F, 19.0F, -12.0F, white);
        rect(g, x, y, s, -20.0F, -22.0F, -15.0F, -12.0F, grey);
        rect(g, x, y, s, 15.0F, -22.0F, 20.0F, -12.0F, grey);
        // maroon gi
        rect(g, x, y, s, -22.0F, -70.0F, 22.0F, -33.0F, maroon);
        rect(g, x, y, s, -22.0F, -45.0F, -17.0F, -33.0F, maroonDark);
        rect(g, x, y, s, 17.0F, -45.0F, 22.0F, -33.0F, maroonDark);
        // open chest (inverted triangle of skin) with chest lines
        for (int i = 0; i < 22; i++) {
            float half = 12.0F - i * 0.55F;
            rect(g, x, y, s, -half, -70.0F + i, half, -69.0F + i, skin);
        }
        rect(g, x, y, s, -0.5F, -66.0F, 0.5F, -46.0F, skinDark);
        for (int i = 0; i < 4; i++) {
            rect(g, x, y, s, -9.0F + i * 0.8F, -63.0F + i * 3.5F, -1.0F, -62.2F + i * 3.5F, skinDark);
            rect(g, x, y, s, 1.0F, -63.0F + i * 3.5F, 9.0F - i * 0.8F, -62.2F + i * 3.5F, skinDark);
        }
        // white belt and the knot with its two hanging ends
        rect(g, x, y, s, -22.0F, -38.0F, 22.0F, -33.0F, white);
        rect(g, x, y, s, -3.0F, -37.0F, 3.0F, -30.0F, white);
        rect(g, x, y, s, -4.0F, -31.0F, -1.0F, -16.0F, white);
        rect(g, x, y, s, 1.0F, -31.0F, 4.0F, -20.0F, grey);
        // neck and head
        rect(g, x, y, s, -6.0F, -78.0F, 6.0F, -68.0F, skin);
        // the big afro, drawn behind the face
        int hair = black;
        fillCircle(g, x, y - 98.0F * s, 19.0F * s, hair);
        fillCircle(g, x - 14.0F * s, y - 90.0F * s, 10.0F * s, hair);
        fillCircle(g, x + 14.0F * s, y - 90.0F * s, 10.0F * s, hair);
        fillCircle(g, x - 9.0F * s, y - 108.0F * s, 10.0F * s, hair);
        fillCircle(g, x + 9.0F * s, y - 108.0F * s, 10.0F * s, hair);
        fillCircle(g, x, y - 112.0F * s, 9.0F * s, hair);
        fillCircle(g, x, y - 84.0F * s, 10.5F * s, skin);
        // angry eyebrows, eyes, nose
        rect(g, x, y, s, -8.0F, -90.0F, -1.5F, -88.0F, black);
        rect(g, x, y, s, 1.5F, -90.0F, 8.0F, -88.0F, black);
        rect(g, x, y, s, -6.5F, -87.0F, -2.5F, -84.5F, white);
        rect(g, x, y, s, 2.5F, -87.0F, 6.5F, -84.5F, white);
        rect(g, x, y, s, -5.0F, -86.5F, -3.5F, -85.0F, boot);
        rect(g, x, y, s, 3.5F, -86.5F, 5.0F, -85.0F, boot);
        rect(g, x, y, s, -1.0F, -84.0F, 1.0F, -80.0F, skinDark);
        // mustache, goatee, mouth
        rect(g, x, y, s, -9.5F, -79.0F, 9.5F, -76.0F, black);
        rect(g, x, y, s, -10.5F, -77.0F, -8.0F, -71.0F, black);
        rect(g, x, y, s, 8.0F, -77.0F, 10.5F, -71.0F, black);
        rect(g, x, y, s, -5.0F, -73.0F, 5.0F, -68.0F, black);
        if (talking && ((int) (t * 0.6F) % 2 == 0)) {
            rect(g, x, y, s, -3.0F, -75.5F, 3.0F, -73.5F, argb(alpha, 0x6A1010));
        }
        // arms: wide maroon sleeves with fists. armRaise 0 = down at his sides, 170 = hands up
        PoseStack pose = g.pose();
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(x + side * 21.0F * s, y - 66.0F * s, 0.0F);
            pose.mulPose(Axis.ZP.rotationDegrees(-side * (armRaise + 6.0F)));
            g.fill((int) (-7.0F * s), 0, (int) (7.0F * s) + 1, (int) (30.0F * s), maroon);
            g.fill((int) (-7.0F * s), (int) (24.0F * s), (int) (7.0F * s) + 1, (int) (30.0F * s), maroonDark);
            g.fill((int) (-4.5F * s), (int) (30.0F * s), (int) (4.5F * s) + 1, (int) (38.0F * s), skin);
            pose.popPose();
        }
    }
}
