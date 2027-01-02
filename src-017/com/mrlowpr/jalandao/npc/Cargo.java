package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.registry.ModContent;
import java.util.UUID;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public final class Cargo {
   public static final int KINDS = 5;

   private Cargo() {
   }

   public static int of(UUID id) {
      return Math.floorMod(id.hashCode(), 5);
   }

   public static ItemStack goods(int kind) {
      return switch (kind) {
         case 0 -> new ItemStack(Items.BREAD, 8);
         case 1 -> new ItemStack((ItemLike)ModContent.QI_PILL.get(), 2);
         case 2 -> new ItemStack(((Block)ModContent.SPIRIT_GRASS.get()).asItem(), 4);
         case 3 -> new ItemStack(Items.WHEAT, 12);
         default -> new ItemStack(Items.COD, 6);
      };
   }
}
