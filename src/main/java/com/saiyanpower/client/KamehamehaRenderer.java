package com.saiyanpower.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.saiyanpower.entity.KamehamehaEntity;
import net.minecraft.client.Minecraft;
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

/** Draws the Kamehameha: a charging ball, then a glowing multi-layer beam with an impact flare. Blue, or red in SSJ4. */
public class KamehamehaRenderer extends EntityRenderer<KamehamehaEntity> {
    public KamehamehaRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(KamehamehaEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true; // the beam is long, never cull it
    }

    @Override
    public ResourceLocation getTextureLocation(KamehamehaEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public void render(KamehamehaEntity entity, float yaw, float pt, PoseStack pose, MultiBufferSource buffers, int light) {
        Entity owner = entity.level().getEntity(entity.getOwnerEntityId());
        if (owner == null) return;

        EnergyPalette pal = entity.isRed() ? EnergyPalette.RED : EnergyPalette.BLUE;
        float age = entity.tickCount + pt;
        float charge = Mth.clamp(age / KamehamehaEntity.CHARGE_TICKS, 0.0F, 1.0F);
        float fire = Mth.clamp((age - KamehamehaEntity.CHARGE_TICKS) / 5.0F, 0.0F, 1.0F);
        float fade = Mth.clamp((KamehamehaEntity.CHARGE_TICKS + KamehamehaEntity.DURATION - age) / 8.0F, 0.0F, 1.0F);
        float pulse = 1.0F + 0.12F * Mth.sin(age * 1.9F);

        // In first person the beam starts right at the camera, so draw it thinner to keep the view clear.
        Minecraft mc = Minecraft.getInstance();
        boolean self = owner == mc.player && mc.options.getCameraType().isFirstPerson();
        float thin = self ? 0.55F : 1.0F;

        Vec3 look = owner.getViewVector(pt);
        Vec3 start = owner.getEyePosition(pt).add(0.0, -0.25, 0.0).add(look.scale(0.8));
        double ex = Mth.lerp((double) pt, entity.xo, entity.getX());
        double ey = Mth.lerp((double) pt, entity.yo, entity.getY());
        double ez = Mth.lerp((double) pt, entity.zo, entity.getZ());

        pose.pushPose();
        pose.translate(start.x - ex, start.y - ey, start.z - ez);
        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());

        // charging / muzzle ball
        float ball = (0.3F + 0.7F * charge) * pulse * thin;
        EnergyRender.glowSphere(pose, vc, pal, ball, fade, 8, 12);

        float length = entity.getBeamLength() * fire;
        if (length > 0.1F) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-owner.getViewYRot(pt)));
            pose.mulPose(Axis.XP.rotationDegrees(owner.getViewXRot(pt)));

            EnergyRender.glowBeam(pose, vc, pal, length, 0.5F * pulse * thin, fade, age);
            EnergyRender.helix(pose, vc, length, 0.62F * pulse * thin, 3, pal.mid[0], pal.mid[1], pal.mid[2], 0.7F * fade, age);

            // impact flare where the beam ends
            pose.translate(0.0F, 0.0F, length);
            EnergyRender.glowSphere(pose, vc, pal, 1.0F * pulse, fade, 8, 12);
            for (int k = 0; k < 2; k++) { // expanding shockwaves at the impact point
                float ph = (age * 0.08F + k * 0.5F) % 1.0F;
                EnergyRender.sphere(pose, vc, 0.6F + ph * 2.4F, pal.outer[0], pal.outer[1], pal.outer[2], (1.0F - ph) * 0.25F * fade, 8, 12);
            }
            pose.popPose();
        }
        pose.popPose();
    }
}
