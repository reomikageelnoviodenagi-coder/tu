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
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * The Super Saiyan 4 cutscene (6.5 seconds), in the style of a manga "counter" scene:
 *  1. white page with black speed lines, a giant ink "AHHHHHH" behind your avatar, who shakes and powers up;
 *     red eyes flare with light streaks;
 *  2. WHITE FLASH, and your avatar is now the red-furred Super Saiyan 4;
 *  3. red rays, a giant "SSJ 4!" slams in behind you, the screen shakes.
 */
public final class Ssj4Cutscene {
    private Ssj4Cutscene() {}

    private static int argb(float a, int rgb) {
        return (Mth.clamp((int) (a * 255.0F), 0, 255) << 24) | (rgb & 0xFFFFFF);
    }

    public static void render(GuiGraphics g, int w, int h, float partial) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;
        Font font = mc.font;

        float total = ClientData.SSJ4_CUTSCENE_TICKS;
        float flashT = ClientData.SSJ4_FLASH_TICK;
        float t = (total - ClientData.cutsceneTicks) + partial;
        float alpha = Math.min(Mth.clamp(t / 4.0F, 0.0F, 1.0F), Mth.clamp((total - t) / 12.0F, 0.0F, 1.0F));
        if (alpha <= 0.02F) return;
        boolean after = t >= flashT;
        float since = t - flashT;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        PoseStack pose = g.pose();

        RandomSource shakeRnd = RandomSource.create((long) (t * 3.0F) + 11L);
        float shakeAmp = after ? Mth.lerp(Mth.clamp(since / 40.0F, 0.0F, 1.0F), 14.0F, 3.0F)
                : 4.0F + 10.0F * Mth.clamp(t / flashT, 0.0F, 1.0F);
        float sx = (shakeRnd.nextFloat() - 0.5F) * shakeAmp;
        float sy = (shakeRnd.nextFloat() - 0.5F) * shakeAmp;

        // ---------------- 1. page background
        g.fill(0, 0, w, h, argb(alpha, after ? 0xFFE3E3 : 0xFFFFFF));
        if (after) {
            float k = Mth.clamp(since / 12.0F, 0.0F, 1.0F);
            g.fillGradient(0, 0, w, h / 2, argb(alpha * 0.55F * k, 0xFF0000), 0x00FF0000);
            g.fillGradient(0, h / 2, w, h, 0x00FF0000, argb(alpha * 0.55F * k, 0xFF0000));
        }

        // ---------------- 2. radial speed lines
        int diag = (int) Math.sqrt((double) w * w + (double) h * h);
        pose.pushPose();
        pose.translate(w / 2.0F + sx * 0.5F, h * 0.42F + sy * 0.5F, 0.0F);
        RandomSource rnd = RandomSource.create(321L);
        for (int i = 0; i < 72; i++) {
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(i * 5.0F + rnd.nextFloat() * 4.0F));
            float inner = (w * 0.16F + rnd.nextFloat() * w * 0.22F) * (1.0F + 0.15F * Mth.sin(t * 0.7F + i));
            int th = 1 + rnd.nextInt(after ? 7 : 5);
            int color = 0x000000;
            if (after && i % 3 != 0) color = (i % 2 == 0) ? 0xE01010 : 0x7A0000;
            g.fill((int) inner, -th / 2, (int) inner + diag, th / 2 + 1, argb(alpha * 0.9F, color));
            pose.popPose();
        }
        if (after) { // big translucent red wedges spinning slowly
            for (int i = 0; i < 12; i++) {
                pose.pushPose();
                pose.mulPose(Axis.ZP.rotationDegrees(i * 30.0F + t * 1.5F));
                g.fill((int) (w * 0.12F), -22, diag, 22, argb(alpha * 0.2F, 0xFF0000));
                pose.popPose();
            }
        }
        pose.popPose();

        // ---------------- 3. giant ink text behind the avatar
        Component fullA = Component.literal("AHHHHHHHH!!").withStyle(ChatFormatting.BOLD);
        Component fullB = Component.literal("SSJ 4!").withStyle(ChatFormatting.BOLD);
        pose.pushPose();
        if (!after) {
            int n = 3 + (int) Mth.clamp(t / flashT * 7.0F, 0.0F, 7.0F);
            Component text = Component.literal("A" + "H".repeat(n)).withStyle(ChatFormatting.BOLD);
            float sc = (w * 1.15F) / font.width(fullA);
            pose.translate(w * 0.5F + sx, h * 0.40F + sy, 0.0F);
            pose.mulPose(Axis.ZP.rotationDegrees(-8.0F));
            pose.scale(sc, sc, 1.0F);
            g.drawString(font, text, -font.width(fullA) / 2, -font.lineHeight / 2, argb(alpha, 0x000000), false);
        } else {
            float slam = Mth.lerp(Mth.clamp(since / 6.0F, 0.0F, 1.0F), 2.2F, 1.0F);
            float sc = (w * 0.95F) / font.width(fullB) * slam;
            pose.translate(w * 0.5F + sx, h * 0.40F + sy, 0.0F);
            pose.mulPose(Axis.ZP.rotationDegrees(-6.0F));
            pose.scale(sc, sc, 1.0F);
            int tx = -font.width(fullB) / 2;
            for (int ox = -2; ox <= 2; ox++) {
                for (int oy = -2; oy <= 2; oy++) {
                    if (ox != 0 || oy != 0) g.drawString(font, fullB, tx + ox, oy - font.lineHeight / 2, argb(alpha, 0x000000), false);
                }
            }
            g.drawString(font, fullB, tx, -font.lineHeight / 2, argb(alpha, 0xE01010), false);
        }
        pose.popPose();

        // ink splatters near the top-left before the flash
        if (!after) {
            RandomSource ink = RandomSource.create(9L);
            for (int i = 0; i < 40; i++) {
                float ix = w * 0.1F + (float) ink.nextGaussian() * w * 0.07F;
                float iy = h * 0.1F + (float) ink.nextGaussian() * h * 0.07F;
                int sz = 2 + ink.nextInt(12);
                g.fill((int) ix, (int) iy, (int) ix + sz, (int) iy + sz, argb(alpha * 0.9F, 0x000000));
            }
        }

        // ---------------- 4. your avatar, in 3D
        float eyeY = h * 0.43F;
        float scale = h * (0.42F + 0.10F * Mth.clamp(t / flashT, 0.0F, 1.0F));
        if (after) scale *= 1.0F + 0.12F * Mth.clamp(1.0F - since / 10.0F, 0.0F, 1.0F);
        float feetY = eyeY + 1.62F * scale + sy;
        renderAvatar(g, player, w * 0.5F + sx, feetY, scale, 0.0F);

        // ---------------- 5. overlays, drawn above the avatar
        pose.pushPose();
        pose.translate(0.0F, 0.0F, 450.0F);

        float ey = feetY - 1.58F * scale;
        float eyeDx = 0.125F * scale;
        float cx = w * 0.5F + sx;

        if (!after && t > 26.0F) { // red eyes with horizontal and vertical light streaks, like the manga panel
            float k = Mth.clamp((t - 26.0F) / 20.0F, 0.0F, 1.0F);
            for (int side = -1; side <= 1; side += 2) {
                float ex = cx + side * eyeDx;
                for (int r = 26; r >= 4; r -= 3) {
                    g.fill((int) (ex - r), (int) (ey - r / 2), (int) (ex + r), (int) (ey + r / 2), argb(alpha * k * 0.07F, 0xFF0000));
                }
                int e = (int) (scale * 0.05F) + 1;
                g.fill((int) ex - e, (int) ey - e / 2 - 1, (int) ex + e, (int) ey + e / 2 + 2, argb(alpha * k, 0xFF1010));
                g.fill((int) ex - e / 2, (int) ey - 1, (int) ex + e / 2, (int) ey + 1, argb(alpha * k, 0xFFFFFF));
                g.fill((int) ex - 1, 0, (int) ex + 2, h, argb(alpha * k * 0.55F, 0xFFFFFF));
            }
            g.fill(0, (int) ey - 1, w, (int) ey + 2, argb(alpha * k, 0xFFFFFF));
            g.fillGradient(0, (int) ey - 9, w, (int) ey, 0x00FFAAAA, argb(alpha * k * 0.35F, 0xFFAAAA));
            g.fillGradient(0, (int) ey + 2, w, (int) ey + 11, argb(alpha * k * 0.35F, 0xFFAAAA), 0x00FFAAAA);
        }

        if (after) { // embers rising
            RandomSource em = RandomSource.create(77L);
            for (int i = 0; i < 46; i++) {
                float x = em.nextFloat() * w;
                float speed = 3.0F + em.nextFloat() * 6.0F;
                float y = h - ((em.nextFloat() * h + since * speed * 2.0F) % h);
                int sz = 2 + em.nextInt(4);
                g.fill((int) x, (int) y, (int) x + sz, (int) y + sz, argb(alpha * 0.9F, em.nextBoolean() ? 0xFF4020 : 0xFFD060));
            }
            if (since > 8.0F) { // subtitle
                pose.pushPose();
                pose.translate(w / 2.0F, h * 0.91F, 0.0F);
                pose.scale(3.0F, 3.0F, 1.0F);
                g.drawCenteredString(font, "SUPER SAIYAN 4", 0, -4, argb(alpha, 0xFFD21A));
                pose.popPose();
            }
        }

        // the white flash when the transformation happens
        float flash = Mth.clamp(1.0F - Math.abs(t - flashT) / 5.0F, 0.0F, 1.0F);
        if (flash > 0.0F) g.fill(0, 0, w, h, argb(flash, 0xFFFFFF));
        pose.popPose();

        RenderSystem.disableBlend();
    }

    /** Draws the real player model (with all layers) into the screen, facing you. (x, y) is the feet position. */
    static void renderAvatar(GuiGraphics g, LocalPlayer p, float x, float y, float scale, float tiltRad) {
        renderAvatar(g, p, x, y, scale, tiltRad, 180.0F, 0.0F);
    }

    /** yawDeg 180 = facing the screen, smaller numbers turn the avatar to show its side; pitchDeg negative = looking up. */
    static void renderAvatar(GuiGraphics g, LocalPlayer p, float x, float y, float scale, float tiltRad, float yawDeg, float pitchDeg) {
        float oldBody = p.yBodyRot;
        float oldBodyO = p.yBodyRotO;
        float oldYaw = p.getYRot();
        float oldYawO = p.yRotO;
        float oldPitch = p.getXRot();
        float oldPitchO = p.xRotO;
        float oldHead = p.yHeadRot;
        float oldHeadO = p.yHeadRotO;

        p.yBodyRot = yawDeg;
        p.yBodyRotO = yawDeg;
        p.setYRot(yawDeg);
        p.yRotO = yawDeg;
        p.setXRot(pitchDeg);
        p.xRotO = pitchDeg;
        p.yHeadRot = yawDeg;
        p.yHeadRotO = yawDeg;

        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 300.0F);
        pose.mulPoseMatrix(new Matrix4f().scaling(scale, scale, -scale));
        pose.mulPose(new Quaternionf().rotateZ((float) Math.PI + tiltRad));
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.setRenderShadow(false);
        dispatcher.render(p, 0.0, 0.0, 0.0, 0.0F, 1.0F, pose, g.bufferSource(), 15728880);
        g.flush();
        dispatcher.setRenderShadow(true);
        pose.popPose();
        Lighting.setupFor3DItems();

        p.yBodyRot = oldBody;
        p.yBodyRotO = oldBodyO;
        p.setYRot(oldYaw);
        p.yRotO = oldYawO;
        p.setXRot(oldPitch);
        p.xRotO = oldPitchO;
        p.yHeadRot = oldHead;
        p.yHeadRotO = oldHeadO;
    }
}
