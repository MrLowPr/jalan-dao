package com.mrlowpr.jalandao.path;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;

/** Empat belas sekte dan pilihan tanpa sekte. Hanya sekte "awal" yang bisa dipilih saat membuat karakter. */
public enum Sect {
    NONE("", null, true),
    MOUNT_HUA("Mount Hua Sect", CultivationPath.RIGHTEOUS, true),
    WUDANG("Wudang Sect", CultivationPath.RIGHTEOUS, true),
    HEAVENLY_DEMON("Heavenly Demon Sect", CultivationPath.DEMONIC, true),
    TANG("Tang Clan", CultivationPath.UNORTHODOX, true),
    MISTY_CLOUD("Misty Cloud Sect", CultivationPath.BUDDHIST, true),
    SHAOLIN("Shaolin Temple", CultivationPath.BUDDHIST, false),
    BEGGAR("Beggar Sect", CultivationPath.UNORTHODOX, false),
    KUNLUN("Kunlun Sect", CultivationPath.RIGHTEOUS, false),
    NORTHERN_SWORD("Northern Heavenly Sword Sect", CultivationPath.RIGHTEOUS, false),
    HIGH_HEAVEN("High Heaven Pavilion", CultivationPath.RIGHTEOUS, false),
    GUSU_LAN("Gusu Lan Sect", CultivationPath.RIGHTEOUS, false),
    TAIYI("Taiyi Sect", CultivationPath.RIGHTEOUS, false),
    HEAVEN_MYSTIC("Heaven Mystic Sect", CultivationPath.UNORTHODOX, false),
    SWORD_GOD("Sword God Sect", CultivationPath.UNORTHODOX, false);

    /** Nama Inggris, sama dengan nama halaman sektenya di dunia. */
    public final String title;
    @Nullable
    public final CultivationPath path;
    public final boolean starter;

    Sect(String title, @Nullable CultivationPath path, boolean starter) {
        this.title = title;
        this.path = path;
        this.starter = starter;
    }

    /** Pilihan sekte untuk satu jalan; "tanpa sekte" selalu ada di urutan pertama. */
    public static List<Sect> choices(CultivationPath path) {
        List<Sect> out = new ArrayList<>();
        out.add(NONE);
        for (Sect sect : values()) if (sect.path == path && sect.starter) out.add(sect);
        return out;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String key() {
        return "sect.jalandao." + id();
    }

    public static Sect byId(String saved) {
        // sekte versi lama dipindahkan ke penerusnya supaya simpanan tetap berlaku
        String id = switch (saved) {
            case "azure_sword" -> "mount_hua";
            case "jade_peak" -> "wudang";
            case "blood_moon", "black_bone" -> "heavenly_demon";
            case "thousand_poison", "free_shadow" -> "tang";
            case "golden_vajra" -> "shaolin";
            case "white_lotus" -> "misty_cloud";
            default -> saved;
        };
        for (Sect sect : values()) {
            if (sect.id().equals(id)) return sect;
        }
        return NONE;
    }
}
