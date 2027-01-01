package com.mrlowpr.jalandao.worldgen;

import com.mrlowpr.jalandao.JalanDao;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.animal.horse.TraderLlama;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Pedagang keliling bawaan digantikan Pedagang kultivator. Desa, kuil, pos penjarah, dan puri
 * dimatikan lewat tag data/minecraft/tags/worldgen/biome/has_structure.
 */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class VanillaReplacement {
    private VanillaReplacement() {}

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent event) {
        // yang sudah ada di dunia lama dibiarkan
        if (!event.loadedFromDisk() && (event.getEntity() instanceof WanderingTrader
                || event.getEntity() instanceof TraderLlama)) {
            event.setCanceled(true);
        }
    }
}
