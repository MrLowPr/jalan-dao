package com.mrlowpr.jalandao.boss;

import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.protection.Protection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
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
public final class WildernessBosses {
   private static final long INTERVAL = 12000L;
   private static final String NEXT_CHECK = "jalandaoNextWildernessBoss";

   private WildernessBosses() {
   }

   @SubscribeEvent
   public static void tick(PlayerTickEvent var0) {
      if (var0.phase == Phase.END
         && var0.player instanceof ServerPlayer var1
         && var1.tickCount % 200 == 0
         && var1.isAlive()
         && !var1.isCreative()
         && !var1.isSpectator()) {
         ServerLevel var9 = var1.serverLevel();
         if (var9.dimension() == Level.OVERWORLD && var9.getDifficulty() != Difficulty.PEACEFUL && var9.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            Realm var3 = CultivationData.get(var1).realm;
            if (var3.atLeast(Realm.QI) && !Protection.isProtected(var9, var1.blockPosition())) {
               CompoundTag var4 = var1.getPersistentData().getCompound("PlayerPersisted");
               long var5 = var9.getGameTime();
               if (var5 >= var4.getLong("jalandaoNextWildernessBoss")) {
                  boolean var7 = !var4.contains("jalandaoNextWildernessBoss");
                  var4.putLong("jalandaoNextWildernessBoss", var5 + 12000L);
                  var1.getPersistentData().put("PlayerPersisted", var4);
                  if (!var7 && var9.random.nextInt(10) == 0) {
                     if (var9.getEntitiesOfClass(BossEntity.class, var1.getBoundingBox().inflate(80.0), LivingEntity::isAlive).isEmpty()) {
                        BossKind var8 = switch (var3) {
                           case QI -> BossKind.TIGER;
                           case FOUNDATION -> BossKind.REMNANT;
                           default -> BossKind.DEMON;
                        };
                        trySpawn(var9, var1.blockPosition(), var8);
                     }
                  }
               }
            }
         }
      }
   }

   private static void trySpawn(ServerLevel var0, BlockPos var1, BossKind var2) {
      for (int var3 = 0; var3 < 6; var3++) {
         double var4 = var0.random.nextDouble() * 2.0 * Math.PI;
         int var6 = 23 + var0.random.nextInt(7);
         int var7 = var1.getX() + (int)Math.round(Math.cos(var4) * (double)var6);
         int var8 = var1.getZ() + (int)Math.round(Math.sin(var4) * (double)var6);
         if (var0.hasChunk(var7 >> 4, var8 >> 4)) {
            BlockPos var9 = new BlockPos(var7, var0.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var7, var8), var8);
            if (Math.abs(var9.getY() - var1.getY()) <= 8
               && var0.getWorldBorder().isWithinBounds(var9)
               && !Protection.isProtected(var0, var9)
               && var0.getFluidState(var9).isEmpty()
               && var0.getBlockState(var9.below()).isFaceSturdy(var0, var9.below(), Direction.UP)
               && BossSummoning.summon(var0, var9, var2, null, null)) {
               return;
            }
         }
      }
   }
}
