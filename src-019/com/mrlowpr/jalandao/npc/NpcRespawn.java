package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.persistence.RespawnData;
import com.mrlowpr.jalandao.registry.ModEntities;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.TickEvent.LevelTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class NpcRespawn {
   private static final long DAY = 24000L;

   private NpcRespawn() {
   }

   public static long due(long var0, RandomSource var2) {
      return var0 + 48000L + (long)var2.nextInt(48001);
   }

   @SubscribeEvent
   public static void tick(LevelTickEvent var0) {
      if (var0.phase == Phase.END && var0.level instanceof ServerLevel var1) {
         if (var1.getGameTime() % 200L == 0L) {
            revive(var1, var1.getGameTime());
         }
      }
   }

   public static int revive(ServerLevel var0, long var1) {
      RespawnData var3 = RespawnData.get(var0);
      int var4 = 0;
      Iterator var5 = var3.waiting.iterator();

      while (var5.hasNext()) {
         RespawnData.Entry var6 = (RespawnData.Entry)var5.next();
         BlockPos var7 = var6.home();
         if (var6.due() <= var1 && var0.isPositionEntityTicking(var7)) {
            NpcKind var8 = NpcKind.byId(var6.kind());
            if (!var8.hostile() || var0.getDifficulty() != Difficulty.PEACEFUL) {
               CultivatorEntity var9 = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var0);
               if (var9 == null) {
                  break;
               }

               var9.moveTo((double)var7.getX() + 0.5, (double)var7.getY(), (double)var7.getZ() + 0.5, var0.random.nextFloat() * 360.0F, 0.0F);
               var9.setKind(var8);
               var9.settle(var7);
               if (var0.addFreshEntity(var9)) {
                  var5.remove();
                  var3.setDirty();
                  var4++;
               }
            }
         }
      }

      return var4;
   }
}
