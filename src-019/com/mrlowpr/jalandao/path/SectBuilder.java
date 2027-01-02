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
   public static void tick(LevelTickEvent var0) {
      if (var0.phase == Phase.END && var0.level instanceof ServerLevel var1) {
         if (var1.dimension() == Level.OVERWORLD && var1.getGameTime() % 40L == 0L && !var1.players().isEmpty()) {
            if (!(var1.getChunkSource().getGenerator() instanceof FlatLevelSource)) {
               SectBuilder.Built var14 = SectBuilder.Built.get(var1);

               for (SectLayout.Place var4 : SectLayout.all(var1.getSeed())) {
                  String var5 = "s" + var4.index();

                  for (ServerPlayer var7 : var1.players()) {
                     double var8 = var7.getX() - (double)var4.x();
                     double var10 = var7.getZ() - (double)var4.z();
                     double var12 = var8 * var8 + var10 * var10;
                     if (!var14.tag.contains(var5)) {
                        if (var12 < 40000.0) {
                           var14.tag.putLong(var5, build(var1, var4).asLong());
                           var14.setDirty();
                           return;
                        }
                     } else if (var12 < 3600.0) {
                        if (!discovered(var1, var7, var4)) {
                           var14.tag.putBoolean(found(var7, var4), true);
                           var14.setDirty();
                        }

                        var7.displayClientMessage(Component.literal(var4.name()), true);
                     }
                  }
               }
            }
         }
      }
   }

   private static String found(ServerPlayer var0, SectLayout.Place var1) {
      return "d" + var1.index() + "_" + var0.getUUID();
   }

   public static boolean discovered(ServerLevel var0, ServerPlayer var1, SectLayout.Place var2) {
      return SectBuilder.Built.get(var0).tag.getBoolean(found(var1, var2));
   }

   public static BlockPos build(ServerLevel var0, SectLayout.Place var1) {
      Coast.Facing var2 = SectSites.of(var0).facing(var1);
      int var3 = var2.sideways() ? 65 : 49;
      int var4 = var2.sideways() ? 49 : 65;
      BlockPos var5 = new BlockPos(var1.x() - var3 / 2, 0, var1.z() - var4 / 2);
      int var6 = Math.max(var0.getSeaLevel(), SpawnSites.flattest(var0, var5.getX(), var5.getZ(), var3, var4, 0).getY());
      var5 = var5.atY(var6);
      prepare(var0, var5, var3, var4);
      Canvas var7 = SectShape.build(var1.name());
      var7.blocks.forEach((var4x, var5x) -> var0.setBlock(turned(var2, var1, var6, var4x), SectSites.state(var2.turn(var5x)), 2));
      var7.loot.forEach((var4x, var5x) -> {
         if (var0.getBlockEntity(turned(var2, var1, var6, var4x)) instanceof RandomizableContainerBlockEntity var6x) {
            var6x.setLootTable(JalanDao.id("chests/" + var5x), var0.random.nextLong());
         }
      });

      for (Canvas.Npc var9 : var7.npcs) {
         CultivatorEntity var10 = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var0);
         if (var10 == null) {
            break;
         }

         BlockPos var11 = turned(var2, var1, var6, var9.pos());
         var10.moveTo((double)var11.getX() + 0.5, (double)var11.getY(), (double)var11.getZ() + 0.5, var0.random.nextFloat() * 360.0F, 0.0F);
         var10.setKind(NpcKind.byId(var9.kind()));
         var10.settle(var11);
         var0.addFreshEntity(var10);
      }

      ProtectionData.get(var0)
         .add(new BoundingBox(var5.getX(), var6 - 1, var5.getZ(), var5.getX() + var3 - 1, var6 + 45, var5.getZ() + var4 - 1));
      return var5;
   }

   private static BlockPos turned(Coast.Facing var0, SectLayout.Place var1, int var2, Canvas.Pos var3) {
      int var4 = var3.x() - 24;
      int var5 = var3.z() - 32;
      return new BlockPos(var1.x() + var0.x(var4, var5), var2 + var3.y(), var1.z() + var0.z(var4, var5));
   }

   private static void prepare(ServerLevel var0, BlockPos var1, int var2, int var3) {
      for (int var4 = 0; var4 < var2; var4++) {
         for (int var5 = 0; var5 < var3; var5++) {
            MutableBlockPos var6 = var1.offset(var4, -1, var5).mutable();
            var0.getChunk(var6.getX() >> 4, var6.getZ() >> 4);

            while (var6.getY() > var0.getMinBuildHeight() && (var0.getBlockState(var6).canBeReplaced() || var0.getBlockState(var6).is(BlockTags.LEAVES))) {
               var0.setBlock(var6, ((Block)StructureBlocks.FOUNDATION_STONE.get()).defaultBlockState(), 2);
               var6.move(Direction.DOWN);
            }

            int var7 = Math.max(var1.getY() + 45, var0.getHeight(Types.WORLD_SURFACE, var1.getX() + var4, var1.getZ() + var5));

            for (int var8 = var1.getY(); var8 <= var7; var8++) {
               var6.set(var1.getX() + var4, var8, var1.getZ() + var5);
               if (!var0.getBlockState(var6).isAir()) {
                  var0.setBlock(var6, Blocks.AIR.defaultBlockState(), 2);
               }
            }
         }
      }
   }

   public static final class Built extends SavedData {
      private final CompoundTag tag;

      private Built(CompoundTag var1) {
         this.tag = var1;
      }

      static SectBuilder.Built get(ServerLevel var0) {
         return (SectBuilder.Built)var0.getDataStorage().computeIfAbsent(SectBuilder.Built::new, () -> new SectBuilder.Built(new CompoundTag()), "jalandao_sects");
      }

      public CompoundTag save(CompoundTag var1) {
         return var1.merge(this.tag);
      }
   }
}
