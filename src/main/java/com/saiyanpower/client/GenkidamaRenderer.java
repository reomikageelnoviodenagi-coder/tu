package com.saiyanpower.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.saiyanpower.entity.GenkidamaEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Draws the Genkidama: a huge pulsing sphere with a white-hot core and orbiting energy motes. Blue, or red in SSJ4. */
public class GenkidamaRenderer extends EntityRenderer<GenkidamaEntity> {
    public GenkidamaRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(GenkidamaEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(GenkidamaEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public void render(GenkidamaEntity entity, float yaw, float pt, PoseStack pose, MultiBufferSource buffers, int light) {
        EnergyPalette pal = entity.isRed() ? EnergyPalette.RED : EnergyPalette.BLUE;
        float age = entity.tickCount + pt;
        float grow = Mth.clamp(age / 10.0F, 0.0F, 1.0F);
        float fade = Mth.clamp((GenkidamaEntity.MAX_AGE - age) / 10.0F, 0.0F, 1.0F);
        float pulse = 1.0F + 0.06F * Mth.sin(age * 0.8F);
        float radius = 2.6F * grow * pulse;
        if (radius < 0.05F) return;

        pose.pushPose();
        pose.translate(0.0, 0.5, 0.0);
        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());

        EnergyRender.glowSphere(pose, vc, pal, radius, fade, 10, 16);
        EnergyRender.sphere(pose, vc, radius * 1.8F, pal.halo[0], pal.halo[1], pal.halo[2], 0.07F * fade, 8, 12);

        // spinning energy rings
        for (int k = 0; k < 2; k++) {
            pose.pushPose();
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(age * (k == 0 ? 3.0F : -4.0F)));
            pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(k == 0 ? 70.0F : 20.0F));
            EnergyRender.ring(pose, vc, radius * 1.55F, radius * 1.68F, pal.mid[0], pal.mid[1], pal.mid[2], 0.55F * fade, 48);
            pose.popPose();
        }

        // orbiting energy motes
        for (int i = 0; i < 8; i++) {
            float ang = age * 0.15F + i * ((float) Math.PI * 2.0F / 8.0F);
            float ox = Mth.cos(ang) * radius * 1.35F;
            float oz = Mth.sin(ang) * radius * 1.35F;
            float oy = Mth.sin(age * 0.1F + i) * radius * 0.5F;
            pose.pushPose();
            pose.translate(ox, oy, oz);
            EnergyRender.glowSphere(pose, vc, pal, 0.2F * grow, fade, 5, 8);
            pose.popPose();
        }
        pose.popPose();
    }
}
