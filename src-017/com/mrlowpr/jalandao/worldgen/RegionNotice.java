package com.mrlowpr.jalandao.worldgen;

import com.mrlowpr.jalandao.worldgen.map.MapPlan;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class RegionNotice {
   private static final Map<UUID, Region> LAST = new HashMap<>();

   private RegionNotice() {
   }

   @SubscribeEvent
   public static void tick(PlayerTickEvent event) {
      if (event.phase == Phase.END && event.player instanceof ServerPlayer player) {
         if (player.tickCount % 60 == 0 && player.level().dimension() == Level.OVERWORLD) {
            if (player.serverLevel().getChunkSource().getGenerator().getBiomeSource() instanceof MultiNoiseBiomeSource) {
               MapPlan.Settlement here = MapPlan.settlementAt(player.getBlockX(), player.getBlockZ());
               if (here != null) {
                  player.displayClientMessage(Component.literal(here.title()), true);
               }

               Region now = Region.at(player.getBlockX(), player.getBlockZ());
               if (LAST.put(player.getUUID(), now) != now) {
                  player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 20));
                  player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(now.nameKey())));
               }
            }
         }
      }
   }

   public static void clear() {
      LAST.clear();
   }
}
