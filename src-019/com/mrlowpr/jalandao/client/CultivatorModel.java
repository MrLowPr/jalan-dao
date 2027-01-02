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

   public CultivatorModel(ModelPart var1) {
      super(var1);
   }

   public static LayerDefinition create() {
      MeshDefinition var0 = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
      PartDefinition var1 = var0.getRoot().getChild("head");
      PartDefinition var2 = var0.getRoot().getChild("body");
      var2.addOrReplaceChild("robe", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5F, 11.0F, -2.5F, 9.0F, 11.0F, 5.0F), PartPose.ZERO);
      var1.addOrReplaceChild(
         "straw_hat",
         CubeListBuilder.create()
            .texOffs(0, 62)
            .addBox(-6.0F, -8.5F, -6.0F, 12.0F, 1.0F, 12.0F)
            .texOffs(0, 76)
            .addBox(-3.0F, -11.5F, -3.0F, 6.0F, 3.0F, 6.0F),
         PartPose.ZERO
      );
      var1.addOrReplaceChild("bun", CubeListBuilder.create().texOffs(0, 48).addBox(-2.0F, -11.0F, -1.0F, 4.0F, 3.0F, 4.0F), PartPose.ZERO);
      var1.addOrReplaceChild(
         "crown", CubeListBuilder.create().texOffs(28, 32).addBox(-4.0F, -9.5F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.6F)), PartPose.ZERO
      );
      var1.addOrReplaceChild("long_hair", CubeListBuilder.create().texOffs(16, 48).addBox(-4.0F, -5.0F, 4.1F, 8.0F, 10.0F, 1.0F), PartPose.ZERO);
      PartDefinition var3 = var1.addOrReplaceChild("horns", CubeListBuilder.create(), PartPose.ZERO);
      CubeListBuilder var4 = CubeListBuilder.create().texOffs(50, 62).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F);
      var3.addOrReplaceChild("right", var4, PartPose.offsetAndRotation(-3.0F, -7.0F, -2.0F, 0.2F, 0.0F, -0.45F));
      var3.addOrReplaceChild("left", var4, PartPose.offsetAndRotation(3.0F, -7.0F, -2.0F, 0.2F, 0.0F, 0.45F));
      var2.addOrReplaceChild("backpack", CubeListBuilder.create().texOffs(34, 48).addBox(-4.0F, 1.0F, 2.0F, 8.0F, 8.0F, 4.0F), PartPose.ZERO);
      var2.addOrReplaceChild(
         "back_sword",
         CubeListBuilder.create().texOffs(58, 42).addBox(-0.5F, -9.0F, 0.0F, 1.0F, 18.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 5.0F, 2.2F, 0.0F, 0.0F, 0.7F)
      );
      return LayerDefinition.create(var0, 64, 96);
   }

   public void setupAnim(CultivatorEntity var1, float var2, float var3, float var4, float var5, float var6) {
      super.setupAnim(var1, var2, var3, var4, var5, var6);
      NpcKind var7 = var1.kind();
      this.strawHat.visible = var7.accessories.contains("hat");
      this.bun.visible = var7.accessories.contains("bun");
      this.crown.visible = var7.accessories.contains("crown");
      this.longHair.visible = var7.accessories.contains("long_hair");
      this.horns.visible = var7.accessories.contains("horns");
      this.backpack.visible = var7.accessories.contains("backpack");
      this.backSword.visible = var7.accessories.contains("sword");
      this.hat.visible = !var7.accessories.contains("hat");
      this.robe.visible = !var1.isMeditating();
      if (var1.isMeditating()) {
         this.rightLeg.xRot = -1.42F;
         this.leftLeg.xRot = -1.42F;
         this.rightLeg.yRot = 0.55F;
         this.leftLeg.yRot = -0.55F;
         this.rightArm.xRot = -0.7F;
         this.leftArm.xRot = -0.7F;
         this.rightArm.yRot = -0.35F;
         this.leftArm.yRot = 0.35F;
      }

      if (var1.isCasting()) {
         this.rightArm.xRot = -2.5F;
         this.leftArm.xRot = -2.5F;
      }
   }
}
