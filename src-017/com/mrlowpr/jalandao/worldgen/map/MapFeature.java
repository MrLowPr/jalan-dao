package com.mrlowpr.jalandao.worldgen.map;

import com.mojang.serialization.Codec;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.path.SectLayout;
import com.mrlowpr.jalandao.registry.ModEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class MapFeature extends Feature<NoneFeatureConfiguration> {
   private static final int CLEAR = 30;
   private static final int PIECE = 2;

   public MapFeature(Codec<NoneFeatureConfiguration> codec) {
      super(codec);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      WorldGenLevel level = context.level();
      ChunkGenerator generator = context.chunkGenerator();
      if (!(generator instanceof FlatLevelSource) && level.getLevel().dimension() == Level.OVERWORLD) {
         int minX = context.origin().getX() >> 4 << 4;
         int minZ = context.origin().getZ() >> 4 << 4;
         SectSites.Plan world = SectSites.of(level.getLevel());
         List<MapPlan.Segment> near = world.roads().stream().filter(s -> distance(s, minX + 8, minZ + 8)[0] < 20.0).toList();
         boolean made = false;

         for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
               MapPlan.Settlement town = MapPlan.settlementAt(x, z);
               if (town != null) {
                  this.city(level, generator, context, town, x, z);
                  made = true;
               } else if (!near.isEmpty()) {
                  made |= this.road(level, world, near, x, z);
               }
            }
         }

         return made;
      } else {
         return false;
      }
   }

   private static double[] distance(MapPlan.Segment s, int x, int z) {
      double dx = (double)(s.x2() - s.x1());
      double dz = (double)(s.z2() - s.z1());
      double length = Math.max(1.0, dx * dx + dz * dz);
      double t = Math.max(0.0, Math.min(1.0, ((double)(x - s.x1()) * dx + (double)(z - s.z1()) * dz) / length));
      return new double[]{Math.hypot((double)(x - s.x1()) - t * dx, (double)(z - s.z1()) - t * dz), t * Math.sqrt(length)};
   }

   private void city(
      final WorldGenLevel level, ChunkGenerator generator, final FeaturePlaceContext<?> context, MapPlan.Settlement town, final int x, final int z
   ) {
      final int base = Math.max(
         level.getSeaLevel(), generator.getBaseHeight(town.x(), town.z(), Types.OCEAN_FLOOR_WG, level, level.getLevel().getChunkSource().randomState()) - 1
      );
      MutableBlockPos pos = new MutableBlockPos();
      int top = Math.max(base + 30, level.getHeight(Types.WORLD_SURFACE_WG, x, z));

      for (int y = base + 1; y <= top; y++) {
         if (!level.getBlockState(pos.set(x, y, z)).isAir()) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
         }
      }

      for (int yx = base - 1; yx > level.getMinBuildHeight(); yx--) {
         BlockState below = level.getBlockState(pos.set(x, yx, z));
         if (!below.canBeReplaced() && !below.is(BlockTags.LEAVES)) {
            break;
         }

         level.setBlock(pos, state("jalandao:foundation_stone"), 2);
      }

      CityShape.column(town, x - town.minX(), z - town.minZ(), new CityShape.Out() {
         @Override
         public void set(int y, String block) {
            level.setBlock(new BlockPos(x, base + y, z), MapFeature.state(block), 2);
         }

         @Override
         public void npc(int y, String kind) {
            CultivatorEntity npc = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(level.getLevel());
            if (npc != null) {
               npc.moveTo((double)x + 0.5, (double)(base + y), (double)z + 0.5, context.random().nextFloat() * 360.0F, 0.0F);
               npc.setKind(NpcKind.byId(kind));
               npc.settle(new BlockPos(x, base + y, z));
               level.addFreshEntity(npc);
            }
         }
      });
   }

   private boolean road(WorldGenLevel level, SectSites.Plan world, List<MapPlan.Segment> near, int x, int z) {
      double best = Double.MAX_VALUE;
      double along = 0.0;
      MapPlan.Segment closest = near.get(0);

      for (MapPlan.Segment s : near) {
         double[] d = distance(s, x, z);
         if (d[0] < best) {
            best = d[0];
            along = d[1];
            closest = s;
         }
      }

      boolean post = best > 4.2 && best <= 5.2 && (int)along % 24 == 0;
      if (best > 3.5 && !post) {
         return false;
      } else {
         for (SectLayout.Place sect : world.sects()) {
            boolean turned = world.facing(sect).sideways();
            if (Math.abs(x - sect.x()) <= (turned ? 32 : 24) && Math.abs(z - sect.z()) <= (turned ? 24 : 32)) {
               return false;
            }
         }

         int floor = level.getHeight(Types.OCEAN_FLOOR_WG, x, z) - 1;
         int water = level.getSeaLevel() - 1;
         MutableBlockPos pos = new MutableBlockPos();

         while (floor > level.getMinBuildHeight() && isGrowth(level.getBlockState(pos.set(x, floor, z)))) {
            floor--;
         }

         boolean bridge = floor < water;
         int deck = bridge ? level.getSeaLevel() : floor;

         for (int y = deck + 1; y <= deck + 8; y++) {
            BlockState there = level.getBlockState(pos.set(x, y, z));
            if (!there.isAir() && there.getFluidState().isEmpty()) {
               level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
         }

         level.setBlock(pos.set(x, deck, z), state(best > 2.5 ? "jalandao:dao_bricks" : "jalandao:courtyard_stone"), 2);
         if (bridge && (int)along % 8 == 0 && best > 2.5) {
            for (int yx = deck - 1; yx > floor; yx--) {
               level.setBlock(pos.set(x, yx, z), state("jalandao:dao_bricks"), 2);
            }
         }

         if (bridge && best > 2.5) {
            boolean eastWest = Math.abs(closest.x2() - closest.x1()) > Math.abs(closest.z2() - closest.z1());
            String rail = "jalandao:crimson_fence" + (eastWest ? "[east=true,west=true]" : "[north=true,south=true]");
            level.setBlock(pos.set(x, deck + 1, z), state(rail), 2);
            if ((int)along % 16 == 0) {
               level.setBlock(pos.set(x, deck + 2, z), state("jalandao:dao_lantern"), 2);
            }
         }

         if (post && !bridge) {
            level.setBlock(pos.set(x, deck + 1, z), state("jalandao:crimson_pillar"), 2);
            level.setBlock(pos.set(x, deck + 2, z), state("jalandao:crimson_pillar"), 2);
            level.setBlock(pos.set(x, deck + 3, z), state("jalandao:dao_lantern"), 2);
         }

         return true;
      }
   }

   private static boolean isGrowth(BlockState state) {
      return state.isAir() || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.canBeReplaced() && state.getFluidState().isEmpty();
   }

   private static BlockState state(String text) {
      return SectSites.state(text);
   }
}
