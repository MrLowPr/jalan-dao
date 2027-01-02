package com.mrlowpr.jalandao.herb;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.protection.Protection;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.worldgen.map.MapPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Menumbuhkan tanaman obat di pegunungan: saat dunia terbentuk dan lambat laun di dekat pemain. */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class HerbGrowth {
    private HerbGrowth() {}

    /** @return true bila satu tanaman tumbuh di kolom itu */
    public static boolean grow(WorldGenLevel level, int x, int z, RandomSource random) {
        if (MapPlan.settlementAt(x, z) != null) return false;
        BlockPos at = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        HerbKind kind = HerbKind.pick(at.getY(), random.nextDouble());
        if (kind == null) return false;
        BlockState there = level.getBlockState(at);
        BlockState below = level.getBlockState(at.below());
        // hanya tanah liar: bukan atap atau lantai bangunan
        boolean wild = below.is(BlockTags.DIRT) || below.is(BlockTags.BASE_STONE_OVERWORLD)
                || below.is(Blocks.SNOW_BLOCK) || below.is(Blocks.GRAVEL) || below.is(Blocks.CALCITE);
        if (!wild || !there.isAir() && !there.is(Blocks.SNOW)) return false;
        level.setBlock(at, ModContent.HERBS.get(kind).get().defaultBlockState(), Block.UPDATE_CLIENTS);
        return true;
    }

    /** Tiap setengah menit, satu tanaman bisa tumbuh lagi di gunung sekitar pemain. */
    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD || level.getGameTime() % 600 != 300
                || level.getChunkSource().getGenerator() instanceof FlatLevelSource) return;
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) continue;
            for (int attempt = 0; attempt < 8; attempt++) {
                int x = player.getBlockX() + level.random.nextInt(97) - 48;
                int z = player.getBlockZ() + level.random.nextInt(97) - 48;
                if (!level.hasChunk(x >> 4, z >> 4)) continue;
                BlockPos at = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                if (!Protection.isProtected(level, at) && grow(level, x, z, level.random)) break;
            }
        }
    }
}
