package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** Memunculkan kultivator pengelana di sekitar pemain. */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class NpcSpawner {
    public static final int INTERVAL = 200;
    public static final int NEARBY_CAP = 5;

    private NpcSpawner() {}

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD || level.getGameTime() % INTERVAL != 0) return;
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) return;
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) continue;
            int near = level.getEntitiesOfClass(CultivatorEntity.class, player.getBoundingBox().inflate(96)).size();
            if (near >= NEARBY_CAP || level.random.nextInt(3) == 0) continue;
            spawnNear(level, player);
        }
    }

    private static void spawnNear(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.random;
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = 24 + random.nextInt(24);
        int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
        int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
        if (!level.hasChunk(x >> 4, z >> 4)) return;
        BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        BlockPos below = pos.below();
        if (!level.getBlockState(below).isFaceSturdy(level, below, net.minecraft.core.Direction.UP)
                || !level.getFluidState(pos).isEmpty()) return;

        NpcKind kind = pick(random, CultivationData.get(player).realm, level.getDifficulty() == Difficulty.PEACEFUL);
        CultivatorEntity npc = ModEntities.CULTIVATOR.get().create(level);
        if (npc == null) return;
        npc.moveTo(x + 0.5, pos.getY(), z + 0.5, random.nextFloat() * 360, 0);
        if (!level.noCollision(npc)) return;
        npc.setKind(kind);
        npc.setWanderer(true);
        level.addFreshEntity(npc);
    }

    /** Musuh yang muncul tidak lebih dari satu ranah di atas pemain. */
    public static boolean allowed(NpcKind kind, Realm player, boolean peaceful) {
        if (!kind.hostile()) return true;
        return !peaceful && kind.realm.ordinal() <= player.ordinal() + 1;
    }

    public static NpcKind pick(RandomSource random, Realm player, boolean peaceful) {
        List<NpcKind> options = new ArrayList<>();
        int total = 0;
        for (NpcKind kind : NpcKind.values()) {
            if (!allowed(kind, player, peaceful)) continue;
            options.add(kind);
            total += kind.weight;
        }
        int roll = random.nextInt(total);
        for (NpcKind kind : options) {
            roll -= kind.weight;
            if (roll < 0) return kind;
        }
        return options.get(0);
    }
}
