package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public final class NpcTrades {
   private NpcTrades() {
   }

   private static ItemStack stack(ItemLike var0, int var1) {
      return new ItemStack(var0, var1);
   }

   private static MerchantOffer offer(ItemStack var0, ItemStack var1, int var2) {
      return new MerchantOffer(var0, var1, var2, 1, 0.0F);
   }

   public static MerchantOffers create(NpcKind var0) {
      Item var1 = (Item)ModContent.SPIRIT_STONE.get();
      Item var2 = (Item)ModContent.BEAST_CORE.get();
      Item var3 = ((Block)ModContent.SPIRIT_GRASS.get()).asItem();
      Item var4 = (Item)ModContent.GOLD_COIN.get();
      MerchantOffers var5 = new MerchantOffers();
      switch (var0) {
         case PETANI:
            var5.add(offer(stack(Items.WHEAT, 16), stack(var4, 4), 12));
            var5.add(offer(stack(var4, 3), stack(Items.BREAD, 6), 12));
            var5.add(offer(stack(var4, 8), stack(Items.GOLDEN_CARROT, 4), 8));
            break;
         case PEMETIK_HERBA:
            var5.add(offer(stack(var4, 10), stack(var3, 3), 8));
            var5.add(offer(stack(var3, 4), stack(var4, 5), 12));
            break;
         case TABIB:
            var5.add(offer(stack(var1, 6), stack((ItemLike)ModContent.QI_PILL.get(), 2), 8));
            var5.add(offer(stack(var1, 16), stack((ItemLike)ModContent.FOUNDATION_PILL.get(), 1), 2));
            var5.add(offer(stack(var1, 32), stack((ItemLike)ModContent.GOLDEN_CORE_PILL.get(), 1), 1));
            break;
         case PEDAGANG:
            var5.add(offer(stack(var4, 8), stack(var1, 1), 16));
            var5.add(offer(stack(var1, 1), stack(var4, 5), 16));
            var5.add(offer(stack(var2, 2), stack(var4, 20), 12));
            var5.add(offer(stack(var4, 30), stack((ItemLike)ModContent.MEDITATION_MAT.get(), 1), 4));
            var5.add(offer(stack(var4, 40), stack(Items.ENDER_PEARL, 2), 6));
            var5.add(offer(stack(var4, 60), stack((ItemLike)ModContent.TALISMAN_TIGER.get(), 1), 2));
            break;
         case GEROBAK:
            var5.add(offer(stack(var4, 2), stack(Items.BREAD, 8), 16));
            var5.add(offer(stack(var4, 3), stack(Items.TORCH, 16), 16));
            var5.add(offer(stack(var4, 5), stack(Items.COOKED_BEEF, 6), 12));
            var5.add(offer(stack(var4, 8), stack(Items.OAK_BOAT, 1), 6));
            break;
         case PANDAI_ARTEFAK:
            var5.add(new MerchantOffer(stack(var1, 24), stack(Items.IRON_SWORD, 1), stack((ItemLike)ModContent.FLYING_SWORD.get(), 1), 1, 1, 0.0F));
            var5.add(offer(stack(var4, 64), stack((ItemLike)ModContent.TALISMAN_REMNANT.get(), 1), 1));
            var5.add(new MerchantOffer(stack(var4, 64), stack(var4, 48), stack((ItemLike)ModContent.TALISMAN_DEMON.get(), 1), 1, 1, 0.0F));
            var5.add(offer(stack(var4, 30), stack(Items.EXPERIENCE_BOTTLE, 8), 6));
      }

      return var5;
   }
}
