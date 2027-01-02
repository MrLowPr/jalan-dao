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
      var0 -> var0.group(
               settingsCodec(var0),
               StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(var0x -> var0x.pool),
               HeightProvider.CODEC.fieldOf("start_height").forGetter(var0x -> var0x.height),
               Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(var0x -> var0x.projection),
               Codec.floatRange(0.0F, 1.0F).fieldOf("max_water").forGetter(var0x -> var0x.maxWater),
               Codec.BOOL.fieldOf("foundation").forGetter(var0x -> var0x.foundation),
               GroundedStructure.EntranceMode.MAP_CODEC.forGetter(var0x -> Optional.of(var0x.entranceMode))
            )
            .apply(var0, GroundedStructure::new)
   );
   private final Holder<StructureTemplatePool> pool;
   private final HeightProvider height;
   private final Optional<Types> projection;
   private final float maxWater;
   private final boolean foundation;
   private final GroundedStructure.EntranceMode entranceMode;
   private static final Map<String, GroundedStructure.WetMark> WET_MARKS = new HashMap<>();

   public GroundedStructure(
      StructureSettings var1,
      Holder<StructureTemplatePool> var2,
      HeightProvider var3,
      Optional<Types> var4,
      float var5,
      boolean var6,
      Optional<GroundedStructure.EntranceMode> var7
   ) {
      super(var1);
      this.pool = var2;
      this.height = var3;
      this.projection = var4;
      this.maxWater = var5;
      this.foundation = var6;
      this.entranceMode = var7.orElse(GroundedStructure.EntranceMode.OPEN);
   }

   protected Optional<GenerationStub> findGenerationPoint(GenerationContext var1) {
      ChunkPos var2 = var1.chunkPos();
      int var3 = this.height.sample(var1.random(), new WorldGenerationContext(var1.chunkGenerator(), var1.heightAccessor()));
      BlockPos var4 = new BlockPos(var2.getMinBlockX(), var3, var2.getMinBlockZ());
      Optional var5 = JigsawPlacement.addPieces(var1, this.pool, Optional.empty(), 1, var4, false, this.projection, 80);
      if (var5.isEmpty()) {
         return var5;
      } else {
         StructurePiecesBuilder var6 = ((GenerationStub)var5.get()).getPiecesBuilder();
         if (var6.isEmpty()) {
            return Optional.empty();
         } else {
            BoundingBox var7 = var6.getBoundingBox();
            boolean[] var8 = wetColumns(var1, var7);
            float var9 = 0.0F;

            for (boolean var13 : var8) {
               if (var13) {
                  var9++;
               }
            }

            var9 /= (float)var8.length;
            if (var9 > this.maxWater) {
               return Optional.empty();
            } else {
               if (var9 > 0.0F) {
                  WET_MARKS.put(var2.getMinBlockX() + "," + var2.getMinBlockZ(), new GroundedStructure.WetMark(var7, var8));
               }

               return Optional.of(new GenerationStub(((GenerationStub)var5.get()).position(), Either.right(var6)));
            }
         }
      }
   }

   private static boolean[] wetColumns(GenerationContext var0, BoundingBox var1) {
      boolean[] var2 = new boolean[var1.getXSpan() * var1.getZSpan()];

      for (int var3 = var1.minX(); var3 <= var1.maxX(); var3++) {
         for (int var4 = var1.minZ(); var4 <= var1.maxZ(); var4++) {
            int var5 = var0.chunkGenerator().getBaseHeight(var3, var4, Types.WORLD_SURFACE_WG, var0.heightAccessor(), var0.randomState());
            int var6 = var0.chunkGenerator().getBaseHeight(var3, var4, Types.OCEAN_FLOOR_WG, var0.heightAccessor(), var0.randomState());
            var2[(var4 - var1.minZ()) * var1.getXSpan() + (var3 - var1.minX())] = var5 > var6;
         }
      }

      return var2;
   }

   public void afterPlace(
      WorldGenLevel var1, StructureManager var2, ChunkGenerator var3, RandomSource var4, BoundingBox var5, ChunkPos var6, PiecesContainer var7
   ) {
      GroundedStructure.WetMark var8 = WET_MARKS.remove(var6.getMinBlockX() + "," + var6.getMinBlockZ());
      BoundingBox var9 = var7.calculateBoundingBox();
      if (this.foundation) {
         buildFoundation(var1, var5, var9);
      }

      if (var8 != null) {
         Direction var10 = landwardDirection(var8.box(), var8.wet());
         if (var10 != null) {
            if (this.entranceMode == GroundedStructure.EntranceMode.OPEN && facesWater(var1, var9, var10)) {
               buildBridge(var1, var9, var10.getOpposite());
            }

            openEntranceTo(var1, var9, var10, this.entranceMode);
         }
      }
   }

   private static void buildFoundation(WorldGenLevel var0, BoundingBox var1, BoundingBox var2) {
      BlockState var3 = ((Block)StructureBlocks.DAO_BRICKS.get()).defaultBlockState();
      MutableBlockPos var4 = new MutableBlockPos();

      for (int var5 = Math.max(var2.minX(), var1.minX()); var5 <= Math.min(var2.maxX(), var1.maxX()); var5++) {
         for (int var6 = Math.max(var2.minZ(), var1.minZ()); var6 <= Math.min(var2.maxZ(), var1.maxZ()); var6++) {
            if (!var0.getBlockState(var4.set(var5, var2.minY(), var6)).canBeReplaced()) {
               var4.move(Direction.DOWN);

               while (var4.getY() > var0.getMinBuildHeight()) {
                  BlockState var7 = var0.getBlockState(var4);
                  if (!var7.canBeReplaced() && !var7.is(BlockTags.LEAVES)) {
                     break;
                  }

                  var0.setBlock(var4, var3, 2);
                  var4.move(Direction.DOWN);
               }
            }
         }
      }
   }

   private static Direction landwardDirection(BoundingBox var0, boolean[] var1) {
      int var2 = var0.getXSpan();
      int var3 = var0.getZSpan();
      int var4 = 0;
      int var5 = 0;
      int var6 = 0;
      int var7 = 0;

      for (int var8 = 0; var8 < var2; var8++) {
         if (var1[var8]) {
            var4++;
         }

         if (var1[(var3 - 1) * var2 + var8]) {
            var5++;
         }
      }

      for (int var9 = 0; var9 < var3; var9++) {
         if (var1[var9 * var2]) {
            var6++;
         }

         if (var1[var9 * var2 + var2 - 1]) {
            var7++;
         }
      }

      if (var4 <= var5 && var4 <= var6 && var4 <= var7) {
         return Direction.NORTH;
      } else if (var5 <= var4 && var5 <= var6 && var5 <= var7) {
         return Direction.SOUTH;
      } else {
         return var6 <= var4 && var6 <= var5 && var6 <= var7 ? Direction.WEST : Direction.EAST;
      }
   }

   private static boolean facesWater(WorldGenLevel var0, BoundingBox var1, Direction var2) {
      Direction var3 = var2.getOpposite();

      int var4 = switch (var3) {
         case EAST -> var1.maxX();
         case WEST -> var1.minX();
         default -> (var1.minX() + var1.maxX()) / 2;
      };

      int var5 = switch (var3) {
         case SOUTH -> var1.maxZ();
         case NORTH -> var1.minZ();
         default -> (var1.minZ() + var1.maxZ()) / 2;
      };

      for (int var6 = var1.minY(); var6 <= var1.minY() + 3; var6++) {
         BlockState var7 = var0.getBlockState(new BlockPos(var4, var6, var5));
         if (!var7.canBeReplaced()) {
            FluidState var8 = var0.getFluidState(new BlockPos(var4 + var3.getStepX(), var6, var5 + var3.getStepZ()));
            return !var8.isEmpty();
         }
      }

      return false;
   }

   private static void buildBridge(WorldGenLevel var0, BoundingBox var1, Direction var2) {
      int var3 = var1.minY();
      int var4 = var2.getStepX();
      int var5 = var2.getStepZ();

      int var6 = switch (var2) {
         case EAST -> var1.maxX();
         case WEST -> var1.minX();
         default -> (var1.minX() + var1.maxX()) / 2;
      };

      int var7 = switch (var2) {
         case SOUTH -> var1.maxZ();
         case NORTH -> var1.minZ();
         default -> (var1.minZ() + var1.maxZ()) / 2;
      };
      BlockState var8 = ((Block)StructureBlocks.DAO_BRICKS.get()).defaultBlockState();
      BlockState var9 = ((Block)StructureBlocks.DAO_BRICKS.get()).defaultBlockState();

      for (int var10 = 0; var10 < 48; var10++) {
         int var11 = var6 + var4;
         int var12 = var7 + var5;
         BlockPos var13 = new BlockPos(var11, var3 - 1, var12);
         BlockState var14 = var0.getBlockState(var13);
         if (!var14.canBeReplaced() && !var14.is(BlockTags.LEAVES)) {
            var0.setBlock(new BlockPos(var11, var3, var12), var8, 2);
            var0.setBlock(new BlockPos(var11, var3 - 1, var12), var9, 2);

            for (int var15 = 0; var15 < 3 && var0.getBlockState(new BlockPos(var11 + var4, var3 - var15 - 1, var12 + var5)).canBeReplaced(); var15++) {
               var0.setBlock(new BlockPos(var11 + var4, var3 - var15, var12 + var5), var8, 2);
            }

            return;
         }

         var0.setBlock(new BlockPos(var11, var3, var12), var8, 2);
         var0.setBlock(new BlockPos(var11, var3 - 1, var12), var9, 2);
         var6 = var11;
         var7 = var12;
      }
   }

   private static void openEntranceTo(WorldGenLevel var0, BoundingBox var1, Direction var2, GroundedStructure.EntranceMode var3) {
      int var4 = switch (var2) {
         case EAST -> var1.maxX();
         case WEST -> var1.minX();
         default -> (var1.minX() + var1.maxX()) / 2;
      };

      int var5 = switch (var2) {
         case SOUTH -> var1.maxZ();
         case NORTH -> var1.minZ();
         default -> (var1.minZ() + var1.maxZ()) / 2;
      };

      for (int var6 = var1.minY() + 1; var6 <= var1.minY() + 3; var6++) {
         BlockState var7 = var0.getBlockState(new BlockPos(var4, var6, var5));
         if (!var7.canBeReplaced()) {
            var0.setBlock(new BlockPos(var4, var6, var5), Blocks.AIR.defaultBlockState(), 2);
         }
      }

      if (var3 == GroundedStructure.EntranceMode.WALL) {
         Direction var12 = var2.getOpposite();

         int var13 = switch (var12) {
            case EAST -> var1.maxX();
            case WEST -> var1.minX();
            default -> (var1.minX() + var1.maxX()) / 2;
         };

         int var8 = switch (var12) {
            case SOUTH -> var1.maxZ();
            case NORTH -> var1.minZ();
            default -> (var1.minZ() + var1.maxZ()) / 2;
         };
         BlockState var9 = ((Block)StructureBlocks.DAO_BRICK_WALL.get()).defaultBlockState();

         for (int var10 = var1.minY() + 1; var10 <= var1.minY() + 3; var10++) {
            BlockState var11 = var0.getBlockState(new BlockPos(var13, var10, var8));
            if (var11.canBeReplaced()) {
               var0.setBlock(new BlockPos(var13, var10, var8), var9, 2);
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
