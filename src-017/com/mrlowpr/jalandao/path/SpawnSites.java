package com.mrlowpr.jalandao.path;

import com.mojang.datafixers.util.Pair;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.npc.NpcSpawner;
import com.mrlowpr.jalandao.persistence.ProtectionData;
import com.mrlowpr.jalandao.registry.ModEntities;
import com.mrlowpr.jalandao.worldgen.map.MapPlan;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public final class SpawnSites {
   private static final int CAMP = 9;

   private SpawnSites() {
   }

   public static SpawnSites.Result create(ServerLevel level, Origin origin, BlockPos from) {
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
            Pair<BlockPos, Holder<Biome>> found = level.findClosestBiome3d(biome -> biome.is(origin.biomes.get(0)), sea, 9600, 64, 64);
            if (found == null) {
               found = level.findClosestBiome3d(biome -> origin.biomes.stream().anyMatch(biome::is), sea, 12800, 64, 64);
            }

            if (found != null) {
               center = (BlockPos)found.getFirst();
               foundBiome = true;
            }
         }
      }

      while (!flat && MapPlan.settlementAt(center.getX(), center.getZ()) != null) {
         center = center.offset(200, 0, 0);
      }

      int index = sites.camps(origin);
      int wantedX = center.getX() + index % 4 * 24;
      int wantedZ = center.getZ() + index / 4 * 24;
      BlockPos camp = flattest(level, wantedX, wantedZ, 9, 9, first && !flat ? 5 : 2);
      BlockPos corner = camp.below();
      place(level, origin.foundation(), "lahir_" + origin.id(), corner, 1);
      BlockPos spawn = corner.offset(4, 2, 4);
      sites.addCamp(origin, camp);
      List<String> placed = new ArrayList<>();
      int npcs = 0;
      if (first && !flat) {
         double angle = random.nextDouble() * Math.PI * 2.0;
         String[] names = new String[]{"paviliun", "altar_urat", "makam_kuno"};

         for (int i = 0; i < names.length; i++) {
            double a = angle + (double)i * Math.PI / 2.0 + (random.nextDouble() - 0.5) * 0.5;
            int distance = 80 + random.nextInt(81);
            Vec3i size = level.getStructureManager().getOrCreate(JalanDao.id(names[i])).getSize();
            BlockPos at = flattest(
               level,
               spawn.getX() + (int)(Math.cos(a) * (double)distance) - size.getX() / 2,
               spawn.getZ() + (int)(Math.sin(a) * (double)distance) - size.getZ() / 2,
               size.getX(),
               size.getZ(),
               3
            );
            boolean buried = names[i].equals("makam_kuno");
            BlockPos origin0 = buried ? at.below(8) : at;
            place(level, origin.foundation(), names[i], origin0, buried ? 8 : 0);
            placed.add(names[i] + " " + origin0.getX() + " " + origin0.getY() + " " + origin0.getZ());
         }
      }

      if (first && !flat) {
         double start = random.nextDouble() * Math.PI * 2.0;

         for (int turn = 0; turn < 8; turn++) {
            double a = start + (double)turn * Math.PI / 4.0;
            BlockPos at = new BlockPos(
               spawn.getX() + (int)(Math.cos(a) * 60.0) - 19,
               Math.min(level.getMaxBuildHeight() - 40, Math.max(spawn.getY() + 40, 130)),
               spawn.getZ() + (int)(Math.sin(a) * 60.0) - 19
            );
            if (overLand(level, at, 38)) {
               island(level, "pulau_sekte", at);
               break;
            }
         }
      }

      if (first) {
         npcs = scatterNpcs(level, spawn, random);
      }

      if (first) {
         SectLayout.Place nearest = null;

         for (SectLayout.Place sect : SectLayout.all(level.getSeed())) {
            if (nearest == null
               || spawn.distSqr(new BlockPos(sect.x(), spawn.getY(), sect.z()))
                  < spawn.distSqr(new BlockPos(nearest.x(), spawn.getY(), nearest.z()))) {
               nearest = sect;
            }
         }

         sites.hall(origin, new BlockPos(nearest.x(), level.getSeaLevel() + 1, nearest.z()));
      }

      return new SpawnSites.Result(spawn, foundBiome, placed, npcs);
   }

   static BlockPos flattest(ServerLevel level, int x, int z, int width, int depth, int rings) {
      BlockPos best = null;
      int bestScore = Integer.MAX_VALUE;

      for (int r = 0; r <= rings && bestScore > 2; r++) {
         for (int dx = -r; dx <= r && bestScore > 2; dx++) {
            for (int dz = -r; dz <= r && bestScore > 2; dz++) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) == r) {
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
                     if (!level.getFluidState(ground).isEmpty()) {
                        water++;
                     }
                  }

                  int score = max - min + water * 3 + r / 2;
                  if (score < bestScore) {
                     bestScore = score;
                     best = new BlockPos(px, Math.round((float)sum / 5.0F), pz);
                  }
               }
            }
         }
      }

      return best;
   }

   private static BlockPos ground(ServerLevel level, int x, int z) {
      level.getChunk(x >> 4, z >> 4);
      MutableBlockPos pos = new MutableBlockPos(x, level.getHeight(Types.WORLD_SURFACE, x, z) - 1, z);

      while (pos.getY() > level.getMinBuildHeight()) {
         BlockState state = level.getBlockState(pos);
         boolean plant = state.is(BlockTags.LOGS)
            || state.is(BlockTags.LEAVES)
            || state.is(Blocks.BAMBOO)
            || state.is(Blocks.MUSHROOM_STEM)
            || state.is(Blocks.MANGROVE_ROOTS)
            || state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty();
         if (!plant) {
            break;
         }

         pos.move(Direction.DOWN);
      }

      return pos.immutable();
   }

   static void place(ServerLevel level, Block foundation, String name, BlockPos corner, int groundLayer) {
      StructureTemplate template = level.getStructureManager().getOrCreate(JalanDao.id(name));
      Vec3i size = template.getSize();

      for (int x = 0; x < size.getX(); x++) {
         for (int z = 0; z < size.getZ(); z++) {
            MutableBlockPos below = corner.offset(x, -1, z).mutable();
            level.getChunk(below.getX() >> 4, below.getZ() >> 4);

            for (int i = 0; i < 64 && (level.getBlockState(below).canBeReplaced() || level.getBlockState(below).is(BlockTags.LEAVES)); i++) {
               level.setBlock(below, foundation.defaultBlockState(), 2);
               below.move(Direction.DOWN);
            }

            for (int y = size.getY(); y < size.getY() + 8; y++) {
               BlockPos above = corner.offset(x, y, z);
               BlockState state = level.getBlockState(above);
               if (state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES)) {
                  level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);
               }
            }
         }
      }

      template.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.random, 2);
      ProtectionData.get(level)
         .add(
            new BoundingBox(
               corner.getX(),
               corner.getY() - 1,
               corner.getZ(),
               corner.getX() + size.getX() - 1,
               corner.getY() + size.getY(),
               corner.getZ() + size.getZ() - 1
            )
         );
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

   private static void island(ServerLevel level, String name, BlockPos corner) {
      StructureTemplate template = level.getStructureManager().getOrCreate(JalanDao.id(name));
      Vec3i size = template.getSize();

      for (int x = 0; x <= size.getX() >> 4; x++) {
         for (int z = 0; z <= size.getZ() >> 4; z++) {
            level.getChunk((corner.getX() >> 4) + x, (corner.getZ() >> 4) + z);
         }
      }

      template.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.random, 2);
      ProtectionData.get(level)
         .add(
            new BoundingBox(
               corner.getX(),
               corner.getY(),
               corner.getZ(),
               corner.getX() + size.getX() - 1,
               corner.getY() + size.getY(),
               corner.getZ() + size.getZ() - 1
            )
         );
   }

   private static int scatterNpcs(ServerLevel level, BlockPos spawn, RandomSource random) {
      int wanted = 4 + random.nextInt(3);
      int made = 0;

      for (int attempt = 0; attempt < wanted * 4 && made < wanted; attempt++) {
         double a = random.nextDouble() * Math.PI * 2.0;
         int distance = 9 + random.nextInt(16);
         BlockPos ground = ground(level, spawn.getX() + (int)(Math.cos(a) * (double)distance), spawn.getZ() + (int)(Math.sin(a) * (double)distance));
         if (level.getFluidState(ground).isEmpty()) {
            CultivatorEntity npc = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(level);
            if (npc == null) {
               break;
            }

            npc.moveTo((double)ground.getX() + 0.5, (double)(ground.getY() + 1), (double)ground.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
            if (level.noCollision(npc)) {
               NpcKind kind = NpcSpawner.pick(random, Realm.MORTAL, true);
               npc.setKind(kind);
               npc.settle(npc.blockPosition());
               level.addFreshEntity(npc);
               made++;
            }
         }
      }

      return made;
   }

   public static record Result(BlockPos spawn, boolean foundBiome, List<String> structures, int npcs) {
      public String report(Origin origin) {
         return "asal "
            + origin.id()
            + " spawn "
            + this.spawn.getX()
            + " "
            + this.spawn.getY()
            + " "
            + this.spawn.getZ()
            + " bioma="
            + this.foundBiome
            + " npc="
            + this.npcs
            + " struktur="
            + String.join(";", this.structures);
      }
   }
}
