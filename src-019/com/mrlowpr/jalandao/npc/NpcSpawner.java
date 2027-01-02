package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.registry.ModEntities;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraftforge.event.TickEvent.LevelTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class NpcSpawner {
   public static final int INTERVAL = 200;
   public static final int NEARBY_CAP = 5;

   private NpcSpawner() {
   }

   @SubscribeEvent
   public static void tick(LevelTickEvent var0) {
      if (var0.phase == Phase.END && var0.level instanceof ServerLevel var1) {
         if (var1.dimension() == Level.OVERWORLD && var1.getGameTime() % 200L == 0L) {
            if (var1.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
               for (ServerPlayer var3 : var1.players()) {
                  if (!var3.isSpectator()) {
                     int var4 = var1.getEntitiesOfClass(CultivatorEntity.class, var3.getBoundingBox().inflate(96.0)).size();
                     if (var4 < 5 && var1.random.nextInt(3) != 0) {
                        spawnNear(var1, var3);
                     }
                  }
               }
            }
         }
      }
   }

   private static void spawnNear(ServerLevel var0, ServerPlayer var1) {
      RandomSource var2 = var0.random;
      double var3 = var2.nextDouble() * Math.PI * 2.0;
      double var5 = (double)(24 + var2.nextInt(24));
      int var7 = (int)Math.floor(var1.getX() + Math.cos(var3) * var5);
      int var8 = (int)Math.floor(var1.getZ() + Math.sin(var3) * var5);
      if (var0.hasChunk(var7 >> 4, var8 >> 4)) {
         BlockPos var9 = new BlockPos(var7, var0.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var7, var8), var8);
         BlockPos var10 = var9.below();
         if (var0.getBlockState(var10).isFaceSturdy(var0, var10, Direction.UP) && var0.getFluidState(var9).isEmpty()) {
            NpcKind var11 = pick(var2, CultivationData.get(var1).realm, var0.getDifficulty() == Difficulty.PEACEFUL);
            CultivatorEntity var12 = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var0);
            if (var12 != null) {
               var12.moveTo((double)var7 + 0.5, (double)var9.getY(), (double)var8 + 0.5, var2.nextFloat() * 360.0F, 0.0F);
               if (var0.noCollision(var12)) {
                  var12.setKind(var11);
                  var12.setWanderer(true);
                  var0.addFreshEntity(var12);
               }
            }
         }
      }
   }

   public static boolean allowed(NpcKind var0, Realm var1, boolean var2) {
      return !var0.hostile() ? true : !var2 && var0.realm.ordinal() <= var1.ordinal() + 1;
   }

   public static NpcKind pick(RandomSource var0, Realm var1, boolean var2) {
      ArrayList var3 = new ArrayList();
      int var4 = 0;

      for (NpcKind var8 : NpcKind.values()) {
         if (allowed(var8, var1, var2)) {
            var3.add(var8);
            var4 += var8.weight;
         }
      }

      int var9 = var0.nextInt(var4);

      for (NpcKind var11 : var3) {
         var9 -= var11.weight;
         if (var9 < 0) {
            return var11;
         }
      }

      return (NpcKind)var3.get(0);
   }
}
