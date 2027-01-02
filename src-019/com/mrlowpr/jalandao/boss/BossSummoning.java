package com.mrlowpr.jalandao.boss;

import com.mrlowpr.jalandao.combat.duel.Arena;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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

   public static boolean summon(ServerLevel var0, BlockPos var1, BossKind var2, @Nullable BlockPos var3, @Nullable ServerPlayer var4) {
      if (var0.dimension() == Arena.DIMENSION) {
         return fail(var4, "message.jalandao.duel.forbidden");
      } else if (var0.getDifficulty() == Difficulty.PEACEFUL) {
         return fail(var4, "message.jalandao.boss.peaceful");
      } else {
         boolean var5 = !var0.getEntitiesOfClass(BossEntity.class, new AABB(var1).inflate(48.0), var1x -> var1x.kind() == var2 && var1x.isAlive()).isEmpty();
         if (var5) {
            return fail(var4, "message.jalandao.boss.already");
         } else {
            BossEntity var6 = (BossEntity)var2.type().create(var0);
            if (var6 != null && place(var0, var6, var1)) {
               int var7 = var0.getEntitiesOfClass(Player.class, new AABB(var1).inflate(32.0), var0x -> var0x.isAlive() && !var0x.isSpectator()).size();
               var6.awaken(var6.blockPosition(), var3, var7);
               var0.addFreshEntity(var6);
               var0.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, var6.getX(), var6.getY() + 1.0, var6.getZ(), 80, 0.8, 1.0, 0.8, 0.05);
               var0.playSound(null, var1, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.7F, 1.2F);
               MutableComponent var8 = Component.translatable("message.jalandao.boss.awaken", new Object[]{var6.getDisplayName()}).withStyle(ChatFormatting.RED);

               for (Player var10 : var0.getEntitiesOfClass(Player.class, new AABB(var1).inflate(48.0))) {
                  var10.displayClientMessage(var8, false);
               }

               return true;
            } else {
               return fail(var4, "message.jalandao.boss.no_space");
            }
         }
      }
   }

   private static boolean place(ServerLevel var0, BossEntity var1, BlockPos var2) {
      int[][] var3 = new int[][]{{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}, {2, 0}, {0, 2}, {-2, 0}, {0, -2}};

      for (int var4 = 0; var4 < 4; var4++) {
         for (int[] var8 : var3) {
            var1.moveTo(
               (double)var2.getX() + 0.5 + (double)var8[0],
               (double)(var2.getY() + var4),
               (double)var2.getZ() + 0.5 + (double)var8[1],
               0.0F,
               0.0F
            );
            if (var0.noCollision(var1)) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean fail(@Nullable ServerPlayer var0, String var1) {
      if (var0 != null) {
         var0.displayClientMessage(Component.translatable(var1).withStyle(ChatFormatting.RED), false);
      }

      return false;
   }
}
