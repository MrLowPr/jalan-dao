package com.mrlowpr.jalandao.path;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.npc.NpcSpawner;
import com.mrlowpr.jalandao.persistence.ProtectionData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.registry.ModEntities;
import com.mrlowpr.jalandao.worldgen.map.MapPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.List;

/** Membangun perkemahan tempat lahir, lalu menebar struktur penting dan kultivator di sekitarnya. */
public final class SpawnSites {
    /** @param spawn tempat pemain berdiri; structures: posisi sudut struktur yang ditebar */
    public record Result(BlockPos spawn, boolean foundBiome, List<String> structures, int npcs) {
        public String report(Origin origin) {
            return "asal " + origin.id() + " spawn " + spawn.getX() + " " + spawn.getY() + " " + spawn.getZ()
                    + " bioma=" + foundBiome + " npc=" + npcs + " struktur=" + String.join(";", structures);
        }
    }

    private static final int CAMP = 9;

    private SpawnSites() {}

    /** @param from titik acuan pencarian bioma; di dunia datar perkemahan dibuat di sini */
    public static Result create(ServerLevel level, Origin origin, BlockPos from) {
        SiteData sites = SiteData.get(level);
        RandomSource random = level.random;
        boolean flat = level.getChunkSource().getGenerator() instanceof FlatLevelSource;
        BlockPos center = sites.center(origin);
        boolean first = center == null;
        boolean foundBiome = !first;
        if (first) {
            center = from;
            if (!flat) {
                BlockPos sea = new BlockPos(from.getX(), level.getSeaLevel(), from.getZ());
                // utamakan bioma khasnya (sakura, hutan bambu, dst.), baru penggantinya
                // radius kecil dan satu lapisan tinggi: pencarian ini menahan server, jadi harus cepat
                var found = level.findClosestBiome3d(biome -> biome.is(origin.biomes.get(0)), sea, 3200, 96, 384);
                if (found == null) {
                    found = level.findClosestBiome3d(biome -> origin.biomes.stream().anyMatch(biome::is), sea, 4800, 127, 384);
                }
                if (found != null) {
                    center = found.getFirst();
                    foundBiome = true;
                }
            }
        }

        // perkemahan tidak boleh menimpa kota
        while (!flat && MapPlan.settlementAt(center.getX(), center.getZ()) != null) center = center.offset(200, 0, 0);

        // tiap pemain mendapat perkemahan (dan petinya) sendiri, berjajar 24 blok
        int index = sites.camps(origin);
        int wantedX = center.getX() + (index % 4) * 24;
        int wantedZ = center.getZ() + (index / 4) * 24;
        BlockPos camp = flattest(level, wantedX, wantedZ, CAMP, CAMP, first && !flat ? 5 : 2);
        // lapis 0 templat adalah ruang harta di bawah lantai
        BlockPos corner = camp.below();
        place(level, origin.foundation(), "lahir_" + origin.id(), corner, 1);
        BlockPos spawn = corner.offset(CAMP / 2, 2, CAMP / 2);
        sites.addCamp(origin, camp);

        List<String> placed = new ArrayList<>();
        int npcs = 0;
        if (first && !flat) {
            double angle = random.nextDouble() * Math.PI * 2;
            String[] names = {"paviliun", "altar_urat", "makam_kuno"};
            for (int i = 0; i < names.length; i++) {
                // satu struktur per perempat lingkaran supaya tidak saling menimpa
                double a = angle + i * Math.PI / 2 + (random.nextDouble() - 0.5) * 0.5;
                int distance = 80 + random.nextInt(81);
                Vec3i size = level.getStructureManager().getOrCreate(JalanDao.id(names[i])).getSize();
                BlockPos at = flattest(level, spawn.getX() + (int) (Math.cos(a) * distance) - size.getX() / 2,
                        spawn.getZ() + (int) (Math.sin(a) * distance) - size.getZ() / 2, size.getX(), size.getZ(), 3);
                // makam terkubur: lapis 8 templatnya sejajar tanah
                boolean buried = names[i].equals("makam_kuno");
                BlockPos origin0 = buried ? at.below(8) : at;
                place(level, origin.foundation(), names[i], origin0, buried ? 8 : 0);
                placed.add(names[i] + " " + origin0.getX() + " " + origin0.getY() + " " + origin0.getZ());
            }
        }
        if (first && !flat) {
            // satu pulau melayang terlihat dari perkemahan
            double start = random.nextDouble() * Math.PI * 2;
            // pulau tidak boleh melayang di atas air; bila semua arah berair, tidak dibuat
            for (int turn = 0; turn < 8; turn++) {
                double a = start + turn * Math.PI / 4;
                BlockPos at = new BlockPos(spawn.getX() + (int) (Math.cos(a) * 60) - 19,
                        Math.min(level.getMaxBuildHeight() - 40, Math.max(spawn.getY() + 40, 130)),
                        spawn.getZ() + (int) (Math.sin(a) * 60) - 19);
                if (!overLand(level, at, 38)) continue;
                island(level, "pulau_sekte", at);
                break;
            }
        }
        if (first) npcs = scatterNpcs(level, spawn, random);
        if (first) {
            // halaman sekte terdekat dari tempat lahir, untuk ditunjukkan ke anggota sekte
            SectLayout.Place nearest = null;
            for (SectLayout.Place sect : SectLayout.all(level.getSeed())) {
                if (nearest == null || spawn.distSqr(new BlockPos(sect.x(), spawn.getY(), sect.z()))
                        < spawn.distSqr(new BlockPos(nearest.x(), spawn.getY(), nearest.z()))) nearest = sect;
            }
            sites.hall(origin, new BlockPos(nearest.x(), level.getSeaLevel() + 1, nearest.z()));
        }
        return new Result(spawn, foundBiome, placed, npcs);
    }

    /** Mencari petak paling rata di sekitar titik; y yang dikembalikan adalah blok permukaan tanah. */
    static BlockPos flattest(ServerLevel level, int x, int z, int width, int depth, int rings) {
        BlockPos best = null;
        int bestScore = Integer.MAX_VALUE;
        for (int r = 0; r <= rings && bestScore > 2; r++) {
            for (int dx = -r; dx <= r && bestScore > 2; dx++) {
                for (int dz = -r; dz <= r && bestScore > 2; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int px = x + dx * 12;
                    int pz = z + dz * 12;
                    int min = Integer.MAX_VALUE;
                    int max = Integer.MIN_VALUE;
                    int sum = 0;
                    int water = 0;
                    for (int[] point : new int[][]{{0, 0}, {width - 1, 0}, {0, depth - 1}, {width - 1, depth - 1}, {width / 2, depth / 2}}) {
                        BlockPos ground = ground(level, px + point[0], pz + point[1]);
                        min = Math.min(min, ground.getY());
                        max = Math.max(max, ground.getY());
                        sum += ground.getY();
                        if (!level.getFluidState(ground).isEmpty()) water++;
                    }
                    int score = max - min + water * 3 + r / 2;
                    if (score < bestScore) {
                        bestScore = score;
                        best = new BlockPos(px, Math.round(sum / 5f), pz);
                    }
                }
            }
        }
        return best;
    }

    /** Blok permukaan teratas, melewati pohon dan tumbuhan. Memaksa chunk dibuat. */
    private static BlockPos ground(ServerLevel level, int x, int z) {
        level.getChunk(x >> 4, z >> 4);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
        while (pos.getY() > level.getMinBuildHeight()) {
            BlockState state = level.getBlockState(pos);
            boolean plant = state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES) || state.is(Blocks.BAMBOO)
                    || state.is(Blocks.MUSHROOM_STEM) || state.is(Blocks.MANGROVE_ROOTS)
                    || state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty();
            if (!plant) break;
            pos.move(Direction.DOWN);
        }
        return pos.immutable();
    }

    /** Menaruh templat; kolom di bawahnya ditopang supaya bangunan tidak menggantung. */
    static void place(ServerLevel level, Block foundation, String name, BlockPos corner, int groundLayer) {
        StructureTemplate template = level.getStructureManager().getOrCreate(JalanDao.id(name));
        Vec3i size = template.getSize();
        for (int x = 0; x < size.getX(); x++) {
            for (int z = 0; z < size.getZ(); z++) {
                BlockPos.MutableBlockPos below = corner.offset(x, -1, z).mutable();
                level.getChunk(below.getX() >> 4, below.getZ() >> 4);
                // sampai tanah padat, termasuk menembus air sampai dasar
                for (int i = 0; i < 64 && (level.getBlockState(below).canBeReplaced()
                        || level.getBlockState(below).is(BlockTags.LEAVES)); i++) {
                    level.setBlock(below, foundation.defaultBlockState(), 2);
                    below.move(Direction.DOWN);
                }
                // bersihkan batang dan daun yang menjulang di atas bangunan
                for (int y = size.getY(); y < size.getY() + 8; y++) {
                    BlockPos above = corner.offset(x, y, z);
                    BlockState state = level.getBlockState(above);
                    if (state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES)) level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        template.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.random, 2);
        ProtectionData.get(level).add(new BoundingBox(corner.getX(), corner.getY() - 1, corner.getZ(),
                corner.getX() + size.getX() - 1, corner.getY() + size.getY(), corner.getZ() + size.getZ() - 1));
    }

    private static boolean overLand(ServerLevel level, BlockPos corner, int width) {
        for (int x = 0; x <= 4; x++) {
            for (int z = 0; z <= 4; z++) {
                if (!level.getFluidState(ground(level, corner.getX() + width * x / 4, corner.getZ() + width * z / 4)).isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Pulau melayang: ditaruh apa adanya, tanpa fondasi ke tanah. */
    private static void island(ServerLevel level, String name, BlockPos corner) {
        StructureTemplate template = level.getStructureManager().getOrCreate(JalanDao.id(name));
        Vec3i size = template.getSize();
        for (int x = 0; x <= size.getX() >> 4; x++) {
            for (int z = 0; z <= size.getZ() >> 4; z++) level.getChunk((corner.getX() >> 4) + x, (corner.getZ() >> 4) + z);
        }
        template.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.random, 2);
        ProtectionData.get(level).add(new BoundingBox(corner.getX(), corner.getY(), corner.getZ(),
                corner.getX() + size.getX() - 1, corner.getY() + size.getY(), corner.getZ() + size.getZ() - 1));
    }

    /** Beberapa kultivator ramah acak yang menetap di sekitar tempat lahir. */
    private static int scatterNpcs(ServerLevel level, BlockPos spawn, RandomSource random) {
        int wanted = 4 + random.nextInt(3);
        int made = 0;
        for (int attempt = 0; attempt < wanted * 4 && made < wanted; attempt++) {
            double a = random.nextDouble() * Math.PI * 2;
            int distance = 9 + random.nextInt(16);
            BlockPos ground = ground(level, spawn.getX() + (int) (Math.cos(a) * distance), spawn.getZ() + (int) (Math.sin(a) * distance));
            if (!level.getFluidState(ground).isEmpty()) continue;
            CultivatorEntity npc = ModEntities.CULTIVATOR.get().create(level);
            if (npc == null) break;
            npc.moveTo(ground.getX() + 0.5, ground.getY() + 1, ground.getZ() + 0.5, random.nextFloat() * 360, 0);
            if (!level.noCollision(npc)) continue;
            NpcKind kind = NpcSpawner.pick(random, Realm.MORTAL, true);
            npc.setKind(kind);
            npc.settle(npc.blockPosition());
            level.addFreshEntity(npc);
            made++;
        }
        return made;
    }
}
