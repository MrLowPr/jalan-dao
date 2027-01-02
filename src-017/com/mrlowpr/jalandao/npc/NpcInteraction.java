package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.CultivationEvents;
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

   public static void open(ServerPlayer player, CultivatorEntity npc) {
      CultivationData data = CultivationData.get(player);
      NpcKind kind = npc.kind();
      NpcQuests.Quest quest = NpcQuests.current(data, kind);
      int have = quest != null && quest.item() != null ? count(player, quest.item().get()) : 0;
      NpcQuests.Status status = NpcQuests.status(data, kind, player.level().getGameTime(), have);
      int progress = quest == null ? 0 : (quest.type() == NpcQuests.Type.DELIVER ? Math.min(have, quest.count()) : NpcQuests.count(data, kind));
      Net.dialog(
         player,
         new Net.DialogPacket(
            npc.getId(),
            kind.ordinal(),
            npc.getRandom().nextInt(3),
            status.ordinal(),
            NpcQuests.step(data, kind),
            progress,
            quest == null ? 0 : quest.count()
         )
      );
   }

   public static void act(ServerPlayer player, int entityId, NpcKind.Cap action) {
      if (player.level().getEntity(entityId) instanceof CultivatorEntity npc && npc.isAlive() && !(npc.distanceToSqr(player) > 64.0)) {
         NpcKind kind = npc.kind();
         if (kind.can(action) && !kind.hostile() && !npc.isDueling() && npc.getTarget() != player) {
            switch (action) {
               case TRADE:
                  if (npc.getTradingPlayer() != null && npc.getTradingPlayer() != player) {
                     return;
                  }

                  npc.setTradingPlayer(player);
                  npc.openTradingScreen(player, npc.getDisplayName(), 1);
                  break;
               case QUEST:
                  quest(player, npc);
                  break;
               case DUEL:
                  DuelManager.offer(player, npc);
                  break;
               case TEACH:
                  teach(player, npc);
                  break;
               case HEAL:
                  heal(player, npc);
            }

            return;
         }

         return;
      }
   }

   private static void quest(ServerPlayer player, CultivatorEntity npc) {
      CultivationData data = CultivationData.get(player);
      NpcKind kind = npc.kind();
      NpcQuests.Quest quest = NpcQuests.current(data, kind);
      if (quest != null) {
         long now = player.level().getGameTime();
         int have = quest.item() == null ? 0 : count(player, quest.item().get());
         NpcQuests.Status status = NpcQuests.status(data, kind, now, have);
         if (status == NpcQuests.Status.AVAILABLE) {
            NpcQuests.accept(data, kind);
            Cultivation.say(player, ChatFormatting.AQUA, "message.jalandao.quest.accept", npc.getDisplayName());
         } else if (status == NpcQuests.Status.READY) {
            if (quest.item() != null && !take(player, quest.item().get(), quest.count())) {
               return;
            }

            NpcQuests.complete(data, kind, now);

            for (ItemStack reward : new ArrayList<>(quest.reward().get())) {
               give(player, reward);
            }

            Cultivation.say(player, ChatFormatting.GREEN, "message.jalandao.quest.done", quest.progress());
         }

         Cultivation.commit(player, data);
         open(player, npc);
      }
   }

   private static void teach(ServerPlayer player, CultivatorEntity npc) {
      CultivationData data = CultivationData.get(player);
      NpcKind kind = npc.kind();
      if (data.realm.ordinal() >= kind.realm.ordinal()) {
         Cultivation.say(player, ChatFormatting.GRAY, "message.jalandao.teach.equal");
      } else {
         long now = player.level().getGameTime();
         String key = "teach_" + kind.id;
         boolean ancestor = kind == NpcKind.LELUHUR;
         if (ancestor ? !data.npc.getBoolean(key) : !waiting(data, key, now)) {
            int price = ancestor ? 0 : (kind == NpcKind.PERTAPA ? 16 : 8);
            if (price > 0 && !take(player, NpcKind.currency(), price)) {
               Cultivation.say(player, ChatFormatting.RED, "message.jalandao.npc.no_money", price);
            } else {
               if (ancestor) {
                  data.npc.putBoolean(key, true);
                  data.insight = 0.5;
                  data.addProgress((double)data.needed());
                  give(player, new ItemStack((ItemLike)ModContent.MARROW_PILL.get()));
               } else {
                  data.npc.putLong(key, now + 24000L);
                  data.insight = Math.min(0.5, data.insight + (kind == NpcKind.PERTAPA ? 0.15 : 0.1));
                  data.addProgress(kind == NpcKind.PERTAPA ? 500.0 : 100.0);
               }

               Cultivation.say(player, ChatFormatting.GREEN, "message.jalandao.teach.done", npc.getDisplayName());
               Cultivation.commit(player, data);
            }
         } else {
            Cultivation.say(player, ChatFormatting.GRAY, "message.jalandao.teach.later");
         }
      }
   }

   private static void heal(ServerPlayer player, CultivatorEntity npc) {
      CultivationData data = CultivationData.get(player);
      int price = data.realm.ordinal() == 0 ? 0 : 10;
      if (price > 0 && !take(player, NpcKind.coin(), price)) {
         Cultivation.say(player, ChatFormatting.RED, "message.jalandao.npc.no_coin", price);
      } else {
         player.setHealth(player.getMaxHealth());
         player.getActiveEffects()
            .stream()
            .<MobEffect>map(MobEffectInstance::getEffect)
            .filter(e -> e.getCategory() == MobEffectCategory.HARMFUL)
            .toList()
            .forEach(player::removeEffect);
         Cultivation.say(player, ChatFormatting.GREEN, "message.jalandao.heal.done", npc.getDisplayName());
      }
   }

   public static void duelWon(ServerPlayer player, NpcKind kind) {
      CultivationData data = CultivationData.get(player);
      Cultivation.say(player, ChatFormatting.GOLD, "message.jalandao.duel.win", Component.translatable(kind.nameKey()));
      long now = player.level().getGameTime();
      String key = "duel_" + kind.id;
      if (!waiting(data, key, now)) {
         data.npc.putLong(key, now + 24000L);
         int rank = kind.realm.ordinal() + 1;
         int gain = 60 * rank * rank;
         data.addProgress((double)gain);
         data.insight = Math.min(0.5, data.insight + 0.05);
         give(player, new ItemStack(NpcKind.currency(), rank));
         Cultivation.say(player, ChatFormatting.GREEN, "message.jalandao.duel.reward", gain);
      }

      Cultivation.commit(player, data);
   }

   public static void slainHostile(ServerPlayer player, CultivatorEntity npc) {
      CultivationData data = CultivationData.get(player);
      data.addProgress(CultivationEvents.killProgress(data, (double)npc.getMaxHealth() * 1.5));
      SectDuties.onKill(data, player.level().getGameTime());
      NpcQuests.onKill(data);
      QuestBoard.onKill(player);
      Cultivation.commit(player, data);
   }

   private static boolean waiting(CultivationData data, String key, long now) {
      long next = data.npc.getLong(key);
      return next > now && next - now <= 24000L;
   }

   public static int count(ServerPlayer player, Item item) {
      return player.getInventory().countItem(item);
   }

   public static boolean take(ServerPlayer player, Item item, int amount) {
      if (player.getAbilities().instabuild) {
         return true;
      } else if (count(player, item) < amount) {
         return false;
      } else {
         Inventory inventory = player.getInventory();

         for (int i = 0; i < inventory.getContainerSize() && amount > 0; i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(item)) {
               int used = Math.min(amount, stack.getCount());
               stack.shrink(used);
               amount -= used;
            }
         }

         return true;
      }
   }

   private static void give(ServerPlayer player, ItemStack stack) {
      if (!player.getInventory().add(stack)) {
         player.drop(stack, false);
      }
   }
}
