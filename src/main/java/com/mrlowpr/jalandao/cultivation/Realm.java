package com.mrlowpr.jalandao.cultivation;

import java.util.Locale;

/**
 * Ranah kultivasi: Fana, lalu 15 ranah dalam tiga tingkat (Bumi, Langit, Surga).
 * Nama konstanta dipakai untuk menyimpan data, jadi jangan diganti:
 * QI = Pengembunan Qi, CORE = Pembentukan Inti, NASCENT = Jiwa Baru, SPIRIT = Pemutusan Jiwa.
 * Kelas ini sengaja tidak memakai kelas Minecraft.
 */
public enum Realm {
    MORTAL(Tier.MORTAL, 20, 0, 1, 100),

    // ---- tingkat 1: Bumi (Jing -> Qi) ----
    QI(Tier.EARTH, 60, 15, 1, 160, 220, 280, 340, 400, 460, 520, 580, 640),
    FOUNDATION(Tier.EARTH, 300, 60, 1.5, 1200, 1800, 2400),
    CORE(Tier.EARTH, 600, 120, 2.5, 4000, 5500, 7000),
    NASCENT(Tier.EARTH, 1200, 250, 4, 10000, 13000, 16000),
    SPIRIT(Tier.EARTH, 2500, 500, 7, 22000, 28000, 35000),
    // Visi Dewa: puncak tingkat Bumi, gerbang menuju Langit
    RADIANT(Tier.EARTH, 3200, 650, 9.5, 36000, 40000, 44000),

    // ---- tingkat 2: Langit (Qi -> Shen) ----
    EMPEROR(Tier.HEAVEN, 4000, 800, 12, 45000, 55000, 65000),
    SAINT(Tier.HEAVEN, 6000, 1200, 20, 80000, 95000, 110000),
    SOVEREIGN(Tier.HEAVEN, 9000, 1800, 32, 130000, 155000, 180000),
    SUPREME(Tier.HEAVEN, 13000, 2500, 50, 210000, 250000, 290000),
    HEAVEN_EARTH(Tier.HEAVEN, 18000, 3500, 80, 340000, 400000, 470000),

    // ---- tingkat 3: Surga (Shen -> Void -> Dao) ----
    YIN_YANG(Tier.DIVINE, 25000, 5000, 120, 550000, 650000, 750000),
    UNITY(Tier.DIVINE, 35000, 7000, 180, 900000, 1050000, 1200000),
    HEAVENLY(Tier.DIVINE, 50000, 10000, 270, 1400000, 1650000, 1900000),
    HEAVENLY_DAO(Tier.DIVINE, 75000, 15000, 400, 2200000, 2600000, 3000000);

    public enum Tier {
        MORTAL, EARTH, HEAVEN, DIVINE;

        public String key() {
            return "tier.jalandao." + name().toLowerCase(Locale.ROOT);
        }
    }

    public final Tier tier;
    private final int qiBase;
    private final int qiStep;
    /** Pengali perolehan kultivasi: ranah tinggi butuh angka jauh lebih besar. */
    public final double gain;
    private final int[] needed;

    Realm(Tier tier, int qiBase, int qiStep, double gain, int... needed) {
        this.tier = tier;
        this.qiBase = qiBase;
        this.qiStep = qiStep;
        this.gain = gain;
        this.needed = needed;
    }

    public int stages() {
        return needed.length;
    }

    /** Kultivasi yang dibutuhkan untuk menerobos dari lapis ini. */
    public int needed(int stage) {
        return needed[Math.max(0, Math.min(stage, needed.length - 1))];
    }

    public Realm next() {
        return this == HEAVENLY_DAO ? HEAVENLY_DAO : values()[ordinal() + 1];
    }

    public boolean atLeast(Realm other) {
        return ordinal() >= other.ordinal();
    }

    public int maxQi(int stage) {
        return qiBase + stage * qiStep;
    }

    /** Ukuran kekuatan untuk menghitung bonus atribut: naik tiap ranah dan tiap lapis. */
    public double power(int stage) {
        return this == MORTAL ? 0 : (ordinal() - 1) + (double) (stage + 1) / stages();
    }

    /** Jumlah sambaran tribulasi saat menerobos DARI ranah ini ke ranah berikutnya. */
    public int tribulationStrikes() {
        return switch (this) {
            case MORTAL, QI, HEAVENLY_DAO -> 0;
            case FOUNDATION -> 3;
            case CORE -> 6;
            // ujung tiap tingkat: tribulasi terbesar
            case SPIRIT, RADIANT, HEAVEN_EARTH, HEAVENLY -> 12;
            default -> 9;
        };
    }

    /** Porsi nyawa maksimum yang diambil satu sambaran; total seluruh tribulasi sekitar 135%. */
    public float strikeFraction() {
        return (float) Math.min(0.22, 1.35 / Math.max(1, tribulationStrikes()));
    }

    /** Nyawa maksimum dalam jumlah hati: Fana 4, batas Bumi dan Langit 15, Surga 25. */
    public int maxHearts(int stage) {
        if (this == MORTAL) return 4;
        int low = switch (tier) {
            case HEAVEN -> 10;
            case DIVINE -> 15;
            default -> 4;
        };
        int index = 0;
        int count = 0;
        for (Realm realm : values()) {
            if (realm.tier != tier) continue;
            if (realm == this) index = count;
            count++;
        }
        double done = (index + Math.min(stage + 1, stages()) / (double) stages()) / count;
        int high = switch (tier) {
            case EARTH -> 10;
            default -> tierHearts();
        };
        return (int) Math.round(low + done * (high - low));
    }

    /** Batas atas hati pada tingkat ini; tanda dao bos tidak bisa melewatinya. */
    public int tierHearts() {
        return switch (tier) {
            case MORTAL -> 4;
            case EARTH, HEAVEN -> 15;
            case DIVINE -> 25;
        };
    }

    /** Pengali luka dari serangan makhluk lain: tubuh Fana lembek, makin tinggi makin tahan banting. */
    public float damageTaken() {
        return switch (this) {
            case MORTAL -> 1.25f;
            case QI -> 1.1f;
            case FOUNDATION -> 0.9f;
            case CORE -> 0.75f;
            case NASCENT -> 0.65f;
            case SPIRIT -> 0.55f;
            case RADIANT -> 0.5f;
            default -> tier == Tier.HEAVEN ? 0.4f : 0.3f;
        };
    }

    /**
     * Apakah pemain di ranah ini bisa membaca ranah target. Ranah Radiant ke atas hanya terbaca
     * oleh sesama Radiant ke atas; selain Fana, target dua ranah atau lebih di atas tidak terbaca.
     */
    public boolean canSense(Realm target) {
        if (target.atLeast(RADIANT) && !atLeast(RADIANT)) return false;
        return this == MORTAL || target.ordinal() - ordinal() < 2;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String key() {
        return "realm.jalandao." + id();
    }
}
