package com.mrlowpr.jalandao.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrlowpr.jalandao.client.ClientHooks;
import com.mrlowpr.jalandao.cultivation.PlayerProfile;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerRenderer.class})
public abstract class PlayerRendererMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
   protected PlayerRendererMixin(Context var1, PlayerModel<AbstractClientPlayer> var2, float var3) {
      super(var1, var2, var3);
   }

   @Inject(
      method = {"renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"
      )}
   )
   private void jalandao$renderProfile(AbstractClientPlayer var1, Component var2, PoseStack var3, MultiBufferSource var4, int var5, CallbackInfo var6) {
      PlayerProfile var7 = ClientHooks.PROFILES.get(var1.getUUID());
      if (var7 != null && var7.job() != PlayerProfile.Job.NONE) {
         Object var8 = var7.title() == PlayerProfile.Title.NONE
            ? var7.job().label()
            : Component.empty().append(var7.title().label()).append(" · ").append(var7.job().label());
         var3.pushPose();
         var3.translate(0.0, 0.27, 0.0);
         super.renderNameTag(var1, (Component)var8, var3, var4, var5);
         var3.popPose();
      }
   }
}
