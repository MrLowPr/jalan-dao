package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.CultivationEvents;
import com.mrlowpr.jalandao.cultivation.PlayerProfile;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.path.SectDuties;
import com.mrlowpr.jalandao.quest.QuestBoard;
import com.mrlowpr.jalandao.registry.ModContent;
import java.util.ArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public final class NpcInteraction {
   public static final long DAY = 24000L;

   private NpcInteraction() {
   }

   public static void open(ServerPlayer var0, CultivatorEntity var1) {
      CultivationData var2 = CultivationData.get(var0);
      NpcKind var3 = var1.kind();
      NpcQuests.Quest var4 = NpcQuests.current(var2, var3);
      int var5 = var4 != null && var4.item() != null ? count(var0, var4.item().get()) : 0;
      NpcQuests.Status var6 = NpcQuests.status(var2, var3, var0.level().getGameTime(), var5);
      int var7 = var4 == null ? 0 : (var4.type() == NpcQuests.Type.DELIVER ? Math.min(var5, var4.count()) : NpcQuests.count(var2, var3));
      Net.dialog(
         var0,
         new Net.DialogPacket(
            var1.getId(), var3.ordinal(), var1.getRandom().nextInt(3), var6.ordinal(), NpcQuests.step(var2, var3), var7, var4 == null ? 0 : var4.count()
         )
      );
   }

   public static void act(ServerPlayer var0, int var1, NpcKind.Cap var2) {
      if (var0.level().getEntity(var1) instanceof CultivatorEntity var4 && var4.isAlive() && !(var4.distanceToSqr(var0) > 64.0)) {
         NpcKind var5 = var4.kind();
         if (var5.can(var2) && !var5.hostile() && !var4.isDueling() && var4.getTarget() != var0) {
            switch (var2) {
               case TRADE:
                  if (var4.getTradingPlayer() != null && var4.getTradingPlayer() != var0) {
                     return;
                  }

                  var4.setTradingPlayer(var0);
                  var4.openTradingScreen(var0, var4.getDisplayName(), 1);
                  break;
               case QUEST:
                  quest(var0, var4);
                  break;
               case DUEL:
                  DuelManager.offer(var0, var4);
                  break;
               case TEACH:
                  teach(var0, var4);
                  break;
               case HEAL:
                  heal(var0, var4);
            }

            return;
         }

         return;
      }
   }

   private static void quest(ServerPlayer var0, CultivatorEntity var1) {
      CultivationData var2 = CultivationData.get(var0);
      NpcKind var3 = var1.kind();
      NpcQuests.Quest var4 = NpcQuests.current(var2, var3);
      if (var4 != null) {
         long var5 = var0.level().getGameTime();
         int var7 = var4.item() == null ? 0 : count(var0, var4.item().get());
         NpcQuests.Status var8 = NpcQuests.status(var2, var3, var5, var7);
         if (var8 == NpcQuests.Status.AVAILABLE) {
            NpcQuests.accept(var2, var3);
            Cultivation.say(var0, ChatFormatting.AQUA, "message.jalandao.quest.accept", var1.getDisplayName());
         } else if (var8 == NpcQuests.Status.READY) {
            if (var4.item() != null && !take(var0, var4.item().get(), var4.count())) {
               return;
            }

            NpcQuests.complete(var2, var3, var5);
            PlayerProfile.recordContract(var0, var2);

            for (ItemStack var10 : new ArrayList<>(var4.reward().get())) {
               give(var0, var10);
            }

            Cultivation.say(var0, ChatFormatting.GREEN, "message.jalandao.quest.done", var4.progress());
         }

         Cultivation.commit(var0, var2);
         open(var0, var1);
      }
   }

   private static void teach(ServerPlayer var0, CultivatorEntity var1) {
      CultivationData var2 = CultivationData.get(var0);
      NpcKind var3 = var1.kind();
      if (var2.realm.ordinal() >= var3.realm.ordinal()) {
         Cultivation.say(var0, ChatFormatting.GRAY, "message.jalandao.teach.equal");
      } else {
         long var4 = var0.level().getGameTime();
         String var6 = "teach_" + var3.id;
         boolean var7 = var3 == NpcKind.LELUHUR;
         if (var7 ? !var2.npc.getBoolean(var6) : !waiting(var2, var6, var4)) {
            int var8 = var7 ? 0 : (var3 == NpcKind.PERTAPA ? 16 : 8);
            if (var8 > 0 && !take(var0, NpcKind.currency(), var8)) {
               Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.npc.no_money", var8);
            } else {
               if (var7) {
                  var2.npc.putBoolean(var6, true);
                  var2.insight = 0.5;
                  var2.addProgress((double)var2.needed());
                  give(var0, new ItemStack((ItemLike)ModContent.MARROW_PILL.get()));
               } else {
                  var2.npc.putLong(var6, var4 + 24000L);
                  var2.insight = Math.min(0.5, var2.insight + (var3 == NpcKind.PERTAPA ? 0.15 : 0.1));
                  var2.addProgress(var3 == NpcKind.PERTAPA ? 500.0 : 100.0);
               }

               Cultivation.say(var0, ChatFormatting.GREEN, "message.jalandao.teach.done", var1.getDisplayName());
               Cultivation.commit(var0, var2);
            }
         } else {
            Cultivation.say(var0, ChatFormatting.GRAY, "message.jalandao.teach.later");
         }
      }
   }

   private static void heal(ServerPlayer var0, CultivatorEntity var1) {
      CultivationData var2 = CultivationData.get(var0);
      int var3 = var2.realm.ordinal() == 0 ? 0 : 10;
      if (var3 > 0 && !take(var0, NpcKind.coin(), var3)) {
         Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.npc.no_coin", var3);
      } else {
         var0.setHealth(var0.getMaxHealth());
         var0.getActiveEffects()
            .stream()
            .<MobEffect>map(MobEffectInstance::getEffect)
            .filter(var0x -> var0x.getCategory() == MobEffectCategory.HARMFUL)
            .toList()
            .forEach(var0::removeEffect);
         Cultivation.say(var0, ChatFormatting.GREEN, "message.jalandao.heal.done", var1.getDisplayName());
      }
   }

   public static void duelWon(ServerPlayer var0, NpcKind var1) {
      CultivationData var2 = CultivationData.get(var0);
      Cultivation.say(var0, ChatFormatting.GOLD, "message.jalandao.duel.win", Component.translatable(var1.nameKey()));
      long var3 = var0.level().getGameTime();
      String var5 = "duel_" + var1.id;
      if (!waiting(var2, var5, var3)) {
         var2.npc.putLong(var5, var3 + 24000L);
         int var6 = var1.realm.ordinal() + 1;
         int var7 = 60 * var6 * var6;
         var2.addProgress((double)var7);
         var2.insight = Math.min(0.5, var2.insight + 0.05);
         give(var0, new ItemStack(NpcKind.currency(), var6));
         Cultivation.say(var0, ChatFormatting.GREEN, "message.jalandao.duel.reward", var7);
      }

      Cultivation.commit(var0, var2);
   }

   public static void slainHostile(ServerPlayer var0, CultivatorEntity var1) {
      CultivationData var2 = CultivationData.get(var0);
      var2.addProgress(CultivationEvents.killProgress(var2, (double)var1.getMaxHealth() * 1.5));
      SectDuties.onKill(var2, var0.level().getGameTime());
      NpcQuests.onKill(var2);
      QuestBoard.onKill(var0);
      Cultivation.commit(var0, var2);
   }

   private static boolean waiting(CultivationData var0, String var1, long var2) {
      long var4 = var0.npc.getLong(var1);
      return var4 > var2 && var4 - var2 <= 24000L;
   }

   public static int count(ServerPlayer var0, Item var1) {
      return var0.getInventory().countItem(var1);
   }

   public static boolean take(ServerPlayer var0, Item var1, int var2) {
      if (var0.getAbilities().instabuild) {
         return true;
      } else if (count(var0, var1) < var2) {
         return false;
      } else {
         Inventory var3 = var0.getInventory();

         for (int var4 = 0; var4 < var3.getContainerSize() && var2 > 0; var4++) {
            ItemStack var5 = var3.getItem(var4);
            if (var5.is(var1)) {
               int var6 = Math.min(var2, var5.getCount());
               var5.shrink(var6);
               var2 -= var6;
            }
         }

         return true;
      }
   }

   private static void give(ServerPlayer var0, ItemStack var1) {
      if (!var0.getInventory().add(var1)) {
         var0.drop(var1, false);
      }
   }
}
