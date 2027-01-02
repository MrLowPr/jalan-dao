package com.mrlowpr.jalandao.boss;

import com.mrlowpr.jalandao.combat.duel.Arena;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public final class BossSummoning {
   private BossSummoning() {
   }

   public static boolean summon(ServerLevel level, BlockPos pos, BossKind kind, @Nullable BlockPos seal, @Nullable ServerPlayer caller) {
      if (level.dimension() == Arena.DIMENSION) {
         return fail(caller, "message.jalandao.duel.forbidden");
      } else if (level.getDifficulty() == Difficulty.PEACEFUL) {
         return fail(caller, "message.jalandao.boss.peaceful");
      } else {
         boolean already = !level.getEntitiesOfClass(BossEntity.class, new AABB(pos).inflate(48.0), b -> b.kind() == kind && b.isAlive()).isEmpty();
         if (already) {
            return fail(caller, "message.jalandao.boss.already");
         } else {
            BossEntity boss = (BossEntity)kind.type().create(level);
            if (boss != null && place(level, boss, pos)) {
               int players = level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(32.0), px -> px.isAlive() && !px.isSpectator()).size();
               boss.awaken(boss.blockPosition(), seal, players);
               level.addFreshEntity(boss);
               level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, boss.getX(), boss.getY() + 1.0, boss.getZ(), 80, 0.8, 1.0, 0.8, 0.05);
               level.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.7F, 1.2F);
               Component message = Component.translatable("message.jalandao.boss.awaken", new Object[]{boss.getDisplayName()}).withStyle(ChatFormatting.RED);

               for (Player p : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(48.0))) {
                  p.displayClientMessage(message, false);
               }

               return true;
            } else {
               return fail(caller, "message.jalandao.boss.no_space");
            }
         }
      }
   }

   private static boolean place(ServerLevel level, BossEntity boss, BlockPos pos) {
      int[][] around = new int[][]{{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}, {2, 0}, {0, 2}, {-2, 0}, {0, -2}};

      for (int dy = 0; dy < 4; dy++) {
         for (int[] o : around) {
            boss.moveTo((double)pos.getX() + 0.5 + (double)o[0], (double)(pos.getY() + dy), (double)pos.getZ() + 0.5 + (double)o[1], 0.0F, 0.0F);
            if (level.noCollision(boss)) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean fail(@Nullable ServerPlayer caller, String key) {
      if (caller != null) {
         caller.displayClientMessage(Component.translatable(key).withStyle(ChatFormatting.RED), false);
      }

      return false;
   }
}
