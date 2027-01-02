package com.mrlowpr.jalandao.path;

import com.mojang.datafixers.util.Pair;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.npc.NpcSpawner;
import com.mrlowpr.jalandao.persistence.ProtectionData;
import com.mrlowpr.jalandao.registry.ModEntities;
import com.mrlowpr.jalandao.worldgen.map.MapPlan;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public final class SpawnSites {
   private static final int CAMP = 9;

   private SpawnSites() {
   }

   public static SpawnSites.Result create(ServerLevel var0, Origin var1, BlockPos var2) {
      SiteData var3 = SiteData.get(var0);
      RandomSource var4 = var0.random;
      boolean var5 = var0.getChunkSource().getGenerator() instanceof FlatLevelSource;
      BlockPos var6 = var3.center(var1);
      boolean var7 = var6 == null;
      boolean var8 = !var7;
      if (var7) {
         var6 = var2;
         if (!var5) {
            BlockPos var9 = new BlockPos(var2.getX(), var0.getSeaLevel(), var2.getZ());
            Pair var10 = var0.findClosestBiome3d(var1x -> var1x.is(var1.biomes.get(0)), var9, 9600, 64, 64);
            if (var10 == null) {
               var10 = var0.findClosestBiome3d(var1x -> var1.biomes.stream().anyMatch(var1x::is), var9, 12800, 64, 64);
            }

            if (var10 != null) {
               var6 = (BlockPos)var10.getFirst();
               var8 = true;
            }
         }
      }

      while (!var5 && MapPlan.settlementAt(var6.getX(), var6.getZ()) != null) {
         var6 = var6.offset(200, 0, 0);
      }

      int var28 = var3.camps(var1);
      int var29 = var6.getX() + var28 % 4 * 24;
      int var11 = var6.getZ() + var28 / 4 * 24;
      BlockPos var12 = flattest(var0, var29, var11, 9, 9, var7 && !var5 ? 5 : 2);
      BlockPos var13 = var12.below();
      place(var0, var1.foundation(), "lahir_" + var1.id(), var13, 1);
      BlockPos var14 = var13.offset(4, 2, 4);
      var3.addCamp(var1, var12);
      ArrayList var15 = new ArrayList();
      int var16 = 0;
      if (var7 && !var5) {
         double var17 = var4.nextDouble() * Math.PI * 2.0;
         String[] var19 = new String[]{"paviliun", "altar_urat", "makam_kuno"};

         for (int var20 = 0; var20 < var19.length; var20++) {
            double var21 = var17 + (double)var20 * Math.PI / 2.0 + (var4.nextDouble() - 0.5) * 0.5;
            int var23 = 80 + var4.nextInt(81);
            Vec3i var24 = var0.getStructureManager().getOrCreate(JalanDao.id(var19[var20])).getSize();
            BlockPos var25 = flattest(
               var0,
               var14.getX() + (int)(Math.cos(var21) * (double)var23) - var24.getX() / 2,
               var14.getZ() + (int)(Math.sin(var21) * (double)var23) - var24.getZ() / 2,
               var24.getX(),
               var24.getZ(),
               3
            );
            boolean var26 = var19[var20].equals("makam_kuno");
            BlockPos var27 = var26 ? var25.below(8) : var25;
            place(var0, var1.foundation(), var19[var20], var27, var26 ? 8 : 0);
            var15.add(var19[var20] + " " + var27.getX() + " " + var27.getY() + " " + var27.getZ());
         }
      }

      if (var7 && !var5) {
         double var30 = var4.nextDouble() * Math.PI * 2.0;

         for (int var32 = 0; var32 < 8; var32++) {
            double var34 = var30 + (double)var32 * Math.PI / 4.0;
            BlockPos var22 = new BlockPos(
               var14.getX() + (int)(Math.cos(var34) * 60.0) - 19,
               Math.min(var0.getMaxBuildHeight() - 40, Math.max(var14.getY() + 40, 130)),
               var14.getZ() + (int)(Math.sin(var34) * 60.0) - 19
            );
            if (overLand(var0, var22, 38)) {
               island(var0, "pulau_sekte", var22);
               break;
            }
         }
      }

      if (var7) {
         var16 = scatterNpcs(var0, var14, var4);
      }

      if (var7) {
         SectLayout.Place var31 = null;

         for (SectLayout.Place var33 : SectLayout.all(var0.getSeed())) {
            if (var31 == null
               || var14.distSqr(new BlockPos(var33.x(), var14.getY(), var33.z()))
                  < var14.distSqr(new BlockPos(var31.x(), var14.getY(), var31.z()))) {
               var31 = var33;
            }
         }

         var3.hall(var1, new BlockPos(var31.x(), var0.getSeaLevel() + 1, var31.z()));
      }

      return new SpawnSites.Result(var14, var8, var15, var16);
   }

   static BlockPos flattest(ServerLevel var0, int var1, int var2, int var3, int var4, int var5) {
      BlockPos var6 = null;
      int var7 = Integer.MAX_VALUE;

      for (int var8 = 0; var8 <= var5 && var7 > 2; var8++) {
         for (int var9 = -var8; var9 <= var8 && var7 > 2; var9++) {
            for (int var10 = -var8; var10 <= var8 && var7 > 2; var10++) {
               if (Math.max(Math.abs(var9), Math.abs(var10)) == var8) {
                  int var11 = var1 + var9 * 12;
                  int var12 = var2 + var10 * 12;
                  int var13 = Integer.MAX_VALUE;
                  int var14 = Integer.MIN_VALUE;
                  int var15 = 0;
                  int var16 = 0;

                  for (int[] var20 : new int[][]{{0, 0}, {var3 - 1, 0}, {0, var4 - 1}, {var3 - 1, var4 - 1}, {var3 / 2, var4 / 2}}) {
                     BlockPos var21 = ground(var0, var11 + var20[0], var12 + var20[1]);
                     var13 = Math.min(var13, var21.getY());
                     var14 = Math.max(var14, var21.getY());
                     var15 += var21.getY();
                     if (!var0.getFluidState(var21).isEmpty()) {
                        var16++;
                     }
                  }

                  int var22 = var14 - var13 + var16 * 3 + var8 / 2;
                  if (var22 < var7) {
                     var7 = var22;
                     var6 = new BlockPos(var11, Math.round((float)var15 / 5.0F), var12);
                  }
               }
            }
         }
      }

      return var6;
   }

   private static BlockPos ground(ServerLevel var0, int var1, int var2) {
      var0.getChunk(var1 >> 4, var2 >> 4);
      MutableBlockPos var3 = new MutableBlockPos(var1, var0.getHeight(Types.WORLD_SURFACE, var1, var2) - 1, var2);

      while (var3.getY() > var0.getMinBuildHeight()) {
         BlockState var4 = var0.getBlockState(var3);
         boolean var5 = var4.is(BlockTags.LOGS)
            || var4.is(BlockTags.LEAVES)
            || var4.is(Blocks.BAMBOO)
            || var4.is(Blocks.MUSHROOM_STEM)
            || var4.is(Blocks.MANGROVE_ROOTS)
            || var4.getFluidState().isEmpty() && var4.getCollisionShape(var0, var3).isEmpty();
         if (!var5) {
            break;
         }

         var3.move(Direction.DOWN);
      }

      return var3.immutable();
   }

   static void place(ServerLevel var0, Block var1, String var2, BlockPos var3, int var4) {
      StructureTemplate var5 = var0.getStructureManager().getOrCreate(JalanDao.id(var2));
      Vec3i var6 = var5.getSize();

      for (int var7 = 0; var7 < var6.getX(); var7++) {
         for (int var8 = 0; var8 < var6.getZ(); var8++) {
            MutableBlockPos var9 = var3.offset(var7, -1, var8).mutable();
            var0.getChunk(var9.getX() >> 4, var9.getZ() >> 4);

            for (int var10 = 0; var10 < 64 && (var0.getBlockState(var9).canBeReplaced() || var0.getBlockState(var9).is(BlockTags.LEAVES)); var10++) {
               var0.setBlock(var9, var1.defaultBlockState(), 2);
               var9.move(Direction.DOWN);
            }

            for (int var13 = var6.getY(); var13 < var6.getY() + 8; var13++) {
               BlockPos var11 = var3.offset(var7, var13, var8);
               BlockState var12 = var0.getBlockState(var11);
               if (var12.is(BlockTags.LOGS) || var12.is(BlockTags.LEAVES)) {
                  var0.setBlock(var11, Blocks.AIR.defaultBlockState(), 2);
               }
            }
         }
      }

      var5.placeInWorld(var0, var3, var3, new StructurePlaceSettings(), var0.random, 2);
      ProtectionData.get(var0)
         .add(
            new BoundingBox(
               var3.getX(),
               var3.getY() - 1,
               var3.getZ(),
               var3.getX() + var6.getX() - 1,
               var3.getY() + var6.getY(),
               var3.getZ() + var6.getZ() - 1
            )
         );
   }

   private static boolean overLand(ServerLevel var0, BlockPos var1, int var2) {
      for (int var3 = 0; var3 <= 4; var3++) {
         for (int var4 = 0; var4 <= 4; var4++) {
            if (!var0.getFluidState(ground(var0, var1.getX() + var2 * var3 / 4, var1.getZ() + var2 * var4 / 4)).isEmpty()) {
               return false;
            }
         }
      }

      return true;
   }

   private static void island(ServerLevel var0, String var1, BlockPos var2) {
      StructureTemplate var3 = var0.getStructureManager().getOrCreate(JalanDao.id(var1));
      Vec3i var4 = var3.getSize();

      for (int var5 = 0; var5 <= var4.getX() >> 4; var5++) {
         for (int var6 = 0; var6 <= var4.getZ() >> 4; var6++) {
            var0.getChunk((var2.getX() >> 4) + var5, (var2.getZ() >> 4) + var6);
         }
      }

      var3.placeInWorld(var0, var2, var2, new StructurePlaceSettings(), var0.random, 2);
      ProtectionData.get(var0)
         .add(
            new BoundingBox(
               var2.getX(),
               var2.getY(),
               var2.getZ(),
               var2.getX() + var4.getX() - 1,
               var2.getY() + var4.getY(),
               var2.getZ() + var4.getZ() - 1
            )
         );
   }

   private static int scatterNpcs(ServerLevel var0, BlockPos var1, RandomSource var2) {
      int var3 = 4 + var2.nextInt(3);
      int var4 = 0;

      for (int var5 = 0; var5 < var3 * 4 && var4 < var3; var5++) {
         double var6 = var2.nextDouble() * Math.PI * 2.0;
         int var8 = 9 + var2.nextInt(16);
         BlockPos var9 = ground(var0, var1.getX() + (int)(Math.cos(var6) * (double)var8), var1.getZ() + (int)(Math.sin(var6) * (double)var8));
         if (var0.getFluidState(var9).isEmpty()) {
            CultivatorEntity var10 = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var0);
            if (var10 == null) {
               break;
            }

            var10.moveTo((double)var9.getX() + 0.5, (double)(var9.getY() + 1), (double)var9.getZ() + 0.5, var2.nextFloat() * 360.0F, 0.0F);
            if (var0.noCollision(var10)) {
               NpcKind var11 = NpcSpawner.pick(var2, Realm.MORTAL, true);
               var10.setKind(var11);
               var10.settle(var10.blockPosition());
               var0.addFreshEntity(var10);
               var4++;
            }
         }
      }

      return var4;
   }

   public static record Result(BlockPos spawn, boolean foundBiome, List<String> structures, int npcs) {
      public String report(Origin var1) {
         return "asal "
            + var1.id()
            + " spawn "
            + this.spawn.getX()
            + " "
            + this.spawn.getY()
            + " "
            + this.spawn.getZ()
            + " bioma="
            + this.foundBiome
            + " npc="
            + this.npcs
            + " struktur="
            + String.join(";", this.structures);
      }
   }
}
