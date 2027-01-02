package com.mrlowpr.jalandao.beast;

import static com.mrlowpr.jalandao.beast.Skill.*;

/** Semua monster: tingkat, kekuatan, ukuran, dan jurusnya. Murni Java. */
public enum BeastKind {
    FENGLAN("fenglan", "Fenglan, Serigala Angin", "Fenglan Wind Wolf", Tier.COMMON, 20, 4, .34, .8f, 1.1f, 1.1f, false, OnHit.NONE, LUNGE, WIND_BURST),
    HEITI_HU("heiti_hu", "Heiti Hu, Harimau Besi Hitam", "Heiti Black Iron Tiger", Tier.COMMON, 70, 8, .28, 1.9f, 2.0f, 2.0f, false, OnHit.NONE, LUNGE, ROAR),
    DUWU_MANG("duwu_mang", "Duwu Mang, Piton Kabut Racun", "Duwu Venom Mist Python", Tier.COMMON, 34, 5, .24, 1.2f, 1.1f, 1.2f, false, OnHit.POISON, POISON_MIST),
    XIANGYA_ZHU("xiangya_zhu", "Xiangya Zhu, Babi Hutan Gading", "Xiangya Ivory Boar", Tier.COMMON, 36, 6, .25, 1.3f, 1.3f, 1.3f, false, OnHit.NONE, CHARGE),

    JIALONG("jialong", "Jialong, Naga Banjir", "Jialong Flood Dragon", Tier.RULER, 200, 10, .28, 2.2f, 2.2f, 1.8f, false, OnHit.NONE, TIDAL_WAVE, WATER_SPOUT, LUNGE),
    ZILEI_DIAO("zilei_diao", "Zilei Diao, Elang Petir Ungu", "Zilei Violet Thunder Eagle", Tier.RULER, 150, 9, .32, 2.0f, 2.0f, 1.7f, true, OnHit.NONE, LIGHTNING, DIVE, WING_BLADES),
    JIUWEI_YAOHU("jiuwei_yaohu", "Jiuwei Yaohu, Rubah Ekor Sembilan", "Jiuwei Nine Tailed Demon Fox", Tier.RULER, 170, 9, .34, 1.6f, 1.9f, 1.7f, false, OnHit.NONE, ILLUSION, FOXFIRE, LUNGE),
    JINSHA_XIE("jinsha_xie", "Jinsha Xie, Kalajengking Pasir Emas", "Jinsha Golden Sand Scorpion", Tier.RULER, 190, 10, .27, 2.4f, 1.6f, 1.7f, false, OnHit.WITHER, SAND_BURY, CHARGE),
    XUANBING_XIONG("xuanbing_xiong", "Xuanbing Xiong, Beruang Es Purba", "Xuanbing Ancient Ice Bear", Tier.RULER, 260, 12, .24, 2.2f, 2.6f, 2.0f, false, OnHit.FROST, FROST_BREATH, ICE_QUAKE, ROAR),

    ZHENLONG("zhenlong", "Zhenlong, Naga Sejati", "Zhenlong True Dragon", Tier.LEGEND, 700, 18, .34, 3.5f, 3.0f, 2.6f, true, OnHit.NONE, DRAGON_BREATH, THUNDERSTORM, TIDAL_WAVE, ROAR),
    FENGHUANG("fenghuang", "Fenghuang, Burung Phoenix", "Fenghuang Phoenix", Tier.LEGEND, 500, 14, .34, 2.6f, 2.8f, 2.4f, true, OnHit.FIRE, FLAME_WING, FIRE_RAIN, DIVE),
    QILIN("qilin", "Qilin, Binatang Suci", "Qilin Sacred Beast", Tier.LEGEND, 550, 14, .34, 2.2f, 3.0f, 2.0f, false, OnHit.NONE, HOLY_LIGHT, BLESSING, CHARGE),
    XUANWU("xuanwu", "Xuanwu, Kura-kura Hitam", "Xuanwu Black Tortoise", Tier.LEGEND, 900, 15, .17, 4.5f, 3.0f, 3.2f, false, OnHit.POISON, SHELL, EARTHQUAKE, TIDAL_WAVE),

    TAOTIE("taotie", "Taotie, Si Rakus", "Taotie the Devourer", Tier.FIEND, 600, 16, .27, 3.0f, 3.0f, 2.3f, false, OnHit.NONE, DEVOUR, ROAR, CHARGE),
    QIONGQI("qiongqi", "Qiongqi, Harimau Bersayap", "Qiongqi Winged Tiger", Tier.FIEND, 500, 16, .34, 2.4f, 2.4f, 2.0f, true, OnHit.WITHER, DIVE, WING_BLADES, ROAR),
    TAOWU("taowu", "Taowu, Si Brutal", "Taowu the Unyielding", Tier.FIEND, 650, 18, .30, 2.4f, 2.6f, 2.1f, false, OnHit.NONE, CHARGE, EARTHQUAKE, LUNGE),
    HUNDUN("hundun", "Hundun, Kekacauan Tanpa Wajah", "Hundun the Faceless Chaos", Tier.FIEND, 600, 15, .24, 3.0f, 3.0f, 2.4f, false, OnHit.NONE, CHAOS, ILLUSION, EARTHQUAKE);

    public enum Tier {COMMON, RULER, LEGEND, FIEND}

    public enum OnHit {NONE, POISON, WITHER, FROST, FIRE}

    public final String id;
    public final String nameId;
    public final String nameEn;
    public final Tier tier;
    public final double health;
    public final double damage;
    public final double speed;
    public final float width;
    public final float height;
    /** Pembesaran model saat digambar. */
    public final float scale;
    public final boolean flies;
    public final OnHit onHit;
    public final Skill[] skills;

    BeastKind(String id, String nameId, String nameEn, Tier tier, double health, double damage, double speed,
              float width, float height, float scale, boolean flies, OnHit onHit, Skill... skills) {
        this.id = id;
        this.nameId = nameId;
        this.nameEn = nameEn;
        this.tier = tier;
        this.health = health;
        this.damage = damage;
        this.speed = speed;
        this.width = width;
        this.height = height;
        this.scale = scale;
        this.flies = flies;
        this.onHit = onHit;
        this.skills = skills;
    }

    public static BeastKind byId(String id) {
        for (BeastKind kind : values()) if (kind.id.equals(id)) return kind;
        return null;
    }
}
