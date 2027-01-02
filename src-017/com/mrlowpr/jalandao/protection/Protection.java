package com.mrlowpr.jalandao.protection;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.combat.duel.Arena;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.persistence.ProtectionData;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import com.mrlowpr.jalandao.worldgen.map.MapPlan;
import java.util.ArrayList;
import java.util.List;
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

   public static boolean isProtected(ServerLevel level, BlockPos pos) {
      if (level.dimension() == Arena.DIMENSION) {
         return true;
      } else {
         return !level.getGameRules().getBoolean(RULE)
            ? false
            : inSettlement(level, pos) || ProtectionData.get(level).contains(pos) || level.structureManager().getStructureWithPieceAt(pos, STRUCTURES).isValid();
      }
   }

   private static boolean inSettlement(ServerLevel level, BlockPos pos) {
      return level.dimension() == Level.OVERWORLD
         && pos.getY() > level.getSeaLevel() - 8
         && !(level.getChunkSource().getGenerator() instanceof FlatLevelSource)
         && MapPlan.settlementAt(pos.getX(), pos.getZ()) != null;
   }

   private static boolean bypass(Player player) {
      return player != null && player.isCreative() && player.hasPermissions(2);
   }

   private static boolean denied(LevelAccessor level, BlockPos pos, Player player) {
      if (level instanceof ServerLevel server && !bypass(player) && isProtected(server, pos)) {
         return true;
      }

      return false;
   }

   private static boolean mayShatter(LevelAccessor level, Player player) {
      if (player instanceof ServerPlayer server && level instanceof ServerLevel world && world.dimension() != Arena.DIMENSION) {
         Realm.Tier tier = CultivationData.get(server).realm.tier;
         return tier == Realm.Tier.HEAVEN || tier == Realm.Tier.DIVINE;
      }

      return false;
   }

   private static void warn(Player player) {
      if (player instanceof ServerPlayer server) {
         server.displayClientMessage(Component.translatable("message.jalandao.protected").withStyle(ChatFormatting.RED), true);
      }
   }

   @SubscribeEvent
   public static void onBreak(BreakEvent event) {
      if (denied(event.getLevel(), event.getPos(), event.getPlayer())) {
         if (!event.getState().is(BREAKABLE) && !mayShatter(event.getLevel(), event.getPlayer())) {
            if (!event.getLevel().getBlockState(event.getPos().below()).is((Block)StructureBlocks.DAO_CHEST.get())) {
               event.setCanceled(true);
               warn(event.getPlayer());
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlace(EntityPlaceEvent event) {
      Player player = event.getEntity() instanceof Player p ? p : null;
      if (denied(event.getLevel(), event.getPos(), player)) {
         event.setCanceled(true);
         warn(player);
      }
   }

   @SubscribeEvent
   public static void onToolUse(BlockToolModificationEvent event) {
      if (denied(event.getLevel(), event.getPos(), event.getPlayer())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onTrample(FarmlandTrampleEvent event) {
      if (denied(event.getLevel(), event.getPos(), null)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onBucket(FillBucketEvent event) {
      if (event.getTarget() instanceof BlockHitResult hit && hit.getType() == Type.BLOCK) {
         BlockPos pos = hit.getBlockPos();
         BlockPos side = pos.relative(hit.getDirection());
         Player player = event.getEntity();
         if (!denied(event.getLevel(), pos, player) && !denied(event.getLevel(), side, player)) {
            return;
         }

         event.setCanceled(true);
         warn(player);
         if (player instanceof ServerPlayer server) {
            server.connection.send(new ClientboundBlockUpdatePacket(event.getLevel(), pos));
            server.connection.send(new ClientboundBlockUpdatePacket(event.getLevel(), side));
            server.inventoryMenu.sendAllDataToRemote();
         }

         return;
      }
   }

   @SubscribeEvent
   public static void onExplosion(Detonate event) {
      if (event.getLevel() instanceof ServerLevel level) {
         event.getAffectedBlocks().removeIf(pos -> isProtected(level, pos));
      }
   }

   @SubscribeEvent
   public static void onMobGriefing(EntityMobGriefingEvent event) {
      if (event.getEntity() != null && event.getEntity().level() instanceof ServerLevel level && isProtected(level, event.getEntity().blockPosition())) {
         event.setResult(Result.DENY);
      }
   }

   @SubscribeEvent
   public static void onMobDestroy(LivingDestroyBlockEvent event) {
      if (event.getEntity().level() instanceof ServerLevel level && isProtected(level, event.getPos())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onPiston(Pre event) {
      if (event.getLevel() instanceof ServerLevel level && !isProtected(level, event.getPos())) {
         PistonStructureResolver resolver = event.getStructureHelper();
         List<BlockPos> touched = new ArrayList<>();
         touched.add(event.getFaceOffsetPos());
         if (resolver != null && resolver.resolve()) {
            Direction move = resolver.getPushDirection();

            for (BlockPos pos : resolver.getToPush()) {
               touched.add(pos);
               touched.add(pos.relative(move));
            }

            touched.addAll(resolver.getToDestroy());
         }

         for (BlockPos pos : touched) {
            if (isProtected(level, pos)) {
               event.setCanceled(true);
               return;
            }
         }

         return;
      }
   }
}
