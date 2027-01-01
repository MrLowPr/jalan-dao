package com.mrlowpr.jalandao.worldgen;

import java.util.Set;

/**
 * Bioma pengganti untuk tiap wilayah, sebagai nama bioma vanilla. Bentuk tanah tidak berubah;
 * lautan, pantai, dan gua dibiarkan. Murni Java.
 */
public final class RegionBiomes {
    private static final Set<String> OPEN = Set.of("plains", "sunflower_plains", "meadow", "cherry_grove", "savanna",
            "savanna_plateau", "snowy_plains", "ice_spikes", "desert", "swamp", "mangrove_swamp", "sparse_jungle");
    private static final Set<String> FOREST = Set.of("forest", "flower_forest", "birch_forest", "old_growth_birch_forest",
            "dark_forest", "taiga", "old_growth_pine_taiga", "old_growth_spruce_taiga", "snowy_taiga", "jungle",
            "bamboo_jungle", "badlands", "eroded_badlands", "wooded_badlands");
    private static final Set<String> HIGH = Set.of("jagged_peaks", "frozen_peaks", "stony_peaks", "snowy_slopes", "grove",
            "windswept_hills", "windswept_gravelly_hills", "windswept_forest", "windswept_savanna");

    private RegionBiomes() {}

    /** @return nama bioma pengganti, atau nama asal bila tidak diganti */
    public static String replace(String biome, Region region) {
        if (biome.equals("river")) return region == Region.NORTH ? "frozen_river" : biome;
        if (biome.equals("beach")) return region == Region.NORTH ? "snowy_beach" : biome;
        boolean open = OPEN.contains(biome);
        boolean forest = FOREST.contains(biome);
        boolean high = HIGH.contains(biome);
        if (!open && !forest && !high) return biome;
        return switch (region) {
            case CENTRAL -> {
                if (high) yield biome.equals("stony_peaks") ? biome : "windswept_hills";
                if (biome.equals("meadow") || biome.equals("cherry_grove")) yield biome;
                yield open ? "plains" : "forest";
            }
            case NORTH -> {
                if (high) yield biome.equals("jagged_peaks") ? biome : "snowy_slopes";
                yield open ? "snowy_plains" : "snowy_taiga";
            }
            case SOUTH -> {
                if (high) yield "windswept_forest";
                if (biome.equals("swamp") || biome.equals("mangrove_swamp") || biome.equals("desert")) yield "swamp";
                if (open) yield "sparse_jungle";
                yield biome.contains("birch") ? "bamboo_jungle" : "jungle";
            }
            case EAST -> {
                if (high) yield "meadow";
                if (open) yield biome.equals("plains") || biome.equals("cherry_grove") ? "cherry_grove" : "meadow";
                yield biome.contains("taiga") || biome.equals("dark_forest") ? "bamboo_jungle" : "cherry_grove";
            }
            case WEST -> {
                if (high) yield "eroded_badlands";
                yield open ? "desert" : "badlands";
            }
        };
    }
}
