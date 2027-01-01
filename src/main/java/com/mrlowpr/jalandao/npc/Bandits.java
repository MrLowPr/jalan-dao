package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.path.SectLayout;
import com.mrlowpr.jalandao.protection.Protection;
import com.mrlowpr.jalandao.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;

/** Gerobak pasokan yang lewat dan bandit yang menghadang. */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class Bandits {
    /** Peluang dihadang, untuk pemain maupun gerobak. */
    public static final double AMBUSH_CHANCE = 0.3;
    private static final int PLAYER_INTERVAL = 6000;
    private static final int CARAVAN_INTERVAL = 1200;

    private Bandits() {}

    /** Di atas Radiant tidak lagi diganggu bandit. */
    public static boolean preys(Realm realm) {
        return realm.ordinal() <= Realm.RADIANT.ordinal();
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount == 0 || player.tickCount % CARAVAN_INTERVAL != 0) return;
        ServerLevel level = player.serverLevel();
        if (level.dimension() != Level.OVERWORLD || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) return;
        boolean peaceful = level.getDifficulty() == Difficulty.PEACEFUL;

        if (level.random.nextInt(5) < 2 && level.getEntitiesOfClass(CultivatorEntity.class,
                player.getBoundingBox().inflate(96), npc -> npc.kind() == NpcKind.GEROBAK).isEmpty()) {
            CultivatorEntity cart = spawn(level, NpcKind.GEROBAK, player.blockPosition(), 28, 20);
            if (cart != null) {
                send(level, cart);
                if (!peaceful && level.random.nextDouble() < AMBUSH_CHANCE) raid(level, cart, 2);
            }
        }

        if (player.tickCount % PLAYER_INTERVAL != 0 || peaceful || player.isCreative() || player.isSpectator()) return;
        Realm realm = CultivationData.get(player).realm;
        if (!preys(realm) || Protection.isProtected(level, player.blockPosition())
                || level.random.nextDouble() >= AMBUSH_CHANCE) return;
        // Fana hanya dihadang satu orang
        if (raid(level, player, realm == Realm.MORTAL ? 1 : 2) > 0) {
            player.sendSystemMessage(Component.translatable("message.jalandao.ambush").withStyle(ChatFormatting.RED));
        }
    }

    /** Gerobak berjalan menuju sekte terdekat dan membawa satu jenis muatan. */
    private static void send(ServerLevel level, CultivatorEntity cart) {
        BlockPos goal = null;
        for (SectLayout.Place place : SectLayout.all(level.getSeed())) {
            BlockPos at = new BlockPos(place.x(), cart.getBlockY(), place.z());
            if (at.distSqr(cart.blockPosition()) > 100 * 100
                    && (goal == null || at.distSqr(cart.blockPosition()) < goal.distSqr(cart.blockPosition()))) goal = at;
        }
        cart.travel(goal);
        cart.setCustomName(Component.translatable("cargo.jalandao." + Cargo.of(cart.getUUID())));
    }

    private static int raid(ServerLevel level, LivingEntity victim, int count) {
        int made = 0;
        for (int i = 0; i < count; i++) {
            CultivatorEntity bandit = spawn(level, NpcKind.BANDIT, victim.blockPosition(), 10, 8);
            if (bandit == null) continue;
            bandit.setTarget(victim);
            made++;
        }
        return made;
    }

    @Nullable
    private static CultivatorEntity spawn(ServerLevel level, NpcKind kind, BlockPos around, int distance, int spread) {
        for (int attempt = 0; attempt < 6; attempt++) {
            double angle = level.random.nextDouble() * Math.PI * 2;
            double far = distance + level.random.nextInt(spread);
            int x = around.getX() + (int) Math.round(Math.cos(angle) * far);
            int z = around.getZ() + (int) Math.round(Math.sin(angle) * far);
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)
                    || !level.getFluidState(pos).isEmpty()) continue;
            CultivatorEntity npc = ModEntities.CULTIVATOR.get().create(level);
            if (npc == null) return null;
            npc.moveTo(x + 0.5, pos.getY(), z + 0.5, level.random.nextFloat() * 360, 0);
            if (!level.noCollision(npc)) continue;
            npc.setKind(kind);
            npc.setWanderer(true);
            level.addFreshEntity(npc);
            return npc;
        }
        return null;
    }
}
