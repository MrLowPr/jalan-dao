package com.mrlowpr.jalandao.cultivation;

import java.util.ArrayList;
import java.util.List;

public enum Technique {
    SWORD_QI(null, Realm.QI, 12, 20),
    WIND_STEP(null, Realm.FOUNDATION, 20, 40),
    GOLD_NEEDLES(Element.METAL, Realm.QI, 18, 60),
    LIFE_SPRING(Element.WOOD, Realm.QI, 30, 300),
    TIDE_WAVE(Element.WATER, Realm.QI, 20, 100),
    FLAME_PALM(Element.FIRE, Realm.QI, 20, 60),
    EARTH_SHIELD(Element.EARTH, Realm.QI, 30, 400),
    HEAVEN_THUNDER(Element.LIGHTNING, Realm.QI, 35, 120),
    FROST_DOMAIN(Element.ICE, Realm.QI, 30, 160);

    public final Element element;
    public final Realm realm;
    public final int cost;
    public final int cooldown;

    Technique(Element element, Realm realm, int cost, int cooldown) {
        this.element = element;
        this.realm = realm;
        this.cost = cost;
        this.cooldown = cooldown;
    }

    public static List<Technique> available(SpiritRoot root, Realm realm) {
        List<Technique> out = new ArrayList<>();
        for (Technique t : values()) {
            if (realm.atLeast(t.realm) && (t.element == null || root.has(t.element))) out.add(t);
        }
        return out;
    }

    public String key() {
        return "technique.jalandao." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
