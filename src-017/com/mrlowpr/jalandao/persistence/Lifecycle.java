package com.mrlowpr.jalandao.persistence;

import com.mrlowpr.jalandao.alchemy.Alchemy;
import com.mrlowpr.jalandao.boss.BossSealBlock;
import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.Techniques;
import com.mrlowpr.jalandao.path.CharacterCreation;
import com.mrlowpr.jalandao.quest.QuestBoard;
import com.mrlowpr.jalandao.worldgen.RegionNotice;
import com.mrlowpr.jalandao.worldgen.map.SectSites;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class Lifecycle {
   private Lifecycle() {
   }

   @SubscribeEvent
   public static void stopped(ServerStoppedEvent event) {
      Cultivation.clearTransient();
      Techniques.clearCooldowns();
      BossSealBlock.clearPending();
      CharacterCreation.clear();
      DuelManager.clear();
      Alchemy.clear();
      QuestBoard.clear();
      RegionNotice.clear();
      SectSites.clear();
   }
}
