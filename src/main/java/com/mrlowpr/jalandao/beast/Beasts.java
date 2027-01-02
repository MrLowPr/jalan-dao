package com.mrlowpr.jalandao.beast;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.boss.TombRemnantEntity;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.protection.Protection;
import com.mrlowpr.jalandao.registry.ModEntities;
import com.mrlowpr.jalandao.worldgen.Region;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** Mengganti mob hostile bawaan dengan monster Dao, dan memunculkan monster langka. */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class Beasts {
    private Beasts() {}

    /**
     * Mob hostile bawaan tidak pernah masuk ke dunia, apa pun asalnya (alami, spawner, struktur,
     * simpanan lama). Naga Ender dan Wither tetap ada: naga dibutuhkan untuk End, Wither hanya
     * muncul bila pemain sendiri yang memanggilnya.
     */
    public static boolean banned(Entity entity) {
        EntityType<?> type = entity.getType();
        return entity instanceof Enemy && type != EntityType.ENDER_DRAGON && type != EntityType.WITHER
                && "minecraft".equals(BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace())
                && !entity.getTags().contains(TombRemnantEntity.SERVANT);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && banned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof BeastEntity beast) || beast.level().dimension() != Level.NETHER) return;
        // pengganti blaze: monster biasa di Nether membawa batang blaze
        if (beast.kind().tier == BeastKind.Tier.COMMON && beast.getRandom().nextBoolean()) {
            event.getDrops().add(new ItemEntity(beast.level(), beast.getX(), beast.getY(), beast.getZ(),
                    new ItemStack(Items.BLAZE_ROD)));
        }
    }

    /** Sekali semenit tiap pemain berpeluang didatangi penguasa wilayah, legenda, atau monster purba. */
    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD || level.getGameTime() % 1200 != 0
                || level.getDifficulty() == Difficulty.PEACEFUL
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
                || level.getChunkSource().getGenerator() instanceof FlatLevelSource) return;
        for (ServerPlayer player : level.players()) {
            if (player.isCreative() || player.isSpectator()) continue;
            int realm = CultivationData.get(player).realm.ordinal();
            float roll = level.random.nextFloat();
            BeastKind.Tier tier;
            // pemula dibiarkan tumbuh dulu
            if (roll < 0.003f && realm >= 4) tier = BeastKind.Tier.LEGEND;
            else if (roll < 0.006f && realm >= 4 && level.isNight()) tier = BeastKind.Tier.FIEND;
            else if (roll < 0.046f && realm >= 1) tier = BeastKind.Tier.RULER;
            else continue;
            appear(level, player, tier);
        }
    }

    private static void appear(ServerLevel level, ServerPlayer player, BeastKind.Tier tier) {
        double angle = level.random.nextDouble() * Math.PI * 2;
        int distance = 32 + level.random.nextInt(24);
        int x = player.getBlockX() + (int) (Math.cos(angle) * distance);
        int z = player.getBlockZ() + (int) (Math.sin(angle) * distance);
        if (!level.hasChunk(x >> 4, z >> 4)) return;
        BlockPos at = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        if (Protection.isProtected(level, at)) return;
        // satu penguasa saja di satu daerah
        if (!level.getEntitiesOfClass(BeastEntity.class, player.getBoundingBox().inflate(192),
                b -> b.kind().tier != BeastKind.Tier.COMMON).isEmpty()) return;
        List<BeastKind> choices = new ArrayList<>();
        for (BeastKind kind : BeastKind.values()) {
            if (kind.tier == tier && lives(kind, level, at)) choices.add(kind);
        }
        if (choices.isEmpty()) return;
        BeastKind kind = choices.get(level.random.nextInt(choices.size()));
        if (ModEntities.beast(kind).spawn(level, at, MobSpawnType.EVENT) == null) return;
        Component message = Component.translatable("message.jalandao.beast.appear",
                Component.translatable("entity.jalandao." + kind.id)).withStyle(ChatFormatting.DARK_RED);
        for (ServerPlayer near : level.players()) {
            if (near.blockPosition().closerThan(at, 128)) near.displayClientMessage(message, false);
        }
    }

    /** Tempat tinggal tiap monster langka, menurut bioma dan wilayah. */
    private static boolean lives(BeastKind kind, ServerLevel level, BlockPos at) {
        var biome = level.getBiome(at);
        Region region = Region.at(at.getX(), at.getZ());
        boolean cold = biome.value().coldEnoughToSnow(at);
        boolean dry = biome.value().getPrecipitationAt(at) == Biome.Precipitation.NONE;
        boolean water = biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_BEACH);
        return switch (kind) {
            case JIALONG -> water || region == Region.SOUTH;
            case ZILEI_DIAO -> at.getY() > 90 || biome.is(BiomeTags.IS_MOUNTAIN);
            case JIUWEI_YAOHU -> biome.is(BiomeTags.IS_FOREST) || region == Region.EAST;
            case JINSHA_XIE -> dry || region == Region.WEST;
            case XUANBING_XIONG -> cold || region == Region.NORTH;
            case FENGHUANG -> dry || region == Region.SOUTH;
            case XUANWU -> water || region == Region.NORTH;
            case QILIN -> region == Region.CENTRAL;
            default -> true;
        };
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        var monster = Commands.literal("monster").requires(s -> s.hasPermission(2));
        for (BeastKind kind : BeastKind.values()) {
            monster.then(Commands.literal(kind.id).executes(c -> {
                ServerPlayer player = c.getSource().getPlayerOrException();
                Vec3 look = player.getLookAngle().multiply(1, 0, 1).normalize();
                BlockPos at = BlockPos.containing(player.position().add(look.scale(8)));
                return ModEntities.beast(kind).spawn(player.serverLevel(), at, MobSpawnType.COMMAND) != null ? 1 : 0;
            }));
        }
        event.getDispatcher().register(Commands.literal("kultivasi").then(monster));
    }
}
