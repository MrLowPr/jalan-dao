package com.mrlowpr.jalandao.combat.duel;

import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.npc.NpcKind;

/**
 * Aturan, hadiah, dan hukuman satu duel. Dihitung di server dan ditampilkan ke pemain
 * sebelum ia menyetujui.
 */
public record DuelTerms(int seconds, int yieldPercent, boolean rewardAvailable, int rewardProgress, int rewardStones,
                        int penaltyProgress, int penaltyStones, int cooldownSeconds) {
    public static final int SECONDS = 120;
    public static final int COOLDOWN_SECONDS = 300;
    public static final double PENALTY_FRACTION = 0.05;
    private static final long DAY = 24000;
    private static final String BAN = "duel_ban";

    public static DuelTerms of(CultivationData data, NpcKind kind, long now) {
        int rank = kind.realm.ordinal() + 1;
        long next = data.npc.getLong("duel_" + kind.id);
        boolean available = !(next > now && next - now <= DAY);
        int lose = (int) Math.min(data.progress, Math.round(data.needed() * PENALTY_FRACTION));
        return new DuelTerms(SECONDS, 30, available, 60 * rank * rank, rank, lose, rank, COOLDOWN_SECONDS);
    }

    /** Sisa jeda tantangan dalam detik setelah kalah. */
    public static int banSeconds(CultivationData data, long now) {
        long until = data.npc.getLong(BAN);
        long left = until - now;
        return left > 0 && left <= COOLDOWN_SECONDS * 20L ? (int) Math.ceil(left / 20.0) : 0;
    }

    /** Mengurangi kultivasi dan memasang jeda; batu spirit diambil pemanggil dari inventaris. */
    public void punish(CultivationData data, long now) {
        data.progress = Math.max(0, data.progress - penaltyProgress);
        data.npc.putLong(BAN, now + cooldownSeconds * 20L);
    }
}
