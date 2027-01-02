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

   public static long due(long now, RandomSource random) {
      return now + 48000L + (long)random.nextInt(48001);
   }

   @SubscribeEvent
   public static void tick(LevelTickEvent event) {
      if (event.phase == Phase.END && event.level instanceof ServerLevel level) {
         if (level.getGameTime() % 200L == 0L) {
            revive(level, level.getGameTime());
         }
      }
   }

   public static int revive(ServerLevel level, long now) {
      RespawnData data = RespawnData.get(level);
      int made = 0;
      Iterator<RespawnData.Entry> it = data.waiting.iterator();

      while (it.hasNext()) {
         RespawnData.Entry entry = it.next();
         BlockPos home = entry.home();
         if (entry.due() <= now && level.isPositionEntityTicking(home)) {
            NpcKind kind = NpcKind.byId(entry.kind());
            if (!kind.hostile() || level.getDifficulty() != Difficulty.PEACEFUL) {
               CultivatorEntity npc = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(level);
               if (npc == null) {
                  break;
               }

               npc.moveTo((double)home.getX() + 0.5, (double)home.getY(), (double)home.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
               npc.setKind(kind);
               npc.settle(home);
               if (level.addFreshEntity(npc)) {
                  it.remove();
                  data.setDirty();
                  made++;
               }
            }
         }
      }

      return made;
   }
}
