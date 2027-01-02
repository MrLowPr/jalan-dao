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

   public static long day(long var0) {
      return var0 / 24000L;
   }

   public static SectDuties.Rank rank(int var0) {
      return var0 >= 100 ? SectDuties.Rank.ELDER : (var0 >= 30 ? SectDuties.Rank.INNER : SectDuties.Rank.OUTER);
   }

   public static SectDuties.Duty duty(long var0, boolean var2) {
      SectDuties.Duty var3 = SectDuties.Duty.values()[(int)Math.floorMod(var0, (long)SectDuties.Duty.values().length)];
      return var3 == SectDuties.Duty.HUNT && var2 ? SectDuties.Duty.OFFER : var3;
   }

   public static Item item(SectDuties.Duty var0) {
      return switch (var0) {
         case HUNT -> null;
         case OFFER -> (Item)ModContent.SPIRIT_STONE.get();
         case GATHER -> ((Block)ModContent.SPIRIT_GRASS.get()).asItem();
      };
   }

   public static boolean suspended(CultivationData var0, long var1) {
      return var0.sect != Sect.NONE && day(var1) - var0.dutyDoneDay > 3L;
   }

   public static boolean doneToday(CultivationData var0, long var1) {
      return var0.dutyDoneDay == day(var1) && var0.dutyDay == day(var1);
   }

   public static int progress(CultivationData var0, long var1) {
      return var0.dutyDay == day(var1) ? var0.dutyProgress : 0;
   }

   public static double meditationBonus(CultivationData var0, long var1) {
      if (var0.sect != Sect.NONE && !suspended(var0, var1)) {
         return switch (rank(var0.contribution)) {
            case OUTER -> 1.25;
            case INNER -> 1.35;
            case ELDER -> 1.5;
         };
      } else {
         return 1.0;
      }
   }

   public static void join(CultivationData var0, Sect var1, long var2) {
      var0.sect = var1;
      var0.contribution = 0;
      var0.dutyProgress = 0;
      var0.dutyDay = -1L;
      var0.dutyDoneDay = day(var2);
      var0.stipendDay = -1L;
   }

   private static void startDay(CultivationData var0, long var1) {
      if (var0.dutyDay != day(var1)) {
         var0.dutyDay = day(var1);
         var0.dutyProgress = 0;
      }
   }

   public static void onKill(CultivationData var0, long var1) {
      if (var0.sect != Sect.NONE && duty(day(var1), false) == SectDuties.Duty.HUNT) {
         startDay(var0, var1);
         if (var0.dutyProgress < SectDuties.Duty.HUNT.count) {
            var0.dutyProgress++;
         }
      }
   }

   public static boolean complete(CultivationData var0, SectDuties.Duty var1, int var2, long var3) {
      if (var0.sect != Sect.NONE && !doneToday(var0, var3)) {
         startDay(var0, var3);
         if ((var1 == SectDuties.Duty.HUNT ? var0.dutyProgress : var2) < var1.count) {
            return false;
         } else {
            var0.dutyProgress = var1.count;
            var0.dutyDoneDay = day(var3);
            var0.contribution += 10;
            return true;
         }
      } else {
         return false;
      }
   }

   public static void submit(ServerPlayer var0) {
      CultivationData var1 = CultivationData.get(var0);
      long var2 = var0.level().getGameTime();
      if (var1.sect != Sect.NONE) {
         if (doneToday(var1, var2)) {
            Cultivation.say(var0, ChatFormatting.GRAY, "message.jalandao.sect.done_already");
         } else {
            SectDuties.Duty var4 = duty(day(var2), var0.level().getDifficulty() == Difficulty.PEACEFUL);
            Item var5 = item(var4);
            int var6 = var5 == null ? 0 : (var0.getAbilities().instabuild ? var4.count : NpcInteraction.count(var0, var5));
            SectDuties.Rank var7 = rank(var1.contribution);
            if (!complete(var1, var4, var6, var2)) {
               Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.sect.not_ready");
            } else {
               if (var5 != null) {
                  NpcInteraction.take(var0, var5, var4.count);
               }

               Cultivation.say(var0, ChatFormatting.GREEN, "message.jalandao.sect.done", 10);
               SectDuties.Rank var8 = rank(var1.contribution);
               if (var8 != var7) {
                  Cultivation.say(var0, ChatFormatting.GOLD, "message.jalandao.sect.promoted", Component.translatable("rank.jalandao." + var8.ordinal()));
                  give(var0, new ItemStack((ItemLike)(var8 == SectDuties.Rank.INNER ? ModContent.FOUNDATION_PILL : ModContent.GOLDEN_CORE_PILL).get()));
               }

               Cultivation.commit(var0, var1);
            }
         }
      }
   }

   public static void stipend(ServerPlayer var0) {
      CultivationData var1 = CultivationData.get(var0);
      long var2 = var0.level().getGameTime();
      if (var1.sect != Sect.NONE) {
         if (suspended(var1, var2)) {
            Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.sect.suspended");
         } else if (var1.stipendDay == day(var2)) {
            Cultivation.say(var0, ChatFormatting.GRAY, "message.jalandao.sect.stipend_taken");
         } else {
            var1.stipendDay = day(var2);
            int var4 = rank(var1.contribution).ordinal() + 1;
            give(var0, new ItemStack((ItemLike)ModContent.QI_PILL.get(), var4));
            give(var0, new ItemStack((ItemLike)ModContent.SPIRIT_STONE.get(), 2 * var4));
            Cultivation.say(var0, ChatFormatting.GREEN, "message.jalandao.sect.stipend");
            Cultivation.commit(var0, var1);
         }
      }
   }

   private static void give(ServerPlayer var0, ItemStack var1) {
      if (!var0.getInventory().add(var1)) {
         var0.drop(var1, false);
      }
   }

   public static enum Duty {
      HUNT(5),
      OFFER(4),
      GATHER(3);

      public final int count;

      private Duty(int var3) {
         this.count = var3;
      }
   }

   public static enum Rank {
      OUTER,
      INNER,
      ELDER;
   }
}
