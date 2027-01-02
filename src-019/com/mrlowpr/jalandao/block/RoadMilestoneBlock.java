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

public class RoadMilestoneBlock extends HorizontalDirectionalBlock {
   private static final VoxelShape NS = Shapes.or(
      box(2.0, 0.0, 3.0, 14.0, 3.0, 13.0), new VoxelShape[]{box(4.0, 3.0, 5.0, 12.0, 13.0, 11.0), box(2.0, 13.0, 3.0, 14.0, 15.0, 13.0)}
   );
   private static final VoxelShape EW = Shapes.or(
      box(3.0, 0.0, 2.0, 13.0, 3.0, 14.0), new VoxelShape[]{box(5.0, 3.0, 4.0, 11.0, 13.0, 12.0), box(3.0, 13.0, 2.0, 13.0, 15.0, 14.0)}
   );

   public RoadMilestoneBlock(Properties var1) {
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
      Direction var5 = (Direction)var1.getValue(FACING);
      return var5 != Direction.EAST && var5 != Direction.WEST ? NS : EW;
   }
}
