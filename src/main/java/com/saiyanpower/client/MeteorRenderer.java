package com.saiyanpower.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.saiyanpower.entity.MeteorEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Draws the METEOR SMASH: a giant fireball with a long burning tail, and a pulsing red warning ring where it lands. */
public class MeteorRenderer extends EntityRenderer<MeteorEntity> {
    private static final float RAD_TO_DEG = 57.29578F;

    public MeteorRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(MeteorEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(MeteorEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public void render(MeteorEntity entity, float yaw, float pt, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = entity.tickCount + pt;
        double px = Mth.lerp((double) pt, entity.xo, entity.getX());
        double py = Mth.lerp((double) pt, entity.yo, entity.getY());
        double pz = Mth.lerp((double) pt, entity.zo, entity.getZ());
        Vec3 target = Vec3.atBottomCenterOf(entity.getTarget());

        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());

        // ---- warning ring on the ground
        float ringPulse = 0.6F + 0.4F * Mth.sin(age * 0.6F);
        float radius = (float) MeteorEntity.RADIUS;
        pose.pushPose();
        pose.translate(target.x - px, target.y + 0.08 - py, target.z - pz);
        EnergyRender.ring(pose, vc, radius - 0.5F, radius, 1.0F, 0.15F, 0.05F, 0.55F * ringPulse, 40);
        EnergyRender.ring(pose, vc, radius * 0.5F - 0.3F, radius * 0.5F, 1.0F, 0.3F, 0.05F, 0.4F * ringPulse, 32);
        EnergyRender.ring(pose, vc, 0.0F, radius, 1.0F, 0.1F, 0.0F, 0.06F * ringPulse, 40);
        pose.popPose();

        // ---- the meteor, pointing at the target
        Vec3 dir = target.add(0.0, 0.5, 0.0).subtract(px, py, pz);
        if (dir.lengthSqr() < 1.0E-4) dir = new Vec3(0.0, -1.0, 0.0);
        dir = dir.normalize();
        float yRot = (float) (Mth.atan2(dir.x, dir.z) * RAD_TO_DEG);
        float xRot = (float) (Mth.atan2(dir.y, Math.sqrt(dir.x * dir.x + dir.z * dir.z)) * RAD_TO_DEG);

        pose.pushPose();
        pose.translate(0.0, 0.5, 0.0);
        pose.mulPose(Axis.YP.rotationDegrees(yRot));
        pose.mulPose(Axis.XP.rotationDegrees(-xRot));

        float r = 1.8F * (1.0F + 0.05F * Mth.sin(age * 1.5F));
        EnergyRender.glowSphere(pose, vc, EnergyPalette.FIRE, r, 1.0F, 10, 16);
        EnergyRender.sphere(pose, vc, r * 1.9F, 1.0F, 0.2F, 0.0F, 0.08F, 8, 12);

        pose.pushPose();                                   // burning tail behind it
        pose.translate(0.0F, 0.0F, -r * 2.2F);
        pose.scale(1.0F, 1.0F, 3.2F);
        EnergyRender.sphere(pose, vc, r * 0.8F, 1.0F, 0.5F, 0.1F, 0.35F, 8, 12);
        EnergyRender.sphere(pose, vc, r * 1.15F, 1.0F, 0.25F, 0.0F, 0.15F, 8, 12);
        pose.popPose();

        pose.popPose();
    }
}
