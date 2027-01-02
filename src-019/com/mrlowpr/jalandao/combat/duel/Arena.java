package com.mrlowpr.jalandao.combat.duel;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class Arena {
   public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION, JalanDao.id("arena"));
   public static final int HALF = 12;
   public static final int FLOOR_Y = 64;
   public static final int SPACING = 256;

   private Arena() {
   }

   public static BlockPos center(int var0) {
      return new BlockPos(var0 * 256, 64, 0);
   }

   public static boolean outside(BlockPos var0, double var1, double var3, double var5) {
      return Math.abs(var1 - (double)var0.getX() - 0.5) > 13.5
         || Math.abs(var5 - (double)var0.getZ() - 0.5) > 13.5
         || var3 < (double)(var0.getY() - 3)
         || var3 > (double)(var0.getY() + 30);
   }

   public static void build(ServerLevel var0, BlockPos var1) {
      ArrayList var2 = new ArrayList();

      for (int var3 = -13; var3 <= 13; var3++) {
         for (int var4 = -13; var4 <= 13; var4++) {
            int var5 = Math.max(Math.abs(var3), Math.abs(var4));
            double var6 = Math.sqrt((double)(var3 * var3 + var4 * var4));
            Block var8 = !(Math.abs(var6 - 7.0) < 0.6) && var5 != 12 ? (Block)StructureBlocks.COURTYARD_STONE.get() : (Block)StructureBlocks.JADE_TILE.get();
            set(var0, var1.offset(var3, 0, var4), var8);
            set(var0, var1.offset(var3, -1, var4), (Block)StructureBlocks.DAO_BRICKS.get());
            if (var5 == 13) {
               BlockPos var9 = var1.offset(var3, 1, var4);
               set(var0, var9, (Block)StructureBlocks.DAO_BRICK_WALL.get());
               var2.add(var9);
            }
         }
      }

      for (BlockPos var15 : var2) {
         BlockState var18 = var0.getBlockState(var15);
         var0.setBlock(var15, Block.updateFromNeighbourShapes(var18, var0, var15), 2);
      }

      for (int var20 : new int[]{-13, 13}) {
         for (int var10 : new int[]{-13, 13}) {
            for (int var11 = 1; var11 <= 5; var11++) {
               set(var0, var1.offset(var20, var11, var10), (Block)StructureBlocks.CRIMSON_PILLAR.get());
            }

            set(var0, var1.offset(var20, 6, var10), (Block)StructureBlocks.DAO_LANTERN.get());
         }
      }

      for (int var14 = -9; var14 <= 9; var14++) {
         for (int var17 = -18; var17 <= -15; var17++) {
            set(var0, var1.offset(var14, 3, var17), (Block)StructureBlocks.JADE_SLATE.get());
         }
      }
   }

   private static void set(ServerLevel var0, BlockPos var1, Block var2) {
      if (!var0.getBlockState(var1).is(var2)) {
         var0.setBlock(var1, var2.defaultBlockState(), 2);
      }
   }
}
