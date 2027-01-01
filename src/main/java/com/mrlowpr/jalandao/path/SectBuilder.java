package com.mrlowpr.jalandao.path;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import com.mrlowpr.jalandao.worldgen.Region;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Membangun sekte saat pertama kali ada pemain yang mendekat, satu per putaran. */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class SectBuilder {
    private static final int BUILD_RANGE = 200;
    private static final int WIDTH = 49;
    private static final int DEPTH = 65;

    private SectBuilder() {}

    /** Sudut halaman sekte yang sudah dibangun. */
    public static final class Built extends SavedData {
        private final CompoundTag tag;

        private Built(CompoundTag tag) {
            this.tag = tag;
        }

        static Built get(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(Built::new, () -> new Built(new CompoundTag()), "jalandao_sects");
        }

        @Override
        public CompoundTag save(CompoundTag out) {
            return out.merge(tag);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD || level.getGameTime() % 40 != 0 || level.players().isEmpty()) return;
        if (level.getChunkSource().getGenerator() instanceof FlatLevelSource) return;
        Built built = Built.get(level);
        for (SectLayout.Place place : SectLayout.all(level.getSeed())) {
            String key = "s" + place.index();
            for (ServerPlayer player : level.players()) {
                double dx = player.getX() - place.x();
                double dz = player.getZ() - place.z();
                double distance = dx * dx + dz * dz;
                if (!built.tag.contains(key)) {
                    if (distance < BUILD_RANGE * BUILD_RANGE) {
                        built.tag.putLong(key, build(level, place).asLong());
                        built.setDirty();
                        return;
                    }
                } else if (distance < 60 * 60) {
                    if (!discovered(level, player, place)) {
                        built.tag.putBoolean(found(player, place), true);
                        built.setDirty();
                    }
                    player.displayClientMessage(Component.literal(place.name()), true);
                }
            }
        }
    }

    private static String found(ServerPlayer player, SectLayout.Place place) {
        return "d" + place.index() + "_" + player.getUUID();
    }

    public static boolean discovered(ServerLevel level, ServerPlayer player, SectLayout.Place place) {
        return Built.get(level).tag.getBoolean(found(player, place));
    }

    /** @return sudut halaman yang dipakai */
    public static BlockPos build(ServerLevel level, SectLayout.Place place) {
        BlockPos at = SpawnSites.flattest(level, place.x() - WIDTH / 2, place.z() - DEPTH / 2, WIDTH, DEPTH, 3);
        String template = place.region() == Region.CENTRAL ? "sekte_sejuk" : "sekte";
        SpawnSites.place(level, StructureBlocks.FOUNDATION_STONE.get(), template, at, 0);
        return at;
    }
}
