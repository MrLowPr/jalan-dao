package com.mrlowpr.jalandao.cultivation;

public enum Element {
    METAL, WOOD, WATER, FIRE, EARTH, LIGHTNING, ICE;

    public String key() {
        return "element.jalandao." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
