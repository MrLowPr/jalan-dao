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

   private CultivationPath(double var3, double var5, double var7) {
      this.breakthroughBonus = var3;
      this.killGain = var5;
      this.pillFactor = var7;
   }

   public double breathing(boolean var1, boolean var2, boolean var3, boolean var4, double var5) {
      return switch (this) {
         case RIGHTEOUS -> var1 ? 1.5 : 1.0;
         case DEMONIC -> var2 ? 1.75 : 1.0;
         case UNORTHODOX -> (var3 ? 1.5 : 1.0) * (var5 < 0.25 ? 2.0 : 1.0);
         case BUDDHIST -> var4 ? 1.5 : 1.0;
      };
   }

   public String id() {
      return this.name().toLowerCase(Locale.ROOT);
   }

   public String key() {
      return "path.jalandao." + this.id();
   }

   @Nullable
   public static CultivationPath byId(String var0) {
      for (CultivationPath var4 : values()) {
         if (var4.id().equals(var0)) {
            return var4;
         }
      }

      return null;
   }
}
