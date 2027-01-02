package com.mrlowpr.jalandao.combat.duel;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import java.util.ArrayList;
import java.util.List;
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

   public static BlockPos center(int slot) {
      return new BlockPos(slot * 256, 64, 0);
   }

   public static boolean outside(BlockPos center, double x, double y, double z) {
      return Math.abs(x - (double)center.getX() - 0.5) > 13.5
         || Math.abs(z - (double)center.getZ() - 0.5) > 13.5
         || y < (double)(center.getY() - 3)
         || y > (double)(center.getY() + 30);
   }

   public static void build(ServerLevel level, BlockPos center) {
      List<BlockPos> walls = new ArrayList<>();

      for (int x = -13; x <= 13; x++) {
         for (int z = -13; z <= 13; z++) {
            int ring = Math.max(Math.abs(x), Math.abs(z));
            double radius = Math.sqrt((double)(x * x + z * z));
            Block floor = !(Math.abs(radius - 7.0) < 0.6) && ring != 12 ? (Block)StructureBlocks.COURTYARD_STONE.get() : (Block)StructureBlocks.JADE_TILE.get();
            set(level, center.offset(x, 0, z), floor);
            set(level, center.offset(x, -1, z), (Block)StructureBlocks.DAO_BRICKS.get());
            if (ring == 13) {
               BlockPos wall = center.offset(x, 1, z);
               set(level, wall, (Block)StructureBlocks.DAO_BRICK_WALL.get());
               walls.add(wall);
            }
         }
      }

      for (BlockPos wall : walls) {
         BlockState state = level.getBlockState(wall);
         level.setBlock(wall, Block.updateFromNeighbourShapes(state, level, wall), 2);
      }

      for (int x : new int[]{-13, 13}) {
         for (int zx : new int[]{-13, 13}) {
            for (int y = 1; y <= 5; y++) {
               set(level, center.offset(x, y, zx), (Block)StructureBlocks.CRIMSON_PILLAR.get());
            }

            set(level, center.offset(x, 6, zx), (Block)StructureBlocks.DAO_LANTERN.get());
         }
      }

      for (int x = -9; x <= 9; x++) {
         for (int zx = -18; zx <= -15; zx++) {
            set(level, center.offset(x, 3, zx), (Block)StructureBlocks.JADE_SLATE.get());
         }
      }
   }

   private static void set(ServerLevel level, BlockPos pos, Block block) {
      if (!level.getBlockState(pos).is(block)) {
         level.setBlock(pos, block.defaultBlockState(), 2);
      }
   }
}
