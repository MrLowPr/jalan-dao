package com.mrlowpr.jalandao.beast;

/** Jurus monster. windup: tick ancang-ancang sebelum kena; range: jarak sasaran paling jauh. */
public enum Skill {
    LUNGE(8, 80, 10), WIND_BURST(15, 140, 8), ROAR(20, 300, 12), CHARGE(20, 120, 14),
    POISON_MIST(20, 160, 9), TIDAL_WAVE(25, 180, 12), WATER_SPOUT(20, 120, 20), LIGHTNING(25, 110, 24),
    DIVE(15, 100, 24), ILLUSION(12, 220, 16), FOXFIRE(18, 90, 20), SAND_BURY(20, 150, 10),
    FROST_BREATH(15, 130, 9), ICE_QUAKE(30, 220, 9), DRAGON_BREATH(25, 140, 18), THUNDERSTORM(40, 320, 24),
    FLAME_WING(20, 130, 10), FIRE_RAIN(35, 260, 22), HOLY_LIGHT(25, 120, 20), BLESSING(30, 400, 32),
    SHELL(10, 300, 16), EARTHQUAKE(35, 200, 14), DEVOUR(30, 180, 14), WING_BLADES(18, 110, 16),
    CHAOS(30, 240, 20);

    public final int windup;
    public final int cooldown;
    public final int range;

    Skill(int windup, int cooldown, int range) {
        this.windup = windup;
        this.cooldown = cooldown;
        this.range = range;
    }
}
