package com.mrlowpr.jalandao.path;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public enum Origin {
   BAMBOO(() -> Blocks.DIRT, List.of(Biomes.BAMBOO_JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.JUNGLE)),
   PEACH(() -> Blocks.DIRT, List.of(Biomes.CHERRY_GROVE, Biomes.FLOWER_FOREST, Biomes.MEADOW)),
   SNOW(() -> Blocks.STONE, List.of(Biomes.SNOWY_SLOPES, Biomes.GROVE, Biomes.SNOWY_TAIGA, Biomes.SNOWY_PLAINS)),
   DESERT(() -> Blocks.SANDSTONE, List.of(Biomes.DESERT, Biomes.BADLANDS)),
   SWAMP(() -> Blocks.DIRT, List.of(Biomes.SWAMP, Biomes.MANGROVE_SWAMP)),
   PLAINS(() -> Blocks.DIRT, List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.FOREST));

   private final Supplier<Block> foundation;
   public final List<ResourceKey<Biome>> biomes;

   private Origin(Supplier<Block> var3, List<ResourceKey<Biome>> var4) {
      this.foundation = var3;
      this.biomes = var4;
   }

   public Block foundation() {
      return this.foundation.get();
   }

   public String id() {
      return this.name().toLowerCase(Locale.ROOT);
   }

   public String key() {
      return "origin.jalandao." + this.id();
   }

   @Nullable
   public static Origin byId(String var0) {
      for (Origin var4 : values()) {
         if (var4.id().equals(var0)) {
            return var4;
         }
      }

      return null;
   }
}
