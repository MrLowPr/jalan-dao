package com.mrlowpr.jalandao.path;

import com.mrlowpr.jalandao.worldgen.Region;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class SectLayout {
   private static final String[][] NAMES = new String[][]{
      {
            "Mount Hua Sect",
            "Wudang Sect",
            "Shaolin Temple",
            "Beggar Sect",
            "Serene Cloud Pavilion",
            "Spring Willow Sect",
            "High Heaven Pavilion",
            "Clear Pond Academy",
            "Taiyi Sect",
            "Sword God Sect"
      },
      {"Northern Heavenly Sword Sect", "Heaven Mystic Sect", "Snow Pine Temple", "Glacier Sword Sect"},
      {"Heavenly Demon Sect", "Tang Clan", "Emerald Serpent Hall", "Southern Flame Sect", "Mist Marsh Temple", "Wild Beast Fortress", "Jungle Shadow Sect"},
      {"Kunlun Sect", "Sand Buddha Temple", "Crimson Dune Fortress"},
      {"Misty Cloud Sect", "Gusu Lan Sect", "Tide Listening Temple", "Flying Crane Sect"}
   };
   private static final Region[] ORDER = new Region[]{Region.CENTRAL, Region.NORTH, Region.SOUTH, Region.WEST, Region.EAST};

   private SectLayout() {
   }

   public static List<SectLayout.Place> all(long var0) {
      ArrayList var2 = new ArrayList(28);
      Random var3 = new Random(var0 ^ 24263L);
      double var4 = var3.nextDouble() * Math.PI * 2.0;

      for (int var6 = 0; var6 < ORDER.length; var6++) {
         Region var7 = ORDER[var6];
         int var8 = NAMES[var6].length;

         for (int var9 = 0; var9 < var8; var9++) {
            double var10;
            double var12;
            if (var7 == Region.CENTRAL) {
               var10 = var4 + (double)var9 * Math.PI * 2.0 / (double)var8;
               var12 = var9 % 2 == 0 ? 1300.0 : 3400.0;
            } else {
               double var14 = switch (var7) {
                  case NORTH -> -Math.PI / 2;
                  case SOUTH -> Math.PI / 2;
                  case WEST -> Math.PI;
                  default -> 0.0;
               };
               var10 = var14 + Math.toRadians(-32.0 + 64.0 * (double)var9 / (double)(var8 - 1));
               var12 = var9 % 2 == 0 ? 7200.0 : 8400.0;
            }

            var12 += (double)(var3.nextInt(81) - 40);
            var2.add(
               new SectLayout.Place(var2.size(), NAMES[var6][var9], var7, (int)Math.round(Math.cos(var10) * var12), (int)Math.round(Math.sin(var10) * var12))
            );
         }
      }

      return var2;
   }

   public static record Place(int index, String name, Region region, int x, int z) {
   }
}
