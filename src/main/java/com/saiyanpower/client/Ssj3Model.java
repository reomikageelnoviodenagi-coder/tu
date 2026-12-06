package com.saiyanpower.client;

import com.saiyanpower.SaiyanMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Super Saiyan 3 hair: a huge mass of golden spikes swept up and back, and an extremely long mane
 * that falls down the whole back to the ankles. "hair" follows the head, "mane" follows the body.
 */
public final class Ssj3Model {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(SaiyanMod.MODID, "ssj3_hair"), "main");

    private Ssj3Model() {}

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation def = new CubeDeformation(0.8F);

        PartDefinition hair = root.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 3.0F, 8.0F, def)
                .addBox(-4.0F, -6.0F, 1.0F, 8.0F, 10.0F, 3.0F, def)
                .addBox(-4.0F, -6.0F, -4.0F, 1.0F, 5.0F, 5.0F, def)
                .addBox(3.0F, -6.0F, -4.0F, 1.0F, 5.0F, 5.0F, def), PartPose.ZERO);

        // x, y, z, tilt forward/back, tilt sideways, length, thickness
        float[][] spikes = {
                {0.0F, -7.5F, 0.5F, -0.35F, 0.0F, 18.0F, 5.0F},
                {-2.5F, -7.5F, 0.0F, -0.2F, -0.35F, 17.0F, 5.0F},
                {2.5F, -7.5F, 0.0F, -0.2F, 0.35F, 17.0F, 5.0F},
                {-4.0F, -6.5F, 0.0F, -0.1F, -0.8F, 15.0F, 4.5F},
                {4.0F, -6.5F, 0.0F, -0.1F, 0.8F, 15.0F, 4.5F},
                {-2.0F, -7.5F, -2.5F, 0.1F, -0.3F, 13.0F, 4.0F},
                {2.0F, -7.5F, -2.5F, 0.1F, 0.3F, 13.0F, 4.0F},
                {0.0F, -7.5F, -3.0F, 0.35F, 0.0F, 11.0F, 4.0F},
                {-3.0F, -6.5F, 3.0F, -0.8F, -0.5F, 19.0F, 5.0F},
                {3.0F, -6.5F, 3.0F, -0.8F, 0.5F, 19.0F, 5.0F},
                {0.0F, -6.0F, 3.8F, -1.0F, 0.0F, 21.0F, 5.5F},
                {-4.2F, -4.0F, 2.5F, -0.7F, -1.0F, 17.0F, 4.5F},
                {4.2F, -4.0F, 2.5F, -0.7F, 1.0F, 17.0F, 4.5F},
                {0.0F, -3.0F, 4.2F, -1.2F, 0.0F, 22.0F, 5.0F},
                {-2.0F, -1.0F, 4.3F, -1.3F, -0.3F, 20.0F, 4.5F},
                {2.0F, -1.0F, 4.3F, -1.3F, 0.3F, 20.0F, 4.5F}
        };
        for (int i = 0; i < spikes.length; i++) {
            float[] s = spikes[i];
            hair.addOrReplaceChild("spike" + i, CubeListBuilder.create().texOffs(0, 0)
                            .addBox(-s[6] / 2.0F, -s[5], -s[6] / 2.0F, s[6], s[5], s[6]),
                    PartPose.offsetAndRotation(s[0], s[1], s[2], s[3], 0.0F, s[4]));
        }
        // a single swept bang across the forehead and strands by the ears
        hair.addOrReplaceChild("bang", CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-1.0F, 0.0F, -0.5F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, -8.9F, -5.0F, 0.3F, 0.0F, 0.25F));
        for (int sx = -1; sx <= 1; sx += 2) {
            hair.addOrReplaceChild("lock" + (sx < 0 ? "L" : "R"), CubeListBuilder.create().texOffs(0, 0)
                            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F),
                    PartPose.offsetAndRotation(sx * 4.9F, -4.0F, -3.0F, 0.05F, 0.0F, -sx * 0.06F));
        }

        // the extremely long mane (follows the body), ending in flared spikes near the ankles
        PartDefinition mane = root.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-5.0F, -5.0F, 2.5F, 10.0F, 32.0F, 3.0F), PartPose.ZERO);
        float[] mx = {-4.0F, -2.0F, 0.0F, 2.0F, 4.0F};
        float[] ml = {8.0F, 11.0F, 14.0F, 11.0F, 8.0F};
        for (int i = 0; i < mx.length; i++) {
            mane.addOrReplaceChild("tip" + i, CubeListBuilder.create().texOffs(0, 0)
                            .addBox(-2.0F, 0.0F, -1.5F, 4.0F, ml[i], 3.0F),
                    PartPose.offsetAndRotation(mx[i], 26.0F, 4.0F, 0.3F, 0.0F, mx[i] * 0.06F));
        }

        return LayerDefinition.create(mesh, 64, 64);
    }
}
