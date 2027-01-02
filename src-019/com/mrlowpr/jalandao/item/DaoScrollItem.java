package com.mrlowpr.jalandao.item;

import com.mrlowpr.jalandao.client.ClientHooks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

public class DaoScrollItem extends Item {
   public DaoScrollItem(Properties var1) {
      super(var1);
   }

   public InteractionResultHolder<ItemStack> use(Level var1, Player var2, InteractionHand var3) {
      if (var1.isClientSide) {
         DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientHooks::openPanel);
      }

      return InteractionResultHolder.sidedSuccess(var2.getItemInHand(var3), var1.isClientSide);
   }
}
