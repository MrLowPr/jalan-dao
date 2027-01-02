package com.mrlowpr.jalandao.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RoadLanternPostBlock extends HorizontalDirectionalBlock {
   private static final VoxelShape POST = box(5.5, 0.0, 5.5, 10.5, 15.0, 10.5);
   private static final VoxelShape NORTH = Shapes.or(
      POST, new VoxelShape[]{box(6.0, 10.0, 0.0, 10.0, 14.0, 7.0), box(5.0, 2.0, 0.5, 11.0, 9.0, 6.5)}
   );
   private static final VoxelShape SOUTH = Shapes.or(
      POST, new VoxelShape[]{box(6.0, 10.0, 9.0, 10.0, 14.0, 16.0), box(5.0, 2.0, 9.5, 11.0, 9.0, 15.5)}
   );
   private static final VoxelShape EAST = Shapes.or(
      POST, new VoxelShape[]{box(9.0, 10.0, 6.0, 16.0, 14.0, 10.0), box(9.5, 2.0, 5.0, 15.5, 9.0, 11.0)}
   );
   private static final VoxelShape WEST = Shapes.or(
      POST, new VoxelShape[]{box(0.0, 10.0, 6.0, 7.0, 14.0, 10.0), box(0.5, 2.0, 5.0, 6.5, 9.0, 11.0)}
   );

   public RoadLanternPostBlock(Properties var1) {
      super(var1);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> var1) {
      var1.add(new Property[]{FACING});
   }

   public BlockState getStateForPlacement(BlockPlaceContext var1) {
      return (BlockState)this.defaultBlockState().setValue(FACING, var1.getHorizontalDirection().getOpposite());
   }

   public VoxelShape getShape(BlockState var1, BlockGetter var2, BlockPos var3, CollisionContext var4) {
      return switch ((Direction)var1.getValue(FACING)) {
         case SOUTH -> SOUTH;
         case EAST -> EAST;
         case WEST -> WEST;
         default -> NORTH;
      };
   }
}
