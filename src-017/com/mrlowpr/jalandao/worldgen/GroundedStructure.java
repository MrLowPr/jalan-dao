package com.mrlowpr.jalandao.worldgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrlowpr.jalandao.registry.ModWorldgen;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationStub;
import net.minecraft.world.level.levelgen.structure.Structure.StructureSettings;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.material.FluidState;

public class GroundedStructure extends Structure {
   public static final Codec<GroundedStructure> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
               settingsCodec(instance),
               StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(s -> s.pool),
               HeightProvider.CODEC.fieldOf("start_height").forGetter(s -> s.height),
               Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(s -> s.projection),
               Codec.floatRange(0.0F, 1.0F).fieldOf("max_water").forGetter(s -> s.maxWater),
               Codec.BOOL.fieldOf("foundation").forGetter(s -> s.foundation),
               GroundedStructure.EntranceMode.MAP_CODEC.forGetter(s -> Optional.of(s.entranceMode))
            )
            .apply(instance, GroundedStructure::new)
   );
   private final Holder<StructureTemplatePool> pool;
   private final HeightProvider height;
   private final Optional<Types> projection;
   private final float maxWater;
   private final boolean foundation;
   private final GroundedStructure.EntranceMode entranceMode;
   private static final Map<String, GroundedStructure.WetMark> WET_MARKS = new HashMap<>();

   public GroundedStructure(
      StructureSettings settings,
      Holder<StructureTemplatePool> pool,
      HeightProvider height,
      Optional<Types> projection,
      float maxWater,
      boolean foundation,
      Optional<GroundedStructure.EntranceMode> entranceMode
   ) {
      super(settings);
      this.pool = pool;
      this.height = height;
      this.projection = projection;
      this.maxWater = maxWater;
      this.foundation = foundation;
      this.entranceMode = entranceMode.orElse(GroundedStructure.EntranceMode.OPEN);
   }

   protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
      ChunkPos chunk = context.chunkPos();
      int y = this.height.sample(context.random(), new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor()));
      BlockPos start = new BlockPos(chunk.getMinBlockX(), y, chunk.getMinBlockZ());
      Optional<GenerationStub> found = JigsawPlacement.addPieces(context, this.pool, Optional.empty(), 1, start, false, this.projection, 80);
      if (found.isEmpty()) {
         return found;
      } else {
         StructurePiecesBuilder pieces = found.get().getPiecesBuilder();
         if (pieces.isEmpty()) {
            return Optional.empty();
         } else {
            BoundingBox box = pieces.getBoundingBox();
            boolean[] wet = wetColumns(context, box);
            float share = 0.0F;

            for (boolean w : wet) {
               if (w) {
                  share++;
               }
            }

            share /= (float)wet.length;
            if (share > this.maxWater) {
               return Optional.empty();
            } else {
               if (share > 0.0F) {
                  WET_MARKS.put(chunk.getMinBlockX() + "," + chunk.getMinBlockZ(), new GroundedStructure.WetMark(box, wet));
               }

               return Optional.of(new GenerationStub(found.get().position(), Either.right(pieces)));
            }
         }
      }
   }

   private static boolean[] wetColumns(GenerationContext context, BoundingBox box) {
      boolean[] wet = new boolean[box.getXSpan() * box.getZSpan()];

      for (int x = box.minX(); x <= box.maxX(); x++) {
         for (int z = box.minZ(); z <= box.maxZ(); z++) {
            int surface = context.chunkGenerator().getBaseHeight(x, z, Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int floor = context.chunkGenerator().getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            wet[(z - box.minZ()) * box.getXSpan() + (x - box.minX())] = surface > floor;
         }
      }

      return wet;
   }

   public void afterPlace(
      WorldGenLevel level,
      StructureManager structures,
      ChunkGenerator generator,
      RandomSource random,
      BoundingBox chunkBox,
      ChunkPos chunkPos,
      PiecesContainer pieces
   ) {
      GroundedStructure.WetMark mark = WET_MARKS.remove(chunkPos.getMinBlockX() + "," + chunkPos.getMinBlockZ());
      BoundingBox box = pieces.calculateBoundingBox();
      if (this.foundation) {
         buildFoundation(level, chunkBox, box);
      }

      if (mark != null) {
         Direction land = landwardDirection(mark.box(), mark.wet());
         if (land != null) {
            if (this.entranceMode == GroundedStructure.EntranceMode.OPEN && facesWater(level, box, land)) {
               buildBridge(level, box, land.getOpposite());
            }

            openEntranceTo(level, box, land, this.entranceMode);
         }
      }
   }

   private static void buildFoundation(WorldGenLevel level, BoundingBox chunkBox, BoundingBox box) {
      BlockState fill = ((Block)StructureBlocks.DAO_BRICKS.get()).defaultBlockState();
      MutableBlockPos pos = new MutableBlockPos();

      for (int x = Math.max(box.minX(), chunkBox.minX()); x <= Math.min(box.maxX(), chunkBox.maxX()); x++) {
         for (int z = Math.max(box.minZ(), chunkBox.minZ()); z <= Math.min(box.maxZ(), chunkBox.maxZ()); z++) {
            if (!level.getBlockState(pos.set(x, box.minY(), z)).canBeReplaced()) {
               pos.move(Direction.DOWN);

               while (pos.getY() > level.getMinBuildHeight()) {
                  BlockState below = level.getBlockState(pos);
                  if (!below.canBeReplaced() && !below.is(BlockTags.LEAVES)) {
                     break;
                  }

                  level.setBlock(pos, fill, 2);
                  pos.move(Direction.DOWN);
               }
            }
         }
      }
   }

   private static Direction landwardDirection(BoundingBox box, boolean[] wet) {
      int xSpan = box.getXSpan();
      int zSpan = box.getZSpan();
      int north = 0;
      int south = 0;
      int west = 0;
      int east = 0;

      for (int x = 0; x < xSpan; x++) {
         if (wet[x]) {
            north++;
         }

         if (wet[(zSpan - 1) * xSpan + x]) {
            south++;
         }
      }

      for (int z = 0; z < zSpan; z++) {
         if (wet[z * xSpan]) {
            west++;
         }

         if (wet[z * xSpan + xSpan - 1]) {
            east++;
         }
      }

      if (north <= south && north <= west && north <= east) {
         return Direction.NORTH;
      } else if (south <= north && south <= west && south <= east) {
         return Direction.SOUTH;
      } else {
         return west <= north && west <= south && west <= east ? Direction.WEST : Direction.EAST;
      }
   }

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

      for (int y = box.minY(); y <= box.minY() + 3; y++) {
         BlockState state = level.getBlockState(new BlockPos(x, y, z));
         if (!state.canBeReplaced()) {
            FluidState fluid = level.getFluidState(new BlockPos(x + sea.getStepX(), y, z + sea.getStepZ()));
            return !fluid.isEmpty();
         }
      }

      return false;
   }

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
      BlockState deck = ((Block)StructureBlocks.DAO_BRICKS.get()).defaultBlockState();
      BlockState support = ((Block)StructureBlocks.DAO_BRICKS.get()).defaultBlockState();

      for (int steps = 0; steps < 48; steps++) {
         int nx = x + stepX;
         int nz = z + stepZ;
         BlockPos below = new BlockPos(nx, floorY - 1, nz);
         BlockState under = level.getBlockState(below);
         if (!under.canBeReplaced() && !under.is(BlockTags.LEAVES)) {
            level.setBlock(new BlockPos(nx, floorY, nz), deck, 2);
            level.setBlock(new BlockPos(nx, floorY - 1, nz), support, 2);

            for (int drop = 0; drop < 3 && level.getBlockState(new BlockPos(nx + stepX, floorY - drop - 1, nz + stepZ)).canBeReplaced(); drop++) {
               level.setBlock(new BlockPos(nx + stepX, floorY - drop, nz + stepZ), deck, 2);
            }

            return;
         }

         level.setBlock(new BlockPos(nx, floorY, nz), deck, 2);
         level.setBlock(new BlockPos(nx, floorY - 1, nz), support, 2);
         x = nx;
         z = nz;
      }
   }

   private static void openEntranceTo(WorldGenLevel level, BoundingBox box, Direction land, GroundedStructure.EntranceMode mode) {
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
         if (!state.canBeReplaced()) {
            level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2);
         }
      }

      if (mode == GroundedStructure.EntranceMode.WALL) {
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
         BlockState wall = ((Block)StructureBlocks.DAO_BRICK_WALL.get()).defaultBlockState();

         for (int yx = box.minY() + 1; yx <= box.minY() + 3; yx++) {
            BlockState state = level.getBlockState(new BlockPos(sx, yx, sz));
            if (state.canBeReplaced()) {
               level.setBlock(new BlockPos(sx, yx, sz), wall, 2);
            }
         }
      }
   }

   public StructureType<?> type() {
      return (StructureType<?>)ModWorldgen.GROUNDED.get();
   }

   public static enum EntranceMode {
      OPEN,
      WALL;

      public static final MapCodec<Optional<GroundedStructure.EntranceMode>> MAP_CODEC = Codec.STRING
         .xmap(GroundedStructure.EntranceMode::valueOf, Enum::name)
         .optionalFieldOf("entrance_mode");
   }

   private static record WetMark(BoundingBox box, boolean[] wet) {
   }
}
