package com.mrlowpr.jalandao.protection;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.combat.duel.Arena;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.persistence.ProtectionData;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import com.mrlowpr.jalandao.worldgen.map.MapPlan;
import java.util.ArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.GameRules.BooleanValue;
import net.minecraft.world.level.GameRules.Category;
import net.minecraft.world.level.GameRules.Key;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.entity.living.LivingDestroyBlockEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.level.BlockEvent.BlockToolModificationEvent;
import net.minecraftforge.event.level.BlockEvent.BreakEvent;
import net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent;
import net.minecraftforge.event.level.BlockEvent.FarmlandTrampleEvent;
import net.minecraftforge.event.level.ExplosionEvent.Detonate;
import net.minecraftforge.event.level.PistonEvent.Pre;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class Protection {
   public static final TagKey<Structure> STRUCTURES = TagKey.create(Registries.STRUCTURE, JalanDao.id("terlindungi"));
   public static final TagKey<Block> BREAKABLE = TagKey.create(Registries.BLOCK, JalanDao.id("boleh_dihancurkan"));
   public static final Key<BooleanValue> RULE = GameRules.register("jalandaoProteksi", Category.PLAYER, BooleanValue.create(true));

   private Protection() {
   }

   public static void init() {
   }

   public static boolean isProtected(ServerLevel var0, BlockPos var1) {
      if (var0.dimension() == Arena.DIMENSION) {
         return true;
      } else {
         return !var0.getGameRules().getBoolean(RULE)
            ? false
            : inSettlement(var0, var1) || ProtectionData.get(var0).contains(var1) || var0.structureManager().getStructureWithPieceAt(var1, STRUCTURES).isValid();
      }
   }

   private static boolean inSettlement(ServerLevel var0, BlockPos var1) {
      return var0.dimension() == Level.OVERWORLD
         && var1.getY() > var0.getSeaLevel() - 8
         && !(var0.getChunkSource().getGenerator() instanceof FlatLevelSource)
         && MapPlan.settlementAt(var1.getX(), var1.getZ()) != null;
   }

   private static boolean bypass(Player var0) {
      return var0 != null && var0.isCreative() && var0.hasPermissions(2);
   }

   private static boolean denied(LevelAccessor var0, BlockPos var1, Player var2) {
      if (var0 instanceof ServerLevel var3 && !bypass(var2) && isProtected(var3, var1)) {
         return true;
      }

      return false;
   }

   private static boolean mayShatter(LevelAccessor var0, Player var1) {
      if (var1 instanceof ServerPlayer var2 && var0 instanceof ServerLevel var3 && var3.dimension() != Arena.DIMENSION) {
         Realm.Tier var4 = CultivationData.get(var2).realm.tier;
         return var4 == Realm.Tier.HEAVEN || var4 == Realm.Tier.DIVINE;
      }

      return false;
   }

   private static void warn(Player var0) {
      if (var0 instanceof ServerPlayer var1) {
         var1.displayClientMessage(Component.translatable("message.jalandao.protected").withStyle(ChatFormatting.RED), true);
      }
   }

   @SubscribeEvent
   public static void onBreak(BreakEvent var0) {
      if (denied(var0.getLevel(), var0.getPos(), var0.getPlayer())) {
         if (!var0.getState().is(BREAKABLE) && !mayShatter(var0.getLevel(), var0.getPlayer())) {
            if (!var0.getLevel().getBlockState(var0.getPos().below()).is((Block)StructureBlocks.DAO_CHEST.get())) {
               var0.setCanceled(true);
               warn(var0.getPlayer());
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlace(EntityPlaceEvent var0) {
      Player var1 = var0.getEntity() instanceof Player var2 ? var2 : null;
      if (denied(var0.getLevel(), var0.getPos(), var1)) {
         var0.setCanceled(true);
         warn(var1);
      }
   }

   @SubscribeEvent
   public static void onToolUse(BlockToolModificationEvent var0) {
      if (denied(var0.getLevel(), var0.getPos(), var0.getPlayer())) {
         var0.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onTrample(FarmlandTrampleEvent var0) {
      if (denied(var0.getLevel(), var0.getPos(), null)) {
         var0.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onBucket(FillBucketEvent var0) {
      if (var0.getTarget() instanceof BlockHitResult var1 && var1.getType() == Type.BLOCK) {
         BlockPos var6 = var1.getBlockPos();
         BlockPos var3 = var6.relative(var1.getDirection());
         Player var4 = var0.getEntity();
         if (!denied(var0.getLevel(), var6, var4) && !denied(var0.getLevel(), var3, var4)) {
            return;
         }

         var0.setCanceled(true);
         warn(var4);
         if (var4 instanceof ServerPlayer var5) {
            var5.connection.send(new ClientboundBlockUpdatePacket(var0.getLevel(), var6));
            var5.connection.send(new ClientboundBlockUpdatePacket(var0.getLevel(), var3));
            var5.inventoryMenu.sendAllDataToRemote();
         }

         return;
      }
   }

   @SubscribeEvent
   public static void onExplosion(Detonate var0) {
      if (var0.getLevel() instanceof ServerLevel var1) {
         var0.getAffectedBlocks().removeIf(var1x -> isProtected(var1, var1x));
      }
   }

   @SubscribeEvent
   public static void onMobGriefing(EntityMobGriefingEvent var0) {
      if (var0.getEntity() != null && var0.getEntity().level() instanceof ServerLevel var1 && isProtected(var1, var0.getEntity().blockPosition())) {
         var0.setResult(Result.DENY);
      }
   }

   @SubscribeEvent
   public static void onMobDestroy(LivingDestroyBlockEvent var0) {
      if (var0.getEntity().level() instanceof ServerLevel var1 && isProtected(var1, var0.getPos())) {
         var0.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onPiston(Pre var0) {
      if (var0.getLevel() instanceof ServerLevel var1 && !isProtected(var1, var0.getPos())) {
         PistonStructureResolver var7 = var0.getStructureHelper();
         ArrayList var3 = new ArrayList();
         var3.add(var0.getFaceOffsetPos());
         if (var7 != null && var7.resolve()) {
            Direction var4 = var7.getPushDirection();

            for (BlockPos var6 : var7.getToPush()) {
               var3.add(var6);
               var3.add(var6.relative(var4));
            }

            var3.addAll(var7.getToDestroy());
         }

         for (BlockPos var9 : var3) {
            if (isProtected(var1, var9)) {
               var0.setCanceled(true);
               return;
            }
         }

         return;
      }
   }
}
