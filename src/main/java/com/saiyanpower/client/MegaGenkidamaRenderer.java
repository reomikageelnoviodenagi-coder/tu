package com.saiyanpower.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.saiyanpower.entity.MegaGenkidamaEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The giant Super Saiyan 3 Genkidama: a huge glowing sphere with spinning rings and a swarm of orbiting energy motes. */
public class MegaGenkidamaRenderer extends EntityRenderer<MegaGenkidamaEntity> {
    public MegaGenkidamaRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(MegaGenkidamaEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(MegaGenkidamaEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public void render(MegaGenkidamaEntity entity, float yaw, float pt, PoseStack pose, MultiBufferSource buffers, int light) {
        EnergyPalette pal = EnergyPalette.BLUE;
        float age = entity.tickCount + pt;
        float radius = entity.getSize() * (1.0F + 0.05F * Mth.sin(age * 0.6F));
        if (radius < 0.1F) return;

        pose.pushPose();
        pose.translate(0.0, 1.0, 0.0);
        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());

        EnergyRender.glowSphere(pose, vc, pal, radius, 1.0F, 12, 18);
        EnergyRender.sphere(pose, vc, radius * 1.9F, pal.halo[0], pal.halo[1], pal.halo[2], 0.07F, 8, 12);
        EnergyRender.sphere(pose, vc, radius * 2.6F, pal.halo[0], pal.halo[1], pal.halo[2], 0.03F, 8, 12);

        for (int k = 0; k < 3; k++) { // spinning rings
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(age * (k % 2 == 0 ? 3.0F : -4.0F) + k * 50.0F));
            pose.mulPose(Axis.XP.rotationDegrees(25.0F + k * 35.0F));
            EnergyRender.ring(pose, vc, radius * 1.5F, radius * 1.62F, pal.mid[0], pal.mid[1], pal.mid[2], 0.55F, 56);
            pose.popPose();
        }
        for (int i = 0; i < 14; i++) { // orbiting motes
            float ang = age * 0.12F + i * ((float) Math.PI * 2.0F / 14.0F);
            float ox = Mth.cos(ang) * radius * 1.35F;
            float oz = Mth.sin(ang) * radius * 1.35F;
            float oy = Mth.sin(age * 0.08F + i) * radius * 0.5F;
            pose.pushPose();
            pose.translate(ox, oy, oz);
            EnergyRender.glowSphere(pose, vc, pal, 0.35F, 1.0F, 5, 8);
            pose.popPose();
        }
        pose.popPose();
    }
}
