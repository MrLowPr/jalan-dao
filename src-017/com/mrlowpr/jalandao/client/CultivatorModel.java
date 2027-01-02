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

public class CultivatorModel extends HumanoidModel<CultivatorEntity> {
   private final ModelPart strawHat = this.head.getChild("straw_hat");
   private final ModelPart bun = this.head.getChild("bun");
   private final ModelPart crown = this.head.getChild("crown");
   private final ModelPart longHair = this.head.getChild("long_hair");
   private final ModelPart horns = this.head.getChild("horns");
   private final ModelPart backpack = this.body.getChild("backpack");
   private final ModelPart backSword = this.body.getChild("back_sword");
   private final ModelPart robe = this.body.getChild("robe");

   public CultivatorModel(ModelPart root) {
      super(root);
   }

   public static LayerDefinition create() {
      MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
      PartDefinition head = mesh.getRoot().getChild("head");
      PartDefinition body = mesh.getRoot().getChild("body");
      body.addOrReplaceChild("robe", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5F, 11.0F, -2.5F, 9.0F, 11.0F, 5.0F), PartPose.ZERO);
      head.addOrReplaceChild(
         "straw_hat",
         CubeListBuilder.create()
            .texOffs(0, 62)
            .addBox(-6.0F, -8.5F, -6.0F, 12.0F, 1.0F, 12.0F)
            .texOffs(0, 76)
            .addBox(-3.0F, -11.5F, -3.0F, 6.0F, 3.0F, 6.0F),
         PartPose.ZERO
      );
      head.addOrReplaceChild("bun", CubeListBuilder.create().texOffs(0, 48).addBox(-2.0F, -11.0F, -1.0F, 4.0F, 3.0F, 4.0F), PartPose.ZERO);
      head.addOrReplaceChild(
         "crown", CubeListBuilder.create().texOffs(28, 32).addBox(-4.0F, -9.5F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.6F)), PartPose.ZERO
      );
      head.addOrReplaceChild("long_hair", CubeListBuilder.create().texOffs(16, 48).addBox(-4.0F, -5.0F, 4.1F, 8.0F, 10.0F, 1.0F), PartPose.ZERO);
      PartDefinition horns = head.addOrReplaceChild("horns", CubeListBuilder.create(), PartPose.ZERO);
      CubeListBuilder horn = CubeListBuilder.create().texOffs(50, 62).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F);
      horns.addOrReplaceChild("right", horn, PartPose.offsetAndRotation(-3.0F, -7.0F, -2.0F, 0.2F, 0.0F, -0.45F));
      horns.addOrReplaceChild("left", horn, PartPose.offsetAndRotation(3.0F, -7.0F, -2.0F, 0.2F, 0.0F, 0.45F));
      body.addOrReplaceChild("backpack", CubeListBuilder.create().texOffs(34, 48).addBox(-4.0F, 1.0F, 2.0F, 8.0F, 8.0F, 4.0F), PartPose.ZERO);
      body.addOrReplaceChild(
         "back_sword",
         CubeListBuilder.create().texOffs(58, 42).addBox(-0.5F, -9.0F, 0.0F, 1.0F, 18.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 5.0F, 2.2F, 0.0F, 0.0F, 0.7F)
      );
      return LayerDefinition.create(mesh, 64, 96);
   }

   public void setupAnim(CultivatorEntity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
      super.setupAnim(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch);
      NpcKind kind = entity.kind();
      this.strawHat.visible = kind.accessories.contains("hat");
      this.bun.visible = kind.accessories.contains("bun");
      this.crown.visible = kind.accessories.contains("crown");
      this.longHair.visible = kind.accessories.contains("long_hair");
      this.horns.visible = kind.accessories.contains("horns");
      this.backpack.visible = kind.accessories.contains("backpack");
      this.backSword.visible = kind.accessories.contains("sword");
      this.hat.visible = !kind.accessories.contains("hat");
      this.robe.visible = !entity.isMeditating();
      if (entity.isMeditating()) {
         this.rightLeg.xRot = -1.42F;
         this.leftLeg.xRot = -1.42F;
         this.rightLeg.yRot = 0.55F;
         this.leftLeg.yRot = -0.55F;
         this.rightArm.xRot = -0.7F;
         this.leftArm.xRot = -0.7F;
         this.rightArm.yRot = -0.35F;
         this.leftArm.yRot = 0.35F;
      }

      if (entity.isCasting()) {
         this.rightArm.xRot = -2.5F;
         this.leftArm.xRot = -2.5F;
      }
   }
}
