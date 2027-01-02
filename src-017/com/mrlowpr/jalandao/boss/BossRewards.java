package com.mrlowpr.jalandao.boss;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class BossRewards {
   private BossRewards() {
   }

   public static boolean apply(CultivationData data, BossKind kind) {
      data.addProgress((double)kind.progress);
      data.insight = Math.min(0.5, data.insight + 0.15);
      boolean first = (data.bossMarks & kind.bit()) == 0;
      data.bossMarks = data.bossMarks | kind.bit();
      return first;
   }

   public static void grant(ServerPlayer player, BossKind kind) {
      CultivationData data = CultivationData.get(player);
      boolean first = apply(data, kind);
      Cultivation.applyAttributes(player, data);
      Cultivation.say(player, ChatFormatting.GREEN, "message.jalandao.boss.reward", kind.progress);
      if (first) {
         player.setHealth(player.getMaxHealth());
         Cultivation.say(player, ChatFormatting.GOLD, "message.jalandao.boss.mark", Component.translatable(kind.nameKey()));
      }

      Cultivation.commit(player, data);
   }
}
