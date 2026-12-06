package com.saiyanpower.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.saiyanpower.entity.KiBlastEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Draws a ki ball: white-hot core, colored glow, stretched along its flight path. Yellow, or red in SSJ4. */
public class KiBlastRenderer extends EntityRenderer<KiBlastEntity> {
    public KiBlastRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(KiBlastEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public void render(KiBlastEntity entity, float yaw, float pt, PoseStack pose, MultiBufferSource buffers, int light) {
        EnergyPalette pal = entity.isRed() ? EnergyPalette.RED : EnergyPalette.YELLOW;
        float age = entity.tickCount + pt;
        float pulse = 1.0F + 0.12F * Mth.sin(age * 1.7F);

        pose.pushPose();
        pose.translate(0.0, 0.2, 0.0);
        pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(pt, entity.yRotO, entity.getYRot())));
        pose.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, entity.xRotO, entity.getXRot())));
        pose.scale(1.0F, 1.0F, 1.7F);

        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());
        EnergyRender.glowSphere(pose, vc, pal, 0.34F * pulse, 1.0F, 6, 10);
        pose.pushPose(); // comet tail
        pose.translate(0.0F, 0.0F, -0.5F);
        pose.scale(0.6F, 0.6F, 2.4F);
        EnergyRender.sphere(pose, vc, 0.3F, pal.outer[0], pal.outer[1], pal.outer[2], 0.28F, 5, 8);
        EnergyRender.sphere(pose, vc, 0.45F, pal.halo[0], pal.halo[1], pal.halo[2], 0.12F, 5, 8);
        pose.popPose();
        pose.popPose();
    }
}
