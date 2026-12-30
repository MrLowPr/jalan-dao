package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;

/** Dagangan tiap NPC. Batu spirit dipakai sebagai uang. */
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
        MerchantOffers offers = new MerchantOffers();
        switch (kind) {
            case PETANI -> {
                offers.add(offer(stack(Items.WHEAT, 16), stack(stone, 1), 12));
                offers.add(offer(stack(stone, 1), stack(Items.BREAD, 6), 12));
                offers.add(offer(stack(stone, 2), stack(Items.GOLDEN_CARROT, 4), 8));
            }
            case PEMETIK_HERBA -> {
                offers.add(offer(stack(stone, 2), stack(grass, 3), 8));
                offers.add(offer(stack(grass, 4), stack(stone, 1), 12));
            }
            case TABIB -> {
                offers.add(offer(stack(stone, 6), stack(ModContent.QI_PILL.get(), 2), 8));
                offers.add(offer(stack(stone, 16), stack(ModContent.FOUNDATION_PILL.get(), 1), 2));
                offers.add(offer(stack(stone, 32), stack(ModContent.GOLDEN_CORE_PILL.get(), 1), 1));
            }
            case PEDAGANG -> {
                offers.add(offer(stack(core, 2), stack(stone, 5), 12));
                offers.add(offer(stack(stone, 6), stack(ModContent.MEDITATION_MAT.get(), 1), 4));
                offers.add(offer(stack(stone, 8), stack(Items.ENDER_PEARL, 2), 6));
                offers.add(offer(stack(stone, 12), stack(ModContent.TALISMAN_TIGER.get(), 1), 2));
            }
            case PANDAI_ARTEFAK -> {
                offers.add(new MerchantOffer(stack(stone, 24), stack(Items.IRON_SWORD, 1),
                        stack(ModContent.FLYING_SWORD.get(), 1), 1, 1, 0f));
                offers.add(offer(stack(stone, 32), stack(ModContent.TALISMAN_REMNANT.get(), 1), 1));
                offers.add(offer(stack(stone, 56), stack(ModContent.TALISMAN_DEMON.get(), 1), 1));
                offers.add(offer(stack(stone, 6), stack(Items.EXPERIENCE_BOTTLE, 8), 6));
            }
            default -> {
            }
        }
        return offers;
    }
}
