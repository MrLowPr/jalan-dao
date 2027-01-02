package com.mrlowpr.jalandao.worldgen.map;

import com.mojang.serialization.Codec;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.path.SectLayout;
import com.mrlowpr.jalandao.registry.ModEntities;
import java.util.Iterator;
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
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class MapFeature extends Feature<NoneFeatureConfiguration> {
   private static final int CLEAR = 30;
   private static final int ROAD_CLEAR_MIN = 18;
   private static final int PIECE = 2;

   public MapFeature(Codec<NoneFeatureConfiguration> var1) {
      super(var1);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> var1) {
      WorldGenLevel var2 = var1.level();
      ChunkGenerator var3 = var1.chunkGenerator();
      if (!(var3 instanceof FlatLevelSource) && var2.getLevel().dimension() == Level.OVERWORLD) {
         int var4 = var1.origin().getX() >> 4 << 4;
         int var5 = var1.origin().getZ() >> 4 << 4;
         SectSites.Plan var6 = SectSites.of(var2.getLevel());
         List var7 = var6.roads().stream().filter(var2x -> RoadLayout.measure(var2x, var4 + 8, var5 + 8).dist() < 28.0).toList();
         boolean var8 = false;

         for (int var9 = var4; var9 < var4 + 16; var9++) {
            for (int var10 = var5; var10 < var5 + 16; var10++) {
               MapPlan.Settlement var11 = MapPlan.settlementAt(var9, var10);
               if (var11 != null) {
                  this.city(var2, var3, var1, var11, var9, var10);
                  var8 = true;
               } else if (!var7.isEmpty()) {
                  var8 |= this.roadColumn(var2, var6, var7, var9, var10);
               }
            }
         }

         if (!var7.isEmpty()) {
            var8 |= this.roadProps(var2, var3, var6, var7, var4, var5);
            var8 |= this.roadsideTrees(var2, var3, var6, var7, var4, var5);
         }

         return var8;
      } else {
         return false;
      }
   }

   private void city(final WorldGenLevel var1, ChunkGenerator var2, final FeaturePlaceContext<?> var3, MapPlan.Settlement var4, final int var5, final int var6) {
      final int var7 = Math.max(var1.getSeaLevel(), var2.getBaseHeight(var4.x(), var4.z(), Types.OCEAN_FLOOR_WG, var1, var1.getLevel().getChunkSource().randomState()) - 1);
      MutableBlockPos var8 = new MutableBlockPos();
      int var9 = Math.max(var7 + 30, var1.getHeight(Types.WORLD_SURFACE_WG, var5, var6));

      for (int var10 = var7 + 1; var10 <= var9; var10++) {
         if (!var1.getBlockState(var8.set(var5, var10, var6)).isAir()) {
            var1.setBlock(var8, Blocks.AIR.defaultBlockState(), 2);
         }
      }

      for (int var12 = var7 - 1; var12 > var1.getMinBuildHeight(); var12--) {
         BlockState var11 = var1.getBlockState(var8.set(var5, var12, var6));
         if (!var11.canBeReplaced() && !var11.is(BlockTags.LEAVES)) {
            break;
         }

         var1.setBlock(var8, state("jalandao:foundation_stone"), 2);
      }

      CityShape.column(var4, var5 - var4.minX(), var6 - var4.minZ(), new CityShape.Out() {
         @Override
         public void set(int var1x, String var2) {
            var1.setBlock(new BlockPos(var5, var7 + var1x, var6), MapFeature.state(var2), 2);
         }

         @Override
         public void npc(int var1x, String var2) {
            CultivatorEntity var3x = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var1.getLevel());
            if (var3x != null) {
               var3x.moveTo((double)var5 + 0.5, (double)(var7 + var1x), (double)var6 + 0.5, var3.random().nextFloat() * 360.0F, 0.0F);
               var3x.setKind(NpcKind.byId(var2));
               var3x.settle(new BlockPos(var5, var7 + var1x, var6));
               var1.addFreshEntity(var3x);
            }
         }
      });
   }

   private boolean roadColumn(WorldGenLevel var1, SectSites.Plan var2, List<MapPlan.Segment> var3, int var4, int var5) {
      double var6 = Double.MAX_VALUE;
      double var8 = 0.0;
      MapPlan.Segment var10 = (MapPlan.Segment)var3.get(0);

      for (MapPlan.Segment var12 : var3) {
         RoadLayout.Metric var13 = RoadLayout.measure(var12, var4, var5);
         if (var13.dist() < var6) {
            var6 = var13.dist();
            var8 = var13.along();
            var10 = var12;
         }
      }

      if (var6 > 5.2) {
         return false;
      } else {
         for (SectLayout.Place var24 : var2.sects()) {
            boolean var26 = var2.facing(var24).sideways();
            if (Math.abs(var4 - var24.x()) <= (var26 ? 32 : 24) && Math.abs(var5 - var24.z()) <= (var26 ? 24 : 32)) {
               return false;
            }
         }

         int var23 = var1.getHeight(Types.OCEAN_FLOOR_WG, var4, var5) - 1;
         int var25 = var1.getHeight(Types.WORLD_SURFACE_WG, var4, var5);
         int var27 = var1.getSeaLevel() - 1;
         MutableBlockPos var14 = new MutableBlockPos();

         while (var23 > var1.getMinBuildHeight() && isGrowth(var1.getBlockState(var14.set(var4, var23, var5)))) {
            var23--;
         }

         boolean var15 = var23 < var27;
         int var16 = var15 ? var1.getSeaLevel() : var23;
         int var17 = Math.max(var16 + 18, var25);
         if (var6 > 3.5) {
            if (var15) {
               return false;
            } else {
               boolean var30 = false;

               for (int var33 = var16 + 1; var33 <= var17; var33++) {
                  BlockState var36 = var1.getBlockState(var14.set(var4, var33, var5));
                  if (!var36.isAir() && var36.getFluidState().isEmpty() && isGrowth(var36)) {
                     if (var36.is(BlockTags.LOGS) || var36.is(BlockTags.LEAVES)) {
                        var30 = true;
                     }

                     var1.setBlock(var14, Blocks.AIR.defaultBlockState(), 2);
                  }
               }

               BlockState var34 = var1.getBlockState(var14.set(var4, var16, var5));
               if (var34.getFluidState().isEmpty()
                  && (var6 <= 4.7 || var30)
                  && (
                     var34.is(BlockTags.DIRT)
                        || var34.is(Blocks.GRASS_BLOCK)
                        || var34.is(Blocks.PODZOL)
                        || var34.is(Blocks.COARSE_DIRT)
                        || var34.is(Blocks.SAND)
                        || var34.is(Blocks.GRAVEL)
                  )) {
                  var1.setBlock(var14, state("jalandao:spirit_soil"), 2);
               }

               return var30;
            }
         } else {
            for (int var18 = var16 + 1; var18 <= var17; var18++) {
               BlockState var19 = var1.getBlockState(var14.set(var4, var18, var5));
               if (!var19.isAir() && var19.getFluidState().isEmpty()) {
                  var1.setBlock(var14, Blocks.AIR.defaultBlockState(), 2);
               }
            }

            if (!var15) {
               for (int var28 = var16 - 1; var28 >= var16 - 4 && var28 > var1.getMinBuildHeight(); var28--) {
                  BlockState var31 = var1.getBlockState(var14.set(var4, var28, var5));
                  if (!var31.canBeReplaced() && !var31.is(BlockTags.LEAVES)) {
                     break;
                  }

                  var1.setBlock(var14, state("jalandao:foundation_stone"), 2);
               }
            }

            int var32 = Math.floorMod(var4 * 31 ^ var5 * 17, 23);
            String var29;
            if (var6 > 2.5) {
               var29 = var32 == 0 ? "jalandao:mossy_dao_bricks" : "jalandao:dao_bricks";
            } else if (var6 <= 0.75 && (int)var8 % 4 == 0) {
               var29 = "jalandao:polished_dao_stone";
            } else {
               var29 = var32 == 1 ? "jalandao:cracked_dao_bricks" : "jalandao:courtyard_stone";
            }

            var1.setBlock(var14.set(var4, var16, var5), state(var29), 2);
            if (var15 && (int)var8 % 8 == 0 && var6 > 2.5) {
               for (int var20 = var16 - 1; var20 > var23; var20--) {
                  var1.setBlock(var14.set(var4, var20, var5), state("jalandao:dao_bricks"), 2);
               }
            }

            if (var15 && var6 > 2.5) {
               boolean var35 = Math.abs(var10.x2() - var10.x1()) > Math.abs(var10.z2() - var10.z1());
               String var21 = "jalandao:crimson_fence" + (var35 ? "[east=true,west=true]" : "[north=true,south=true]");
               var1.setBlock(var14.set(var4, var16 + 1, var5), state(var21), 2);
               if ((int)var8 % 16 == 0) {
                  var1.setBlock(var14.set(var4, var16 + 2, var5), state("jalandao:dao_lantern"), 2);
               }
            }

            return true;
         }
      }
   }

   private boolean roadProps(WorldGenLevel var1, ChunkGenerator var2, SectSites.Plan var3, List<MapPlan.Segment> var4, int var5, int var6) {
      List var7 = RoadLayout.propsForChunk(var4, var4, var3.sects(), var1x -> var3.facing(var1x), var5, var6);
      if (var7.isEmpty()) {
         return false;
      } else {
         MutableBlockPos var8 = new MutableBlockPos();
         int var9 = var1.getSeaLevel() - 1;
         boolean var10 = false;

         for (RoadLayout.PropSpot var12 : var7) {
            int var13 = var1.getHeight(Types.OCEAN_FLOOR_WG, var12.x(), var12.z()) - 1;

            while (var13 > var1.getMinBuildHeight() && isGrowth(var1.getBlockState(var8.set(var12.x(), var13, var12.z())))) {
               var13--;
            }

            if (var13 >= var9) {
               for (int var14 = var13 + 1; var14 <= var13 + 6; var14++) {
                  BlockState var15 = var1.getBlockState(var8.set(var12.x(), var14, var12.z()));
                  if (!var15.isAir() && var15.getFluidState().isEmpty()) {
                     var1.setBlock(var8, Blocks.AIR.defaultBlockState(), 2);
                  }
               }

               for (int var16 = var13 - 1; var16 >= var13 - 2 && var16 > var1.getMinBuildHeight(); var16--) {
                  BlockState var17 = var1.getBlockState(var8.set(var12.x(), var16, var12.z()));
                  if (!var17.canBeReplaced() && !var17.is(BlockTags.LEAVES)) {
                     break;
                  }

                  var1.setBlock(var8, state("jalandao:foundation_stone"), 2);
               }

               var1.setBlock(var8.set(var12.x(), var13, var12.z()), state("jalandao:carved_dao_stone"), 2);
               if (var12.lantern()) {
                  var1.setBlock(var8.set(var12.x(), var13 + 1, var12.z()), state("jalandao:crimson_pillar"), 2);
                  var1.setBlock(var8.set(var12.x(), var13 + 2, var12.z()), state("jalandao:crimson_pillar"), 2);
                  var1.setBlock(var8.set(var12.x(), var13 + 3, var12.z()), state("jalandao:road_lantern_post[facing=" + var12.facing() + "]"), 2);
                  var10 = true;
               } else if (var12.milestone()) {
                  var1.setBlock(var8.set(var12.x(), var13 + 1, var12.z()), state("jalandao:road_milestone[facing=" + var12.facing() + "]"), 2);
                  var10 = true;
               }
            }
         }

         return var10;
      }
   }

   private boolean roadsideTrees(WorldGenLevel var1, ChunkGenerator var2, SectSites.Plan var3, List<MapPlan.Segment> var4, int var5, int var6) {
      List var7 = RoadLayout.treesForChunk(var4, var4, var3.sects(), var1x -> var3.facing(var1x), var5, var6);
      if (var7.isEmpty()) {
         return false;
      } else {
         RandomState var8 = var1.getLevel().getChunkSource().randomState();
         int var9 = var1.getSeaLevel();
         MutableBlockPos var10 = new MutableBlockPos();
         boolean var11 = false;
         BlockState var12 = state("jalandao:blossom_trunk");
         BlockState var13 = state("jalandao:spirit_leaves[persistent=true]");
         BlockState var14 = state("jalandao:spirit_soil");
         Iterator var15 = var7.iterator();

         while (true) {
            RoadLayout.TreeSpot var16;
            int var17;
            while (true) {
               if (!var15.hasNext()) {
                  return var11;
               }

               var16 = (RoadLayout.TreeSpot)var15.next();
               var17 = var2.getBaseHeight(var16.x(), var16.z(), Types.OCEAN_FLOOR_WG, var1, var8) - 1;
               if (var17 >= var9 - 1 && var17 > var1.getMinBuildHeight()) {
                  if (var16.x() < var5 || var16.x() >= var5 + 16 || var16.z() < var6 || var16.z() >= var6 + 16) {
                     break;
                  }

                  BlockState var18 = var1.getBlockState(var10.set(var16.x(), var17, var16.z()));
                  if (var18.getFluidState().isEmpty()) {
                     var1.setBlock(var10.set(var16.x(), var17, var16.z()), var14, 2);

                     for (int var19 = var17 - 1; var19 >= var17 - 2 && var19 > var1.getMinBuildHeight(); var19--) {
                        BlockState var20 = var1.getBlockState(var10.set(var16.x(), var19, var16.z()));
                        if (!var20.canBeReplaced() && !var20.is(BlockTags.LEAVES)) {
                           break;
                        }

                        var1.setBlock(var10, state("jalandao:foundation_earth"), 2);
                     }

                     for (int var26 = 1; var26 <= var16.height(); var26++) {
                        var1.setBlock(var10.set(var16.x(), var17 + var26, var16.z()), var12, 2);
                     }

                     var11 = true;
                     break;
                  }
               }
            }

            byte var25 = 2;

            for (int var27 = var16.height() - 1; var27 <= var16.height() + 1; var27++) {
               for (int var28 = -var25; var28 <= var25; var28++) {
                  for (int var21 = -var25; var21 <= var25; var21++) {
                     if (RoadLayout.hasLeaf(var28, var27, var21, var16.height(), var16.seed()) && (var28 != 0 || var21 != 0 || var27 > var16.height())) {
                        int var22 = var16.x() + var28;
                        int var23 = var16.z() + var21;
                        if (var22 >= var5 && var22 < var5 + 16 && var23 >= var6 && var23 < var6 + 16) {
                           BlockState var24 = var1.getBlockState(var10.set(var22, var17 + var27, var23));
                           if (var24.isAir() || var24.canBeReplaced() && var24.getFluidState().isEmpty() || var24.is(BlockTags.LEAVES)) {
                              var1.setBlock(var10, var13, 2);
                              var11 = true;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isGrowth(BlockState var0) {
      return var0.isAir() || var0.is(BlockTags.LEAVES) || var0.is(BlockTags.LOGS) || var0.canBeReplaced() && var0.getFluidState().isEmpty();
   }

   private static BlockState state(String var0) {
      return SectSites.state(var0);
   }
}
