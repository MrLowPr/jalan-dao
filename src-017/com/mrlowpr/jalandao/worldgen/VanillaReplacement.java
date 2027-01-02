package com.mrlowpr.jalandao.worldgen;

import net.minecraft.world.entity.animal.horse.TraderLlama;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class VanillaReplacement {
   private VanillaReplacement() {
   }

   @SubscribeEvent
   public static void join(EntityJoinLevelEvent event) {
      if (!event.loadedFromDisk() && (event.getEntity() instanceof WanderingTrader || event.getEntity() instanceof TraderLlama)) {
         event.setCanceled(true);
      }
   }
}
