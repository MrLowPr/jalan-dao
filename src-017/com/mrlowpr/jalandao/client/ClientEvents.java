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
   public static void tick(ClientTickEvent event) {
      if (event.phase == Phase.END && Minecraft.getInstance().player != null) {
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
   public static void displayName(NameFormat event) {
      String nick = ClientHooks.NAMES.get(event.getEntity().getUUID());
      if (nick != null && event.getEntity().level().isClientSide) {
         event.setDisplayname(Component.literal(nick));
      }
   }

   @SubscribeEvent
   public static void logout(LoggingOut event) {
      ClientHooks.clear();
      LOWERED.clear();
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void lower(Pre event) {
      int id = event.getEntity().getId();
      if (ClientHooks.MEDITATORS.contains(id)) {
         event.getPoseStack().pushPose();
         event.getPoseStack().translate(0.0, -0.52, 0.0);
         LOWERED.add(id);
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void raise(Post event) {
      if (LOWERED.remove(event.getEntity().getId())) {
         event.getPoseStack().popPose();
      }
   }

   @SubscribeEvent
   public static void renderSword(Post event) {
      Player player = event.getEntity();
      if (ClientHooks.SWORD_FLYERS.contains(player.getId())) {
         PoseStack pose = event.getPoseStack();
         pose.pushPose();
         float yaw = Mth.rotLerp(event.getPartialTick(), player.yBodyRotO, player.yBodyRot);
         pose.mulPose(Axis.YP.rotationDegrees(-yaw));
         pose.translate(0.0, -0.08, 0.0);
         pose.mulPose(Axis.XP.rotationDegrees(90.0F));
         pose.mulPose(Axis.ZP.rotationDegrees(-45.0F));
         pose.scale(2.2F, 2.2F, 2.2F);
         Minecraft.getInstance()
            .getItemRenderer()
            .renderStatic(
               new ItemStack((ItemLike)ModContent.FLYING_SWORD.get()),
               ItemDisplayContext.FIXED,
               event.getPackedLight(),
               OverlayTexture.NO_OVERLAY,
               pose,
               event.getMultiBufferSource(),
               player.level(),
               player.getId()
            );
         pose.popPose();
      }
   }
}
