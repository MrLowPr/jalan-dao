package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.persistence.RespawnData;
import com.mrlowpr.jalandao.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Iterator;

/** NPC penetap (dari struktur dan tempat lahir) muncul lagi 2–4 hari gim setelah mati. */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class NpcRespawn {
    private static final long DAY = 24000;

    private NpcRespawn() {}

    public static long due(long now, RandomSource random) {
        return now + 2 * DAY + random.nextInt((int) (2 * DAY) + 1);
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (level.getGameTime() % 200 != 0) return;
        revive(level, level.getGameTime());
    }

    /** Memunculkan semua yang sudah waktunya dan chunk-nya sedang aktif. */
    public static int revive(ServerLevel level, long now) {
        RespawnData data = RespawnData.get(level);
        int made = 0;
        for (Iterator<RespawnData.Entry> it = data.waiting.iterator(); it.hasNext(); ) {
            RespawnData.Entry entry = it.next();
            BlockPos home = entry.home();
            if (entry.due() > now || !level.isPositionEntityTicking(home)) continue;
            NpcKind kind = NpcKind.byId(entry.kind());
            if (kind.hostile() && level.getDifficulty() == Difficulty.PEACEFUL) continue;
            CultivatorEntity npc = ModEntities.CULTIVATOR.get().create(level);
            if (npc == null) break;
            npc.moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, level.random.nextFloat() * 360, 0);
            npc.setKind(kind);
            npc.settle(home);
            if (!level.addFreshEntity(npc)) continue;
            it.remove();
            data.setDirty();
            made++;
        }
        return made;
    }
}
