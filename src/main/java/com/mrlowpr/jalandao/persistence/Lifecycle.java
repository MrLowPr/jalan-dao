package com.mrlowpr.jalandao.persistence;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.boss.BossSealBlock;
import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.Techniques;
import com.mrlowpr.jalandao.path.CharacterCreation;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Semua peta statis di sisi server dikosongkan saat server berhenti. Di game tunggal,
 * JVM tetap hidup saat pemain pindah dunia, jadi tanpa ini keadaan dunia lama terbawa.
 */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class Lifecycle {
    private Lifecycle() {}

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        Cultivation.clearTransient();
        Techniques.clearCooldowns();
        BossSealBlock.clearPending();
        CharacterCreation.clear();
        DuelManager.clear();
        com.mrlowpr.jalandao.contest.Contests.clear();
        com.mrlowpr.jalandao.alchemy.Alchemy.clear();
        com.mrlowpr.jalandao.quest.QuestBoard.clear();
        com.mrlowpr.jalandao.worldgen.RegionNotice.clear();
        com.mrlowpr.jalandao.worldgen.map.SectSites.clear();
    }
}
