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
 * The Super Saiyan 4 look, built from cubes that sit on the player's own model:
 * wild black hair with red markings around the eyes, red fur on the arms, back and shoulders,
 * bare chest, blue sash, blue wristbands, orange pants, blue boots and a long red tail.
 *
 * texture (64x64): fur (0,0)  blue (32,0)  orange (0,24)  black hair (32,24)  skin (0,48)
 */
public final class Ssj4Model {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(SaiyanMod.MODID, "ssj4_costume"), "main");

    private static final int FUR_U = 0, FUR_V = 0;
    private static final int BLUE_U = 32, BLUE_V = 0;
    private static final int ORG_U = 0, ORG_V = 24;
    private static final int BLK_U = 32, BLK_V = 24;
    private static final int SKIN_U = 0, SKIN_V = 48;

    private Ssj4Model() {}

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation fur = new CubeDeformation(0.4F);

        // ---------- hair (follows the head): a huge wild black mane like Goku's SSJ4
        CubeDeformation crownDef = new CubeDeformation(0.7F);
        PartDefinition hair = root.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(BLK_U, BLK_V)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 3.0F, 8.0F, crownDef)               // crown
                .addBox(-4.0F, -6.0F, 1.0F, 8.0F, 9.0F, 3.0F, crownDef)                 // thick back of the head
                .addBox(-4.0F, -6.0F, -4.0F, 1.0F, 5.0F, 5.0F, crownDef)               // left side
                .addBox(3.0F, -6.0F, -4.0F, 1.0F, 5.0F, 5.0F, crownDef), PartPose.ZERO); // right side

        // x, y, z, tilt forward/back, tilt sideways, length, thickness
        float[][] spikes = {
                {0.0F, -7.5F, 1.5F, -0.25F, 0.0F, 17.0F, 5.0F},
                {-2.5F, -7.5F, 0.5F, -0.1F, -0.5F, 16.0F, 4.5F},
                {2.5F, -7.5F, 0.5F, -0.1F, 0.5F, 16.0F, 4.5F},
                {-4.0F, -6.5F, 0.0F, 0.0F, -0.95F, 14.0F, 4.0F},
                {4.0F, -6.5F, 0.0F, 0.0F, 0.95F, 14.0F, 4.0F},
                {-1.5F, -7.5F, -2.5F, 0.35F, -0.25F, 11.0F, 3.5F},
                {1.5F, -7.5F, -2.5F, 0.35F, 0.25F, 11.0F, 3.5F},
                {0.0F, -7.5F, -3.0F, 0.55F, 0.0F, 9.0F, 3.0F},
                {-3.0F, -6.5F, 3.0F, -0.9F, -0.55F, 16.0F, 4.5F},
                {3.0F, -6.5F, 3.0F, -0.9F, 0.55F, 16.0F, 4.5F},
                {0.0F, -6.0F, 3.8F, -1.15F, 0.0F, 18.0F, 5.0F},
                {-4.2F, -4.0F, 2.5F, -0.8F, -1.15F, 14.0F, 4.0F},
                {4.2F, -4.0F, 2.5F, -0.8F, 1.15F, 14.0F, 4.0F},
                {0.0F, -3.0F, 4.2F, -1.35F, 0.0F, 15.0F, 4.5F},
                {-2.0F, -2.0F, 4.3F, -1.4F, -0.35F, 14.0F, 4.0F},
                {2.0F, -2.0F, 4.3F, -1.4F, 0.35F, 14.0F, 4.0F},
                {-4.6F, -7.0F, -1.0F, 0.1F, -1.3F, 12.0F, 3.5F},
                {4.6F, -7.0F, -1.0F, 0.1F, 1.3F, 12.0F, 3.5F}
        };
        for (int i = 0; i < spikes.length; i++) {
            float[] s = spikes[i];
            hair.addOrReplaceChild("spike" + i, CubeListBuilder.create().texOffs(BLK_U, BLK_V)
                            .addBox(-s[6] / 2.0F, -s[5], -s[6] / 2.0F, s[6], s[5], s[6]),
                    PartPose.offsetAndRotation(s[0], s[1], s[2], s[3], 0.0F, s[4]));
        }

        // spiky bangs over the forehead
        float[] bangX = {-3.2F, -1.6F, 0.0F, 1.6F, 3.2F};
        for (int i = 0; i < bangX.length; i++) {
            hair.addOrReplaceChild("bang" + i, CubeListBuilder.create().texOffs(BLK_U, BLK_V)
                            .addBox(-0.8F, 0.0F, -0.5F, 1.6F, 3.5F, 1.0F),
                    PartPose.offsetAndRotation(bangX[i], -8.8F, -4.9F, 0.25F, 0.0F, bangX[i] * 0.1F));
        }

        // the two long locks that frame the face, like in the anime
        for (int sx = -1; sx <= 1; sx += 2) {
            String side = sx < 0 ? "L" : "R";
            hair.addOrReplaceChild("lock" + side + "1", CubeListBuilder.create().texOffs(BLK_U, BLK_V)
                            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 15.0F, 2.0F),
                    PartPose.offsetAndRotation(sx * 4.9F, -4.0F, -3.2F, 0.05F, 0.0F, -sx * 0.06F));
            hair.addOrReplaceChild("lock" + side + "2", CubeListBuilder.create().texOffs(BLK_U, BLK_V)
                            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F),
                    PartPose.offsetAndRotation(sx * 4.7F, -5.0F, -2.0F, 0.05F, 0.0F, -sx * 0.1F));
        }

        // long hair falling down the back (follows the body), ending in spiky tips
        PartDefinition mane = root.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(BLK_U, BLK_V)
                .addBox(-5.0F, -4.0F, 2.5F, 10.0F, 18.0F, 3.0F), PartPose.ZERO);
        float[] mx = {-4.0F, -2.0F, 0.0F, 2.0F, 4.0F};
        float[] ml = {9.0F, 12.0F, 14.0F, 12.0F, 9.0F};
        for (int i = 0; i < mx.length; i++) {
            mane.addOrReplaceChild("tip" + i, CubeListBuilder.create().texOffs(BLK_U, BLK_V)
                            .addBox(-2.0F, 0.0F, -1.5F, 4.0F, ml[i], 3.0F),
                    PartPose.offsetAndRotation(mx[i], 13.5F, 4.0F, 0.25F, 0.0F, mx[i] * 0.07F));
        }

        // red markings just above the eyes
        root.addOrReplaceChild("markings", CubeListBuilder.create().texOffs(FUR_U, FUR_V)
                .addBox(-3.6F, -4.9F, -5.3F, 3.0F, 1.0F, 1.0F)
                .addBox(0.6F, -4.9F, -5.3F, 3.0F, 1.0F, 1.0F), PartPose.ZERO);

        // ---------- torso (follows the body)
        root.addOrReplaceChild("body_fur", CubeListBuilder.create().texOffs(FUR_U, FUR_V)
                .addBox(-4.0F, 0.0F, 0.0F, 8.0F, 12.0F, 2.0F, fur)                    // back
                .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 3.0F, 4.0F, new CubeDeformation(0.5F)) // shoulders
                .addBox(-4.0F, 3.0F, -2.0F, 1.0F, 9.0F, 4.0F, fur)                    // flanks
                .addBox(3.0F, 3.0F, -2.0F, 1.0F, 9.0F, 4.0F, fur), PartPose.ZERO);
        root.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(SKIN_U, SKIN_V)
                .addBox(-3.5F, 3.0F, -2.0F, 7.0F, 6.0F, 1.0F, new CubeDeformation(0.3F)), PartPose.ZERO);
        root.addOrReplaceChild("sash", CubeListBuilder.create().texOffs(BLUE_U, BLUE_V)
                .addBox(-4.0F, 9.0F, -2.0F, 8.0F, 3.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.ZERO);

        // ---------- tail (a chain of segments that curls upward)
        PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.ZERO);
        float[] tilt = {-0.5F, 0.45F, 0.55F, 0.6F, 0.5F};
        PartDefinition prev = tail;
        for (int i = 0; i < tilt.length; i++) {
            float oy = i == 0 ? 10.0F : 0.0F;
            float oz = i == 0 ? 2.0F : 5.0F;
            prev = prev.addOrReplaceChild("t" + (i + 1), CubeListBuilder.create().texOffs(FUR_U, FUR_V)
                            .addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.15F)),
                    PartPose.offsetAndRotation(0.0F, oy, oz, tilt[i], 0.0F, 0.0F));
        }

        // ---------- arms
        root.addOrReplaceChild("arm_fur_r", CubeListBuilder.create().texOffs(FUR_U, FUR_V)
                .addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, fur), PartPose.ZERO);
        root.addOrReplaceChild("arm_fur_l", CubeListBuilder.create().texOffs(FUR_U, FUR_V)
                .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, fur), PartPose.ZERO);
        root.addOrReplaceChild("band_r", CubeListBuilder.create().texOffs(BLUE_U, BLUE_V)
                .addBox(-3.0F, 7.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.ZERO);
        root.addOrReplaceChild("band_l", CubeListBuilder.create().texOffs(BLUE_U, BLUE_V)
                .addBox(-1.0F, 7.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.ZERO);

        // ---------- legs: orange pants, blue boots
        root.addOrReplaceChild("pants_r", CubeListBuilder.create().texOffs(ORG_U, ORG_V)
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.3F)), PartPose.ZERO);
        root.addOrReplaceChild("pants_l", CubeListBuilder.create().texOffs(ORG_U, ORG_V)
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.3F)), PartPose.ZERO);
        root.addOrReplaceChild("boots_r", CubeListBuilder.create().texOffs(BLUE_U, BLUE_V)
                .addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.45F)), PartPose.ZERO);
        root.addOrReplaceChild("boots_l", CubeListBuilder.create().texOffs(BLUE_U, BLUE_V)
                .addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.45F)), PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }
}
