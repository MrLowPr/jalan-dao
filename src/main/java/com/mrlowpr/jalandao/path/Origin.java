package com.mrlowpr.jalandao.path;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Tempat lahir yang bisa dipilih. Tiap tempat punya anugerah tersembunyi yang sengaja
 * tidak ditampilkan di layar pemilihan; pemain menemukannya saat pertama kali bersila.
 */
public enum Origin {
    BAMBOO(() -> Blocks.DIRT, List.of(Biomes.BAMBOO_JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.JUNGLE)),
    PEACH(() -> Blocks.DIRT, List.of(Biomes.CHERRY_GROVE, Biomes.FLOWER_FOREST, Biomes.MEADOW)),
    SNOW(() -> Blocks.STONE, List.of(Biomes.SNOWY_SLOPES, Biomes.GROVE, Biomes.SNOWY_TAIGA, Biomes.SNOWY_PLAINS)),
    DESERT(() -> Blocks.SANDSTONE, List.of(Biomes.DESERT, Biomes.BADLANDS)),
    SWAMP(() -> Blocks.DIRT, List.of(Biomes.SWAMP, Biomes.MANGROVE_SWAMP)),
    PLAINS(() -> Blocks.DIRT, List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.FOREST));

    /** Blok penopang di bawah bangunan kalau tanahnya tidak rata. */
    private final Supplier<Block> foundation;
    public final List<ResourceKey<Biome>> biomes;

    Origin(Supplier<Block> foundation, List<ResourceKey<Biome>> biomes) {
        this.foundation = foundation;
        this.biomes = biomes;
    }

    public Block foundation() {
        return foundation.get();
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String key() {
        return "origin.jalandao." + id();
    }

    @Nullable
    public static Origin byId(String id) {
        for (Origin origin : values()) {
            if (origin.id().equals(id)) return origin;
        }
        return null;
    }
}
