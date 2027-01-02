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

   public static String replace(String biome, Region region) {
      if (biome.equals("river")) {
         return region == Region.NORTH ? "frozen_river" : biome;
      } else if (biome.equals("beach")) {
         return region == Region.NORTH ? "snowy_beach" : biome;
      } else {
         boolean open = OPEN.contains(biome);
         boolean forest = FOREST.contains(biome);
         boolean high = HIGH.contains(biome);
         if (!open && !forest && !high) {
            return biome;
         } else {
            return switch (region) {
               case CENTRAL -> high
               ? (biome.equals("stony_peaks") ? biome : "windswept_hills")
               : (!biome.equals("meadow") && !biome.equals("cherry_grove") ? (open ? "plains" : "forest") : biome);
               case NORTH -> high ? (biome.equals("jagged_peaks") ? biome : "snowy_slopes") : (open ? "snowy_plains" : "snowy_taiga");
               case SOUTH -> high
               ? "windswept_forest"
               : (
                  !biome.equals("swamp") && !biome.equals("mangrove_swamp") && !biome.equals("desert")
                     ? (open ? "sparse_jungle" : (biome.contains("birch") ? "bamboo_jungle" : "jungle"))
                     : "swamp"
               );
               case EAST -> high
               ? "meadow"
               : (
                  open
                     ? (!biome.equals("plains") && !biome.equals("cherry_grove") ? "meadow" : "cherry_grove")
                     : (!biome.contains("taiga") && !biome.equals("dark_forest") ? "cherry_grove" : "bamboo_jungle")
               );
               case WEST -> high ? "eroded_badlands" : (open ? "desert" : "badlands");
            };
         }
      }
   }
}
