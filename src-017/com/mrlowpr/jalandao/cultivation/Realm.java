package com.mrlowpr.jalandao.cultivation;

import java.util.Locale;

public enum Realm {
   MORTAL(Realm.Tier.MORTAL, 20, 0, 1.0, 100),
   QI(Realm.Tier.EARTH, 60, 15, 1.0, 160, 220, 280, 340, 400, 460, 520, 580, 640),
   FOUNDATION(Realm.Tier.EARTH, 300, 60, 1.5, 1200, 1800, 2400),
   CORE(Realm.Tier.EARTH, 600, 120, 2.5, 4000, 5500, 7000),
   NASCENT(Realm.Tier.EARTH, 1200, 250, 4.0, 10000, 13000, 16000),
   SPIRIT(Realm.Tier.EARTH, 2500, 500, 7.0, 22000, 28000, 35000),
   RADIANT(Realm.Tier.EARTH, 3200, 650, 9.5, 36000, 40000, 44000),
   EMPEROR(Realm.Tier.HEAVEN, 4000, 800, 12.0, 45000, 55000, 65000),
   SAINT(Realm.Tier.HEAVEN, 6000, 1200, 20.0, 80000, 95000, 110000),
   SOVEREIGN(Realm.Tier.HEAVEN, 9000, 1800, 32.0, 130000, 155000, 180000),
   SUPREME(Realm.Tier.HEAVEN, 13000, 2500, 50.0, 210000, 250000, 290000),
   HEAVEN_EARTH(Realm.Tier.HEAVEN, 18000, 3500, 80.0, 340000, 400000, 470000),
   YIN_YANG(Realm.Tier.DIVINE, 25000, 5000, 120.0, 550000, 650000, 750000),
   UNITY(Realm.Tier.DIVINE, 35000, 7000, 180.0, 900000, 1050000, 1200000),
   HEAVENLY(Realm.Tier.DIVINE, 50000, 10000, 270.0, 1400000, 1650000, 1900000),
   HEAVENLY_DAO(Realm.Tier.DIVINE, 75000, 15000, 400.0, 2200000, 2600000, 3000000);

   public final Realm.Tier tier;
   private final int qiBase;
   private final int qiStep;
   public final double gain;
   private final int[] needed;

   private Realm(Realm.Tier tier, int qiBase, int qiStep, double gain, int... needed) {
      this.tier = tier;
      this.qiBase = qiBase;
      this.qiStep = qiStep;
      this.gain = gain;
      this.needed = needed;
   }

   public int stages() {
      return this.needed.length;
   }

   public int needed(int stage) {
      return this.needed[Math.max(0, Math.min(stage, this.needed.length - 1))];
   }

   public Realm next() {
      return this == HEAVENLY_DAO ? HEAVENLY_DAO : values()[this.ordinal() + 1];
   }

   public boolean atLeast(Realm other) {
      return this.ordinal() >= other.ordinal();
   }

   public int maxQi(int stage) {
      return this.qiBase + stage * this.qiStep;
   }

   public double power(int stage) {
      return this == MORTAL ? 0.0 : (double)(this.ordinal() - 1) + (double)(stage + 1) / (double)this.stages();
   }

   public int tribulationStrikes() {
      return switch (this) {
         case MORTAL, QI, HEAVENLY_DAO -> 0;
         case FOUNDATION -> 3;
         case CORE -> 6;
         case SPIRIT, RADIANT, HEAVEN_EARTH, HEAVENLY -> 12;
         default -> 9;
      };
   }

   public float strikeFraction() {
      return (float)Math.min(0.22, 1.35 / (double)Math.max(1, this.tribulationStrikes()));
   }

   public int maxHearts(int stage) {
      if (this == MORTAL) {
         return 4;
      } else {
         int low = switch (this.tier) {
            case HEAVEN -> 10;
            case DIVINE -> 15;
            default -> 4;
         };
         int index = 0;
         int count = 0;

         for (Realm realm : values()) {
            if (realm.tier == this.tier) {
               if (realm == this) {
                  index = count;
               }

               count++;
            }
         }

         double done = ((double)index + (double)Math.min(stage + 1, this.stages()) / (double)this.stages()) / (double)count;

         int high = switch (this.tier) {
            case EARTH -> 10;
            default -> this.tierHearts();
         };
         return (int)Math.round((double)low + done * (double)(high - low));
      }
   }

   public int tierHearts() {
      return switch (this.tier) {
         case HEAVEN, EARTH -> 15;
         case DIVINE -> 25;
         case MORTAL -> 4;
      };
   }

   public float damageTaken() {
      return switch (this) {
         case MORTAL -> 1.25F;
         case QI -> 1.1F;
         default -> this.tier == Realm.Tier.HEAVEN ? 0.4F : 0.3F;
         case FOUNDATION -> 0.9F;
         case CORE -> 0.75F;
         case SPIRIT -> 0.55F;
         case RADIANT -> 0.5F;
         case NASCENT -> 0.65F;
      };
   }

   public boolean canSense(Realm target) {
      return target.atLeast(RADIANT) && !this.atLeast(RADIANT) ? false : this == MORTAL || target.ordinal() - this.ordinal() < 2;
   }

   public String id() {
      return this.name().toLowerCase(Locale.ROOT);
   }

   public String key() {
      return "realm.jalandao." + this.id();
   }

   public static enum Tier {
      MORTAL,
      EARTH,
      HEAVEN,
      DIVINE;

      public String key() {
         return "tier.jalandao." + this.name().toLowerCase(Locale.ROOT);
      }
   }
}
