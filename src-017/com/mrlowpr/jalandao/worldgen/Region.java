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

   public static Region at(int x, int z) {
      double bx = (double)x + 120.0 * Math.sin((double)z / 170.0) + 50.0 * Math.sin((double)z / 47.0);
      double bz = (double)z + 120.0 * Math.sin((double)x / 190.0) + 50.0 * Math.sin((double)x / 53.0);
      if (bx * bx + bz * bz <= 3.6E7) {
         return CENTRAL;
      } else if (Math.abs(bx) > Math.abs(bz)) {
         return bx > 0.0 ? EAST : WEST;
      } else {
         return bz < 0.0 ? NORTH : SOUTH;
      }
   }
}
