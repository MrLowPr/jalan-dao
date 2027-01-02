package com.mrlowpr.jalandao.alchemy;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public class AlchemyFurnaceBlock extends Block {
   public AlchemyFurnaceBlock(Properties var1) {
      super(var1);
   }

   public InteractionResult use(BlockState var1, Level var2, BlockPos var3, Player var4, InteractionHand var5, BlockHitResult var6) {
      if (var4 instanceof ServerPlayer var7) {
         Alchemy.open(var7, var3);
      }

      return InteractionResult.sidedSuccess(var2.isClientSide);
   }
}
