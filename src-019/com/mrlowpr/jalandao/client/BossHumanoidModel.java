package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.boss.BossEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class BossHumanoidModel<T extends BossEntity> extends HumanoidModel<T> {
   public BossHumanoidModel(ModelPart var1) {
      super(var1);
   }

   public void setupAnim(T var1, float var2, float var3, float var4, float var5, float var6) {
      super.setupAnim(var1, var2, var3, var4, var5, var6);
      if (var1.isCasting()) {
         float var7 = Mth.sin(var4 * 0.6F) * 0.1F;
         this.rightArm.xRot = -2.5F + var7;
         this.leftArm.xRot = -2.5F - var7;
         this.rightArm.zRot = 0.3F;
         this.leftArm.zRot = -0.3F;
      }
   }
}
