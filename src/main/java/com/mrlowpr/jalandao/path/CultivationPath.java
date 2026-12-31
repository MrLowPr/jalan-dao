package com.mrlowpr.jalandao.path;

import java.util.Locale;
import javax.annotation.Nullable;

/**
 * Jalan kultivasi. Tiap jalan punya teknik pernapasan (kecepatan saat bersila),
 * teknik kultivasi (aturan terobosan dan pertumbuhan), jurus, gerak, dan seni tubuh sendiri.
 * Kelas ini sengaja tidak memakai kelas Minecraft.
 */
public enum CultivationPath {
    /** Tambahan peluang terobosan, pengali kultivasi dari membunuh, pengali khasiat pil. */
    RIGHTEOUS(0.10, 1.5, 1.0),
    DEMONIC(-0.10, 2.0, 1.0),
    UNORTHODOX(0.0, 1.0, 1.5),
    BUDDHIST(0.0, 0.5, 1.0);

    public final double breakthroughBonus;
    public final double killGain;
    public final double pillFactor;

    CultivationPath(double breakthroughBonus, double killGain, double pillFactor) {
        this.breakthroughBonus = breakthroughBonus;
        this.killGain = killGain;
        this.pillFactor = pillFactor;
    }

    /**
     * Teknik pernapasan: pengali kultivasi per detik bersila.
     *
     * @param sky   langit terbuka di siang hari
     * @param night malam hari
     * @param deep  jauh di bawah tanah
     * @param calm  tidak ada monster di dekatnya
     * @param luck  angka acak 0..1
     */
    public double breathing(boolean sky, boolean night, boolean deep, boolean calm, double luck) {
        return switch (this) {
            case RIGHTEOUS -> sky ? 1.5 : 1.0;
            case DEMONIC -> night ? 1.75 : 1.0;
            case UNORTHODOX -> (deep ? 1.5 : 1.0) * (luck < 0.25 ? 2.0 : 1.0);
            case BUDDHIST -> calm ? 1.5 : 1.0;
        };
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String key() {
        return "path.jalandao." + id();
    }

    @Nullable
    public static CultivationPath byId(String id) {
        for (CultivationPath path : values()) {
            if (path.id().equals(id)) return path;
        }
        return null;
    }
}
