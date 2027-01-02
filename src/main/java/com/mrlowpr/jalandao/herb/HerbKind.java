package com.mrlowpr.jalandao.herb;

/** Tanaman obat pegunungan: tinggi minimum, kelangkaan, nilai lomba, dan harga jual. Murni Java. */
public enum HerbKind {
    LINGZHI("lingzhi", "Lingzhi Merah", "Red Lingzhi", 90, 30, 1, 4),
    GINSENG("ginseng_seribu", "Ginseng Seribu Tahun", "Thousand Year Ginseng", 95, 25, 1, 5),
    ANGGREK_GIOK("anggrek_giok", "Anggrek Giok", "Jade Orchid", 105, 18, 2, 8),
    RUMPUT_API("rumput_api", "Rumput Api", "Flame Grass", 110, 14, 2, 9),
    TERATAI_SALJU("teratai_salju", "Teratai Salju", "Snow Lotus", 125, 10, 3, 16),
    DARAH_NAGA("buah_darah_naga", "Buah Darah Naga", "Dragon Blood Fruit", 140, 3, 5, 40);

    /** Di bawah ketinggian ini tidak ada tanaman obat sama sekali. */
    public static final int MOUNTAIN = 90;

    public final String id;
    public final String nameId;
    public final String nameEn;
    public final int minY;
    public final int weight;
    public final int points;
    /** Harga jual dalam koin emas. */
    public final int coins;

    HerbKind(String id, String nameId, String nameEn, int minY, int weight, int points, int coins) {
        this.id = id;
        this.nameId = nameId;
        this.nameEn = nameEn;
        this.minY = minY;
        this.weight = weight;
        this.points = points;
        this.coins = coins;
    }

    /** @param roll 0 sampai 1. @return jenis yang bisa tumbuh di ketinggian itu, atau null */
    public static HerbKind pick(int y, double roll) {
        int total = 0;
        for (HerbKind kind : values()) if (y >= kind.minY) total += kind.weight;
        if (total == 0) return null;
        double left = roll * total;
        HerbKind last = null;
        for (HerbKind kind : values()) {
            if (y < kind.minY) continue;
            last = kind;
            left -= kind.weight;
            if (left < 0) break;
        }
        return last;
    }
}
