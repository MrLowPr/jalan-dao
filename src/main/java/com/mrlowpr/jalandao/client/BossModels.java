package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.JalanDao;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Bentuk 3D bos. UV-nya cocok dengan tools/buat_tekstur.py. */
public final class BossModels {
    public static final ModelLayerLocation TIGER = layer("jade_tiger");
    public static final ModelLayerLocation REMNANT = layer("tomb_remnant");
    public static final ModelLayerLocation ELDER = layer("blood_elder");
    public static final ModelLayerLocation CULTIVATOR = layer("cultivator");

    private BossModels() {}

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(JalanDao.id(name), "main");
    }

    public static LayerDefinition tiger() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7f, -6f, -12f, 14f, 12f, 24f),
                PartPose.offset(0f, 9f, 2f));
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(78, 0).addBox(-6f, -5f, -10f, 12f, 10f, 10f)
                        .texOffs(78, 22).addBox(-3f, 1f, -14f, 6f, 4f, 4f),
                PartPose.offset(0f, 6f, -9f));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(100, 22).addBox(-6f, -8f, -5f, 3f, 3f, 2f), PartPose.ZERO);
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(100, 22).addBox(3f, -8f, -5f, 3f, 3f, 2f), PartPose.ZERO);
        CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 38).addBox(-2.5f, 0f, -2.5f, 5f, 12f, 5f);
        root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-5f, 12f, -7f));
        root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(5f, 12f, -7f));
        root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-5f, 12f, 11f));
        root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(5f, 12f, 11f));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(24, 38).addBox(-1.5f, -1.5f, 0f, 3f, 3f, 14f),
                PartPose.offsetAndRotation(0f, 6f, 13f, 0.6f, 0f, 0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Manusia dengan jubah panjang. */
    private static MeshDefinition robed() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0f);
        mesh.getRoot().getChild("body").addOrReplaceChild("robe",
                CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, 11f, -2.5f, 9f, 11f, 5f), PartPose.ZERO);
        return mesh;
    }

    public static LayerDefinition remnant() {
        return LayerDefinition.create(robed(), 64, 64);
    }

    public static LayerDefinition elder() {
        MeshDefinition mesh = robed();
        PartDefinition head = mesh.getRoot().getChild("head");
        CubeListBuilder horn = CubeListBuilder.create().texOffs(32, 32).addBox(-1f, -5f, -1f, 2f, 5f, 2f);
        head.addOrReplaceChild("right_horn", horn, PartPose.offsetAndRotation(-3f, -7f, -2f, 0.2f, 0f, -0.45f));
        head.addOrReplaceChild("left_horn", horn, PartPose.offsetAndRotation(3f, -7f, -2f, 0.2f, 0f, 0.45f));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
