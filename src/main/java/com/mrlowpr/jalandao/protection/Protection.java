package com.mrlowpr.jalandao.protection;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.combat.duel.Arena;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.persistence.ProtectionData;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import com.mrlowpr.jalandao.worldgen.map.MapPlan;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.entity.living.LivingDestroyBlockEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.level.PistonEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * Struktur dan arena tidak bisa diubah pemain. Semua diputuskan di server.
 * OP dalam mode creative dikecualikan; gamerule jalandaoProteksi=false mematikan proteksi struktur.
 */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class Protection {
    public static final TagKey<Structure> STRUCTURES = TagKey.create(Registries.STRUCTURE, JalanDao.id("terlindungi"));
    /** Blok yang tetap boleh dihancurkan di area terlindungi: penghalang jalan dan spawner. */
    public static final TagKey<Block> BREAKABLE = TagKey.create(Registries.BLOCK, JalanDao.id("boleh_dihancurkan"));
    public static final GameRules.Key<GameRules.BooleanValue> RULE =
            GameRules.register("jalandaoProteksi", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true));

    private Protection() {}

    /** Memaksa gamerule terdaftar saat mod dimuat. */
    public static void init() {}

    public static boolean isProtected(ServerLevel level, BlockPos pos) {
        if (level.dimension() == Arena.DIMENSION) return true;
        if (!level.getGameRules().getBoolean(RULE)) return false;
        return inSettlement(level, pos) || ProtectionData.get(level).contains(pos)
                || level.structureManager().getStructureWithPieceAt(pos, STRUCTURES).isValid();
    }

    /** Kota dan desa peta terlindungi dari sedikit di bawah tanah sampai ke langit. */
    private static boolean inSettlement(ServerLevel level, BlockPos pos) {
        return level.dimension() == Level.OVERWORLD && pos.getY() > level.getSeaLevel() - 8
                && !(level.getChunkSource().getGenerator() instanceof FlatLevelSource)
                && MapPlan.settlementAt(pos.getX(), pos.getZ()) != null;
    }

    private static boolean bypass(Player player) {
        return player != null && player.isCreative() && player.hasPermissions(2);
    }

    private static boolean denied(LevelAccessor level, BlockPos pos, Player player) {
        return level instanceof ServerLevel server && !bypass(player) && isProtected(server, pos);
    }

    /** Kultivator tingkat Langit dan Surga sanggup menghancurkan struktur; arena duel tetap utuh. */
    private static boolean mayShatter(LevelAccessor level, Player player) {
        if (!(player instanceof ServerPlayer server) || !(level instanceof ServerLevel world)
                || world.dimension() == Arena.DIMENSION) return false;
        Realm.Tier tier = CultivationData.get(server).realm.tier;
        return tier == Realm.Tier.HEAVEN || tier == Realm.Tier.DIVINE;
    }

    private static void warn(Player player) {
        if (player instanceof ServerPlayer server) {
            server.displayClientMessage(Component.translatable("message.jalandao.protected")
                    .withStyle(ChatFormatting.RED), true);
        }
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!denied(event.getLevel(), event.getPos(), event.getPlayer())) return;
        if (event.getState().is(BREAKABLE) || mayShatter(event.getLevel(), event.getPlayer())) return;
        // lantai tepat di atas peti tersembunyi boleh dibongkar, supaya harta tempat lahir bisa diambil
        if (event.getLevel().getBlockState(event.getPos().below()).is(StructureBlocks.DAO_CHEST.get())) return;
        event.setCanceled(true);
        warn(event.getPlayer());
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        Player player = event.getEntity() instanceof Player p ? p : null;
        if (!denied(event.getLevel(), event.getPos(), player)) return;
        event.setCanceled(true);
        warn(player);
    }

    @SubscribeEvent
    public static void onToolUse(BlockEvent.BlockToolModificationEvent event) {
        if (denied(event.getLevel(), event.getPos(), event.getPlayer())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (denied(event.getLevel(), event.getPos(), null)) event.setCanceled(true);
    }

    /** Ember tidak lewat event pasang blok, jadi diperiksa terpisah. */
    @SubscribeEvent
    public static void onBucket(FillBucketEvent event) {
        if (!(event.getTarget() instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = hit.getBlockPos();
        BlockPos side = pos.relative(hit.getDirection());
        Player player = event.getEntity();
        if (!denied(event.getLevel(), pos, player) && !denied(event.getLevel(), side, player)) return;
        event.setCanceled(true);
        warn(player);
        if (player instanceof ServerPlayer server) {
            // client sudah terlanjur menebak hasilnya: kirim ulang keadaan yang benar
            server.connection.send(new ClientboundBlockUpdatePacket(event.getLevel(), pos));
            server.connection.send(new ClientboundBlockUpdatePacket(event.getLevel(), side));
            server.inventoryMenu.sendAllDataToRemote();
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel level) {
            event.getAffectedBlocks().removeIf(pos -> isProtected(level, pos));
        }
    }

    @SubscribeEvent
    public static void onMobGriefing(EntityMobGriefingEvent event) {
        if (event.getEntity() != null && event.getEntity().level() instanceof ServerLevel level
                && isProtected(level, event.getEntity().blockPosition())) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onMobDestroy(LivingDestroyBlockEvent event) {
        if (event.getEntity().level() instanceof ServerLevel level && isProtected(level, event.getPos())) {
            event.setCanceled(true);
        }
    }

    /** Piston di luar area tidak boleh mendorong atau menarik isi area terlindungi. */
    @SubscribeEvent
    public static void onPiston(PistonEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel level) || isProtected(level, event.getPos())) return;
        PistonStructureResolver resolver = event.getStructureHelper();
        List<BlockPos> touched = new ArrayList<>();
        touched.add(event.getFaceOffsetPos());
        if (resolver != null && resolver.resolve()) {
            Direction move = resolver.getPushDirection();
            for (BlockPos pos : resolver.getToPush()) {
                touched.add(pos);
                touched.add(pos.relative(move));
            }
            touched.addAll(resolver.getToDestroy());
        }
        for (BlockPos pos : touched) {
            if (isProtected(level, pos)) {
                event.setCanceled(true);
                return;
            }
        }
    }
}
