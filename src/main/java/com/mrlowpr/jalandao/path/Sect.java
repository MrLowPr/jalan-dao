package com.mrlowpr.jalandao.path;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;

/** Delapan sekte, dua untuk tiap jalan, dan pilihan tanpa sekte. */
public enum Sect {
    NONE(null),
    AZURE_SWORD(CultivationPath.RIGHTEOUS),
    JADE_PEAK(CultivationPath.RIGHTEOUS),
    BLOOD_MOON(CultivationPath.DEMONIC),
    BLACK_BONE(CultivationPath.DEMONIC),
    THOUSAND_POISON(CultivationPath.UNORTHODOX),
    FREE_SHADOW(CultivationPath.UNORTHODOX),
    GOLDEN_VAJRA(CultivationPath.BUDDHIST),
    WHITE_LOTUS(CultivationPath.BUDDHIST);

    @Nullable
    public final CultivationPath path;

    Sect(@Nullable CultivationPath path) {
        this.path = path;
    }

    /** Pilihan sekte untuk satu jalan; "tanpa sekte" selalu ada di urutan pertama. */
    public static List<Sect> choices(CultivationPath path) {
        List<Sect> out = new ArrayList<>();
        out.add(NONE);
        for (Sect sect : values()) if (sect.path == path) out.add(sect);
        return out;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String key() {
        return "sect.jalandao." + id();
    }

    public static Sect byId(String id) {
        for (Sect sect : values()) {
            if (sect.id().equals(id)) return sect;
        }
        return NONE;
    }
}
