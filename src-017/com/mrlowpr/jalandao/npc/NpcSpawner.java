package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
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
   public static void tick(LevelTickEvent event) {
      if (event.phase == Phase.END && event.level instanceof ServerLevel level) {
         if (level.dimension() == Level.OVERWORLD && level.getGameTime() % 200L == 0L) {
            if (level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
               for (ServerPlayer player : level.players()) {
                  if (!player.isSpectator()) {
                     int near = level.getEntitiesOfClass(CultivatorEntity.class, player.getBoundingBox().inflate(96.0)).size();
                     if (near < 5 && level.random.nextInt(3) != 0) {
                        spawnNear(level, player);
                     }
                  }
               }
            }
         }
      }
   }

   private static void spawnNear(ServerLevel level, ServerPlayer player) {
      RandomSource random = level.random;
      double angle = random.nextDouble() * Math.PI * 2.0;
      double distance = (double)(24 + random.nextInt(24));
      int x = (int)Math.floor(player.getX() + Math.cos(angle) * distance);
      int z = (int)Math.floor(player.getZ() + Math.sin(angle) * distance);
      if (level.hasChunk(x >> 4, z >> 4)) {
         BlockPos pos = new BlockPos(x, level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
         BlockPos below = pos.below();
         if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP) && level.getFluidState(pos).isEmpty()) {
            NpcKind kind = pick(random, CultivationData.get(player).realm, level.getDifficulty() == Difficulty.PEACEFUL);
            CultivatorEntity npc = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(level);
            if (npc != null) {
               npc.moveTo((double)x + 0.5, (double)pos.getY(), (double)z + 0.5, random.nextFloat() * 360.0F, 0.0F);
               if (level.noCollision(npc)) {
                  npc.setKind(kind);
                  npc.setWanderer(true);
                  level.addFreshEntity(npc);
               }
            }
         }
      }
   }

   public static boolean allowed(NpcKind kind, Realm player, boolean peaceful) {
      return !kind.hostile() ? true : !peaceful && kind.realm.ordinal() <= player.ordinal() + 1;
   }

   public static NpcKind pick(RandomSource random, Realm player, boolean peaceful) {
      List<NpcKind> options = new ArrayList<>();
      int total = 0;

      for (NpcKind kind : NpcKind.values()) {
         if (allowed(kind, player, peaceful)) {
            options.add(kind);
            total += kind.weight;
         }
      }

      int roll = random.nextInt(total);

      for (NpcKind kindx : options) {
         roll -= kindx.weight;
         if (roll < 0) {
            return kindx;
         }
      }

      return options.get(0);
   }
}
