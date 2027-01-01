package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcKind;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Manusia berjubah dengan aksesori yang dinyalakan sesuai jenis NPC. UV cocok dengan tools/buat_tekstur.py. */
public class CultivatorModel extends HumanoidModel<CultivatorEntity> {
    private final ModelPart strawHat;
    private final ModelPart bun;
    private final ModelPart crown;
    private final ModelPart longHair;
    private final ModelPart horns;
    private final ModelPart backpack;
    private final ModelPart backSword;
    private final ModelPart robe;

    public CultivatorModel(ModelPart root) {
        super(root);
        this.strawHat = head.getChild("straw_hat");
        this.bun = head.getChild("bun");
        this.crown = head.getChild("crown");
        this.longHair = head.getChild("long_hair");
        this.horns = head.getChild("horns");
        this.backpack = body.getChild("backpack");
        this.backSword = body.getChild("back_sword");
        this.robe = body.getChild("robe");
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0f);
        PartDefinition head = mesh.getRoot().getChild("head");
        PartDefinition body = mesh.getRoot().getChild("body");
        body.addOrReplaceChild("robe", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, 11f, -2.5f, 9f, 11f, 5f), PartPose.ZERO);
        head.addOrReplaceChild("straw_hat", CubeListBuilder.create()
                .texOffs(0, 62).addBox(-6f, -8.5f, -6f, 12f, 1f, 12f)
                .texOffs(0, 76).addBox(-3f, -11.5f, -3f, 6f, 3f, 6f), PartPose.ZERO);
        head.addOrReplaceChild("bun", CubeListBuilder.create().texOffs(0, 48).addBox(-2f, -11f, -1f, 4f, 3f, 4f), PartPose.ZERO);
        head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(28, 32)
                .addBox(-4f, -9.5f, -4f, 8f, 2f, 8f, new CubeDeformation(0.6f)), PartPose.ZERO);
        head.addOrReplaceChild("long_hair", CubeListBuilder.create().texOffs(16, 48).addBox(-4f, -5f, 4.1f, 8f, 10f, 1f), PartPose.ZERO);
        PartDefinition horns = head.addOrReplaceChild("horns", CubeListBuilder.create(), PartPose.ZERO);
        CubeListBuilder horn = CubeListBuilder.create().texOffs(50, 62).addBox(-1f, -5f, -1f, 2f, 5f, 2f);
        horns.addOrReplaceChild("right", horn, PartPose.offsetAndRotation(-3f, -7f, -2f, 0.2f, 0f, -0.45f));
        horns.addOrReplaceChild("left", horn, PartPose.offsetAndRotation(3f, -7f, -2f, 0.2f, 0f, 0.45f));
        body.addOrReplaceChild("backpack", CubeListBuilder.create().texOffs(34, 48).addBox(-4f, 1f, 2f, 8f, 8f, 4f), PartPose.ZERO);
        body.addOrReplaceChild("back_sword", CubeListBuilder.create().texOffs(58, 42).addBox(-0.5f, -9f, 0f, 1f, 18f, 2f),
                PartPose.offsetAndRotation(0f, 5f, 2.2f, 0f, 0f, 0.7f));
        return LayerDefinition.create(mesh, 64, 96);
    }

    @Override
    public void setupAnim(CultivatorEntity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch);
        NpcKind kind = entity.kind();
        strawHat.visible = kind.accessories.contains("hat");
        bun.visible = kind.accessories.contains("bun");
        crown.visible = kind.accessories.contains("crown");
        longHair.visible = kind.accessories.contains("long_hair");
        horns.visible = kind.accessories.contains("horns");
        backpack.visible = kind.accessories.contains("backpack");
        backSword.visible = kind.accessories.contains("sword");
        hat.visible = !kind.accessories.contains("hat");
        // jubah bawah disembunyikan saat bersila supaya tidak menembus tanah
        robe.visible = !entity.isMeditating();
        if (entity.isMeditating()) {
            rightLeg.xRot = -1.42f;
            leftLeg.xRot = -1.42f;
            rightLeg.yRot = 0.55f;
            leftLeg.yRot = -0.55f;
            rightArm.xRot = -0.7f;
            leftArm.xRot = -0.7f;
            rightArm.yRot = -0.35f;
            leftArm.yRot = 0.35f;
        }
        if (entity.isCasting()) {
            rightArm.xRot = -2.5f;
            leftArm.xRot = -2.5f;
        }
    }
}
