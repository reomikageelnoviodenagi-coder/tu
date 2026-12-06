package com.saiyanpower.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.saiyanpower.entity.DragonFistEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws the DRAGON FIST: a golden energy dragon with horns, glowing eyes, whiskers and an open mouth.
 * Its body is a coiling chain of glowing balls that follows the path the head has flown.
 */
public class DragonFistRenderer extends EntityRenderer<DragonFistEntity> {
    private static final float RAD_TO_DEG = 57.29578F;

    public DragonFistRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(DragonFistEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(DragonFistEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public void render(DragonFistEntity entity, float yaw, float pt, PoseStack pose, MultiBufferSource buffers, int light) {
        List<Vec3> trail = entity.getTrail();
        if (trail.size() < 3) return;

        float age = entity.tickCount + pt;
        float fade = Mth.clamp((DragonFistEntity.LIFE - age) / 8.0F, 0.0F, 1.0F);
        if (fade <= 0.0F) return;

        double ex = Mth.lerp((double) pt, entity.xo, entity.getX());
        double ey = Mth.lerp((double) pt, entity.yo, entity.getY());
        double ez = Mth.lerp((double) pt, entity.zo, entity.getZ());

        // path points, head first, with one extra point between every pair so the body looks smooth
        List<Vec3> pts = new ArrayList<>();
        for (int i = 0; i < trail.size() - 1; i++) {
            Vec3 a = trail.get(i);
            Vec3 b = trail.get(i + 1);
            pts.add(a);
            pts.add(a.lerp(b, 0.5));
        }
        pts.add(trail.get(trail.size() - 1));
        int n = pts.size();

        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());
        EnergyPalette gold = EnergyPalette.GOLD;

        // ---- body (tail first), coiling around the path
        for (int i = n - 1; i >= 2; i--) {
            Vec3 dir = pts.get(i - 1).subtract(pts.get(Math.min(i + 1, n - 1)));
            if (dir.lengthSqr() < 1.0E-6) continue;
            dir = dir.normalize();
            Vec3 side = dir.cross(new Vec3(0.0, 1.0, 0.0));
            if (side.lengthSqr() < 1.0E-4) side = dir.cross(new Vec3(1.0, 0.0, 0.0));
            side = side.normalize();
            Vec3 up = dir.cross(side);
            float f = (float) i / n;
            double wave = Math.sin(i * 0.5 - age * 0.9) * 0.55 * (0.4 + f);
            double wave2 = Math.cos(i * 0.5 - age * 0.9) * 0.4 * (0.4 + f);
            Vec3 p = pts.get(i).add(side.scale(wave)).add(up.scale(wave2));
            float radius = Math.max(0.12F, 0.55F * (1.0F - f * 0.85F));

            pose.pushPose();
            pose.translate(p.x - ex, p.y - ey, p.z - ez);
            EnergyRender.glowSphere(pose, vc, gold, radius, fade * (1.0F - f * 0.5F), 4, 6);
            if (i % 3 == 0) { // dorsal spike
                EnergyRender.blob(pose, vc, gold, (float) up.x * radius * 1.2F, (float) up.y * radius * 1.2F, (float) up.z * radius * 1.2F,
                        0.5F, 0.5F, 0.5F, radius * 0.5F, fade * 0.8F);
            }
            pose.popPose();
        }

        // ---- head
        Vec3 head = pts.get(0);
        Vec3 dir = head.subtract(pts.get(Math.min(2, n - 1)));
        if (dir.lengthSqr() < 1.0E-6) dir = new Vec3(0.0, 0.0, 1.0);
        dir = dir.normalize();
        float yRot = (float) (Mth.atan2(dir.x, dir.z) * RAD_TO_DEG);
        float xRot = (float) (Mth.atan2(dir.y, Math.sqrt(dir.x * dir.x + dir.z * dir.z)) * RAD_TO_DEG);

        pose.pushPose();
        pose.translate(head.x - ex, head.y - ey, head.z - ez);
        pose.mulPose(Axis.YP.rotationDegrees(yRot));
        pose.mulPose(Axis.XP.rotationDegrees(-xRot));
        pose.scale(1.15F, 1.15F, 1.15F);

        EnergyRender.blob(pose, vc, gold, 0.0F, 0.0F, 0.0F, 1.0F, 0.9F, 1.3F, 0.7F, fade);       // skull
        EnergyRender.blob(pose, vc, gold, 0.0F, -0.1F, 1.1F, 0.7F, 0.5F, 1.1F, 0.55F, fade);     // snout

        pose.pushPose();                                                                          // open lower jaw
        pose.translate(0.0F, -0.45F, 0.7F);
        pose.mulPose(Axis.XP.rotationDegrees(18.0F));
        EnergyRender.blob(pose, vc, gold, 0.0F, 0.0F, 0.45F, 0.6F, 0.25F, 1.0F, 0.5F, fade);
        pose.popPose();

        EnergyRender.blob(pose, vc, gold, 0.0F, -0.2F, 1.3F, 0.4F, 0.3F, 0.7F, 0.35F, fade);     // glowing mouth

        for (int sx = -1; sx <= 1; sx += 2) {
            pose.pushPose();                                                                      // horn
            pose.translate(sx * 0.42F, 0.55F, -0.15F);
            pose.mulPose(Axis.XP.rotationDegrees(50.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(sx * -15.0F));
            EnergyRender.blob(pose, vc, gold, 0.0F, 0.0F, -0.9F, 0.15F, 0.15F, 1.0F, 0.8F, fade);
            pose.popPose();

            EnergyRender.blob(pose, vc, gold, sx * 0.38F, 0.22F, 0.65F, 1.0F, 1.0F, 1.0F, 0.14F, fade); // eye

            pose.pushPose();                                                                      // whisker
            pose.translate(sx * 0.5F, -0.1F, 1.0F);
            pose.mulPose(Axis.YP.rotationDegrees(sx * -28.0F));
            EnergyRender.blob(pose, vc, gold, 0.0F, 0.0F, -1.4F, 0.07F, 0.07F, 1.5F, 1.0F, fade * 0.8F);
            pose.popPose();
        }
        pose.popPose();
    }
}
