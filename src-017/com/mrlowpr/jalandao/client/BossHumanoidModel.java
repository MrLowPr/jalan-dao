package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.boss.BossEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class BossHumanoidModel<T extends BossEntity> extends HumanoidModel<T> {
   public BossHumanoidModel(ModelPart root) {
      super(root);
   }

   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
      super.setupAnim(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch);
      if (entity.isCasting()) {
         float sway = Mth.sin(age * 0.6F) * 0.1F;
         this.rightArm.xRot = -2.5F + sway;
         this.leftArm.xRot = -2.5F - sway;
         this.rightArm.zRot = 0.3F;
         this.leftArm.zRot = -0.3F;
      }
   }
}
