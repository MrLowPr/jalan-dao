package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.path.SectLayout;
import com.mrlowpr.jalandao.protection.Protection;
import com.mrlowpr.jalandao.registry.ModEntities;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class Bandits {
   public static final double AMBUSH_CHANCE = 0.3;
   private static final int PLAYER_INTERVAL = 6000;
   private static final int CARAVAN_INTERVAL = 1200;

   private Bandits() {
   }

   public static boolean preys(Realm var0) {
      return var0.ordinal() <= Realm.RADIANT.ordinal();
   }

   @SubscribeEvent
   public static void tick(PlayerTickEvent var0) {
      if (var0.phase == Phase.END && var0.player instanceof ServerPlayer var1) {
         if (var1.tickCount != 0 && var1.tickCount % 1200 == 0) {
            ServerLevel var5 = var1.serverLevel();
            if (var5.dimension() == Level.OVERWORLD && var5.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
               boolean var3 = var5.getDifficulty() == Difficulty.PEACEFUL;
               if (var5.random.nextInt(5) < 2
                  && var5.getEntitiesOfClass(CultivatorEntity.class, var1.getBoundingBox().inflate(96.0), var0x -> var0x.kind() == NpcKind.GEROBAK).isEmpty()) {
                  CultivatorEntity var4 = spawn(var5, NpcKind.GEROBAK, var1.blockPosition(), 28, 20);
                  if (var4 != null) {
                     send(var5, var4);
                     if (!var3 && var5.random.nextDouble() < 0.3) {
                        raid(var5, var4, 2);
                     }
                  }
               }

               if (var1.tickCount % 6000 == 0 && !var3 && !var1.isCreative() && !var1.isSpectator()) {
                  Realm var6 = CultivationData.get(var1).realm;
                  if (preys(var6) && !Protection.isProtected(var5, var1.blockPosition()) && !(var5.random.nextDouble() >= 0.3)) {
                     if (raid(var5, var1, var6 == Realm.MORTAL ? 1 : 2) > 0) {
                        var1.sendSystemMessage(Component.translatable("message.jalandao.ambush").withStyle(ChatFormatting.RED));
                     }
                  }
               }
            }
         }
      }
   }

   private static void send(ServerLevel var0, CultivatorEntity var1) {
      BlockPos var2 = null;

      for (SectLayout.Place var4 : SectLayout.all(var0.getSeed())) {
         BlockPos var5 = new BlockPos(var4.x(), var1.getBlockY(), var4.z());
         if (var5.distSqr(var1.blockPosition()) > 10000.0 && (var2 == null || var5.distSqr(var1.blockPosition()) < var2.distSqr(var1.blockPosition()))) {
            var2 = var5;
         }
      }

      var1.travel(var2);
      var1.setCustomName(Component.translatable("cargo.jalandao." + Cargo.of(var1.getUUID())));
   }

   private static int raid(ServerLevel var0, LivingEntity var1, int var2) {
      int var3 = 0;

      for (int var4 = 0; var4 < var2; var4++) {
         CultivatorEntity var5 = spawn(var0, NpcKind.BANDIT, var1.blockPosition(), 10, 8);
         if (var5 != null) {
            var5.setTarget(var1);
            var3++;
         }
      }

      return var3;
   }

   @Nullable
   private static CultivatorEntity spawn(ServerLevel var0, NpcKind var1, BlockPos var2, int var3, int var4) {
      for (int var5 = 0; var5 < 6; var5++) {
         double var6 = var0.random.nextDouble() * Math.PI * 2.0;
         double var8 = (double)(var3 + var0.random.nextInt(var4));
         int var10 = var2.getX() + (int)Math.round(Math.cos(var6) * var8);
         int var11 = var2.getZ() + (int)Math.round(Math.sin(var6) * var8);
         if (var0.hasChunk(var10 >> 4, var11 >> 4)) {
            BlockPos var12 = new BlockPos(var10, var0.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var10, var11), var11);
            if (var0.getBlockState(var12.below()).isFaceSturdy(var0, var12.below(), Direction.UP) && var0.getFluidState(var12).isEmpty()) {
               CultivatorEntity var13 = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var0);
               if (var13 == null) {
                  return null;
               }

               var13.moveTo((double)var10 + 0.5, (double)var12.getY(), (double)var11 + 0.5, var0.random.nextFloat() * 360.0F, 0.0F);
               if (var0.noCollision(var13)) {
                  var13.setKind(var1);
                  var13.setWanderer(true);
                  var0.addFreshEntity(var13);
                  return var13;
               }
            }
         }
      }

      return null;
   }
}
