package com.saiyanpower.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.saiyanpower.data.ClientData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * The Kaioken cutscene (2 seconds): the screen floods red, red rays spin in toward your face,
 * the heartbeat pulses, then "KAIOKEN!!" slams onto the screen followed by "TIMES TWO!".
 */
public final class KaiokenCutscene {
    private KaiokenCutscene() {}

    private static int argb(float a, int rgb) {
        return (Mth.clamp((int) (a * 255.0F), 0, 255) << 24) | (rgb & 0xFFFFFF);
    }

    public static void render(GuiGraphics g, int w, int h, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        Font font = mc.font;

        float total = ClientData.KAIOKEN_CUTSCENE_TICKS;
        float t = (total - ClientData.cutsceneTicks) + partial;
        float alpha = Math.min(Mth.clamp(t / 3.0F, 0.0F, 1.0F), Mth.clamp((total - t) / 8.0F, 0.0F, 1.0F));
        if (alpha <= 0.02F) return;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        PoseStack pose = g.pose();

        // red flood + heartbeat pulses on the edges
        g.fill(0, 0, w, h, argb(alpha * 0.5F, 0x7A0000));
        float beat = 0.5F + 0.5F * Mth.sin(t * 0.9F);
        int edge = argb(alpha * (0.35F + 0.45F * beat), 0xFF0000);
        g.fillGradient(0, 0, w, h / 3, edge, 0x00FF0000);
        g.fillGradient(0, h * 2 / 3, w, h, 0x00FF0000, edge);

        // spinning red rays that tighten around the middle
        pose.pushPose();
        pose.translate(w / 2.0F, h / 2.0F, 0.0F);
        RandomSource rnd = RandomSource.create(5L);
        int len = (int) Math.sqrt((double) w * w + (double) h * h);
        float tighten = Mth.clamp(t / 10.0F, 0.0F, 1.0F);
        for (int i = 0; i < 36; i++) {
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(i * 10.0F + t * 2.0F));
            int th = 1 + rnd.nextInt(5);
            float inner = Mth.lerp(tighten, len * 0.6F, 60.0F + rnd.nextInt(80));
            int length = 80 + rnd.nextInt(len / 2);
            int color = rnd.nextBoolean() ? 0xFF1A1A : 0xFF7A00;
            g.fill((int) inner, -th / 2, (int) inner + length, th / 2 + 1, argb(alpha * 0.9F, color));
            pose.popPose();
        }
        pose.popPose();

        // your avatar in 3D, slammed in and shaking (the red Kaioken aura appears right after the flash)
        RandomSource shakeRnd = RandomSource.create((long) (t * 3.0F));
        float shake = 7.0F * (1.0F - Mth.clamp(t / total, 0.0F, 1.0F) * 0.5F);
        float sx = (shakeRnd.nextFloat() - 0.5F) * shake;
        float sy = (shakeRnd.nextFloat() - 0.5F) * shake;
        float avScale = h * 0.5F * Mth.lerp(Mth.clamp(t / 5.0F, 0.0F, 1.0F), 1.3F, 1.0F);
        float feetY = h * 0.42F + 1.62F * avScale + sy;
        Ssj4Cutscene.renderAvatar(g, mc.player, w * 0.5F + sx, feetY, avScale, 0.1F);

        pose.pushPose();
        pose.translate(0.0F, 0.0F, 450.0F);

        // "KAIOKEN!!" slams in
        Component title = Component.literal("KAIOKEN!!").withStyle(ChatFormatting.BOLD);
        float base = (w * 0.55F) / font.width(title);
        float s = base * Mth.lerp(Mth.clamp(t / 5.0F, 0.0F, 1.0F), 1.8F, 1.0F);
        pose.pushPose();
        pose.translate(w * 0.5F + sx, h * 0.78F + sy, 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(-4.0F));
        pose.scale(s, s, 1.0F);
        int tx = -font.width(title) / 2;
        for (int ox = -1; ox <= 1; ox++) {
            for (int oy = -1; oy <= 1; oy++) {
                if (ox != 0 || oy != 0) g.drawString(font, title, tx + ox, oy - font.lineHeight / 2, argb(alpha, 0x000000), false);
            }
        }
        g.drawString(font, title, tx, -font.lineHeight / 2, argb(alpha, 0xFF2020), false);
        pose.popPose();

        if (t > 12.0F) {
            pose.pushPose();
            pose.translate(w * 0.5F, h * 0.92F, 0.0F);
            pose.scale(2.2F, 2.2F, 1.0F);
            g.drawCenteredString(font, "TIMES TWO!", 0, -4, argb(alpha, 0xFFD21A));
            pose.popPose();
        }

        // red-white flash on impact
        float flash = Mth.clamp(1.0F - Math.abs(t - 4.0F) / 3.0F, 0.0F, 1.0F);
        if (flash > 0.0F) g.fill(0, 0, w, h, argb(flash * 0.8F, 0xFFC0C0));

        pose.popPose();

        RenderSystem.disableBlend();
    }
}
