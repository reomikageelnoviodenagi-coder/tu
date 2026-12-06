package com.saiyanpower.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.saiyanpower.SaiyanMod;
import com.saiyanpower.data.ClientData;
import com.saiyanpower.data.PlayerStats;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Everything a transformed player looks like: the glowing aura and flames (all forms),
 * the golden hair (Super Saiyan) and the full red-fur costume with tail (Super Saiyan 4).
 */
public class SaiyanHairLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation HAIR_TEXTURE = new ResourceLocation(SaiyanMod.MODID, "textures/entity/ssj_hair.png");
    private static final ResourceLocation SSJ3_TEXTURE = new ResourceLocation(SaiyanMod.MODID, "textures/entity/ssj3_hair.png");
    private static final ResourceLocation COSTUME_TEXTURE = new ResourceLocation(SaiyanMod.MODID, "textures/entity/ssj4_costume.png");

    private final ModelPart hair;
    private final ModelPart costume;
    private final ModelPart hair3;

    public SaiyanHairLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, EntityModelSet models) {
        super(parent);
        this.hair = models.bakeLayer(HairModel.LAYER);
        this.costume = models.bakeLayer(Ssj4Model.LAYER);
        this.hair3 = models.bakeLayer(Ssj3Model.LAYER);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible()) return;
        int form = ClientData.displayedForm(player.getUUID());
        if (form == PlayerStats.FORM_NONE) return;

        if (form == PlayerStats.FORM_SSJ) {
            hair.copyFrom(getParentModel().head);
            VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(HAIR_TEXTURE));
            hair.render(pose, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        } else if (form == PlayerStats.FORM_SSJ3) {
            VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(SSJ3_TEXTURE));
            ModelPart h = hair3.getChild("hair");
            h.copyFrom(getParentModel().head);
            h.render(pose, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            ModelPart m = hair3.getChild("mane");
            m.copyFrom(getParentModel().body);
            m.render(pose, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        } else if (form == PlayerStats.FORM_SSJ4) {
            renderCostume(pose, buffer, light, ageInTicks);
        }

        renderAura(pose, buffer, form, ageInTicks);
    }

    private void part(PoseStack pose, VertexConsumer vc, int light, String name, ModelPart source) {
        ModelPart p = costume.getChild(name);
        p.copyFrom(source);
        p.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
    }

    private void renderCostume(PoseStack pose, MultiBufferSource buffer, int light, float age) {
        PlayerModel<AbstractClientPlayer> m = getParentModel();
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(COSTUME_TEXTURE));

        // the tail sways
        ModelPart t1 = costume.getChild("tail").getChild("t1");
        t1.yRot = Mth.sin(age * 0.08F) * 0.25F;
        ModelPart t2 = t1.getChild("t2");
        t2.yRot = Mth.sin(age * 0.08F + 0.8F) * 0.2F;

        part(pose, vc, light, "hair", m.head);
        part(pose, vc, light, "markings", m.head);
        part(pose, vc, light, "mane", m.body);
        part(pose, vc, light, "body_fur", m.body);
        part(pose, vc, light, "chest", m.body);
        part(pose, vc, light, "sash", m.body);
        part(pose, vc, light, "tail", m.body);
        part(pose, vc, light, "arm_fur_r", m.rightArm);
        part(pose, vc, light, "band_r", m.rightArm);
        part(pose, vc, light, "arm_fur_l", m.leftArm);
        part(pose, vc, light, "band_l", m.leftArm);
        part(pose, vc, light, "pants_r", m.rightLeg);
        part(pose, vc, light, "boots_r", m.rightLeg);
        part(pose, vc, light, "pants_l", m.leftLeg);
        part(pose, vc, light, "boots_l", m.leftLeg);
    }

    private void renderAura(PoseStack pose, MultiBufferSource buffer, int form, float age) {
        boolean ssj = form == PlayerStats.FORM_SSJ || form == PlayerStats.FORM_SSJ3;
        boolean ssj3 = form == PlayerStats.FORM_SSJ3;
        boolean ssj4 = form == PlayerStats.FORM_SSJ4;
        float cr = 1.0F;
        float cg = ssj ? 0.8F : 0.12F;
        float cb = ssj ? 0.15F : 0.05F;
        float big = ssj4 ? 1.25F : ssj3 ? 1.12F : 1.0F;
        float pulse = 1.0F + 0.06F * Mth.sin(age * 0.9F);

        VertexConsumer glow = buffer.getBuffer(RenderType.lightning());
        pose.pushPose();
        pose.translate(0.0F, 0.5F, 0.0F);
        pose.scale(0.8F * pulse * big, 1.15F * pulse * big, 0.8F * pulse * big);
        EnergyRender.sphere(pose, glow, 1.0F, cr, cg, cb, 0.16F, 8, 12);
        pose.scale(1.18F, 1.12F, 1.18F);
        EnergyRender.sphere(pose, glow, 1.0F, cr, cg, cb, 0.09F, 8, 12);
        pose.popPose();

        // flame blades rising from the ground around the feet (the model's +Y is down, so flip it)
        pose.pushPose();
        pose.translate(0.0F, 1.5F, 0.0F);
        pose.scale(1.0F, -1.0F, 1.0F);
        EnergyRender.flames(pose, glow, ssj4 || ssj3 ? 14 : 9, 0.55F * big, ssj4 ? 2.6F : ssj3 ? 2.3F : 2.0F, cr, cg + 0.1F, cb, 0.55F, age);

        // crackling lightning that flickers around the body (not for Kaioken)
        if (ssj || ssj4) {
            int bolts = ssj4 || ssj3 ? 6 : 4;
            for (int k = 0; k < bolts; k++) {
                long step = (long) (age * 0.5F);
                if ((step + k) % 3 == 0) continue; // blink
                float ang = (float) (Math.PI * 2.0) * k / bolts + step * 0.9F;
                pose.pushPose();
                pose.translate(Mth.cos(ang) * 0.5F * big, 0.1F + 0.3F * ((k * 7 + step) % 4), Mth.sin(ang) * 0.5F * big);
                EnergyRender.bolt(pose, glow, step * 31L + k, 1.5F, 0.25F, 0.025F,
                        1.0F, ssj ? 0.95F : 0.7F, ssj ? 0.5F : 0.6F, 0.9F);
                pose.popPose();
            }
        }
        pose.popPose();
    }
}
