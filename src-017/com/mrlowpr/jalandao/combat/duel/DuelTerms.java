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

   public static DuelTerms of(CultivationData data, NpcKind kind, long now) {
      int rank = kind.realm.ordinal() + 1;
      long next = data.npc.getLong("duel_" + kind.id);
      boolean available = next <= now || next - now > 24000L;
      int lose = (int)Math.min(data.progress, (double)Math.round((double)data.needed() * 0.05));
      return new DuelTerms(120, 30, available, 60 * rank * rank, rank, lose, rank, 300);
   }

   public static int banSeconds(CultivationData data, long now) {
      long until = data.npc.getLong("duel_ban");
      long left = until - now;
      return left > 0L && left <= 6000L ? (int)Math.ceil((double)left / 20.0) : 0;
   }

   public void punish(CultivationData data, long now) {
      data.progress = Math.max(0.0, data.progress - (double)this.penaltyProgress);
      data.npc.putLong("duel_ban", now + (long)this.cooldownSeconds * 20L);
   }
}
