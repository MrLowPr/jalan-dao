package com.mrlowpr.jalandao.boss;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.PlayerProfile;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class BossRewards {
   private BossRewards() {
   }

   public static boolean apply(CultivationData var0, BossKind var1) {
      var0.addProgress((double)var1.progress);
      var0.insight = Math.min(0.5, var0.insight + 0.15);
      boolean var2 = (var0.bossMarks & var1.bit()) == 0;
      var0.bossMarks = var0.bossMarks | var1.bit();
      return var2;
   }

   public static void grant(ServerPlayer var0, BossKind var1) {
      CultivationData var2 = CultivationData.get(var0);
      PlayerProfile var3 = PlayerProfile.from(var2);
      boolean var4 = apply(var2, var1);
      PlayerProfile.announceChange(var0, var2, var3);
      Cultivation.applyAttributes(var0, var2);
      Cultivation.say(var0, ChatFormatting.GREEN, "message.jalandao.boss.reward", var1.progress);
      if (var4) {
         var0.setHealth(var0.getMaxHealth());
         Cultivation.say(var0, ChatFormatting.GOLD, "message.jalandao.boss.mark", Component.translatable(var1.nameKey()));
      }

      Cultivation.commit(var0, var2);
   }
}
