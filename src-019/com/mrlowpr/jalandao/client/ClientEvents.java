package com.mrlowpr.jalandao.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.registry.ModContent;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.minecraftforge.client.event.RenderPlayerEvent.Post;
import net.minecraftforge.client.event.RenderPlayerEvent.Pre;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.player.PlayerEvent.NameFormat;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao",
   value = {Dist.CLIENT}
)
public final class ClientEvents {
   private static final Set<Integer> LOWERED = new HashSet<>();

   private ClientEvents() {
   }

   @SubscribeEvent
   public static void tick(ClientTickEvent var0) {
      if (var0.phase == Phase.END && Minecraft.getInstance().player != null) {
         while (ClientSetup.MEDITATE.consumeClick()) {
            Net.send(Net.Action.MEDITATE);
         }

         while (ClientSetup.BREAKTHROUGH.consumeClick()) {
            Net.send(Net.Action.BREAKTHROUGH);
         }

         while (ClientSetup.CAST.consumeClick()) {
            Net.send(Net.Action.CAST);
         }

         while (ClientSetup.CYCLE.consumeClick()) {
            Net.send(Net.Action.CYCLE);
         }

         while (ClientSetup.PANEL.consumeClick()) {
            ClientHooks.openPanel();
         }

         while (ClientSetup.GUIDE.consumeClick()) {
            Net.send(Net.Action.GUIDE);
         }

         ClientHooks.tickCreation();
      }
   }

   @SubscribeEvent
   public static void displayName(NameFormat var0) {
      String var1 = ClientHooks.NAMES.get(var0.getEntity().getUUID());
      if (var1 != null && var0.getEntity().level().isClientSide) {
         var0.setDisplayname(Component.literal(var1));
      }
   }

   @SubscribeEvent
   public static void logout(LoggingOut var0) {
      ClientHooks.clear();
      LOWERED.clear();
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void lower(Pre var0) {
      int var1 = var0.getEntity().getId();
      if (ClientHooks.MEDITATORS.contains(var1)) {
         var0.getPoseStack().pushPose();
         var0.getPoseStack().translate(0.0, -0.52, 0.0);
         LOWERED.add(var1);
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void raise(Post var0) {
      if (LOWERED.remove(var0.getEntity().getId())) {
         var0.getPoseStack().popPose();
      }
   }

   @SubscribeEvent
   public static void renderSword(Post var0) {
      Player var1 = var0.getEntity();
      if (ClientHooks.SWORD_FLYERS.contains(var1.getId())) {
         PoseStack var2 = var0.getPoseStack();
         var2.pushPose();
         float var3 = Mth.rotLerp(var0.getPartialTick(), var1.yBodyRotO, var1.yBodyRot);
         var2.mulPose(Axis.YP.rotationDegrees(-var3));
         var2.translate(0.0, -0.08, 0.0);
         var2.mulPose(Axis.XP.rotationDegrees(90.0F));
         var2.mulPose(Axis.ZP.rotationDegrees(-45.0F));
         var2.scale(2.2F, 2.2F, 2.2F);
         Minecraft.getInstance()
            .getItemRenderer()
            .renderStatic(
               new ItemStack((ItemLike)ModContent.FLYING_SWORD.get()),
               ItemDisplayContext.FIXED,
               var0.getPackedLight(),
               OverlayTexture.NO_OVERLAY,
               var2,
               var0.getMultiBufferSource(),
               var1.level(),
               var1.getId()
            );
         var2.popPose();
      }
   }
}
