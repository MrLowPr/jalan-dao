package com.mrlowpr.jalandao.beast;

public enum BeastKind {
   FENGLAN(
      "fenglan",
      "Fenglan, Serigala Angin",
      "Fenglan Wind Wolf",
      BeastKind.Tier.COMMON,
      20.0,
      4.0,
      0.34,
      0.8F,
      1.1F,
      1.1F,
      false,
      BeastKind.OnHit.NONE,
      Skill.LUNGE,
      Skill.WIND_BURST
   ),
   HEITI_HU(
      "heiti_hu",
      "Heiti Hu, Harimau Besi Hitam",
      "Heiti Black Iron Tiger",
      BeastKind.Tier.COMMON,
      70.0,
      8.0,
      0.28,
      1.9F,
      2.0F,
      2.0F,
      false,
      BeastKind.OnHit.NONE,
      Skill.LUNGE,
      Skill.ROAR
   ),
   DUWU_MANG(
      "duwu_mang",
      "Duwu Mang, Piton Kabut Racun",
      "Duwu Venom Mist Python",
      BeastKind.Tier.COMMON,
      34.0,
      5.0,
      0.24,
      1.2F,
      1.1F,
      1.2F,
      false,
      BeastKind.OnHit.POISON,
      Skill.POISON_MIST
   ),
   XIANGYA_ZHU(
      "xiangya_zhu",
      "Xiangya Zhu, Babi Hutan Gading",
      "Xiangya Ivory Boar",
      BeastKind.Tier.COMMON,
      36.0,
      6.0,
      0.25,
      1.3F,
      1.3F,
      1.3F,
      false,
      BeastKind.OnHit.NONE,
      Skill.CHARGE
   ),
   JIALONG(
      "jialong",
      "Jialong, Naga Banjir",
      "Jialong Flood Dragon",
      BeastKind.Tier.RULER,
      200.0,
      10.0,
      0.28,
      2.2F,
      2.2F,
      1.8F,
      false,
      BeastKind.OnHit.NONE,
      Skill.TIDAL_WAVE,
      Skill.WATER_SPOUT,
      Skill.LUNGE
   ),
   ZILEI_DIAO(
      "zilei_diao",
      "Zilei Diao, Elang Petir Ungu",
      "Zilei Violet Thunder Eagle",
      BeastKind.Tier.RULER,
      150.0,
      9.0,
      0.32,
      2.0F,
      2.0F,
      1.7F,
      true,
      BeastKind.OnHit.NONE,
      Skill.LIGHTNING,
      Skill.DIVE,
      Skill.WING_BLADES
   ),
   JIUWEI_YAOHU(
      "jiuwei_yaohu",
      "Jiuwei Yaohu, Rubah Ekor Sembilan",
      "Jiuwei Nine Tailed Demon Fox",
      BeastKind.Tier.RULER,
      170.0,
      9.0,
      0.34,
      1.6F,
      1.9F,
      1.7F,
      false,
      BeastKind.OnHit.NONE,
      Skill.ILLUSION,
      Skill.FOXFIRE,
      Skill.LUNGE
   ),
   JINSHA_XIE(
      "jinsha_xie",
      "Jinsha Xie, Kalajengking Pasir Emas",
      "Jinsha Golden Sand Scorpion",
      BeastKind.Tier.RULER,
      190.0,
      10.0,
      0.27,
      2.4F,
      1.6F,
      1.7F,
      false,
      BeastKind.OnHit.WITHER,
      Skill.SAND_BURY,
      Skill.CHARGE
   ),
   XUANBING_XIONG(
      "xuanbing_xiong",
      "Xuanbing Xiong, Beruang Es Purba",
      "Xuanbing Ancient Ice Bear",
      BeastKind.Tier.RULER,
      260.0,
      12.0,
      0.24,
      2.2F,
      2.6F,
      2.0F,
      false,
      BeastKind.OnHit.FROST,
      Skill.FROST_BREATH,
      Skill.ICE_QUAKE,
      Skill.ROAR
   ),
   ZHENLONG(
      "zhenlong",
      "Zhenlong, Naga Emas",
      "Zhenlong Golden Dragon",
      BeastKind.Tier.LEGEND,
      700.0,
      18.0,
      0.34,
      3.5F,
      3.0F,
      2.6F,
      true,
      BeastKind.OnHit.NONE,
      Skill.DRAGON_BREATH,
      Skill.THUNDERSTORM,
      Skill.TIDAL_WAVE,
      Skill.ROAR
   ),
   FENGHUANG(
      "fenghuang",
      "Fenghuang, Burung Phoenix",
      "Fenghuang Phoenix",
      BeastKind.Tier.LEGEND,
      500.0,
      14.0,
      0.34,
      2.6F,
      2.8F,
      2.4F,
      true,
      BeastKind.OnHit.FIRE,
      Skill.FLAME_WING,
      Skill.FIRE_RAIN,
      Skill.DIVE
   ),
   QILIN(
      "qilin",
      "Qilin, Binatang Suci",
      "Qilin Sacred Beast",
      BeastKind.Tier.LEGEND,
      550.0,
      14.0,
      0.34,
      2.2F,
      3.0F,
      2.0F,
      false,
      BeastKind.OnHit.NONE,
      Skill.HOLY_LIGHT,
      Skill.BLESSING,
      Skill.CHARGE
   ),
   XUANWU(
      "xuanwu",
      "Xuanwu, Kura-kura Hitam",
      "Xuanwu Black Tortoise",
      BeastKind.Tier.LEGEND,
      900.0,
      15.0,
      0.17,
      4.5F,
      3.0F,
      3.2F,
      false,
      BeastKind.OnHit.POISON,
      Skill.SHELL,
      Skill.EARTHQUAKE,
      Skill.TIDAL_WAVE
   ),
   TAOTIE(
      "taotie",
      "Taotie, Si Rakus",
      "Taotie the Devourer",
      BeastKind.Tier.FIEND,
      600.0,
      16.0,
      0.27,
      3.0F,
      3.0F,
      2.3F,
      false,
      BeastKind.OnHit.NONE,
      Skill.DEVOUR,
      Skill.ROAR,
      Skill.CHARGE
   ),
   QIONGQI(
      "qiongqi",
      "Qiongqi, Harimau Bersayap",
      "Qiongqi Winged Tiger",
      BeastKind.Tier.FIEND,
      500.0,
      16.0,
      0.34,
      2.4F,
      2.4F,
      2.0F,
      true,
      BeastKind.OnHit.WITHER,
      Skill.DIVE,
      Skill.WING_BLADES,
      Skill.ROAR
   ),
   TAOWU(
      "taowu",
      "Taowu, Si Brutal",
      "Taowu the Unyielding",
      BeastKind.Tier.FIEND,
      650.0,
      18.0,
      0.3,
      2.4F,
      2.6F,
      2.1F,
      false,
      BeastKind.OnHit.NONE,
      Skill.CHARGE,
      Skill.EARTHQUAKE,
      Skill.LUNGE
   ),
   HUNDUN(
      "hundun",
      "Hundun, Kekacauan Tanpa Wajah",
      "Hundun the Faceless Chaos",
      BeastKind.Tier.FIEND,
      600.0,
      15.0,
      0.24,
      3.0F,
      3.0F,
      2.4F,
      false,
      BeastKind.OnHit.NONE,
      Skill.CHAOS,
      Skill.ILLUSION,
      Skill.EARTHQUAKE
   ),
   QINGLONG(
      "qinglong",
      "Qinglong, Naga Biru",
      "Qinglong Azure Dragon",
      BeastKind.Tier.LEGEND,
      620.0,
      16.0,
      0.33,
      3.1F,
      3.1F,
      2.3F,
      true,
      BeastKind.OnHit.FROST,
      Skill.FROST_BREATH,
      Skill.THUNDERSTORM,
      Skill.WATER_SPOUT
   ),
   BAIHU(
      "baihu",
      "Baihu, Macan Putih",
      "Baihu White Tiger",
      BeastKind.Tier.LEGEND,
      570.0,
      15.0,
      0.35,
      2.4F,
      2.5F,
      1.8F,
      false,
      BeastKind.OnHit.NONE,
      Skill.LUNGE,
      Skill.CHARGE,
      Skill.ROAR
   ),
   ZHUQUE(
      "zhuque",
      "Zhuque, Burung Merah",
      "Zhuque Vermilion Bird",
      BeastKind.Tier.LEGEND,
      470.0,
      13.0,
      0.36,
      2.4F,
      2.4F,
      2.0F,
      true,
      BeastKind.OnHit.FIRE,
      Skill.FLAME_WING,
      Skill.DIVE,
      Skill.WING_BLADES
   );

   public final String id;
   public final String nameId;
   public final String nameEn;
   public final BeastKind.Tier tier;
   public final double health;
   public final double damage;
   public final double speed;
   public final float width;
   public final float height;
   public final float scale;
   public final boolean flies;
   public final BeastKind.OnHit onHit;
   public final Skill[] skills;

   private BeastKind(
      String var3,
      String var4,
      String var5,
      BeastKind.Tier var6,
      double var7,
      double var9,
      double var11,
      float var13,
      float var14,
      float var15,
      boolean var16,
      BeastKind.OnHit var17,
      Skill... var18
   ) {
      this.id = var3;
      this.nameId = var4;
      this.nameEn = var5;
      this.tier = var6;
      this.health = var7;
      this.damage = var9;
      this.speed = var11;
      this.width = var13;
      this.height = var14;
      this.scale = var15;
      this.flies = var16;
      this.onHit = var17;
      this.skills = var18;
   }

   public static BeastKind byId(String var0) {
      for (BeastKind var4 : values()) {
         if (var4.id.equals(var0)) {
            return var4;
         }
      }

      return null;
   }

   public static enum OnHit {
      NONE,
      POISON,
      WITHER,
      FROST,
      FIRE;
   }

   public static enum Tier {
      COMMON,
      RULER,
      LEGEND,
      FIEND;
   }
}
