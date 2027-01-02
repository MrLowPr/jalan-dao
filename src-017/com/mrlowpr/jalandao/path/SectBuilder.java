package com.mrlowpr.jalandao.path;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.persistence.ProtectionData;
import com.mrlowpr.jalandao.registry.ModEntities;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import com.mrlowpr.jalandao.worldgen.map.Canvas;
import com.mrlowpr.jalandao.worldgen.map.Coast;
import com.mrlowpr.jalandao.worldgen.map.SectShape;
import com.mrlowpr.jalandao.worldgen.map.SectSites;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent.LevelTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class SectBuilder {
   private static final int BUILD_RANGE = 200;
   private static final int HEIGHT = 45;

   private SectBuilder() {
   }

   @SubscribeEvent
   public static void tick(LevelTickEvent event) {
      if (event.phase == Phase.END && event.level instanceof ServerLevel level) {
         if (level.dimension() == Level.OVERWORLD && level.getGameTime() % 40L == 0L && !level.players().isEmpty()) {
            if (!(level.getChunkSource().getGenerator() instanceof FlatLevelSource)) {
               SectBuilder.Built built = SectBuilder.Built.get(level);

               for (SectLayout.Place place : SectLayout.all(level.getSeed())) {
                  String key = "s" + place.index();

                  for (ServerPlayer player : level.players()) {
                     double dx = player.getX() - (double)place.x();
                     double dz = player.getZ() - (double)place.z();
                     double distance = dx * dx + dz * dz;
                     if (!built.tag.contains(key)) {
                        if (distance < 40000.0) {
                           built.tag.putLong(key, build(level, place).asLong());
                           built.setDirty();
                           return;
                        }
                     } else if (distance < 3600.0) {
                        if (!discovered(level, player, place)) {
                           built.tag.putBoolean(found(player, place), true);
                           built.setDirty();
                        }

                        player.displayClientMessage(Component.literal(place.name()), true);
                     }
                  }
               }
            }
         }
      }
   }

   private static String found(ServerPlayer player, SectLayout.Place place) {
      return "d" + place.index() + "_" + player.getUUID();
   }

   public static boolean discovered(ServerLevel level, ServerPlayer player, SectLayout.Place place) {
      return SectBuilder.Built.get(level).tag.getBoolean(found(player, place));
   }

   public static BlockPos build(ServerLevel level, SectLayout.Place place) {
      Coast.Facing facing = SectSites.of(level).facing(place);
      int width = facing.sideways() ? 65 : 49;
      int depth = facing.sideways() ? 49 : 65;
      BlockPos corner = new BlockPos(place.x() - width / 2, 0, place.z() - depth / 2);
      int y = Math.max(level.getSeaLevel(), SpawnSites.flattest(level, corner.getX(), corner.getZ(), width, depth, 0).getY());
      corner = corner.atY(y);
      prepare(level, corner, width, depth);
      Canvas canvas = SectShape.build(place.name());
      canvas.blocks.forEach((pos, block) -> level.setBlock(turned(facing, place, y, pos), SectSites.state(facing.turn(block)), 2));
      canvas.loot.forEach((pos, table) -> {
         if (level.getBlockEntity(turned(facing, place, y, pos)) instanceof RandomizableContainerBlockEntity chest) {
            chest.setLootTable(JalanDao.id("chests/" + table), level.random.nextLong());
         }
      });

      for (Canvas.Npc spot : canvas.npcs) {
         CultivatorEntity npc = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(level);
         if (npc == null) {
            break;
         }

         BlockPos at = turned(facing, place, y, spot.pos());
         npc.moveTo((double)at.getX() + 0.5, (double)at.getY(), (double)at.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
         npc.setKind(NpcKind.byId(spot.kind()));
         npc.settle(at);
         level.addFreshEntity(npc);
      }

      ProtectionData.get(level)
         .add(new BoundingBox(corner.getX(), y - 1, corner.getZ(), corner.getX() + width - 1, y + 45, corner.getZ() + depth - 1));
      return corner;
   }

   private static BlockPos turned(Coast.Facing facing, SectLayout.Place place, int y, Canvas.Pos pos) {
      int dx = pos.x() - 24;
      int dz = pos.z() - 32;
      return new BlockPos(place.x() + facing.x(dx, dz), y + pos.y(), place.z() + facing.z(dx, dz));
   }

   private static void prepare(ServerLevel level, BlockPos corner, int width, int depth) {
      for (int x = 0; x < width; x++) {
         for (int z = 0; z < depth; z++) {
            MutableBlockPos pos = corner.offset(x, -1, z).mutable();
            level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);

            while (pos.getY() > level.getMinBuildHeight() && (level.getBlockState(pos).canBeReplaced() || level.getBlockState(pos).is(BlockTags.LEAVES))) {
               level.setBlock(pos, ((Block)StructureBlocks.FOUNDATION_STONE.get()).defaultBlockState(), 2);
               pos.move(Direction.DOWN);
            }

            int top = Math.max(corner.getY() + 45, level.getHeight(Types.WORLD_SURFACE, corner.getX() + x, corner.getZ() + z));

            for (int y = corner.getY(); y <= top; y++) {
               pos.set(corner.getX() + x, y, corner.getZ() + z);
               if (!level.getBlockState(pos).isAir()) {
                  level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
               }
            }
         }
      }
   }

   public static final class Built extends SavedData {
      private final CompoundTag tag;

      private Built(CompoundTag tag) {
         this.tag = tag;
      }

      static SectBuilder.Built get(ServerLevel level) {
         return (SectBuilder.Built)level.getDataStorage().computeIfAbsent(SectBuilder.Built::new, () -> new SectBuilder.Built(new CompoundTag()), "jalandao_sects");
      }

      public CompoundTag save(CompoundTag out) {
         return out.merge(this.tag);
      }
   }
}
