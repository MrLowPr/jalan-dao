package com.mrlowpr.jalandao.boss;

import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.registry.ModEntities;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;

/** Daftar bos beserta ranah, warna bar, dan hadiahnya. */
public enum BossKind {
    TIGER("jade_tiger", Realm.QI, BossEvent.BossBarColor.GREEN, 400, 60),
    REMNANT("tomb_remnant", Realm.FOUNDATION, BossEvent.BossBarColor.BLUE, 1500, 120),
    DEMON("blood_elder", Realm.CORE, BossEvent.BossBarColor.RED, 5000, 250);

    public final String id;
    /** Ranah bos; pemain di bawahnya kena tekanan ranah. */
    public final Realm realm;
    public final BossEvent.BossBarColor barColor;
    /** Kultivasi yang diberikan kepada tiap penakluk. */
    public final int progress;
    public final int xp;

    BossKind(String id, Realm realm, BossEvent.BossBarColor barColor, int progress, int xp) {
        this.id = id;
        this.realm = realm;
        this.barColor = barColor;
        this.progress = progress;
        this.xp = xp;
    }

    public EntityType<? extends BossEntity> type() {
        return switch (this) {
            case TIGER -> ModEntities.JADE_TIGER.get();
            case REMNANT -> ModEntities.TOMB_REMNANT.get();
            case DEMON -> ModEntities.BLOOD_ELDER.get();
        };
    }

    public String nameKey() {
        return "entity.jalandao." + id;
    }

    public int bit() {
        return 1 << ordinal();
    }
}
