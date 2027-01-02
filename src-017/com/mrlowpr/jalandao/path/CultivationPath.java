package com.mrlowpr.jalandao.path;

import java.util.Locale;
import javax.annotation.Nullable;

public enum CultivationPath {
   RIGHTEOUS(0.1, 1.5, 1.0),
   DEMONIC(-0.1, 2.0, 1.0),
   UNORTHODOX(0.0, 1.0, 1.5),
   BUDDHIST(0.0, 0.5, 1.0);

   public final double breakthroughBonus;
   public final double killGain;
   public final double pillFactor;

   private CultivationPath(double breakthroughBonus, double killGain, double pillFactor) {
      this.breakthroughBonus = breakthroughBonus;
      this.killGain = killGain;
      this.pillFactor = pillFactor;
   }

   public double breathing(boolean sky, boolean night, boolean deep, boolean calm, double luck) {
      return switch (this) {
         case RIGHTEOUS -> sky ? 1.5 : 1.0;
         case DEMONIC -> night ? 1.75 : 1.0;
         case UNORTHODOX -> (deep ? 1.5 : 1.0) * (luck < 0.25 ? 2.0 : 1.0);
         case BUDDHIST -> calm ? 1.5 : 1.0;
      };
   }

   public String id() {
      return this.name().toLowerCase(Locale.ROOT);
   }

   public String key() {
      return "path.jalandao." + this.id();
   }

   @Nullable
   public static CultivationPath byId(String id) {
      for (CultivationPath path : values()) {
         if (path.id().equals(id)) {
            return path;
         }
      }

      return null;
   }
}
