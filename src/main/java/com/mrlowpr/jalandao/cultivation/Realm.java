package com.mrlowpr.jalandao.cultivation;

import java.util.Locale;

/**
 * Ranah kultivasi: Fana, lalu 14 ranah dalam tiga tingkat (Bumi, Langit, Surga).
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
            case SPIRIT, HEAVEN_EARTH, HEAVENLY -> 12;
            default -> 9;
        };
    }

    /** Porsi nyawa maksimum yang diambil satu sambaran; total seluruh tribulasi sekitar 135%. */
    public float strikeFraction() {
        return (float) Math.min(0.22, 1.35 / Math.max(1, tribulationStrikes()));
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String key() {
        return "realm.jalandao." + id();
    }
}
