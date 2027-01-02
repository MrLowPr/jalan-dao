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

   public static List<SectLayout.Place> all(long seed) {
      List<SectLayout.Place> out = new ArrayList<>(28);
      Random random = new Random(seed ^ 24263L);
      double turn = random.nextDouble() * Math.PI * 2.0;

      for (int r = 0; r < ORDER.length; r++) {
         Region region = ORDER[r];
         int count = NAMES[r].length;

         for (int i = 0; i < count; i++) {
            double angle;
            double radius;
            if (region == Region.CENTRAL) {
               angle = turn + (double)i * Math.PI * 2.0 / (double)count;
               radius = i % 2 == 0 ? 1300.0 : 3400.0;
            } else {
               double axis = switch (region) {
                  case NORTH -> -Math.PI / 2;
                  case SOUTH -> Math.PI / 2;
                  case WEST -> Math.PI;
                  default -> 0.0;
               };
               angle = axis + Math.toRadians(-32.0 + 64.0 * (double)i / (double)(count - 1));
               radius = i % 2 == 0 ? 7200.0 : 8400.0;
            }

            radius += (double)(random.nextInt(81) - 40);
            out.add(new SectLayout.Place(out.size(), NAMES[r][i], region, (int)Math.round(Math.cos(angle) * radius), (int)Math.round(Math.sin(angle) * radius)));
         }
      }

      return out;
   }

   public static record Place(int index, String name, Region region, int x, int z) {
   }
}
