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
   public static void tick(ServerTickEvent var0) {
      if (var0.phase == Phase.END) {
         DuelManager.tick(var0.getServer());
      }
   }

   @SubscribeEvent
   public static void login(PlayerLoggedInEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         DuelManager.onLogin(var1);
      }
   }

   @SubscribeEvent
   public static void logout(PlayerLoggedOutEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         DuelManager.onLogout(var1);
      }
   }

   @SubscribeEvent
   public static void started(ServerStartedEvent var0) {
      DuelManager.onServerStarted(var0.getServer());
   }

   @SubscribeEvent
   public static void stopping(ServerStoppingEvent var0) {
      DuelManager.onServerStopping(var0.getServer());
   }

   @SubscribeEvent
   public static void join(EntityJoinLevelEvent var0) {
      if (var0.loadedFromDisk() && var0.getLevel().dimension() == Arena.DIMENSION && var0.getEntity().getTags().contains("jalandao_arena")) {
         var0.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void attack(LivingAttackEvent var0) {
      if (!(var0.getEntity() instanceof ServerPlayer var1) || !DuelManager.fighting(var1)) {
         return;
      }

      if (!var0.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         if (!DuelManager.inFight(var1.getUUID()) || !DuelManager.isFighterOf(var1.getUUID(), var0.getSource().getEntity())) {
            var0.setCanceled(true);
         }
      }
   }

   private static boolean forbidden(ItemStack var0) {
      return var0.getItem() instanceof PillItem || var0.getItem() instanceof PotionItem || var0.getItem() instanceof EnderpearlItem || var0.isEdible();
   }

   private static void refuse(Player var0) {
      if (var0 instanceof ServerPlayer var1) {
         Cultivation.say(var1, ChatFormatting.RED, "message.jalandao.duel.forbidden");
      }
   }

   @SubscribeEvent
   public static void useItem(RightClickItem var0) {
      if (!var0.getLevel().isClientSide && DuelManager.fighting(var0.getEntity()) && forbidden(var0.getItemStack())) {
         var0.setCanceled(true);
         refuse(var0.getEntity());
      }
   }

   @SubscribeEvent
   public static void eat(Start var0) {
      if (var0.getEntity() instanceof ServerPlayer var1 && DuelManager.fighting(var1) && forbidden(var0.getItem())) {
         var0.setCanceled(true);
         refuse(var1);
      }
   }

   @SubscribeEvent
   public static void commands(RegisterCommandsEvent var0) {
      var0.getDispatcher()
         .register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("duel")
                     .then(Commands.literal("tonton").then(Commands.argument("pemain", StringArgumentType.word()).executes(var0x -> {
                        ServerPlayer var1 = ((CommandSourceStack)var0x.getSource()).getPlayerOrException();
                        ServerPlayer var2 = var1.server.getPlayerList().getPlayerByName(StringArgumentType.getString(var0x, "pemain"));
                        if (var2 != null && DuelManager.watch(var1, var2)) {
                           return 1;
                        } else {
                           Cultivation.say(var1, ChatFormatting.RED, "message.jalandao.duel.cannot_watch");
                           return 0;
                        }
                     }))))
                  .then(Commands.literal("keluar").executes(var0x -> {
                     ServerPlayer var1 = ((CommandSourceStack)var0x.getSource()).getPlayerOrException();
                     return DuelManager.leave(var1.server, var1.getUUID(), true) ? 1 : 0;
                  })))
               .then(Commands.literal("menyerah").executes(var0x -> DuelManager.surrender(((CommandSourceStack)var0x.getSource()).getPlayerOrException()) ? 1 : 0))
         );
   }
}
