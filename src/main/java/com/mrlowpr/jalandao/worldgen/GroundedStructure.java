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
            Codec.BOOL.fieldOf("foundation").forGetter(s -> s.foundation)
    ).apply(instance, GroundedStructure::new));

    private static final int SAMPLES = 5;

    private final Holder<StructureTemplatePool> pool;
    private final HeightProvider height;
    private final Optional<Heightmap.Types> projection;
    /** Bagian tapak yang boleh berada di atas air, 0 sampai 1. */
    private final float maxWater;
    private final boolean foundation;

    public GroundedStructure(StructureSettings settings, Holder<StructureTemplatePool> pool, HeightProvider height,
                             Optional<Heightmap.Types> projection, float maxWater, boolean foundation) {
        super(settings);
        this.pool = pool;
        this.height = height;
        this.projection = projection;
        this.maxWater = maxWater;
        this.foundation = foundation;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        int y = height.sample(context.random(), new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor()));
        BlockPos start = new BlockPos(chunk.getMinBlockX(), y, chunk.getMinBlockZ());
        Optional<GenerationStub> found = JigsawPlacement.addPieces(context, pool, Optional.empty(), 1, start, false, projection, 80);
        if (found.isEmpty()) return found;
        StructurePiecesBuilder pieces = found.get().getPiecesBuilder();
        if (pieces.isEmpty() || waterShare(context, pieces.getBoundingBox()) > maxWater) return Optional.empty();
        return Optional.of(new GenerationStub(found.get().position(), Either.right(pieces)));
    }

    /** Berapa bagian titik sampel di tapak bangunan yang tertutup air. */
    private static float waterShare(GenerationContext context, BoundingBox box) {
        int wet = 0;
        for (int i = 0; i < SAMPLES; i++) {
            for (int j = 0; j < SAMPLES; j++) {
                int x = box.minX() + (box.getXSpan() - 1) * i / (SAMPLES - 1);
                int z = box.minZ() + (box.getZSpan() - 1) * j / (SAMPLES - 1);
                int surface = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                        context.heightAccessor(), context.randomState());
                int floor = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG,
                        context.heightAccessor(), context.randomState());
                if (surface > floor) wet++;
            }
        }
        return wet / (float) (SAMPLES * SAMPLES);
    }

    @Override
    public void afterPlace(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                           BoundingBox chunkBox, ChunkPos chunkPos, PiecesContainer pieces) {
        if (!foundation) return;
        BoundingBox box = pieces.calculateBoundingBox();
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

    @Override
    public StructureType<?> type() {
        return ModWorldgen.GROUNDED.get();
    }
}
