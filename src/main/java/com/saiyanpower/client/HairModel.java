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

/** Golden Super Saiyan hair, built from a few cubes that sit on the player's head. */
public final class HairModel {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(SaiyanMod.MODID, "ssj_hair"), "main");

    private HairModel() {}

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation d = new CubeDeformation(0.6F);

        root.addOrReplaceChild("cap", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 3.0F, 8.0F, d)   // top
                .addBox(-4.0F, -5.0F, 1.0F, 8.0F, 5.0F, 3.0F, d)    // back
                .addBox(-4.0F, -5.0F, -4.0F, 1.0F, 3.0F, 5.0F, d)   // left side
                .addBox(3.0F, -5.0F, -4.0F, 1.0F, 3.0F, 5.0F, d),   // right side
                PartPose.ZERO);

        root.addOrReplaceChild("spikes", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -11.0F, -3.0F, 3.0F, 4.0F, 3.0F)
                .addBox(1.0F, -11.0F, -3.0F, 3.0F, 4.0F, 3.0F)
                .addBox(-2.0F, -13.0F, -1.0F, 4.0F, 5.0F, 4.0F)
                .addBox(-4.0F, -11.0F, 1.0F, 3.0F, 4.0F, 3.0F)
                .addBox(1.0F, -11.0F, 1.0F, 3.0F, 4.0F, 3.0F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 32, 32);
    }
}
