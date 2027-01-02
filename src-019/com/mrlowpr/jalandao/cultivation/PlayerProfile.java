package com.mrlowpr.jalandao.cultivation;

import com.mrlowpr.jalandao.network.Net;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public record PlayerProfile(PlayerProfile.Title title, PlayerProfile.Job job) {
   public static PlayerProfile from(CultivationData var0) {
      if (var0.markCount() >= 3) {
         return new PlayerProfile(PlayerProfile.Title.BEAST_CONQUEROR, PlayerProfile.Job.BEAST_HUNTER);
      } else if (var0.perfectBrews >= 8) {
         return new PlayerProfile(PlayerProfile.Title.PILL_ADEPT, PlayerProfile.Job.ALCHEMIST);
      } else if (var0.contractsCompleted >= 4) {
         return new PlayerProfile(PlayerProfile.Title.CONTRACTOR, PlayerProfile.Job.ADVENTURER);
      } else if (var0.markCount() > 0) {
         return new PlayerProfile(PlayerProfile.Title.NONE, PlayerProfile.Job.BEAST_HUNTER);
      } else if (var0.perfectBrews > 0) {
         return new PlayerProfile(PlayerProfile.Title.NONE, PlayerProfile.Job.ALCHEMIST);
      } else {
         return var0.contractsCompleted > 0
            ? new PlayerProfile(PlayerProfile.Title.NONE, PlayerProfile.Job.ADVENTURER)
            : new PlayerProfile(PlayerProfile.Title.NONE, PlayerProfile.Job.NONE);
      }
   }

   public static void recordContract(ServerPlayer var0, CultivationData var1) {
      if (var1.contractsCompleted < 4) {
         PlayerProfile var2 = from(var1);
         var1.contractsCompleted++;
         announceChange(var0, var1, var2);
      }
   }

   public static void recordPerfectBrew(ServerPlayer var0) {
      CultivationData var1 = CultivationData.get(var0);
      if (var1.perfectBrews < 8) {
         PlayerProfile var2 = from(var1);
         var1.perfectBrews++;
         Cultivation.commit(var0, var1);
         announceChange(var0, var1, var2);
      }
   }

   public static void announceChange(ServerPlayer var0, CultivationData var1, PlayerProfile var2) {
      PlayerProfile var3 = from(var1);
      if (!var3.equals(var2)) {
         Net.name(var0, var1);
      }

      if (var3.title != var2.title) {
         Cultivation.say(var0, ChatFormatting.GOLD, "message.jalandao.title_earned", var3.title.label());
      }
   }

   public static enum Job {
      NONE,
      ADVENTURER,
      ALCHEMIST,
      BEAST_HUNTER;

      public Component label() {
         return Component.translatable("job.jalandao." + this.name().toLowerCase(Locale.ROOT));
      }
   }

   public static enum Title {
      NONE(0, ChatFormatting.GRAY),
      CONTRACTOR(3, ChatFormatting.GREEN),
      PILL_ADEPT(6, ChatFormatting.AQUA),
      BEAST_CONQUEROR(9, ChatFormatting.LIGHT_PURPLE);

      private final int bonus;
      private final ChatFormatting color;

      private Title(int var3, ChatFormatting var4) {
         this.bonus = var3;
         this.color = var4;
      }

      public int bonus() {
         return this.bonus;
      }

      public double meditationMultiplier() {
         return 1.0 + (double)this.bonus / 100.0;
      }

      public Component label() {
         return Component.translatable("title.jalandao." + this.name().toLowerCase(Locale.ROOT)).withStyle(this.color);
      }
   }
}
