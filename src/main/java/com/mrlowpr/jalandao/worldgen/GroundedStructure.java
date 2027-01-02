package com.mrlowpr.jalandao.worldgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrlowpr.jalandao.registry.ModWorldgen;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.material.FluidState;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Struktur satu templat yang tidak boleh menggantung di atas air: batal dibuat bila terlalu banyak
 * bagiannya berada di atas air, dan bagian yang tersisa ditopang fondasi padat sampai dasar.
 */
public class GroundedStructure extends Structure {
    public static final Codec<GroundedStructure> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(s -> s.pool),
            HeightProvider.CODEC.fieldOf("start_height").forGetter(s -> s.height),
            Heightmap.Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(s -> s.projection),
            Codec.floatRange(0f, 1f).fieldOf("max_water").forGetter(s -> s.maxWater),
            Codec.BOOL.fieldOf("foundation").forGetter(s -> s.foundation),
            EntranceMode.MAP_CODEC.optionalFieldOf("entrance_mode").forGetter(s -> s.entranceMode)
    ).apply(instance, GroundedStructure::new));

    private final Holder<StructureTemplatePool> pool;
    private final HeightProvider height;
    private final Optional<Heightmap.Types> projection;
    /** Bagian tapak yang boleh berada di atas air, 0 sampai 1. */
    private final float maxWater;
    private final boolean foundation;
    /** OPEN: pintu masuk dipindah ke sisi daratan. WALL: tembok dibuka di sisi daratan. */
    private final EntranceMode entranceMode;

    public GroundedStructure(StructureSettings settings, Holder<StructureTemplatePool> pool, HeightProvider height,
                             Optional<Heightmap.Types> projection, float maxWater, boolean foundation,
                             Optional<EntranceMode> entranceMode) {
        super(settings);
        this.pool = pool;
        this.height = height;
        this.projection = projection;
        this.maxWater = maxWater;
        this.foundation = foundation;
        this.entranceMode = entranceMode.orElse(EntranceMode.OPEN);
    }

    /**
     * Mode pintu masuk. OPEN untuk bangunan terbuka (paviliun, altar, makam):
     * bukaan yang sudah ada di templat dipindah ke sisi daratan. WALL untuk
     * bangunan bertembok (sekte): tembok dibuka di sisi daratan.
     */
    public enum EntranceMode {
        OPEN, WALL;
        public static final com.mojang.serialization.MapCodec<EntranceMode> MAP_CODEC =
                Codec.STRING.xmap(EntranceMode::valueOf, Enum::name).fieldOf("entrance_mode");
    }

    /**
     * Kolom air yang ditandai di {@link #findGenerationPoint} untuk chunk ini.
     * Kunci {@code minX + "," + minZ}; dipakai {@link #afterPlace} untuk memutuskan
     * ke arah mana jembatan harus dibangun dan pintu masuk menghadap ke mana.
     * Struktur ditandai per chunk, bukan per dunia, karena {@link #afterPlace}
     * dipanggil sekali per chunk.
     */
    private static final Map<String, WetMark> WET_MARKS = new HashMap<>();

    private record WetMark(BoundingBox box, boolean[] wet) {}

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        int y = height.sample(context.random(), new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor()));
        BlockPos start = new BlockPos(chunk.getMinBlockX(), y, chunk.getMinBlockZ());
        Optional<GenerationStub> found = JigsawPlacement.addPieces(context, pool, Optional.empty(), 1, start, false, projection, 80);
        if (found.isEmpty()) return found;
        StructurePiecesBuilder pieces = found.get().getPiecesBuilder();
        if (pieces.isEmpty()) return Optional.empty();
        BoundingBox box = pieces.getBoundingBox();
        boolean[] wet = wetColumns(context, box);
        float share = 0f;
        for (boolean w : wet) if (w) share += 1f;
        share /= wet.length;
        if (share > maxWater) return Optional.empty();
        // Hanya perlu diingat bila ada kolom air di tapak: bila semua kering,
        // tidak ada jembatan maupun pemindahan pintu yang perlu dilakukan.
        if (share > 0f) WET_MARKS.put(chunk.getMinBlockX() + "," + chunk.getMinBlockZ(), new WetMark(box, wet));
        return Optional.of(new GenerationStub(found.get().position(), Either.right(pieces)));
    }

    /**
     * Tandai tiap kolom tapak (bukan 5x5 sampel) yang tertutup air: permukaan
     * lebih tinggi dari lantai dasar berarti ada air di antara keduanya.
     */
    private static boolean[] wetColumns(GenerationContext context, BoundingBox box) {
        boolean[] wet = new boolean[(box.getXSpan()) * (box.getZSpan())];
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                int surface = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                        context.heightAccessor(), context.randomState());
                int floor = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG,
                        context.heightAccessor(), context.randomState());
                wet[(z - box.minZ()) * box.getXSpan() + (x - box.minX())] = surface > floor;
            }
        }
        return wet;
    }

    @Override
    public void afterPlace(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                           BoundingBox chunkBox, ChunkPos chunkPos, PiecesContainer pieces) {
        WetMark mark = WET_MARKS.remove(chunkPos.getMinBlockX() + "," + chunkPos.getMinBlockZ());
        BoundingBox box = pieces.calculateBoundingBox();
        if (foundation) buildFoundation(level, chunkBox, box);
        if (mark == null) return;
        Direction land = landwardDirection(mark.box(), mark.wet());
        if (land == null) return;
        // Jembatan dibangun dari sisi lautan menuju daratan, bila pintu
        // masuk berhadapan dengan air dan bangunan tidak bertembok.
        if (entranceMode == EntranceMode.OPEN && facesWater(level, box, land)) {
            buildBridge(level, box, land.getOpposite());
        }
        openEntranceTo(level, box, land, entranceMode);
    }

    /** Fondasi seperti semula: kolom di bawah lantai bangunan ditopang sampai dasar. */
    private static void buildFoundation(WorldGenLevel level, BoundingBox chunkBox, BoundingBox box) {
        BlockState fill = StructureBlocks.DAO_BRICKS.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Math.max(box.minX(), chunkBox.minX()); x <= Math.min(box.maxX(), chunkBox.maxX()); x++) {
            for (int z = Math.max(box.minZ(), chunkBox.minZ()); z <= Math.min(box.maxZ(), chunkBox.maxZ()); z++) {
                // hanya di bawah kolom yang memang berlantai
                if (level.getBlockState(pos.set(x, box.minY(), z)).canBeReplaced()) continue;
                pos.move(Direction.DOWN);
                while (pos.getY() > level.getMinBuildHeight()) {
                    BlockState below = level.getBlockState(pos);
                    if (!below.canBeReplaced() && !below.is(BlockTags.LEAVES)) break;
                    level.setBlock(pos, fill, 2);
                    pos.move(Direction.DOWN);
                }
            }
        }
    }

    /** Arah ke daratan: sisi tapak dengan paling sedikit kolom air. */
    private static Direction landwardDirection(BoundingBox box, boolean[] wet) {
        int xSpan = box.getXSpan();
        int zSpan = box.getZSpan();
        int north = 0, south = 0, west = 0, east = 0;
        for (int x = 0; x < xSpan; x++) {
            if (wet[x]) north++;
            if (wet[(zSpan - 1) * xSpan + x]) south++;
        }
        for (int z = 0; z < zSpan; z++) {
            if (wet[z * xSpan]) west++;
            if (wet[z * xSpan + xSpan - 1]) east++;
        }
        // urutan seri tidak penting; yang penting bukan lautan
        if (north <= south && north <= west && north <= east) return Direction.NORTH;
        if (south <= north && south <= west && south <= east) return Direction.SOUTH;
        if (west <= north && west <= south && west <= east) return Direction.WEST;
        return Direction.EAST;
    }

    /**
     * Apakah pintu masuk templat (sisi yang berhadapan dengan lautan) menghadap
     * ke air, bukan daratan. Dipakai untuk memutuskan apakah jembatan perlu
     * dibangun dari sisi lautan.
     */
    private static boolean facesWater(WorldGenLevel level, BoundingBox box, Direction land) {
        Direction sea = land.getOpposite();
        int x = switch (sea) {
            case EAST -> box.maxX();
            case WEST -> box.minX();
            default -> (box.minX() + box.maxX()) / 2;
        };
        int z = switch (sea) {
            case SOUTH -> box.maxZ();
            case NORTH -> box.minZ();
            default -> (box.minZ() + box.maxZ()) / 2;
        };
        // cari blok berlantai di tengah sisi itu, lalu lihat apa yang ada tepat di luarnya
        for (int y = box.minY(); y <= box.minY() + 3; y++) {
            BlockState state = level.getBlockState(new BlockPos(x, y, z));
            if (!state.canBeReplaced()) {
                FluidState fluid = level.getFluidState(new BlockPos(x + sea.getStepX(), y, z + sea.getStepZ()));
                return !fluid.isEmpty();
            }
        }
        return false;
    }

    /**
     * Jembatan: dek satu lebar dari tepi tapak ke arah daratan sampai daratan
     * yang benar-benar padat, dua tiang penopang di tiap ujung, dan tangga
     * kecil di daratan bila permukaan daratan lebih rendah dari lantai bangunan.
     * Dipanggil dari sisi lautan: pintu masuk berhadapan dengan air, jadi
     * jembatan dibangun dari tepi lautan menuju daratan.
     */
    private static void buildBridge(WorldGenLevel level, BoundingBox box, Direction sea) {
        int floorY = box.minY();
        int stepX = sea.getStepX();
        int stepZ = sea.getStepZ();
        int x = switch (sea) {
            case EAST -> box.maxX();
            case WEST -> box.minX();
            default -> (box.minX() + box.maxX()) / 2;
        };
        int z = switch (sea) {
            case SOUTH -> box.maxZ();
            case NORTH -> box.minZ();
            default -> (box.minZ() + box.maxZ()) / 2;
        };
        BlockState deck = StructureBlocks.DAO_BRICKS.get().defaultBlockState();
        BlockState support = StructureBlocks.DAO_BRICKS.get().defaultBlockState();
        int steps = 0;
        while (steps < 48) {
            int nx = x + stepX;
            int nz = z + stepZ;
            BlockPos below = new BlockPos(nx, floorY - 1, nz);
            BlockState under = level.getBlockState(below);
            if (!under.canBeReplaced() && !under.is(BlockTags.LEAVES)) {
                // daratan padat: dek berhenti, lalu turun satu anak tangga
                level.setBlock(new BlockPos(nx, floorY, nz), deck, 2);
                level.setBlock(new BlockPos(nx, floorY - 1, nz), support, 2);
                int drop = 0;
                while (drop < 3 && level.getBlockState(new BlockPos(nx + stepX, floorY - drop - 1, nz + stepZ)).canBeReplaced()) {
                    level.setBlock(new BlockPos(nx + stepX, floorY - drop, nz + stepZ), deck, 2);
                    drop++;
                }
                return;
            }
            // masih air: dek dan tiang penopang
            level.setBlock(new BlockPos(nx, floorY, nz), deck, 2);
            level.setBlock(new BlockPos(nx, floorY - 1, nz), support, 2);
            x = nx;
            z = nz;
            steps++;
        }
        // terlalu jauh ke daratan: jembatan dibatalkan, pintu tetap diarahkan ke daratan
    }

    /**
     * Pintu masuk menghadap ke daratan: bukaan dibuat di tengah sisi daratan
     * dan ditutup di tengah sisi lautan. OPEN untuk bangunan terbuka
     * (paviliun, altar, makam), WALL untuk bangunan bertembok (sekte).
     */
    private static void openEntranceTo(WorldGenLevel level, BoundingBox box, Direction land, EntranceMode mode) {
        int x = switch (land) {
            case EAST -> box.maxX();
            case WEST -> box.minX();
            default -> (box.minX() + box.maxX()) / 2;
        };
        int z = switch (land) {
            case SOUTH -> box.maxZ();
            case NORTH -> box.minZ();
            default -> (box.minZ() + box.maxZ()) / 2;
        };
        for (int y = box.minY() + 1; y <= box.minY() + 3; y++) {
            BlockState state = level.getBlockState(new BlockPos(x, y, z));
            if (!state.canBeReplaced()) level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2);
        }
        // Bangunan bertembok: pintu lama di sisi lautan harus ditutup agar
        // satu-satunya pintu masuk menghadap daratan.
        if (mode == EntranceMode.WALL) {
            Direction sea = land.getOpposite();
            int sx = switch (sea) {
                case EAST -> box.maxX();
                case WEST -> box.minX();
                default -> (box.minX() + box.maxX()) / 2;
            };
            int sz = switch (sea) {
                case SOUTH -> box.maxZ();
                case NORTH -> box.minZ();
                default -> (box.minZ() + box.maxZ()) / 2;
            };
            BlockState wall = StructureBlocks.DAO_BRICK_WALL.get().defaultBlockState();
            for (int y = box.minY() + 1; y <= box.minY() + 3; y++) {
                BlockState state = level.getBlockState(new BlockPos(sx, y, sz));
                if (state.canBeReplaced()) level.setBlock(new BlockPos(sx, y, sz), wall, 2);
            }
        }
    }

    @Override
    public StructureType<?> type() {
        return ModWorldgen.GROUNDED.get();
    }
}
