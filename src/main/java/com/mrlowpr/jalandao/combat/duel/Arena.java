package com.mrlowpr.jalandao.combat.duel;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** Gelanggang di dimensi jalandao:arena. Tiap duel memakai petak sendiri, berjarak 256 blok. */
public final class Arena {
    public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION, JalanDao.id("arena"));
    public static final int HALF = 12;
    public static final int FLOOR_Y = 64;
    public static final int SPACING = 256;

    private Arena() {}

    public static BlockPos center(int slot) {
        return new BlockPos(slot * SPACING, FLOOR_Y, 0);
    }

    /** Keluar gelanggang: melewati tembok, jatuh, atau terbang terlalu tinggi. */
    public static boolean outside(BlockPos center, double x, double y, double z) {
        return Math.abs(x - center.getX() - 0.5) > HALF + 1.5 || Math.abs(z - center.getZ() - 0.5) > HALF + 1.5
                || y < center.getY() - 3 || y > center.getY() + 30;
    }

    public static void build(ServerLevel level, BlockPos center) {
        List<BlockPos> walls = new ArrayList<>();
        for (int x = -HALF - 1; x <= HALF + 1; x++) {
            for (int z = -HALF - 1; z <= HALF + 1; z++) {
                int ring = Math.max(Math.abs(x), Math.abs(z));
                double radius = Math.sqrt(x * x + z * z);
                Block floor = Math.abs(radius - 7) < 0.6 || ring == HALF ? StructureBlocks.JADE_TILE.get()
                        : StructureBlocks.COURTYARD_STONE.get();
                set(level, center.offset(x, 0, z), floor);
                set(level, center.offset(x, -1, z), StructureBlocks.DAO_BRICKS.get());
                if (ring == HALF + 1) {
                    BlockPos wall = center.offset(x, 1, z);
                    set(level, wall, StructureBlocks.DAO_BRICK_WALL.get());
                    walls.add(wall);
                }
            }
        }
        // sambungkan bentuk tembok setelah semua terpasang
        for (BlockPos wall : walls) {
            BlockState state = level.getBlockState(wall);
            level.setBlock(wall, Block.updateFromNeighbourShapes(state, level, wall), 2);
        }
        for (int x : new int[]{-HALF - 1, HALF + 1}) {
            for (int z : new int[]{-HALF - 1, HALF + 1}) {
                for (int y = 1; y <= 5; y++) set(level, center.offset(x, y, z), StructureBlocks.CRIMSON_PILLAR.get());
                set(level, center.offset(x, 6, z), StructureBlocks.DAO_LANTERN.get());
            }
        }
        // panggung penonton di sisi utara
        for (int x = -9; x <= 9; x++) {
            for (int z = -HALF - 6; z <= -HALF - 3; z++) set(level, center.offset(x, 3, z), StructureBlocks.JADE_SLATE.get());
        }
    }

    private static void set(ServerLevel level, BlockPos pos, Block block) {
        if (!level.getBlockState(pos).is(block)) level.setBlock(pos, block.defaultBlockState(), 2);
    }

}
