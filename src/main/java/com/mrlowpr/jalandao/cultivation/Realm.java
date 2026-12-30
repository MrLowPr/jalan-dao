package com.mrlowpr.jalandao.cultivation;

/** Ranah kultivasi. Kelas ini sengaja tidak memakai kelas Minecraft. */
public enum Realm {
    MORTAL(100),
    QI(160, 220, 280, 340, 400, 460, 520, 580, 640),
    FOUNDATION(1200, 1800, 2400),
    CORE(4000, 5500, 7000),
    NASCENT(10000, 13000, 16000),
    SPIRIT(22000, 28000, 35000);

    private final int[] needed;

    Realm(int... needed) {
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
        return this == SPIRIT ? SPIRIT : values()[ordinal() + 1];
    }

    public boolean atLeast(Realm other) {
        return ordinal() >= other.ordinal();
    }

    public int maxQi(int stage) {
        return switch (this) {
            case MORTAL -> 20;
            case QI -> 60 + stage * 15;
            case FOUNDATION -> 300 + stage * 60;
            case CORE -> 600 + stage * 120;
            case NASCENT -> 1200 + stage * 250;
            case SPIRIT -> 2500 + stage * 500;
        };
    }

    /** Ukuran kekuatan untuk menghitung bonus atribut: naik tiap ranah dan tiap lapis. */
    public double power(int stage) {
        return this == MORTAL ? 0 : (ordinal() - 1) + (double) (stage + 1) / stages();
    }

    /** Jumlah sambaran tribulasi saat menerobos DARI ranah ini ke ranah berikutnya. */
    public int tribulationStrikes() {
        return switch (this) {
            case FOUNDATION -> 3;
            case CORE -> 6;
            case NASCENT -> 9;
            default -> 0;
        };
    }

    public String key() {
        return "realm.jalandao." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
