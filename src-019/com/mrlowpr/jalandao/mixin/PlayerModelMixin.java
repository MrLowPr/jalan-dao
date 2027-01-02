package com.mrlowpr.jalandao.mixin;

import com.mrlowpr.jalandao.client.ClientHooks;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerModel.class})
public abstract class PlayerModelMixin {
   @Inject(
      method = {"setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V"},
      at = {@At("TAIL")}
   )
   private void jalandao$sitCrossLegged(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, CallbackInfo var7) {
      if (var1 instanceof Player && ClientHooks.MEDITATORS.contains(var1.getId())) {
         PlayerModel var8 = (PlayerModel)this;
         float var9 = Mth.sin(var4 * 0.07F) * 0.03F;
         jalandao$rotate(var8.rightLeg, -1.52F, -0.75F, 0.0F);
         jalandao$rotate(var8.leftLeg, -1.36F, 0.75F, 0.0F);
         jalandao$rotate(var8.rightArm, -0.75F + var9, -0.45F, 0.0F);
         jalandao$rotate(var8.leftArm, -0.75F + var9, 0.45F, 0.0F);
         jalandao$rotate(var8.head, 0.15F, 0.0F, 0.0F);
         var8.hat.copyFrom(var8.head);
         var8.rightPants.copyFrom(var8.rightLeg);
         var8.leftPants.copyFrom(var8.leftLeg);
         var8.rightSleeve.copyFrom(var8.rightArm);
         var8.leftSleeve.copyFrom(var8.leftArm);
      }
   }

   private static void jalandao$rotate(ModelPart var0, float var1, float var2, float var3) {
      var0.xRot = var1;
      var0.yRot = var2;
      var0.zRot = var3;
   }
}
