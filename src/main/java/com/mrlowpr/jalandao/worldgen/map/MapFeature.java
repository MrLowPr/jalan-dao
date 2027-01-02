package com.mrlowpr.jalandao.worldgen.map;

import com.mojang.serialization.Codec;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.path.SectLayout;
import com.mrlowpr.jalandao.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import net.minecraft.server.level.ServerLevel;

import java.util.List;

/** Membangun bagian kota dan jalan yang jatuh di chunk yang sedang dibuat. */
public class MapFeature extends Feature<NoneFeatureConfiguration> {
    private static final int CLEAR = 30;
    private static final int PIECE = 2;
    public MapFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkGenerator generator = context.chunkGenerator();
        if (generator instanceof FlatLevelSource || level.getLevel().dimension() != Level.OVERWORLD) return false;
        int minX = context.origin().getX() >> 4 << 4;
        int minZ = context.origin().getZ() >> 4 << 4;
        SectSites.Plan world = SectSites.of(level.getLevel());
        List<MapPlan.Segment> near = world.roads().stream().filter(s -> distance(s, minX + 8, minZ + 8)[0] < 20).toList();
        boolean made = false;
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                MapPlan.Settlement town = MapPlan.settlementAt(x, z);
                if (town != null) {
                    city(level, generator, context, town, x, z);
                    made = true;
                } else if (!near.isEmpty()) {
                    made |= road(level, world, near, x, z);
                }
            }
        }
        return made;
    }

    /** @return jarak ke ruas jalan dan posisi sepanjang ruas */
    private static double[] distance(MapPlan.Segment s, int x, int z) {
        double dx = s.x2() - s.x1();
        double dz = s.z2() - s.z1();
        double length = Math.max(1, dx * dx + dz * dz);
        double t = Math.max(0, Math.min(1, ((x - s.x1()) * dx + (z - s.z1()) * dz) / length));
        return new double[]{Math.hypot(x - s.x1() - t * dx, z - s.z1() - t * dz), t * Math.sqrt(length)};
    }

    /** Tinggi lantai dasar sebuah kota. */
    public static int baseY(ServerLevel level, ChunkGenerator generator, MapPlan.Settlement town) {
        return Math.max(level.getSeaLevel(), generator.getBaseHeight(town.x(), town.z(),
                Heightmap.Types.OCEAN_FLOOR_WG, level, level.getChunkSource().randomState()) - 1);
    }

    private void city(WorldGenLevel level, ChunkGenerator generator, FeaturePlaceContext<?> context,
                      MapPlan.Settlement town, int x, int z) {
        // tinggi dasar sama untuk seluruh kota, dihitung dari pusatnya
        int base = baseY(level.getLevel(), generator, town);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        // gunung di atas kota dipangkas habis supaya tidak ada sisa yang menggantung
        int top = Math.max(base + CLEAR, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z));
        for (int y = base + 1; y <= top; y++) {
            if (!level.getBlockState(pos.set(x, y, z)).isAir()) level.setBlock(pos, Blocks.AIR.defaultBlockState(), PIECE);
        }
        // padat sampai tanah, juga bila di bawahnya air
        for (int y = base - 1; y > level.getMinBuildHeight(); y--) {
            BlockState below = level.getBlockState(pos.set(x, y, z));
            if (!below.canBeReplaced() && !below.is(BlockTags.LEAVES)) break;
            level.setBlock(pos, state("jalandao:foundation_stone"), PIECE);
        }
        CityShape.column(town, x - town.minX(), z - town.minZ(), new CityShape.Out() {
            @Override
            public void set(int y, String block) {
                level.setBlock(new BlockPos(x, base + y, z), state(block), PIECE);
            }

            @Override
            public void npc(int y, String kind) {
                CultivatorEntity npc = ModEntities.CULTIVATOR.get().create(level.getLevel());
                if (npc == null) return;
                npc.moveTo(x + 0.5, base + y, z + 0.5, context.random().nextFloat() * 360, 0);
                npc.setKind(NpcKind.byId(kind));
                npc.settle(new BlockPos(x, base + y, z));
                level.addFreshEntity(npc);
            }
        });
    }

    private boolean road(WorldGenLevel level, SectSites.Plan world, List<MapPlan.Segment> near, int x, int z) {
        double best = Double.MAX_VALUE;
        double along = 0;
        MapPlan.Segment closest = near.get(0);
        for (MapPlan.Segment s : near) {
            double[] d = distance(s, x, z);
            if (d[0] < best) {
                best = d[0];
                along = d[1];
                closest = s;
            }
        }
        boolean post = best > 4.2 && best <= 5.2 && ((int) along) % 24 == 0;
        if (best > 3.5 && !post) return false;
        for (SectLayout.Place sect : world.sects()) {
            boolean turned = world.facing(sect).sideways();
            if (Math.abs(x - sect.x()) <= (turned ? 32 : 24) && Math.abs(z - sect.z()) <= (turned ? 24 : 32)) return false;
        }
        int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
        int water = level.getSeaLevel() - 1;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        // pohon dan semak di atas jalan dibersihkan; pohon dihitung sebagai lantai oleh heightmap
        while (floor > level.getMinBuildHeight() && isGrowth(level.getBlockState(pos.set(x, floor, z)))) floor--;
        boolean bridge = floor < water;
        int deck = bridge ? level.getSeaLevel() : floor;
        // di pegunungan jalan menyempit jadi setapak supaya lereng tidak tertutup
        if (!bridge && deck > level.getSeaLevel() + 20 && best > 1.5) return false;
        for (int y = deck + 1; y <= deck + 8; y++) {
            BlockState there = level.getBlockState(pos.set(x, y, z));
            // hanya tumbuhan yang dibersihkan; batu dan tanah gunung tidak pernah dipotong
            if (!there.isAir() && there.getFluidState().isEmpty() && isGrowth(there)) level.setBlock(pos, Blocks.AIR.defaultBlockState(), PIECE);
        }
        level.setBlock(pos.set(x, deck, z), state(best > 2.5 ? "jalandao:dao_bricks" : "jalandao:courtyard_stone"), PIECE);
        if (bridge && ((int) along) % 8 == 0 && best > 2.5) {
            // tiang jembatan sampai dasar
            for (int y = deck - 1; y > floor; y--) level.setBlock(pos.set(x, y, z), state("jalandao:dao_bricks"), PIECE);
        }
        if (bridge && best > 2.5) {
            // pagar jembatan, dengan lentera tiap beberapa langkah
            boolean eastWest = Math.abs(closest.x2() - closest.x1()) > Math.abs(closest.z2() - closest.z1());
            String rail = "jalandao:crimson_fence" + (eastWest ? "[east=true,west=true]" : "[north=true,south=true]");
            level.setBlock(pos.set(x, deck + 1, z), state(rail), PIECE);
            if (((int) along) % 16 == 0) level.setBlock(pos.set(x, deck + 2, z), state("jalandao:dao_lantern"), PIECE);
        }
        // di atas air tiang lampu di luar badan jalan akan melayang
        if (post && !bridge) {
            level.setBlock(pos.set(x, deck + 1, z), state("jalandao:crimson_pillar"), PIECE);
            level.setBlock(pos.set(x, deck + 2, z), state("jalandao:crimson_pillar"), PIECE);
            level.setBlock(pos.set(x, deck + 3, z), state("jalandao:dao_lantern"), PIECE);
        }
        return true;
    }

    private static boolean isGrowth(BlockState state) {
        return state.isAir() || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.canBeReplaced() && state.getFluidState().isEmpty();
    }

    private static BlockState state(String text) {
        return SectSites.state(text);
    }
}
