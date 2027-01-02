package com.mrlowpr.jalandao.combat.duel;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.item.PillItem;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Start;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class DuelEvents {
   private DuelEvents() {
   }

   @SubscribeEvent
   public static void tick(ServerTickEvent event) {
      if (event.phase == Phase.END) {
         DuelManager.tick(event.getServer());
      }
   }

   @SubscribeEvent
   public static void login(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         DuelManager.onLogin(player);
      }
   }

   @SubscribeEvent
   public static void logout(PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         DuelManager.onLogout(player);
      }
   }

   @SubscribeEvent
   public static void started(ServerStartedEvent event) {
      DuelManager.onServerStarted(event.getServer());
   }

   @SubscribeEvent
   public static void stopping(ServerStoppingEvent event) {
      DuelManager.onServerStopping(event.getServer());
   }

   @SubscribeEvent
   public static void join(EntityJoinLevelEvent event) {
      if (event.loadedFromDisk() && event.getLevel().dimension() == Arena.DIMENSION && event.getEntity().getTags().contains("jalandao_arena")) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void attack(LivingAttackEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || !DuelManager.fighting(player)) {
         return;
      }

      if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         if (!DuelManager.inFight(player.getUUID()) || !DuelManager.isFighterOf(player.getUUID(), event.getSource().getEntity())) {
            event.setCanceled(true);
         }
      }
   }

   private static boolean forbidden(ItemStack stack) {
      return stack.getItem() instanceof PillItem || stack.getItem() instanceof PotionItem || stack.getItem() instanceof EnderpearlItem || stack.isEdible();
   }

   private static void refuse(Player player) {
      if (player instanceof ServerPlayer server) {
         Cultivation.say(server, ChatFormatting.RED, "message.jalandao.duel.forbidden");
      }
   }

   @SubscribeEvent
   public static void useItem(RightClickItem event) {
      if (!event.getLevel().isClientSide && DuelManager.fighting(event.getEntity()) && forbidden(event.getItemStack())) {
         event.setCanceled(true);
         refuse(event.getEntity());
      }
   }

   @SubscribeEvent
   public static void eat(Start event) {
      if (event.getEntity() instanceof ServerPlayer player && DuelManager.fighting(player) && forbidden(event.getItem())) {
         event.setCanceled(true);
         refuse(player);
      }
   }

   @SubscribeEvent
   public static void commands(RegisterCommandsEvent event) {
      event.getDispatcher()
         .register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("duel")
                     .then(Commands.literal("tonton").then(Commands.argument("pemain", StringArgumentType.word()).executes(c -> {
                        ServerPlayer viewer = ((CommandSourceStack)c.getSource()).getPlayerOrException();
                        ServerPlayer fighter = viewer.server.getPlayerList().getPlayerByName(StringArgumentType.getString(c, "pemain"));
                        if (fighter != null && DuelManager.watch(viewer, fighter)) {
                           return 1;
                        } else {
                           Cultivation.say(viewer, ChatFormatting.RED, "message.jalandao.duel.cannot_watch");
                           return 0;
                        }
                     }))))
                  .then(Commands.literal("keluar").executes(c -> {
                     ServerPlayer viewer = ((CommandSourceStack)c.getSource()).getPlayerOrException();
                     return DuelManager.leave(viewer.server, viewer.getUUID(), true) ? 1 : 0;
                  })))
               .then(Commands.literal("menyerah").executes(c -> DuelManager.surrender(((CommandSourceStack)c.getSource()).getPlayerOrException()) ? 1 : 0))
         );
   }
}
