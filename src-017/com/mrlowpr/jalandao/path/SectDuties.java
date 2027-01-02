package com.mrlowpr.jalandao.path;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.npc.NpcInteraction;
import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public final class SectDuties {
   public static final long DAY = 24000L;
   private static final int GRACE_DAYS = 3;
   private static final int CONTRIBUTION = 10;

   private SectDuties() {
   }

   public static long day(long gameTime) {
      return gameTime / 24000L;
   }

   public static SectDuties.Rank rank(int contribution) {
      return contribution >= 100 ? SectDuties.Rank.ELDER : (contribution >= 30 ? SectDuties.Rank.INNER : SectDuties.Rank.OUTER);
   }

   public static SectDuties.Duty duty(long day, boolean peaceful) {
      SectDuties.Duty duty = SectDuties.Duty.values()[(int)Math.floorMod(day, (long)SectDuties.Duty.values().length)];
      return duty == SectDuties.Duty.HUNT && peaceful ? SectDuties.Duty.OFFER : duty;
   }

   public static Item item(SectDuties.Duty duty) {
      return switch (duty) {
         case HUNT -> null;
         case OFFER -> (Item)ModContent.SPIRIT_STONE.get();
         case GATHER -> ((Block)ModContent.SPIRIT_GRASS.get()).asItem();
      };
   }

   public static boolean suspended(CultivationData data, long gameTime) {
      return data.sect != Sect.NONE && day(gameTime) - data.dutyDoneDay > 3L;
   }

   public static boolean doneToday(CultivationData data, long gameTime) {
      return data.dutyDoneDay == day(gameTime) && data.dutyDay == day(gameTime);
   }

   public static int progress(CultivationData data, long gameTime) {
      return data.dutyDay == day(gameTime) ? data.dutyProgress : 0;
   }

   public static double meditationBonus(CultivationData data, long gameTime) {
      if (data.sect != Sect.NONE && !suspended(data, gameTime)) {
         return switch (rank(data.contribution)) {
            case OUTER -> 1.25;
            case INNER -> 1.35;
            case ELDER -> 1.5;
         };
      } else {
         return 1.0;
      }
   }

   public static void join(CultivationData data, Sect sect, long gameTime) {
      data.sect = sect;
      data.contribution = 0;
      data.dutyProgress = 0;
      data.dutyDay = -1L;
      data.dutyDoneDay = day(gameTime);
      data.stipendDay = -1L;
   }

   private static void startDay(CultivationData data, long gameTime) {
      if (data.dutyDay != day(gameTime)) {
         data.dutyDay = day(gameTime);
         data.dutyProgress = 0;
      }
   }

   public static void onKill(CultivationData data, long gameTime) {
      if (data.sect != Sect.NONE && duty(day(gameTime), false) == SectDuties.Duty.HUNT) {
         startDay(data, gameTime);
         if (data.dutyProgress < SectDuties.Duty.HUNT.count) {
            data.dutyProgress++;
         }
      }
   }

   public static boolean complete(CultivationData data, SectDuties.Duty duty, int have, long gameTime) {
      if (data.sect != Sect.NONE && !doneToday(data, gameTime)) {
         startDay(data, gameTime);
         if ((duty == SectDuties.Duty.HUNT ? data.dutyProgress : have) < duty.count) {
            return false;
         } else {
            data.dutyProgress = duty.count;
            data.dutyDoneDay = day(gameTime);
            data.contribution += 10;
            return true;
         }
      } else {
         return false;
      }
   }

   public static void submit(ServerPlayer player) {
      CultivationData data = CultivationData.get(player);
      long now = player.level().getGameTime();
      if (data.sect != Sect.NONE) {
         if (doneToday(data, now)) {
            Cultivation.say(player, ChatFormatting.GRAY, "message.jalandao.sect.done_already");
         } else {
            SectDuties.Duty duty = duty(day(now), player.level().getDifficulty() == Difficulty.PEACEFUL);
            Item item = item(duty);
            int have = item == null ? 0 : (player.getAbilities().instabuild ? duty.count : NpcInteraction.count(player, item));
            SectDuties.Rank before = rank(data.contribution);
            if (!complete(data, duty, have, now)) {
               Cultivation.say(player, ChatFormatting.RED, "message.jalandao.sect.not_ready");
            } else {
               if (item != null) {
                  NpcInteraction.take(player, item, duty.count);
               }

               Cultivation.say(player, ChatFormatting.GREEN, "message.jalandao.sect.done", 10);
               SectDuties.Rank after = rank(data.contribution);
               if (after != before) {
                  Cultivation.say(player, ChatFormatting.GOLD, "message.jalandao.sect.promoted", Component.translatable("rank.jalandao." + after.ordinal()));
                  give(player, new ItemStack((ItemLike)(after == SectDuties.Rank.INNER ? ModContent.FOUNDATION_PILL : ModContent.GOLDEN_CORE_PILL).get()));
               }

               Cultivation.commit(player, data);
            }
         }
      }
   }

   public static void stipend(ServerPlayer player) {
      CultivationData data = CultivationData.get(player);
      long now = player.level().getGameTime();
      if (data.sect != Sect.NONE) {
         if (suspended(data, now)) {
            Cultivation.say(player, ChatFormatting.RED, "message.jalandao.sect.suspended");
         } else if (data.stipendDay == day(now)) {
            Cultivation.say(player, ChatFormatting.GRAY, "message.jalandao.sect.stipend_taken");
         } else {
            data.stipendDay = day(now);
            int factor = rank(data.contribution).ordinal() + 1;
            give(player, new ItemStack((ItemLike)ModContent.QI_PILL.get(), factor));
            give(player, new ItemStack((ItemLike)ModContent.SPIRIT_STONE.get(), 2 * factor));
            Cultivation.say(player, ChatFormatting.GREEN, "message.jalandao.sect.stipend");
            Cultivation.commit(player, data);
         }
      }
   }

   private static void give(ServerPlayer player, ItemStack stack) {
      if (!player.getInventory().add(stack)) {
         player.drop(stack, false);
      }
   }

   public static enum Duty {
      HUNT(5),
      OFFER(4),
      GATHER(3);

      public final int count;

      private Duty(int count) {
         this.count = count;
      }
   }

   public static enum Rank {
      OUTER,
      INNER,
      ELDER;
   }
}
