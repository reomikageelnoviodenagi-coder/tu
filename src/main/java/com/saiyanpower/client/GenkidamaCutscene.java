package com.saiyanpower.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.saiyanpower.data.ClientData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import java.util.List;

import static com.saiyanpower.client.GuiArt.argb;
import static com.saiyanpower.client.GuiArt.ease;

/**
 * The 36 second GENKIDAMA cutscene of Super Saiyan 3, shown as a film with letterbox bars and subtitles:
 *   0s-6s     the Earth in danger
 *   6s-15s    Mr. Satan asks the world for help
 *  15s-24s    people everywhere raise their hands and give their energy
 *  24s-30s    Goku gathers the energy into the Genkidama
 *  30s-36s    the full Genkidama is thrown
 * (The dialogue is written in my own words, in the spirit of the show.)
 */
public final class GenkidamaCutscene {
    private static final int NARR = 0x9AD8FF;
    private static final int GOLD = 0xFFD21A;
    private static final int ORANGE = 0xFF9A30;
    private static final int PINK = 0xFF9ACD;
    private static final int GREEN = 0x8FE08F;
    private static final int WHITE = 0xFFFFFF;

    private static final class Cue {
        final int start;
        final int end;
        final String speaker;
        final String text;
        final int color;
        final boolean big;

        Cue(int start, int end, String speaker, String text, int color, boolean big) {
            this.start = start;
            this.end = end;
            this.speaker = speaker;
            this.text = text;
            this.color = color;
            this.big = big;
        }
    }

    private static final Cue[] CUES = {
            new Cue(10, 112, "NARRATOR", "The Earth hangs in the balance... and Goku's strength is almost gone.", NARR, false),
            new Cue(125, 170, "MR. SATAN", "Everyone, listen to me!", GOLD, false),
            new Cue(172, 222, "MR. SATAN", "It's me, Mr. Satan, your World Champion!", GOLD, false),
            new Cue(224, 264, "MR. SATAN", "Goku is fighting for all of us, and he needs our strength!", GOLD, false),
            new Cue(266, 300, "MR. SATAN", "Please, raise your hands to the sky!", GOLD, false),
            new Cue(304, 348, "MR. SATAN", "Even a little from each of us is enough!", GOLD, false),
            new Cue(352, 395, "CHILD", "Go, Goku! We believe in you!", PINK, false),
            new Cue(397, 440, "VILLAGER", "Take my strength too!", GREEN, false),
            new Cue(442, 480, "EVERYONE", "GOKU!!!", WHITE, false),
            new Cue(486, 540, "NARRATOR", "Every voice. Every heartbeat. Every hope.", NARR, false),
            new Cue(544, 598, "GOKU", "Everyone... thank you. I can feel your power!", ORANGE, false),
            new Cue(604, 640, "GOKU", "This is for all of us!", ORANGE, false),
            new Cue(641, 692, "", "GENKIDAMA!!!", WHITE, true)
    };

    private static final int[] CHAPTER_START = {8, 123, 303, 483, 600};
    private static final String[] CHAPTER_NUM = {"I", "II", "III", "IV", "V"};
    private static final String[] CHAPTER_TITLE = {
            "THE EARTH IN DANGER", "A CALL FOR HELP", "THE POWER OF EVERYONE", "THE SPIRIT BOMB GATHERS", "FOR ALL OF US"};

    private GenkidamaCutscene() {}

    public static void render(GuiGraphics g, int w, int h, float partial) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;
        Font font = mc.font;

        float total = ClientData.GENKI_CUTSCENE_TICKS;
        float t = (total - ClientData.cutsceneTicks) + partial;
        float alpha = Math.min(Mth.clamp(t / 15.0F, 0.0F, 1.0F), Mth.clamp((total - t) / 25.0F, 0.0F, 1.0F));
        if (alpha <= 0.02F) return;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        PoseStack pose = g.pose();

        if (t < 120.0F) sceneEarth(g, mc, w, h, t, alpha);
        else if (t < 300.0F) sceneSatan(g, mc, w, h, t, alpha);
        else if (t < 480.0F) scenePeople(g, w, h, t, alpha);
        else sceneGoku(g, w, h, t, alpha, player);

        // dip to black at the scene cuts
        int[] cuts = {120, 300, 480};
        for (int cut : cuts) {
            float d = Math.abs(t - cut);
            if (d < 8.0F) g.fill(0, 0, w, h, argb(alpha * (1.0F - d / 8.0F), 0x000000));
        }

        // everything below is drawn on top of the avatar
        pose.pushPose();
        pose.translate(0.0F, 0.0F, 450.0F);

        float barH = h * 0.11F * ease(t / 20.0F);
        g.fill(0, 0, w, (int) barH, argb(alpha, 0x000000));
        g.fill(0, (int) (h - barH), w, h, argb(alpha, 0x000000));

        drawChapter(g, font, w, t, alpha, barH);
        drawSubtitles(g, font, w, h, t, alpha, barH);

        // the white flash when the Genkidama is thrown
        float fl = Mth.clamp((t - 665.0F) / 25.0F, 0.0F, 1.0F);
        if (fl > 0.0F) g.fill(0, 0, w, h, argb(alpha * fl, 0xFFFFFF));
        pose.popPose();

        RenderSystem.disableBlend();
    }

    // ---------------------------------------------------------------- scene 1: the Earth

    private static void sceneEarth(GuiGraphics g, Minecraft mc, int w, int h, float t, float alpha) {
        g.fill(0, 0, w, h, argb(alpha, 0x02030A));
        g.fillGradient(0, h / 2, w, h, 0x00102050, argb(alpha * 0.5F, 0x102050));
        GuiArt.stars(g, w, h, t, alpha);
        float r = h * (0.20F + 0.08F * Mth.clamp(t / 120.0F, 0.0F, 1.0F));
        float cx = w * 0.5F;
        float cy = h * 0.52F;
        GuiArt.drawEarth(g, cx, cy, r, t * 0.012F, alpha);

        // flashes of the battle on the surface
        RandomSource rnd = RandomSource.create((long) (t * 0.25F) + 5L);
        for (int i = 0; i < 6; i++) {
            float a = rnd.nextFloat() * 6.28F;
            float d = rnd.nextFloat() * r * 0.8F;
            GuiArt.glowCircle(g, cx + Mth.cos(a) * d, cy + Mth.sin(a) * d * 0.9F, 3 + rnd.nextInt(5), 0xFF8A30,
                    alpha * (0.5F + 0.5F * rnd.nextFloat()));
        }
    }

    // ---------------------------------------------------------------- scene 2: Mr. Satan

    private static void sceneSatan(GuiGraphics g, Minecraft mc, int w, int h, float t, float alpha) {
        float vt = t - 120.0F;
        g.fillGradient(0, 0, w, h, argb(alpha, 0x1B2A5C), argb(alpha, 0xE98A5A));

        RandomSource r = RandomSource.create(88L);
        for (int i = 0; i < 24; i++) {
            float x = r.nextFloat() * w;
            float y = h * (0.25F + 0.5F * r.nextFloat());
            float rad = 6 + r.nextInt(14);
            float tw = 0.6F + 0.4F * Mth.sin(t * 0.07F + i);
            GuiArt.fillCircle(g, x, y, rad, argb(alpha * 0.12F * tw, 0xFFE8B0));
        }
        GuiArt.skyline(g, w, (int) (h * 0.80F), 7L, 0x0E1330, alpha, (int) (h * 0.12F), (int) (h * 0.40F));
        g.fill(0, (int) (h * 0.80F), w, h, argb(alpha, 0x151A30));
        // light shafts on the speaker
        g.fillGradient((int) (w * 0.38F), 0, (int) (w * 0.62F), (int) (h * 0.9F), argb(alpha * 0.18F, 0xFFF3C8), 0x00FFF3C8);

        float zoom = 1.0F + 0.08F * Mth.clamp(vt / 180.0F, 0.0F, 1.0F);
        float s = h * 0.0064F * zoom;
        float raise = ease((t - 215.0F) / 40.0F) * 150.0F;
        GuiArt.mrSatan(g, w * 0.5F, h * 0.95F, s, raise, true, t, alpha);

        // "LIVE" badge
        float blink = 0.5F + 0.5F * Mth.sin(t * 0.3F);
        GuiArt.fillCircle(g, w - 86.0F, h * 0.17F, 6.0F, argb(alpha * (0.5F + 0.5F * blink), 0xFF2020));
        g.drawString(mc.font, "LIVE", w - 74, (int) (h * 0.17F) - 4, argb(alpha, 0xFFFFFF), true);
    }

    // ---------------------------------------------------------------- scene 3: the people of the Earth

    private static void scenePeople(GuiGraphics g, int w, int h, float t, float alpha) {
        float lt = t - 300.0F;
        int v = Mth.clamp((int) (lt / 45.0F), 0, 3);
        float vt = lt - v * 45.0F;

        switch (v) {
            case 0 -> { // a city at sunset
                g.fillGradient(0, 0, w, h, argb(alpha, 0x5B3A8C), argb(alpha, 0xFF9A4D));
                GuiArt.fillCircle(g, w * 0.7F, h * 0.5F, 60.0F, argb(alpha * 0.9F, 0xFFD27A));
                GuiArt.skyline(g, w, (int) (h * 0.75F), 21L, 0x2A1840, alpha, (int) (h * 0.15F), (int) (h * 0.45F));
                g.fill(0, (int) (h * 0.75F), w, h, argb(alpha, 0x2B2233));
            }
            case 1 -> { // the countryside
                g.fillGradient(0, 0, w, h, argb(alpha, 0x6EC1FF), argb(alpha, 0xCFF1FF));
                GuiArt.glowCircle(g, w * 0.2F, h * 0.2F, 36.0F, 0xFFF2A0, alpha);
                GuiArt.fillCircle(g, w * 0.3F, h * 1.05F, h * 0.45F, argb(alpha, 0x3C9A3C));
                GuiArt.fillCircle(g, w * 0.8F, h * 1.1F, h * 0.5F, argb(alpha, 0x2F8A3A));
                g.fill(0, (int) (h * 0.8F), w, h, argb(alpha, 0x2F8A3A));
            }
            case 2 -> { // the beach at dusk
                g.fillGradient(0, 0, w, h, argb(alpha, 0x3B3A8C), argb(alpha, 0xFFB36B));
                GuiArt.fillCircle(g, w * 0.5F, h * 0.62F, 70.0F, argb(alpha * 0.9F, 0xFFE08A));
                g.fill(0, (int) (h * 0.62F), w, (int) (h * 0.8F), argb(alpha, 0x1C5FA8));
                for (int i = 0; i < 14; i++) {
                    float ly = h * (0.63F + 0.016F * i);
                    g.fill((int) (w * 0.5F - 70 + i * 4), (int) ly, (int) (w * 0.5F + 70 - i * 4), (int) ly + 2, argb(alpha * 0.5F, 0xFFE08A));
                }
                g.fill(0, (int) (h * 0.8F), w, h, argb(alpha, 0xE3C58A));
            }
            default -> { // a night festival
                g.fillGradient(0, 0, w, h, argb(alpha, 0x050A24), argb(alpha, 0x1A2A5C));
                GuiArt.stars(g, w, h, t, alpha);
                GuiArt.fillCircle(g, w * 0.25F, h * 0.85F, h * 0.35F, argb(alpha, 0x0B1230));
                GuiArt.fillCircle(g, w * 0.7F, h * 0.9F, h * 0.4F, argb(alpha, 0x0A0F28));
                g.fill(0, (int) (h * 0.8F), w, h, argb(alpha, 0x0D142C));
                RandomSource lr = RandomSource.create(61L);
                for (int i = 0; i < 12; i++) {
                    GuiArt.glowCircle(g, lr.nextFloat() * w, h * (0.2F + 0.4F * lr.nextFloat()), 6.0F, 0xFFB050, alpha * 0.8F);
                }
            }
        }

        // the crowd: two rows, hands going up one after another
        int[] shirts = {0xD94A4A, 0x3A7BD9, 0x4AA860, 0xE0B030, 0x9A4AD9, 0xE07A30, 0x30B0B0, 0xD9D9D9};
        int[] skins = {0xF2C9A0, 0xC98B5A, 0x8A5A3A, 0xE8B890};
        RandomSource pr = RandomSource.create(900L + v);
        float focusX = w * 0.5F;
        float focusY = -h * 0.15F;
        for (int row = 0; row < 2; row++) {
            int count = row == 0 ? 15 : 11;
            float baseY = row == 0 ? h * 0.84F : h * 0.96F;
            float s = row == 0 ? h * 0.0058F : h * 0.0078F;
            for (int i = 0; i < count; i++) {
                float x = (i + 0.3F + pr.nextFloat() * 0.4F) * (w / (float) count);
                float size = s * (pr.nextInt(5) == 0 ? 0.7F : 1.0F); // some children
                int shirt = shirts[pr.nextInt(shirts.length)];
                int skin = skins[pr.nextInt(skins.length)];
                float up = ease((vt - 3.0F - i * 0.7F) / 16.0F);
                GuiArt.person(g, x, baseY, size, shirt, skin, 0x2A2A3A, up * 165.0F, alpha);
                if (up > 0.05F) {
                    float handY = baseY - 17.0F * size;
                    GuiArt.line(g, x, handY, focusX + (x - focusX) * 0.15F, focusY, 1.5F, argb(alpha * 0.35F * up, 0xBFE8FF));
                    GuiArt.glowCircle(g, x, handY - 3.0F * size, 3.5F * size, 0xBFE8FF, alpha * up);
                    float u = (t * 0.04F + i * 0.173F + row * 0.31F) % 1.0F;
                    float px = Mth.lerp(u, x, focusX + (x - focusX) * 0.15F);
                    float py = Mth.lerp(u, handY, focusY);
                    GuiArt.glowCircle(g, px, py, 3.0F, 0xE8F8FF, alpha * up);
                }
            }
        }
        if (v > 0 || vt < 8.0F) {
            g.fill(0, 0, w, h, argb(alpha * Mth.clamp(1.0F - vt / 8.0F, 0.0F, 1.0F) * 0.8F, 0xFFFFFF));
        }
    }

    // ---------------------------------------------------------------- scenes 4 and 5: Goku and the Genkidama

    private static void drawBall(GuiGraphics g, float cx, float cy, float r, float alpha, float t) {
        float rr = r * (1.0F + 0.03F * Mth.sin(t * 0.5F));
        GuiArt.fillCircle(g, cx, cy, rr * 1.55F, argb(alpha * 0.10F, 0x3A7BFF));
        GuiArt.fillCircle(g, cx, cy, rr * 1.3F, argb(alpha * 0.16F, 0x3A7BFF));
        GuiArt.fillCircle(g, cx, cy, rr * 1.1F, argb(alpha * 0.30F, 0x4F90FF));
        GuiArt.fillCircle(g, cx, cy, rr, argb(alpha * 0.55F, 0x4FA0FF));
        GuiArt.fillCircle(g, cx, cy, rr * 0.78F, argb(alpha * 0.75F, 0x9ADAFF));
        GuiArt.fillCircle(g, cx, cy, rr * 0.5F, argb(alpha * 0.95F, 0xE8F8FF));
        GuiArt.fillCircle(g, cx, cy, rr * 0.28F, argb(alpha, 0xFFFFFF));
        for (int i = 0; i < 16; i++) {
            float ang = i * 0.3927F + t * 0.02F;
            float len = rr * (1.5F + 0.6F * Mth.sin(t * 0.2F + i * 1.3F));
            GuiArt.line(g, cx + Mth.cos(ang) * rr, cy + Mth.sin(ang) * rr,
                    cx + Mth.cos(ang) * len, cy + Mth.sin(ang) * len, 2.0F, argb(alpha * 0.3F, 0xC8EAFF));
        }
    }

    private static void sceneGoku(GuiGraphics g, int w, int h, float t, float alpha, LocalPlayer player) {
        float gt = t - 480.0F;

        // the battlefield at dusk
        g.fillGradient(0, 0, w, h, argb(alpha, 0x12081F), argb(alpha, 0x8A3A1C));
        g.fill(0, (int) (h * 0.82F), w, h, argb(alpha, 0x1A0F10));
        RandomSource cr = RandomSource.create(31L);
        for (int i = 0; i < 12; i++) {
            float x0 = cr.nextFloat() * w;
            float glow = 0.6F + 0.4F * Mth.sin(t * 0.1F + i);
            GuiArt.line(g, x0, h * 0.82F, x0 + (cr.nextFloat() - 0.5F) * 200.0F, h, 2.0F, argb(alpha * 0.5F * glow, 0xFF6A20));
        }

        float build = ease(gt / 110.0F);
        float r = h * (0.04F + 0.22F * build);
        float sx = w * 0.5F;
        float sy = h * 0.25F;
        float u = Mth.clamp((t - 640.0F) / 40.0F, 0.0F, 1.0F);
        float flyEase = u * u;
        float cy = Mth.lerp(flyEase, sy, h * 0.42F);
        float radius = r * (1.0F - 0.85F * flyEase);

        // streams of energy from the whole Earth rush into the sphere
        float ramp = Mth.clamp(gt / 40.0F, 0.0F, 1.0F) * (1.0F - Mth.clamp((t - 640.0F) / 20.0F, 0.0F, 1.0F));
        if (ramp > 0.0F) {
            RandomSource sr = RandomSource.create(555L);
            for (int i = 0; i < 40; i++) {
                float x0;
                float y0;
                int edge = sr.nextInt(3);
                if (edge == 0) { x0 = sr.nextFloat() * w; y0 = 0.0F; }
                else if (edge == 1) { x0 = 0.0F; y0 = sr.nextFloat() * h * 0.8F; }
                else { x0 = w; y0 = sr.nextFloat() * h * 0.8F; }
                GuiArt.line(g, x0, y0, sx, sy, 1.5F, argb(alpha * 0.35F * ramp, 0x9AD8FF));
                float u2 = (gt * 0.025F + i * 0.137F) % 1.0F;
                GuiArt.glowCircle(g, Mth.lerp(u2, x0, sx), Mth.lerp(u2, y0, sy), 3.0F + 3.0F * u2, 0xD8F4FF, alpha * ramp);
            }
            g.fillGradient((int) (sx - 14), (int) (sy + r * 0.8F), (int) (sx + 14), (int) (h * 0.55F),
                    argb(alpha * 0.4F * ramp, 0x9ADAFF), 0x009ADAFF);
        }

        // a fading trail while it flies away
        if (u > 0.0F) {
            for (int k = 8; k >= 1; k--) {
                float uk = Math.max(0.0F, u - k * 0.05F);
                float ck = Mth.lerp(uk * uk, sy, h * 0.42F);
                GuiArt.fillCircle(g, sx, ck, r * (1.0F - 0.85F * uk * uk) * 0.9F, argb(alpha * 0.05F * (9 - k), 0x4FA0FF));
            }
        }
        drawBall(g, sx, cy, radius, alpha, t);

        // radial lines when it is thrown
        if (t >= 640.0F && t < 675.0F) {
            RandomSource lr = RandomSource.create(123L);
            for (int i = 0; i < 36; i++) {
                float ang = lr.nextFloat() * 6.2832F;
                float inner = radius * 1.1F + lr.nextFloat() * 40.0F;
                GuiArt.line(g, sx + Mth.cos(ang) * inner, cy + Mth.sin(ang) * inner,
                        sx + Mth.cos(ang) * (inner + 200.0F), cy + Mth.sin(ang) * (inner + 200.0F), 2.0F,
                        argb(alpha * (1.0F - (t - 640.0F) / 35.0F) * 0.7F, 0xFFFFFF));
            }
        }

        // Goku (your avatar), looking up at the sphere and then throwing it
        RandomSource shk = RandomSource.create((long) (t * 3.0F) + 17L);
        float amp = t < 640.0F ? 2.0F + 6.0F * Mth.clamp(gt / 110.0F, 0.0F, 1.0F) : 3.0F;
        float ox = (shk.nextFloat() - 0.5F) * amp;
        float oy = (shk.nextFloat() - 0.5F) * amp;
        float tilt = 0.0F;
        float pitch = -55.0F;
        if (t >= 600.0F && t < 640.0F) {
            tilt = -0.12F * ease((t - 600.0F) / 40.0F);
            pitch = -35.0F;
        } else if (t >= 640.0F) {
            float k = Mth.clamp((t - 640.0F) / 20.0F, 0.0F, 1.0F);
            tilt = 0.10F * (1.0F - k);
            pitch = Mth.lerp(Mth.clamp((t - 640.0F) / 15.0F, 0.0F, 1.0F), -35.0F, 5.0F);
        }
        Ssj4Cutscene.renderAvatar(g, player, w * 0.5F + ox, h * 0.97F + oy, h * 0.30F, tilt, 180.0F, pitch);
    }

    // ---------------------------------------------------------------- chapter cards and subtitles

    private static void drawChapter(GuiGraphics g, Font font, int w, float t, float alpha, float barH) {
        PoseStack pose = g.pose();
        for (int i = 0; i < CHAPTER_START.length; i++) {
            float start = CHAPTER_START[i];
            if (t < start || t > start + 70.0F) continue;
            float a = Math.min(Mth.clamp((t - start) / 10.0F, 0.0F, 1.0F), Mth.clamp((start + 70.0F - t) / 10.0F, 0.0F, 1.0F)) * alpha;
            float x = w * 0.05F;
            float y = barH + 12.0F;
            pose.pushPose();
            pose.translate(x, y, 0.0F);
            pose.pushPose();
            pose.scale(3.0F, 3.0F, 1.0F);
            g.drawString(font, CHAPTER_NUM[i], 0, 0, argb(a, GOLD), true);
            pose.popPose();
            g.drawString(font, CHAPTER_TITLE[i], 14 * CHAPTER_NUM[i].length() + 14, 4, argb(a, 0xFFFFFF), true);
            int lineLen = (int) (ease((t - start) / 20.0F) * w * 0.22F);
            g.fill(0, 30, lineLen, 32, argb(a, GOLD));
            pose.popPose();
        }
    }

    private static void drawSubtitles(GuiGraphics g, Font font, int w, int h, float t, float alpha, float barH) {
        PoseStack pose = g.pose();
        for (Cue c : CUES) {
            if (t < c.start || t >= c.end) continue;
            float a = Math.min(Mth.clamp((t - c.start) / 5.0F, 0.0F, 1.0F), Mth.clamp((c.end - t) / 6.0F, 0.0F, 1.0F)) * alpha;
            int typed = Math.min(c.text.length(), (int) ((t - c.start) * 1.6F) + 1);

            if (c.big) {
                Component big = Component.literal(c.text).withStyle(ChatFormatting.BOLD);
                float since = t - c.start;
                float pop = Mth.lerp(Mth.clamp(since / 5.0F, 0.0F, 1.0F), 2.0F, 1.0F);
                float sc = (w * 0.7F) / font.width(big) * pop;
                RandomSource sk = RandomSource.create((long) (t * 4.0F));
                float jx = (sk.nextFloat() - 0.5F) * 6.0F;
                float jy = (sk.nextFloat() - 0.5F) * 6.0F;
                pose.pushPose();
                pose.translate(w * 0.5F + jx, h * 0.5F + jy, 0.0F);
                pose.mulPose(Axis.ZP.rotationDegrees(-4.0F));
                pose.scale(sc, sc, 1.0F);
                int tx = -font.width(big) / 2;
                int ty = -font.lineHeight / 2;
                for (int ox = -2; ox <= 2; ox++) {
                    for (int oy = -2; oy <= 2; oy++) {
                        if (ox != 0 || oy != 0) g.drawString(font, big, tx + ox, ty + oy, argb(a, 0x0A2A8A), false);
                    }
                }
                g.drawString(font, big, tx, ty, argb(a, 0xFFFFFF), false);
                pose.popPose();
                continue;
            }

            float sc = 1.5F;
            int maxW = (int) (w * 0.74F / sc);
            List<net.minecraft.network.chat.FormattedText> lines = font.getSplitter().splitLines(c.text, maxW, Style.EMPTY);
            float lineH = font.lineHeight + 2;
            float blockH = lines.size() * lineH * sc;
            float yTop = h - barH + (barH - blockH) / 2.0F;

            // speaker tag above the bottom bar
            if (!c.speaker.isEmpty()) {
                pose.pushPose();
                pose.translate(w * 0.13F, h - barH - 16.0F, 0.0F);
                pose.scale(1.2F, 1.2F, 1.0F);
                g.drawString(font, Component.literal(c.speaker).withStyle(ChatFormatting.BOLD), 0, 0, argb(a, c.color), true);
                g.fill(0, 11, font.width(c.speaker) + 6, 12, argb(a, c.color));
                pose.popPose();
            }

            pose.pushPose();
            pose.translate(w * 0.5F, yTop, 0.0F);
            pose.scale(sc, sc, 1.0F);
            int remaining = typed;
            for (int i = 0; i < lines.size(); i++) {
                String full = lines.get(i).getString();
                int take = Math.min(full.length(), Math.max(0, remaining));
                remaining -= full.length();
                if (take <= 0) break;
                int fullW = font.width(full);
                g.drawString(font, full.substring(0, take), (int) (-fullW / 2.0F), (int) (i * lineH), argb(a, 0xFFFFFF), true);
            }
            pose.popPose();
        }
    }
}
