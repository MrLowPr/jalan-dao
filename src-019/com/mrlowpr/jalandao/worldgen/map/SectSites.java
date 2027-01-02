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

   public static SectSites.Plan of(ServerLevel var0) {
      SectSites.Plan var1 = plan;
      if (var1 != null && var1.seed() == var0.getSeed()) {
         return var1;
      } else {
         synchronized (SectSites.class) {
            if (plan != null && plan.seed() == var0.getSeed()) {
               return plan;
            } else {
               ChunkGenerator var3 = var0.getChunkSource().getGenerator();
               RandomState var4 = var0.getChunkSource().randomState();
               Coast.Water var5 = (var3x, var4x) -> var3.getBaseHeight(var3x, var4x, Types.OCEAN_FLOOR_WG, var0, var4) < var0.getSeaLevel();
               List var6 = SectLayout.all(var0.getSeed());
               ConcurrentHashMap var7 = new ConcurrentHashMap();

               for (SectLayout.Place var9 : var6) {
                  var7.put(var9.index(), Coast.choose(var9.x(), var9.z(), var5));
               }

               List var12 = MapPlan.roads(var0.getSeed(), var1x -> (Coast.Gate)var7.get(var1x.index()));
               plan = new SectSites.Plan(var0.getSeed(), var6, var7, var12);
               return plan;
            }
         }
      }
   }

   public static BlockState state(String var0) {
      return STATES.computeIfAbsent(var0, var0x -> {
         try {
            return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), var0x, false).blockState();
         } catch (CommandSyntaxException var2) {
            throw new IllegalStateException("blok peta tidak dikenal: " + var0x, var2);
         }
      });
   }

   public static void clear() {
      plan = null;
   }

   public static record Plan(long seed, List<SectLayout.Place> sects, Map<Integer, Coast.Gate> gates, List<MapPlan.Segment> roads) {
      public Coast.Facing facing(SectLayout.Place var1) {
         return this.gates.get(var1.index()).facing();
      }
   }
}
