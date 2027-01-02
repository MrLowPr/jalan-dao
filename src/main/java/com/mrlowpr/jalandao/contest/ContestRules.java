package com.mrlowpr.jalandao.contest;

import java.util.Random;

/** Aturan kompetisi sekte: jenis, tingkat hadiah, nilai saingan, dan peringkat. Murni Java. */
public final class ContestRules {
    public static final int RIVALS = 4;
    /** Jarak sasaran lomba lari. */
    public static final int RACE_MIN = 200;
    public static final int RACE_SPREAD = 101;

    public enum Type {
        PANEN("panen", 12000), BERBURU("berburu", 12000), MEMANCING("memancing", 12000), LARI("lari", 6000);

        public final String id;
        public final int ticks;

        Type(String id, int ticks) {
            this.id = id;
            this.ticks = ticks;
        }

        public static Type byId(String id) {
            for (Type type : values()) if (type.id.equals(id)) return type;
            return null;
        }
    }

    public enum Prize {
        BIASA("biasa", 60, 1.0), BAGUS("bagus", 25, 1.3), LANGKA("langka", 12, 1.6), FANTASTIS("fantastis", 3, 2.0);

        public final String id;
        public final int weight;
        /** Makin besar hadiahnya, makin kuat saingannya. */
        public final double strength;

        Prize(String id, int weight, double strength) {
            this.id = id;
            this.weight = weight;
            this.strength = strength;
        }

        /** @param roll 0 sampai 99 */
        public static Prize pick(int roll) {
            for (Prize prize : values()) {
                roll -= prize.weight;
                if (roll < 0) return prize;
            }
            return FANTASTIS;
        }
    }

    private ContestRules() {}

    /** Nilai akhir saingan; untuk lomba lari berupa waktu tempuh dalam tick. */
    public static int[] rivals(Type type, Prize prize, Random random) {
        int[] result = new int[RIVALS];
        for (int i = 0; i < RIVALS; i++) {
            result[i] = switch (type) {
                case PANEN -> (int) Math.round((2 + random.nextInt(5)) * prize.strength);
                case BERBURU -> (int) Math.round((3 + random.nextInt(6)) * prize.strength);
                case MEMANCING -> (int) Math.round((2 + random.nextInt(4)) * prize.strength);
                // 35 sampai 75 detik, lebih cepat untuk hadiah besar
                case LARI -> (int) Math.round((700 + random.nextInt(801)) / (0.7 + 0.3 * prize.strength));
            };
        }
        return result;
    }

    /** Nilai saingan yang sudah tercapai setelah sekian tick, naik sedikit demi sedikit. */
    public static int soFar(Type type, int target, int elapsed) {
        if (type == Type.LARI) return elapsed >= target ? 1 : 0;
        return (int) ((long) target * Math.min(elapsed, type.ticks) / type.ticks);
    }

    /** Peringkat 1 yang terbaik; seri dimenangkan pemain. */
    public static int rank(Type type, int score, int[] others) {
        int rank = 1;
        for (int other : others) {
            if (type == Type.LARI ? other < score : other > score) rank++;
        }
        return rank;
    }
}
