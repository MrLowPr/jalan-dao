package com.mrlowpr.jalandao.combat.duel;

import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.npc.NpcKind;

public record DuelTerms(
   int seconds, int yieldPercent, boolean rewardAvailable, int rewardProgress, int rewardStones, int penaltyProgress, int penaltyStones, int cooldownSeconds
) {
   public static final int SECONDS = 120;
   public static final int COOLDOWN_SECONDS = 300;
   public static final double PENALTY_FRACTION = 0.05;
   private static final long DAY = 24000L;
   private static final String BAN = "duel_ban";

   public static DuelTerms of(CultivationData var0, NpcKind var1, long var2) {
      int var4 = var1.realm.ordinal() + 1;
      long var5 = var0.npc.getLong("duel_" + var1.id);
      boolean var7 = var5 <= var2 || var5 - var2 > 24000L;
      int var8 = (int)Math.min(var0.progress, (double)Math.round((double)var0.needed() * 0.05));
      return new DuelTerms(120, 30, var7, 60 * var4 * var4, var4, var8, var4, 300);
   }

   public static int banSeconds(CultivationData var0, long var1) {
      long var3 = var0.npc.getLong("duel_ban");
      long var5 = var3 - var1;
      return var5 > 0L && var5 <= 6000L ? (int)Math.ceil((double)var5 / 20.0) : 0;
   }

   public void punish(CultivationData var1, long var2) {
      var1.progress = Math.max(0.0, var1.progress - (double)this.penaltyProgress);
      var1.npc.putLong("duel_ban", var2 + (long)this.cooldownSeconds * 20L);
   }
}
