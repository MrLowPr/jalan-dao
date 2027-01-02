package com.mrlowpr.jalandao.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MeditationMatBlock extends Block {
   private static final VoxelShape SHAPE = box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);

   public MeditationMatBlock(Properties var1) {
      super(var1);
   }

   public VoxelShape getShape(BlockState var1, BlockGetter var2, BlockPos var3, CollisionContext var4) {
      return SHAPE;
   }

   public boolean canSurvive(BlockState var1, LevelReader var2, BlockPos var3) {
      return !var2.isEmptyBlock(var3.below());
   }

   public BlockState updateShape(BlockState var1, Direction var2, BlockState var3, LevelAccessor var4, BlockPos var5, BlockPos var6) {
      return var1.canSurvive(var4, var5) ? super.updateShape(var1, var2, var3, var4, var5, var6) : Blocks.AIR.defaultBlockState();
   }
}
