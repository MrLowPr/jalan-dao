package com.mrlowpr.jalandao.block;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.BlockHitResult;

public final class AscensionGateBlock extends Block {
   public static final ResourceKey<Level> HEAVEN = ResourceKey.create(Registries.DIMENSION, JalanDao.id("heaven"));
   public static final ResourceKey<Level> CELESTIAL = ResourceKey.create(Registries.DIMENSION, JalanDao.id("celestial"));
   private static final String EARTH_RETURN = "jalandaoEarthReturn";
   private static final BlockPos HUB = new BlockPos(0, 220, 0);
   private static final BlockPos ARRIVAL = HUB.offset(0, 1, 2);

   public AscensionGateBlock(Properties var1) {
      super(var1);
   }

   public InteractionResult use(BlockState var1, Level var2, BlockPos var3, Player var4, InteractionHand var5, BlockHitResult var6) {
      if (var4 instanceof ServerPlayer var7 && var7.isAlive() && !var7.isSpectator()) {
         travel(var7);
      }

      return InteractionResult.sidedSuccess(var2.isClientSide);
   }

   private static void travel(ServerPlayer var0) {
      ResourceKey var1 = var0.level().dimension();
      boolean var2 = var0.isShiftKeyDown();
      ResourceKey var3;
      if (var1 == Level.OVERWORLD && !var2) {
         var3 = HEAVEN;
      } else if (var1 == HEAVEN) {
         var3 = var2 ? Level.OVERWORLD : CELESTIAL;
      } else {
         if (var1 != CELESTIAL) {
            return;
         }

         var3 = HEAVEN;
      }

      Realm var4 = requiredRealm(var1, var3);
      if (!CultivationData.get(var0).realm.atLeast(var4)) {
         Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.gate.rank", Cultivation.realmName(var4, 0));
      } else {
         ServerLevel var5 = var0.server.getLevel(var3);
         if (var5 == null) {
            unavailable(var0);
         } else {
            BlockPos var6 = var3 == Level.OVERWORLD ? earthLanding(var0, var5) : upperLanding(var5);
            if (var6 == null) {
               unavailable(var0);
            } else {
               if (var1 == Level.OVERWORLD) {
                  CompoundTag var7 = var0.getPersistentData().getCompound("PlayerPersisted");
                  var7.putLong("jalandaoEarthReturn", var0.blockPosition().asLong());
                  var0.getPersistentData().put("PlayerPersisted", var7);
               }

               var0.stopRiding();
               var0.teleportTo(var5, (double)var6.getX() + 0.5, (double)var6.getY(), (double)var6.getZ() + 0.5, var0.getYRot(), 0.0F);
            }
         }
      }
   }

   public static Realm requiredRealm(ResourceKey<Level> var0, ResourceKey<Level> var1) {
      if (var1 == CELESTIAL) {
         return Realm.YIN_YANG;
      } else {
         return var0 == Level.OVERWORLD && var1 == HEAVEN ? Realm.EMPEROR : Realm.MORTAL;
      }
   }

   private static void unavailable(ServerPlayer var0) {
      Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.gate.unavailable");
   }

   private static BlockPos earthLanding(ServerPlayer var0, ServerLevel var1) {
      CompoundTag var2 = var0.getPersistentData().getCompound("PlayerPersisted");
      if (var2.contains("jalandaoEarthReturn", 4)) {
         BlockPos var3 = BlockPos.of(var2.getLong("jalandaoEarthReturn"));
         if (canLand(var1, var3)) {
            return var3;
         }
      }

      BlockPos var7 = var1.getSharedSpawnPos();

      for (BlockPos var5 : BlockPos.betweenClosed(var7.offset(-4, 0, -4), var7.offset(4, 0, 4))) {
         BlockPos var6 = var1.getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, var5);
         if (canLand(var1, var6)) {
            return var6;
         }
      }

      return null;
   }

   private static boolean canLand(ServerLevel var0, BlockPos var1) {
      return var0.getWorldBorder().isWithinBounds(var1)
         && !var0.isOutsideBuildHeight(var1.above())
         && var0.isEmptyBlock(var1)
         && var0.isEmptyBlock(var1.above())
         && var0.getBlockState(var1.below()).isFaceSturdy(var0, var1.below(), Direction.UP);
   }

   private static BlockPos upperLanding(ServerLevel var0) {
      BlockPos var1 = HUB.above();
      if (!var0.getBlockState(var1).is((Block)ModContent.HEAVENWARD_GATE.get())) {
         if (!var0.isEmptyBlock(var1)) {
            return null;
         }

         boolean var2 = var0.dimension() == CELESTIAL;
         Block var3 = var2 ? (Block)ModContent.CELESTIAL_MARBLE.get() : (Block)ModContent.HEAVEN_JADE.get();

         for (BlockPos var5 : BlockPos.betweenClosed(HUB.offset(-3, 0, -3), HUB.offset(3, 0, 3))) {
            if (var0.isEmptyBlock(var5)) {
               var0.setBlockAndUpdate(var5, var3.defaultBlockState());
            }
         }

         for (int var7 : new int[]{-2, 2}) {
            BlockPos var8 = HUB.offset(var7, 1, 0);
            if (var0.isEmptyBlock(var8)) {
               var0.setBlockAndUpdate(var8, ((Block)StructureBlocks.SUN_PILLAR.get()).defaultBlockState());
            }

            if (var0.isEmptyBlock(var8.above())) {
               var0.setBlockAndUpdate(var8.above(), ((Block)StructureBlocks.DAO_LANTERN.get()).defaultBlockState());
            }
         }

         var0.setBlockAndUpdate(var1, ((Block)ModContent.HEAVENWARD_GATE.get()).defaultBlockState());
      }

      if (canLand(var0, ARRIVAL)) {
         return ARRIVAL;
      } else {
         for (BlockPos var10 : BlockPos.betweenClosed(HUB.offset(-2, 1, -2), HUB.offset(2, 1, 2))) {
            if (canLand(var0, var10)) {
               return var10.immutable();
            }
         }

         return null;
      }
   }
}
