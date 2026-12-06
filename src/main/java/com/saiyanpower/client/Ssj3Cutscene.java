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
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import static com.saiyanpower.client.GuiArt.argb;
import static com.saiyanpower.client.GuiArt.ease;

/**
 * The Super Saiyan 3 cutscene (5 seconds), in the style of a "cut-in" panel:
 * a slanted red banner with white and black borders and burst lines slams in, your avatar breaks out of it,
 * a giant black ink word crashes behind you; at the flash the banner turns gold and your avatar's hair grows
 * down to the ground.
 */
public final class Ssj3Cutscene {
    private Ssj3Cutscene() {}

    public static void render(GuiGraphics g, int w, int h, float partial) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;
        Font font = mc.font;

        float total = ClientData.SSJ3_CUTSCENE_TICKS;
        float flashT = ClientData.SSJ3_FLASH_TICK;
        float t = (total - ClientData.cutsceneTicks) + partial;
        float alpha = Math.min(Mth.clamp(t / 4.0F, 0.0F, 1.0F), Mth.clamp((total - t) / 12.0F, 0.0F, 1.0F));
        if (alpha <= 0.02F) return;
        boolean after = t >= flashT;
        float since = t - flashT;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        PoseStack pose = g.pose();

        RandomSource shakeRnd = RandomSource.create((long) (t * 3.0F) + 7L);
        float shakeAmp = after ? Mth.lerp(Mth.clamp(since / 35.0F, 0.0F, 1.0F), 12.0F, 2.0F) : 3.0F + 9.0F * Mth.clamp(t / flashT, 0.0F, 1.0F);
        float sx = (shakeRnd.nextFloat() - 0.5F) * shakeAmp;
        float sy = (shakeRnd.nextFloat() - 0.5F) * shakeAmp;

        // ---- white page with faint grey speed lines
        g.fill(0, 0, w, h, argb(alpha, 0xF4F4F4));
        RandomSource gr = RandomSource.create(14L);
        for (int i = 0; i < 40; i++) {
            float y = gr.nextFloat() * h;
            float x = ((gr.nextFloat() * w * 2.0F) + t * (20.0F + gr.nextFloat() * 40.0F)) % (w * 1.5F) - w * 0.25F;
            g.fill((int) x, (int) y, (int) (x + 120 + gr.nextInt(200)), (int) y + 1 + gr.nextInt(2), argb(alpha * 0.25F, 0x808080));
        }

        // ---- the slanted banner
        float slide = (1.0F - ease(t / 8.0F)) * -w * 0.9F;
        int bannerRed = after ? 0xE8A500 : 0xC8141E;
        int burstA = after ? 0xB03000 : 0x6A0A10;
        int burstB = after ? 0xFFE060 : 0xE8303A;
        int bw = (int) (w * 0.58F);
        int bh = (int) (h * 1.7F);
        pose.pushPose();
        pose.translate(w * 0.5F + slide + sx * 0.6F, h * 0.5F + sy * 0.6F, 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(-12.0F));
        // borders: white band, black line, white line
        g.fill(-bw / 2 - 30, -bh / 2, -bw / 2 - 16, bh / 2, argb(alpha, 0xFFFFFF));
        g.fill(-bw / 2 - 16, -bh / 2, -bw / 2 - 10, bh / 2, argb(alpha, 0x000000));
        g.fill(-bw / 2 - 10, -bh / 2, -bw / 2, bh / 2, argb(alpha, 0xFFFFFF));
        g.fill(bw / 2, -bh / 2, bw / 2 + 10, bh / 2, argb(alpha, 0xFFFFFF));
        g.fill(bw / 2 + 10, -bh / 2, bw / 2 + 16, bh / 2, argb(alpha, 0x000000));
        g.fill(bw / 2 + 16, -bh / 2, bw / 2 + 30, bh / 2, argb(alpha, 0xFFFFFF));
        g.fill(-bw / 2, -bh / 2, bw / 2, bh / 2, argb(alpha, bannerRed));
        // burst lines coming from the top right of the banner
        pose.pushPose();
        pose.translate(bw * 0.15F, -h * 0.2F, 0.0F);
        RandomSource br = RandomSource.create(99L);
        for (int i = 0; i < 70; i++) {
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(i * 5.14F + br.nextFloat() * 3.0F));
            float inner = bw * 0.08F + br.nextFloat() * bw * 0.18F;
            int th = 1 + br.nextInt(after ? 7 : 5);
            g.fill((int) inner, -th / 2, (int) (inner + bw * 0.55F), th / 2 + 1, argb(alpha * 0.9F, br.nextBoolean() ? burstA : burstB));
            pose.popPose();
        }
        pose.popPose();
        pose.popPose();

        // ---- the giant ink word behind the avatar
        pose.pushPose();
        float slam = after ? Mth.lerp(Mth.clamp(since / 6.0F, 0.0F, 1.0F), 2.2F, 1.0F) : Mth.lerp(ease(t / 10.0F), 2.0F, 1.0F);
        Component word = Component.literal(after ? "SSJ 3" : "!!!").withStyle(ChatFormatting.BOLD);
        float sc = (w * (after ? 0.62F : 0.42F)) / font.width(word) * slam;
        pose.translate(w * 0.66F + sx, h * 0.18F + sy, 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(-10.0F));
        pose.scale(sc, sc, 1.0F);
        g.drawString(font, word, -font.width(word) / 2, -font.lineHeight / 2, argb(alpha, 0x050505), false);
        pose.popPose();
        RandomSource ink = RandomSource.create(5L);
        for (int i = 0; i < 36; i++) { // ink splatters around the word
            float ix = w * 0.66F + (float) ink.nextGaussian() * w * 0.12F;
            float iy = h * 0.18F + (float) ink.nextGaussian() * h * 0.10F;
            int sz = 2 + ink.nextInt(9);
            g.fill((int) ix, (int) iy, (int) ix + sz, (int) iy + sz, argb(alpha * 0.9F, 0x050505));
        }

        // ---- your avatar breaks out of the banner (turned a little to show the hair)
        float pop = ease(t / 8.0F);
        float scale = h * (0.40F + 0.06F * pop) * (after ? 1.0F + 0.10F * Mth.clamp(1.0F - since / 10.0F, 0.0F, 1.0F) : 1.0F);
        float feetY = h * 0.40F + 1.62F * scale + sy;
        Ssj4Cutscene.renderAvatar(g, player, w * 0.46F + sx, feetY, scale, -0.12F, after ? 150.0F : 165.0F, 0.0F);

        // ---- effects above the avatar
        pose.pushPose();
        pose.translate(0.0F, 0.0F, 450.0F);
        if (after) {
            RandomSource em = RandomSource.create(61L);
            for (int i = 0; i < 40; i++) { // golden sparks rising
                float x = em.nextFloat() * w;
                float speed = 3.0F + em.nextFloat() * 6.0F;
                float y = h - ((em.nextFloat() * h + since * speed * 2.0F) % h);
                int sz = 2 + em.nextInt(4);
                g.fill((int) x, (int) y, (int) x + sz, (int) y + sz, argb(alpha * 0.9F, em.nextBoolean() ? 0xFFE060 : 0xFFFFFF));
            }
            if (since > 8.0F) {
                pose.pushPose();
                pose.translate(w * 0.5F, h * 0.9F, 0.0F);
                pose.scale(3.0F, 3.0F, 1.0F);
                g.drawCenteredString(font, "SUPER SAIYAN 3", 0, -4, argb(alpha, 0xFFD21A));
                pose.popPose();
            }
        }
        float flash = Mth.clamp(1.0F - Math.abs(t - flashT) / 5.0F, 0.0F, 1.0F);
        if (flash > 0.0F) g.fill(0, 0, w, h, argb(flash, 0xFFFFFF));
        pose.popPose();

        RenderSystem.disableBlend();
    }
}
