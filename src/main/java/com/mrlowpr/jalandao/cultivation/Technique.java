package com.mrlowpr.jalandao.cultivation;

import com.mrlowpr.jalandao.path.CultivationPath;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Teknik aktif: lima per jalan (jurus, gerak, seni tubuh) dan satu per elemen akar spiritual. */
public enum Technique {
    // Jalan Lurus
    SWORD_QI(CultivationPath.RIGHTEOUS, Kind.SKILL, Realm.QI, 12, 20),
    CLOUD_STEP(CultivationPath.RIGHTEOUS, Kind.MOVEMENT, Realm.QI, 15, 40),
    TRIGRAM(CultivationPath.RIGHTEOUS, Kind.SKILL, Realm.FOUNDATION, 40, 200),
    QI_BARRIER(CultivationPath.RIGHTEOUS, Kind.BODY, Realm.FOUNDATION, 30, 400),
    SUN_SWORD(CultivationPath.RIGHTEOUS, Kind.SKILL, Realm.CORE, 60, 160),

    // Jalan Iblis
    BLOOD_CLAW(CultivationPath.DEMONIC, Kind.SKILL, Realm.QI, 12, 20),
    SHADOW_STEP(CultivationPath.DEMONIC, Kind.MOVEMENT, Realm.QI, 18, 60),
    CORPSE_MIST(CultivationPath.DEMONIC, Kind.SKILL, Realm.FOUNDATION, 35, 200),
    BLOOD_BODY(CultivationPath.DEMONIC, Kind.BODY, Realm.FOUNDATION, 10, 400),
    SOUL_DEVOUR(CultivationPath.DEMONIC, Kind.SKILL, Realm.CORE, 60, 240),

    // Jalan Liar
    VENOM_NEEDLE(CultivationPath.UNORTHODOX, Kind.SKILL, Realm.QI, 10, 15),
    EEL_LEAP(CultivationPath.UNORTHODOX, Kind.MOVEMENT, Realm.QI, 12, 40),
    TREASURE_EYE(CultivationPath.UNORTHODOX, Kind.SKILL, Realm.FOUNDATION, 20, 200),
    SMOKE_VEIL(CultivationPath.UNORTHODOX, Kind.SKILL, Realm.FOUNDATION, 30, 240),
    CICADA_SHELL(CultivationPath.UNORTHODOX, Kind.BODY, Realm.CORE, 35, 300),

    // Jalan Buddha
    VAJRA_PALM(CultivationPath.BUDDHIST, Kind.SKILL, Realm.QI, 14, 30),
    LOTUS_STEP(CultivationPath.BUDDHIST, Kind.MOVEMENT, Realm.QI, 12, 60),
    LION_ROAR(CultivationPath.BUDDHIST, Kind.SKILL, Realm.FOUNDATION, 40, 200),
    COMPASSION(CultivationPath.BUDDHIST, Kind.SKILL, Realm.FOUNDATION, 35, 300),
    GOLDEN_BELL(CultivationPath.BUDDHIST, Kind.BODY, Realm.CORE, 50, 500),

    // Jurus Elemen, dari akar spiritual
    GOLD_NEEDLES(Element.METAL, Realm.QI, 18, 60),
    LIFE_SPRING(Element.WOOD, Realm.QI, 30, 300),
    TIDE_WAVE(Element.WATER, Realm.QI, 20, 100),
    FLAME_PALM(Element.FIRE, Realm.QI, 20, 60),
    EARTH_SHIELD(Element.EARTH, Realm.QI, 30, 400),
    HEAVEN_THUNDER(Element.LIGHTNING, Realm.QI, 35, 120),
    FROST_DOMAIN(Element.ICE, Realm.QI, 30, 160);

    public enum Kind { SKILL, MOVEMENT, BODY, ELEMENT }

    @Nullable
    public final CultivationPath path;
    @Nullable
    public final Element element;
    public final Kind kind;
    public final Realm realm;
    public final int cost;
    public final int cooldown;

    Technique(CultivationPath path, Kind kind, Realm realm, int cost, int cooldown) {
        this.path = path;
        this.element = null;
        this.kind = kind;
        this.realm = realm;
        this.cost = cost;
        this.cooldown = cooldown;
    }

    Technique(Element element, Realm realm, int cost, int cooldown) {
        this.path = null;
        this.element = element;
        this.kind = Kind.ELEMENT;
        this.realm = realm;
        this.cost = cost;
        this.cooldown = cooldown;
    }

    public static List<Technique> available(SpiritRoot root, Realm realm, @Nullable CultivationPath path) {
        List<Technique> out = new ArrayList<>();
        for (Technique t : values()) {
            if (!realm.atLeast(t.realm)) continue;
            if (t.element != null ? root.has(t.element) : t.path == path) out.add(t);
        }
        return out;
    }

    public static List<Technique> of(CultivationPath path) {
        List<Technique> out = new ArrayList<>();
        for (Technique t : values()) if (t.path == path) out.add(t);
        return out;
    }

    public String key() {
        return "technique.jalandao." + name().toLowerCase(Locale.ROOT);
    }
}
