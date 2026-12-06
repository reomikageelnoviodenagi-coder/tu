package com.saiyanpower.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.saiyanpower.entity.PunchBarrageEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** The Punches Barrage: dozens of golden fists with speed streaks flicker in front of you, with flashes where they land. */
public class PunchBarrageRenderer extends EntityRenderer<PunchBarrageEntity> {
    public PunchBarrageRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(PunchBarrageEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(PunchBarrageEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public void render(PunchBarrageEntity entity, float yaw, float pt, PoseStack pose, MultiBufferSource buffers, int light) {
        Entity owner = entity.level().getEntity(entity.getOwnerEntityId());
        if (owner == null) return;

        float age = entity.tickCount + pt;
        float fade = Mth.clamp((PunchBarrageEntity.DURATION - age) / 6.0F, 0.0F, 1.0F);
        Vec3 eye = owner.getEyePosition(pt);
        double ex = Mth.lerp((double) pt, entity.xo, entity.getX());
        double ey = Mth.lerp((double) pt, entity.yo, entity.getY());
        double ez = Mth.lerp((double) pt, entity.zo, entity.getZ());

        pose.pushPose();
        pose.translate(eye.x - ex, eye.y - ey, eye.z - ez);
        pose.mulPose(Axis.YP.rotationDegrees(-owner.getViewYRot(pt)));
        pose.mulPose(Axis.XP.rotationDegrees(owner.getViewXRot(pt)));
        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());

        java.util.Random rnd = new java.util.Random((long) (age * 2.0F) * 7919L);
        EnergyPalette gold = EnergyPalette.GOLD;

        for (int i = 0; i < 9; i++) { // the fists, each with a streak behind it
            float x = (rnd.nextFloat() - 0.5F) * 1.8F;
            float y = (rnd.nextFloat() - 0.5F) * 1.4F - 0.2F;
            float z = 1.0F + rnd.nextFloat() * 2.4F;
            pose.pushPose();
            pose.translate(x, y, z);
            EnergyRender.glowSphere(pose, vc, gold, 0.22F, fade, 5, 8);
            pose.translate(0.0F, 0.0F, -0.5F);
            pose.scale(0.6F, 0.6F, 2.6F);
            EnergyRender.sphere(pose, vc, 0.25F, gold.outer[0], gold.outer[1], gold.outer[2], 0.3F * fade, 5, 8);
            pose.popPose();
        }
        for (int i = 0; i < 3; i++) { // impact flashes
            pose.pushPose();
            pose.translate((rnd.nextFloat() - 0.5F) * 1.2F, (rnd.nextFloat() - 0.5F) * 1.0F, 2.4F + rnd.nextFloat());
            EnergyRender.sphere(pose, vc, 0.25F + 0.2F * rnd.nextFloat(), 1.0F, 1.0F, 0.9F, 0.55F * fade, 6, 8);
            pose.popPose();
        }
        for (int i = 0; i < 6; i++) { // speed streaks
            pose.pushPose();
            pose.translate((rnd.nextFloat() - 0.5F) * 2.0F, (rnd.nextFloat() - 0.5F) * 1.6F, 0.5F);
            EnergyRender.beam(pose, vc, 3.5F, 0.02F, 1.0F, 0.95F, 0.6F, 0.6F * fade, age);
            pose.popPose();
        }
        pose.popPose();
    }
}
