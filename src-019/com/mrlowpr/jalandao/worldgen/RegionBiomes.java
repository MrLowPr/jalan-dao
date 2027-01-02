package com.mrlowpr.jalandao.worldgen;

import java.util.Set;

public final class RegionBiomes {
   private static final Set<String> OPEN = Set.of(
      "plains",
      "sunflower_plains",
      "meadow",
      "cherry_grove",
      "savanna",
      "savanna_plateau",
      "snowy_plains",
      "ice_spikes",
      "desert",
      "swamp",
      "mangrove_swamp",
      "sparse_jungle"
   );
   private static final Set<String> FOREST = Set.of(
      "forest",
      "flower_forest",
      "birch_forest",
      "old_growth_birch_forest",
      "dark_forest",
      "taiga",
      "old_growth_pine_taiga",
      "old_growth_spruce_taiga",
      "snowy_taiga",
      "jungle",
      "bamboo_jungle",
      "badlands",
      "eroded_badlands",
      "wooded_badlands"
   );
   private static final Set<String> HIGH = Set.of(
      "jagged_peaks",
      "frozen_peaks",
      "stony_peaks",
      "snowy_slopes",
      "grove",
      "windswept_hills",
      "windswept_gravelly_hills",
      "windswept_forest",
      "windswept_savanna"
   );

   private RegionBiomes() {
   }

   public static String replace(String var0, Region var1) {
      if (var0.equals("river")) {
         return var1 == Region.NORTH ? "frozen_river" : var0;
      } else if (var0.equals("beach")) {
         return var1 == Region.NORTH ? "snowy_beach" : var0;
      } else {
         boolean var2 = OPEN.contains(var0);
         boolean var3 = FOREST.contains(var0);
         boolean var4 = HIGH.contains(var0);
         if (!var2 && !var3 && !var4) {
            return var0;
         } else {
            return switch (var1) {
               case CENTRAL -> var4
               ? (var0.equals("stony_peaks") ? var0 : "windswept_hills")
               : (!var0.equals("meadow") && !var0.equals("cherry_grove") ? (var2 ? "plains" : "forest") : var0);
               case NORTH -> var4 ? (var0.equals("jagged_peaks") ? var0 : "snowy_slopes") : (var2 ? "snowy_plains" : "snowy_taiga");
               case SOUTH -> var4
               ? "windswept_forest"
               : (
                  !var0.equals("swamp") && !var0.equals("mangrove_swamp") && !var0.equals("desert")
                     ? (var2 ? "sparse_jungle" : (var0.contains("birch") ? "bamboo_jungle" : "jungle"))
                     : "swamp"
               );
               case EAST -> var4
               ? "meadow"
               : (
                  var2
                     ? (!var0.equals("plains") && !var0.equals("cherry_grove") ? "meadow" : "cherry_grove")
                     : (!var0.contains("taiga") && !var0.equals("dark_forest") ? "cherry_grove" : "bamboo_jungle")
               );
               case WEST -> var4 ? "eroded_badlands" : (var2 ? "desert" : "badlands");
            };
         }
      }
   }
}
