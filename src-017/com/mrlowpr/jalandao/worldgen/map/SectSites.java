package com.mrlowpr.jalandao.worldgen.map;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mrlowpr.jalandao.path.SectLayout;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class SectSites {
   private static final Map<String, BlockState> STATES = new ConcurrentHashMap<>();
   private static volatile SectSites.Plan plan;

   private SectSites() {
   }

   public static SectSites.Plan of(ServerLevel level) {
      SectSites.Plan current = plan;
      if (current != null && current.seed() == level.getSeed()) {
         return current;
      } else {
         synchronized (SectSites.class) {
            if (plan != null && plan.seed() == level.getSeed()) {
               return plan;
            } else {
               ChunkGenerator generator = level.getChunkSource().getGenerator();
               RandomState random = level.getChunkSource().randomState();
               Coast.Water water = (x, z) -> generator.getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, level, random) < level.getSeaLevel();
               List<SectLayout.Place> sects = SectLayout.all(level.getSeed());
               Map<Integer, Coast.Gate> gates = new ConcurrentHashMap<>();

               for (SectLayout.Place sect : sects) {
                  gates.put(sect.index(), Coast.choose(sect.x(), sect.z(), water));
               }

               List<MapPlan.Segment> roads = MapPlan.roads(level.getSeed(), sectx -> gates.get(sectx.index()));
               plan = new SectSites.Plan(level.getSeed(), sects, gates, roads);
               return plan;
            }
         }
      }
   }

   public static BlockState state(String text) {
      return STATES.computeIfAbsent(text, key -> {
         try {
            return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), key, false).blockState();
         } catch (CommandSyntaxException var2) {
            throw new IllegalStateException("blok peta tidak dikenal: " + key, var2);
         }
      });
   }

   public static void clear() {
      plan = null;
   }

   public static record Plan(long seed, List<SectLayout.Place> sects, Map<Integer, Coast.Gate> gates, List<MapPlan.Segment> roads) {
      public Coast.Facing facing(SectLayout.Place place) {
         return this.gates.get(place.index()).facing();
      }
   }
}
