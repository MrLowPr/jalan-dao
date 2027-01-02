package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.herb.HerbKind;
import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;

/** Dagangan tiap NPC: koin emas untuk barang biasa, batu spirit untuk pil dan pedang terbang. */
public final class NpcTrades {
    private NpcTrades() {}

    private static ItemStack stack(ItemLike item, int count) {
        return new ItemStack(item, count);
    }

    private static MerchantOffer offer(ItemStack cost, ItemStack result, int uses) {
        return new MerchantOffer(cost, result, uses, 1, 0f);
    }

    public static MerchantOffers create(NpcKind kind) {
        Item stone = ModContent.SPIRIT_STONE.get();
        Item core = ModContent.BEAST_CORE.get();
        Item grass = ModContent.SPIRIT_GRASS.get().asItem();
        Item coin = ModContent.GOLD_COIN.get();
        MerchantOffers offers = new MerchantOffers();
        switch (kind) {
            case PETANI -> {
                offers.add(offer(stack(Items.WHEAT, 16), stack(coin, 4), 12));
                offers.add(offer(stack(coin, 3), stack(Items.BREAD, 6), 12));
                offers.add(offer(stack(coin, 8), stack(Items.GOLDEN_CARROT, 4), 8));
            }
            case PEMETIK_HERBA -> {
                offers.add(offer(stack(coin, 10), stack(grass, 3), 8));
                offers.add(offer(stack(grass, 4), stack(coin, 5), 12));
                offers.add(offer(stack(coin, 12), stack(ModContent.HERBS.get(HerbKind.LINGZHI).get(), 1), 6));
                offers.add(offer(stack(coin, 15), stack(ModContent.HERBS.get(HerbKind.GINSENG).get(), 1), 4));
            }
            case TABIB -> {
                // pil dibeli dengan batu spirit
                offers.add(offer(stack(stone, 6), stack(ModContent.QI_PILL.get(), 2), 8));
                offers.add(offer(stack(stone, 16), stack(ModContent.FOUNDATION_PILL.get(), 1), 2));
                offers.add(offer(stack(stone, 32), stack(ModContent.GOLDEN_CORE_PILL.get(), 1), 1));
                // tabib membeli semua tanaman obat
                for (HerbKind herb : HerbKind.values()) {
                    offers.add(offer(stack(ModContent.HERBS.get(herb).get(), 2), stack(coin, herb.coins * 2), 16));
                }
            }
            case PEDAGANG -> {
                // penukaran uang
                offers.add(offer(stack(coin, 8), stack(stone, 1), 16));
                offers.add(offer(stack(stone, 1), stack(coin, 5), 16));
                offers.add(offer(stack(core, 2), stack(coin, 20), 12));
                offers.add(offer(stack(coin, 30), stack(ModContent.MEDITATION_MAT.get(), 1), 4));
                offers.add(offer(stack(coin, 40), stack(Items.ENDER_PEARL, 2), 6));
                offers.add(offer(stack(coin, 60), stack(ModContent.TALISMAN_TIGER.get(), 1), 2));
            }
            case GEROBAK -> {
                // pedagang keliling menjual bekal perjalanan dengan harga terjangkau
                offers.add(offer(stack(coin, 2), stack(Items.BREAD, 8), 16));
                offers.add(offer(stack(coin, 3), stack(Items.TORCH, 16), 16));
                offers.add(offer(stack(coin, 5), stack(Items.COOKED_BEEF, 6), 12));
                offers.add(offer(stack(coin, 8), stack(Items.OAK_BOAT, 1), 6));
            }
            case PANDAI_ARTEFAK -> {
                offers.add(new MerchantOffer(stack(stone, 24), stack(Items.IRON_SWORD, 1),
                        stack(ModContent.FLYING_SWORD.get(), 1), 1, 1, 0f));
                offers.add(offer(stack(coin, 64), stack(ModContent.TALISMAN_REMNANT.get(), 1), 1));
                offers.add(new MerchantOffer(stack(coin, 64), stack(coin, 48),
                        stack(ModContent.TALISMAN_DEMON.get(), 1), 1, 1, 0f));
                offers.add(offer(stack(coin, 30), stack(Items.EXPERIENCE_BOTTLE, 8), 6));
            }
            default -> {
            }
        }
        return offers;
    }
}
