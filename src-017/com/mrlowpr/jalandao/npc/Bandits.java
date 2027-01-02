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

   public static boolean preys(Realm realm) {
      return realm.ordinal() <= Realm.RADIANT.ordinal();
   }

   @SubscribeEvent
   public static void tick(PlayerTickEvent event) {
      if (event.phase == Phase.END && event.player instanceof ServerPlayer player) {
         if (player.tickCount != 0 && player.tickCount % 1200 == 0) {
            ServerLevel level = player.serverLevel();
            if (level.dimension() == Level.OVERWORLD && level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
               boolean peaceful = level.getDifficulty() == Difficulty.PEACEFUL;
               if (level.random.nextInt(5) < 2
                  && level.getEntitiesOfClass(CultivatorEntity.class, player.getBoundingBox().inflate(96.0), npc -> npc.kind() == NpcKind.GEROBAK).isEmpty()) {
                  CultivatorEntity cart = spawn(level, NpcKind.GEROBAK, player.blockPosition(), 28, 20);
                  if (cart != null) {
                     send(level, cart);
                     if (!peaceful && level.random.nextDouble() < 0.3) {
                        raid(level, cart, 2);
                     }
                  }
               }

               if (player.tickCount % 6000 == 0 && !peaceful && !player.isCreative() && !player.isSpectator()) {
                  Realm realm = CultivationData.get(player).realm;
                  if (preys(realm) && !Protection.isProtected(level, player.blockPosition()) && !(level.random.nextDouble() >= 0.3)) {
                     if (raid(level, player, realm == Realm.MORTAL ? 1 : 2) > 0) {
                        player.sendSystemMessage(Component.translatable("message.jalandao.ambush").withStyle(ChatFormatting.RED));
                     }
                  }
               }
            }
         }
      }
   }

   private static void send(ServerLevel level, CultivatorEntity cart) {
      BlockPos goal = null;

      for (SectLayout.Place place : SectLayout.all(level.getSeed())) {
         BlockPos at = new BlockPos(place.x(), cart.getBlockY(), place.z());
         if (at.distSqr(cart.blockPosition()) > 10000.0 && (goal == null || at.distSqr(cart.blockPosition()) < goal.distSqr(cart.blockPosition()))) {
            goal = at;
         }
      }

      cart.travel(goal);
      cart.setCustomName(Component.translatable("cargo.jalandao." + Cargo.of(cart.getUUID())));
   }

   private static int raid(ServerLevel level, LivingEntity victim, int count) {
      int made = 0;

      for (int i = 0; i < count; i++) {
         CultivatorEntity bandit = spawn(level, NpcKind.BANDIT, victim.blockPosition(), 10, 8);
         if (bandit != null) {
            bandit.setTarget(victim);
            made++;
         }
      }

      return made;
   }

   @Nullable
   private static CultivatorEntity spawn(ServerLevel level, NpcKind kind, BlockPos around, int distance, int spread) {
      for (int attempt = 0; attempt < 6; attempt++) {
         double angle = level.random.nextDouble() * Math.PI * 2.0;
         double far = (double)(distance + level.random.nextInt(spread));
         int x = around.getX() + (int)Math.round(Math.cos(angle) * far);
         int z = around.getZ() + (int)Math.round(Math.sin(angle) * far);
         if (level.hasChunk(x >> 4, z >> 4)) {
            BlockPos pos = new BlockPos(x, level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP) && level.getFluidState(pos).isEmpty()) {
               CultivatorEntity npc = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(level);
               if (npc == null) {
                  return null;
               }

               npc.moveTo((double)x + 0.5, (double)pos.getY(), (double)z + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
               if (level.noCollision(npc)) {
                  npc.setKind(kind);
                  npc.setWanderer(true);
                  level.addFreshEntity(npc);
                  return npc;
               }
            }
         }
      }

      return null;
   }
}
