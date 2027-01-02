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
   public static void tick(PlayerTickEvent var0) {
      if (var0.phase == Phase.END && var0.player instanceof ServerPlayer var1) {
         if (var1.tickCount % 60 == 0 && var1.level().dimension() == Level.OVERWORLD) {
            if (var1.serverLevel().getChunkSource().getGenerator().getBiomeSource() instanceof MultiNoiseBiomeSource) {
               MapPlan.Settlement var4 = MapPlan.settlementAt(var1.getBlockX(), var1.getBlockZ());
               if (var4 != null) {
                  var1.displayClientMessage(Component.literal(var4.title()), true);
               }

               Region var3 = Region.at(var1.getBlockX(), var1.getBlockZ());
               if (LAST.put(var1.getUUID(), var3) != var3) {
                  var1.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 20));
                  var1.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(var3.nameKey())));
               }
            }
         }
      }
   }

   public static void clear() {
      LAST.clear();
   }
}
