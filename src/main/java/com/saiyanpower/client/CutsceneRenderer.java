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

/** The Super Saiyan transformation cutscene: orange speed lines, your face, "AHHHHHH". */
public final class CutsceneRenderer {
    private CutsceneRenderer() {}

    private static int argb(float a, int rgb) {
        return (Mth.clamp((int) (a * 255.0F), 0, 255) << 24) | (rgb & 0xFFFFFF);
    }

    public static void render(GuiGraphics g, int w, int h, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        Font font = mc.font;

        float total = ClientData.CUTSCENE_TICKS;
        float t = (total - ClientData.cutsceneTicks) + partial;
        float alpha = Math.min(Mth.clamp(t / 5.0F, 0.0F, 1.0F), Mth.clamp((total - t) / 10.0F, 0.0F, 1.0F));
        if (alpha <= 0.02F) return;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        PoseStack pose = g.pose();

        // --- background
        g.fill(0, 0, w, h, argb(alpha, 0xD94F00));

        // --- speed lines
        pose.pushPose();
        pose.translate(w / 2.0F, h / 2.0F, 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(-16.0F));
        int diag = (int) Math.sqrt((double) w * w + (double) h * h);
        RandomSource rnd = RandomSource.create(77L);
        int[] colors = {0xFF8A00, 0xFFC400, 0xA81800, 0xFF5A00, 0xFFE060};
        for (int i = 0; i < 90; i++) {
            int y = rnd.nextInt(diag) - diag / 2;
            int th = 1 + rnd.nextInt(12);
            int len = 150 + rnd.nextInt(diag);
            float speed = 30.0F + rnd.nextFloat() * 90.0F;
            int c = colors[rnd.nextInt(colors.length)];
            float x = ((rnd.nextInt(diag * 2) + t * speed) % (diag * 2.0F)) - diag;
            g.fill((int) x, y, (int) (x + len), y + th, argb(alpha * 0.9F, c));
        }
        pose.popPose();

        // --- shake
        RandomSource shakeRnd = RandomSource.create((long) (t * 3.0F));
        float shake = (t < 34.0F ? 1.0F : 0.25F) * 8.0F;
        float sx = (shakeRnd.nextFloat() - 0.5F) * shake;
        float sy = (shakeRnd.nextFloat() - 0.5F) * shake;

        // --- your avatar in 3D (the golden hair and aura appear at the flash)
        float avScale = h * (0.46F + 0.06F * Mth.clamp(t / 30.0F, 0.0F, 1.0F));
        float feetY = h * 0.40F + 1.62F * avScale + sy;
        Ssj4Cutscene.renderAvatar(g, mc.player, w * 0.70F + sx, feetY, avScale, -0.2F);

        // --- "AHHHHHH"
        int n = 2 + (int) Mth.clamp(t / total * 12.0F, 0.0F, 9.0F);
        String shown = "A" + "H".repeat(n) + (t > 30.0F ? "!!" : "");
        Component comp = Component.literal(shown).withStyle(ChatFormatting.BOLD);
        Component fullComp = Component.literal("A" + "H".repeat(11) + "!!").withStyle(ChatFormatting.BOLD);
        float sc = (w * 0.55F) / font.width(fullComp);

        pose.pushPose();
        pose.translate(w * 0.03F + sx, h * 0.50F + sy, 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(-8.0F));
        pose.scale(sc, sc, 1.0F);
        for (int ox = -1; ox <= 1; ox++) {
            for (int oy = -1; oy <= 1; oy++) {
                if (ox != 0 || oy != 0) g.drawString(font, comp, ox, oy - font.lineHeight / 2, argb(alpha, 0x000000), false);
            }
        }
        g.drawString(font, comp, 0, -font.lineHeight / 2, argb(alpha, 0xFFFFFF), false);
        pose.popPose();

        pose.pushPose();
        pose.translate(0.0F, 0.0F, 450.0F);

        // --- title
        if (t > 34.0F) {
            pose.pushPose();
            pose.translate(w / 2.0F, h * 0.88F, 0.0F);
            pose.scale(3.0F, 3.0F, 1.0F);
            g.drawCenteredString(font, "SUPER SAIYAN", 0, -4, argb(alpha, 0xFFD21A));
            pose.popPose();
        }

        // --- white flash at the moment of transformation
        float flash = Mth.clamp(1.0F - Math.abs(t - 30.0F) / 4.0F, 0.0F, 1.0F);
        if (flash > 0.0F) g.fill(0, 0, w, h, argb(flash, 0xFFFFFF));

        pose.popPose();

        RenderSystem.disableBlend();
    }
}
