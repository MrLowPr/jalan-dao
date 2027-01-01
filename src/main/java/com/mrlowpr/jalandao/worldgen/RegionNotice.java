package com.mrlowpr.jalandao.worldgen;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.worldgen.map.MapPlan;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Menampilkan nama wilayah saat pemain memasukinya. */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class RegionNotice {
    private static final Map<UUID, Region> LAST = new HashMap<>();

    private RegionNotice() {}

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 60 != 0 || player.level().dimension() != Level.OVERWORLD) return;
        // dunia datar tidak punya wilayah
        if (!(player.serverLevel().getChunkSource().getGenerator().getBiomeSource() instanceof MultiNoiseBiomeSource)) return;
        MapPlan.Settlement here = MapPlan.settlementAt(player.getBlockX(), player.getBlockZ());
        if (here != null) player.displayClientMessage(Component.literal(here.title()), true);
        Region now = Region.at(player.getBlockX(), player.getBlockZ());
        if (LAST.put(player.getUUID(), now) == now) return;
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 20));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(now.nameKey())));
    }

    public static void clear() {
        LAST.clear();
    }
}
