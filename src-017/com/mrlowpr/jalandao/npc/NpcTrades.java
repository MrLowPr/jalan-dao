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

   private static ItemStack stack(ItemLike item, int count) {
      return new ItemStack(item, count);
   }

   private static MerchantOffer offer(ItemStack cost, ItemStack result, int uses) {
      return new MerchantOffer(cost, result, uses, 1, 0.0F);
   }

   public static MerchantOffers create(NpcKind kind) {
      Item stone = (Item)ModContent.SPIRIT_STONE.get();
      Item core = (Item)ModContent.BEAST_CORE.get();
      Item grass = ((Block)ModContent.SPIRIT_GRASS.get()).asItem();
      Item coin = (Item)ModContent.GOLD_COIN.get();
      MerchantOffers offers = new MerchantOffers();
      switch (kind) {
         case PETANI:
            offers.add(offer(stack(Items.WHEAT, 16), stack(coin, 4), 12));
            offers.add(offer(stack(coin, 3), stack(Items.BREAD, 6), 12));
            offers.add(offer(stack(coin, 8), stack(Items.GOLDEN_CARROT, 4), 8));
            break;
         case PEMETIK_HERBA:
            offers.add(offer(stack(coin, 10), stack(grass, 3), 8));
            offers.add(offer(stack(grass, 4), stack(coin, 5), 12));
            break;
         case TABIB:
            offers.add(offer(stack(stone, 6), stack((ItemLike)ModContent.QI_PILL.get(), 2), 8));
            offers.add(offer(stack(stone, 16), stack((ItemLike)ModContent.FOUNDATION_PILL.get(), 1), 2));
            offers.add(offer(stack(stone, 32), stack((ItemLike)ModContent.GOLDEN_CORE_PILL.get(), 1), 1));
            break;
         case PEDAGANG:
            offers.add(offer(stack(coin, 8), stack(stone, 1), 16));
            offers.add(offer(stack(stone, 1), stack(coin, 5), 16));
            offers.add(offer(stack(core, 2), stack(coin, 20), 12));
            offers.add(offer(stack(coin, 30), stack((ItemLike)ModContent.MEDITATION_MAT.get(), 1), 4));
            offers.add(offer(stack(coin, 40), stack(Items.ENDER_PEARL, 2), 6));
            offers.add(offer(stack(coin, 60), stack((ItemLike)ModContent.TALISMAN_TIGER.get(), 1), 2));
            break;
         case GEROBAK:
            offers.add(offer(stack(coin, 2), stack(Items.BREAD, 8), 16));
            offers.add(offer(stack(coin, 3), stack(Items.TORCH, 16), 16));
            offers.add(offer(stack(coin, 5), stack(Items.COOKED_BEEF, 6), 12));
            offers.add(offer(stack(coin, 8), stack(Items.OAK_BOAT, 1), 6));
            break;
         case PANDAI_ARTEFAK:
            offers.add(new MerchantOffer(stack(stone, 24), stack(Items.IRON_SWORD, 1), stack((ItemLike)ModContent.FLYING_SWORD.get(), 1), 1, 1, 0.0F));
            offers.add(offer(stack(coin, 64), stack((ItemLike)ModContent.TALISMAN_REMNANT.get(), 1), 1));
            offers.add(new MerchantOffer(stack(coin, 64), stack(coin, 48), stack((ItemLike)ModContent.TALISMAN_DEMON.get(), 1), 1, 1, 0.0F));
            offers.add(offer(stack(coin, 30), stack(Items.EXPERIENCE_BOTTLE, 8), 6));
      }

      return offers;
   }
}
