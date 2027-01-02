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

   public JadeTigerModel(ModelPart var1) {
      this.root = var1;
      this.head = var1.getChild("head");
      this.tail = var1.getChild("tail");
      this.rightFront = var1.getChild("right_front_leg");
      this.leftFront = var1.getChild("left_front_leg");
      this.rightHind = var1.getChild("right_hind_leg");
      this.leftHind = var1.getChild("left_hind_leg");
   }

   public ModelPart root() {
      return this.root;
   }

   public void setupAnim(JadeTigerEntity var1, float var2, float var3, float var4, float var5, float var6) {
      this.head.yRot = var5 * (float) (Math.PI / 180.0);
      this.head.xRot = var6 * (float) (Math.PI / 180.0);
      float var7 = Mth.cos(var2 * 0.6662F) * 1.2F * var3;
      this.rightFront.xRot = var7;
      this.leftHind.xRot = var7;
      this.leftFront.xRot = -var7;
      this.rightHind.xRot = -var7;
      this.tail.yRot = Mth.sin(var4 * 0.12F) * 0.35F;
      this.tail.xRot = var1.isCasting() ? 1.1F : 0.6F;
      if (var1.isCasting()) {
         this.head.xRot += 0.45F;
         this.rightFront.xRot = -0.5F;
         this.leftFront.xRot = -0.5F;
      }
   }
}
