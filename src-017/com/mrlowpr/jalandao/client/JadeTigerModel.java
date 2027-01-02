package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.boss.JadeTigerEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class JadeTigerModel extends HierarchicalModel<JadeTigerEntity> {
   private final ModelPart root;
   private final ModelPart head;
   private final ModelPart tail;
   private final ModelPart rightFront;
   private final ModelPart leftFront;
   private final ModelPart rightHind;
   private final ModelPart leftHind;

   public JadeTigerModel(ModelPart root) {
      this.root = root;
      this.head = root.getChild("head");
      this.tail = root.getChild("tail");
      this.rightFront = root.getChild("right_front_leg");
      this.leftFront = root.getChild("left_front_leg");
      this.rightHind = root.getChild("right_hind_leg");
      this.leftHind = root.getChild("left_hind_leg");
   }

   public ModelPart root() {
      return this.root;
   }

   public void setupAnim(JadeTigerEntity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
      this.head.yRot = headYaw * (float) (Math.PI / 180.0);
      this.head.xRot = headPitch * (float) (Math.PI / 180.0);
      float swing = Mth.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount;
      this.rightFront.xRot = swing;
      this.leftHind.xRot = swing;
      this.leftFront.xRot = -swing;
      this.rightHind.xRot = -swing;
      this.tail.yRot = Mth.sin(age * 0.12F) * 0.35F;
      this.tail.xRot = entity.isCasting() ? 1.1F : 0.6F;
      if (entity.isCasting()) {
         this.head.xRot += 0.45F;
         this.rightFront.xRot = -0.5F;
         this.leftFront.xRot = -0.5F;
      }
   }
}
