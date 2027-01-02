package com.mrlowpr.jalandao.worldgen;

import java.util.Locale;

public enum Region {
   CENTRAL,
   NORTH,
   SOUTH,
   EAST,
   WEST;

   public static final int CENTER_RADIUS = 6000;

   public String nameKey() {
      return "region.jalandao." + this.name().toLowerCase(Locale.ROOT);
   }

   public static Region at(int var0, int var1) {
      double var2 = (double)var0 + 120.0 * Math.sin((double)var1 / 170.0) + 50.0 * Math.sin((double)var1 / 47.0);
      double var4 = (double)var1 + 120.0 * Math.sin((double)var0 / 190.0) + 50.0 * Math.sin((double)var0 / 53.0);
      if (var2 * var2 + var4 * var4 <= 3.6E7) {
         return CENTRAL;
      } else if (Math.abs(var2) > Math.abs(var4)) {
         return var2 > 0.0 ? EAST : WEST;
      } else {
         return var4 < 0.0 ? NORTH : SOUTH;
      }
   }
}
