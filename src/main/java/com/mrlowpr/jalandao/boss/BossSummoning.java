package com.mrlowpr.jalandao.boss;

import com.mrlowpr.jalandao.combat.duel.Arena;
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

import javax.annotation.Nullable;

/** Satu pintu untuk membangkitkan bos: segel, jimat, dan perintah. */
public final class BossSummoning {
    private BossSummoning() {}

    public static boolean summon(ServerLevel level, BlockPos pos, BossKind kind, @Nullable BlockPos seal,
                                 @Nullable ServerPlayer caller) {
        if (level.dimension() == Arena.DIMENSION) return fail(caller, "message.jalandao.duel.forbidden");
        if (level.getDifficulty() == Difficulty.PEACEFUL) return fail(caller, "message.jalandao.boss.peaceful");
        boolean already = !level.getEntitiesOfClass(BossEntity.class, new AABB(pos).inflate(48),
                b -> b.kind() == kind && b.isAlive()).isEmpty();
        if (already) return fail(caller, "message.jalandao.boss.already");
        BossEntity boss = kind.type().create(level);
        if (boss == null || !place(level, boss, pos)) return fail(caller, "message.jalandao.boss.no_space");

        int players = level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(32), p -> p.isAlive() && !p.isSpectator()).size();
        boss.awaken(boss.blockPosition(), seal, players);
        level.addFreshEntity(boss);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, boss.getX(), boss.getY() + 1, boss.getZ(), 80, 0.8, 1.0, 0.8, 0.05);
        level.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.7f, 1.2f);
        Component message = Component.translatable("message.jalandao.boss.awaken", boss.getDisplayName()).withStyle(ChatFormatting.RED);
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(48))) {
            p.displayClientMessage(message, false);
        }
        return true;
    }

    /** Mencari tempat kosong di sekitar titik pemanggilan. */
    private static boolean place(ServerLevel level, BossEntity boss, BlockPos pos) {
        int[][] around = {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}, {2, 0}, {0, 2}, {-2, 0}, {0, -2}};
        for (int dy = 0; dy < 4; dy++) {
            for (int[] o : around) {
                boss.moveTo(pos.getX() + 0.5 + o[0], pos.getY() + dy, pos.getZ() + 0.5 + o[1], 0, 0);
                if (level.noCollision(boss)) return true;
            }
        }
        return false;
    }

    private static boolean fail(@Nullable ServerPlayer caller, String key) {
        if (caller != null) caller.displayClientMessage(Component.translatable(key).withStyle(ChatFormatting.RED), false);
        return false;
    }
}
