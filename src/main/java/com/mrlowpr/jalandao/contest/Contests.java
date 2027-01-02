package com.mrlowpr.jalandao.contest;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.beast.BeastEntity;
import com.mrlowpr.jalandao.beast.BeastKind;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.herb.HerbBlock;
import com.mrlowpr.jalandao.path.Sect;
import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Kompetisi yang digelar sekte besar secara acak. Semua pemain otomatis ikut; nilainya
 * dihitung di server dan dibandingkan dengan peserta dari sekte-sekte lain.
 */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class Contests {
    private static final int FIRST = 6000;
    private static final int GAP_MIN = 24000;
    private static final int GAP_SPREAD = 24001;

    private static final class Running {
        ContestRules.Type type;
        ContestRules.Prize prize;
        Sect host;
        int elapsed;
        int[] rivals;
        /** Nilai pemain; untuk lomba lari berupa waktu tempuh. */
        final Map<UUID, Integer> scores = new HashMap<>();
        final Map<UUID, Vec3> targets = new HashMap<>();
        ServerBossEvent bar;
    }

    private static final Random RANDOM = new Random();
    private static Running running;
    private static int wait = FIRST;

    private Contests() {}

    public static void clear() {
        if (running != null) running.bar.removeAllPlayers();
        running = null;
        wait = FIRST;
    }

    public static boolean active() {
        return running != null;
    }

    public static int score(UUID player) {
        return running == null ? 0 : running.scores.getOrDefault(player, 0);
    }

    public static boolean start(MinecraftServer server, ContestRules.Type type) {
        if (running != null) return false;
        Running next = new Running();
        next.type = type;
        next.prize = ContestRules.Prize.pick(RANDOM.nextInt(100));
        Sect[] sects = Sect.values();
        next.host = sects[1 + RANDOM.nextInt(sects.length - 1)];
        next.rivals = ContestRules.rivals(type, next.prize, RANDOM);
        next.bar = new ServerBossEvent(title(next), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
        running = next;
        broadcast(server, Component.translatable("message.jalandao.contest.start", next.host.title,
                name(type), Component.translatable("contest.jalandao.prize." + next.prize.id),
                type.ticks / 1200).withStyle(ChatFormatting.GOLD));
        broadcast(server, Component.translatable("contest.jalandao." + type.id + ".goal").withStyle(ChatFormatting.YELLOW));
        return true;
    }

    private static Component name(ContestRules.Type type) {
        return Component.translatable("contest.jalandao." + type.id);
    }

    private static Component title(Running contest) {
        return Component.translatable("contest.jalandao.bar", contest.host.title, name(contest.type),
                Component.translatable("contest.jalandao.prize." + contest.prize.id));
    }

    private static void broadcast(MinecraftServer server, Component message) {
        server.getPlayerList().broadcastSystemMessage(message, false);
    }

    /** Pemain kreatif dan penonton tidak dinilai. */
    private static boolean competes(ServerPlayer player) {
        return !player.isCreative() && !player.isSpectator();
    }

    private static void add(ServerPlayer player, int points) {
        running.scores.merge(player.getUUID(), points, Integer::sum);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void harvest(BlockEvent.BreakEvent event) {
        if (running == null || running.type != ContestRules.Type.PANEN
                || !(event.getPlayer() instanceof ServerPlayer player) || !competes(player)) return;
        var state = event.getState();
        if (state.getBlock() instanceof HerbBlock herb && !state.getValue(HerbBlock.PLACED)) add(player, herb.kind.points);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hunt(LivingDeathEvent event) {
        if (running == null || running.type != ContestRules.Type.BERBURU
                || !(event.getEntity() instanceof BeastEntity beast)
                || !(event.getSource().getEntity() instanceof ServerPlayer player) || !competes(player)) return;
        add(player, beast.kind().tier == BeastKind.Tier.COMMON ? 1 : beast.kind().tier == BeastKind.Tier.RULER ? 5 : 15);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fish(ItemFishedEvent event) {
        if (running != null && running.type == ContestRules.Type.MEMANCING
                && event.getEntity() instanceof ServerPlayer player && competes(player)) add(player, 1);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = event.getServer();
        var players = server.getPlayerList().getPlayers();
        if (running == null) {
            // di dunia datar (uji) kompetisi hanya dimulai lewat perintah
            if (players.isEmpty() || server.overworld().getChunkSource().getGenerator() instanceof FlatLevelSource
                    || --wait > 0) return;
            ContestRules.Type[] types = ContestRules.Type.values();
            start(server, types[RANDOM.nextInt(types.length)]);
            return;
        }
        running.elapsed++;
        if (running.elapsed % 20 == 0) {
            running.bar.setProgress(Math.max(0f, 1f - (float) running.elapsed / running.type.ticks));
            for (ServerPlayer player : players) {
                running.bar.addPlayer(player);
                if (competes(player)) report(player);
            }
        }
        if (running.type == ContestRules.Type.LARI) {
            for (ServerPlayer player : players) race(player);
        }
        if (running.elapsed >= running.type.ticks) finish(server);
    }

    /** Lomba lari: tiap pemain mendapat sasaran sendiri; terbang dan berkendara tidak dihitung. */
    private static void race(ServerPlayer player) {
        if (!competes(player) || player.level().dimension() != Level.OVERWORLD
                || running.scores.containsKey(player.getUUID())) return;
        Vec3 target = running.targets.computeIfAbsent(player.getUUID(), id -> {
            double angle = RANDOM.nextDouble() * Math.PI * 2;
            int distance = ContestRules.RACE_MIN + RANDOM.nextInt(ContestRules.RACE_SPREAD);
            return player.position().add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance);
        });
        double dx = target.x - player.getX();
        double dz = target.z - player.getZ();
        double distance = Math.hypot(dx, dz);
        if (distance <= 6) {
            CultivationData data = CultivationData.get(player);
            if (player.isPassenger() || player.isFallFlying() || data.swordFlight || player.getAbilities().flying) return;
            running.scores.put(player.getUUID(), running.elapsed);
            Cultivation.say(player, ChatFormatting.GREEN, "message.jalandao.contest.arrived", running.elapsed / 20);
        } else if (running.elapsed % 10 == 0 && distance < 96) {
            // pilar cahaya di sasaran, hanya terlihat oleh pemiliknya
            for (int y = -4; y < 24; y += 2) {
                player.serverLevel().sendParticles(player, ParticleTypes.END_ROD, true,
                        target.x, player.getY() + y, target.z, 1, 0.2, 0.5, 0.2, 0);
            }
        }
    }

    private static void report(ServerPlayer player) {
        Component message;
        if (running.type == ContestRules.Type.LARI) {
            Integer time = running.scores.get(player.getUUID());
            Vec3 target = running.targets.get(player.getUUID());
            if (time != null) message = Component.translatable("contest.jalandao.time", time / 20);
            else if (target != null) {
                message = Component.translatable("contest.jalandao.target", (int) target.x, (int) target.z,
                        (int) Math.hypot(target.x - player.getX(), target.z - player.getZ()));
            } else return;
        } else {
            int best = 0;
            for (int rival : running.rivals) best = Math.max(best, ContestRules.soFar(running.type, rival, running.elapsed));
            message = Component.translatable("contest.jalandao.score", score(player.getUUID()), best);
        }
        player.displayClientMessage(message, true);
    }

    public static void finish(MinecraftServer server) {
        if (running == null) return;
        Running done = running;
        running = null;
        wait = GAP_MIN + RANDOM.nextInt(GAP_SPREAD);
        done.bar.removeAllPlayers();
        broadcast(server, Component.translatable("message.jalandao.contest.end", done.host.title, name(done.type))
                .withStyle(ChatFormatting.GOLD));
        // peringkat dihitung di antara semua pemain yang mendapat nilai dan para saingan
        int[] all = new int[done.rivals.length + done.scores.size()];
        System.arraycopy(done.rivals, 0, all, 0, done.rivals.length);
        int i = done.rivals.length;
        for (int score : done.scores.values()) all[i++] = score;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Integer score = done.scores.get(player.getUUID());
            if (score == null) continue;
            int rank = ContestRules.rank(done.type, score, all);
            broadcast(server, Component.translatable("message.jalandao.contest.rank", player.getDisplayName(), rank));
            reward(player, done.prize, rank);
        }
    }

    /** Juara 1 mendapat hadiah utama, juara 2 dan 3 hadiah hiburan. */
    private static void reward(ServerPlayer player, ContestRules.Prize prize, int rank) {
        if (rank > 3) return;
        if (rank > 1) {
            give(player, new ItemStack(ModContent.GOLD_COIN.get(), rank == 2 ? 16 : 8));
            give(player, new ItemStack(ModContent.QI_PILL.get(), 1));
            return;
        }
        switch (prize) {
            case BIASA -> {
                give(player, new ItemStack(ModContent.GOLD_COIN.get(), 24));
                give(player, new ItemStack(ModContent.QI_PILL.get(), 3));
            }
            case BAGUS -> {
                give(player, new ItemStack(ModContent.SPIRIT_STONE.get(), 8));
                give(player, new ItemStack(ModContent.FOUNDATION_PILL.get(), 1));
            }
            case LANGKA -> {
                give(player, new ItemStack(ModContent.SPIRIT_STONE.get(), 24));
                give(player, new ItemStack(ModContent.GOLDEN_CORE_PILL.get(), 1));
                give(player, new ItemStack(ModContent.FLYING_SWORD.get(), 1));
            }
            case FANTASTIS -> {
                give(player, new ItemStack(ModContent.SPIRIT_STONE.get(), 64));
                give(player, new ItemStack(ModContent.MARROW_PILL.get(), 1));
                give(player, new ItemStack(ModContent.BLOOD_PEARL.get(), 1));
                give(player, new ItemStack(Items.NETHERITE_INGOT, 2));
            }
        }
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    private static int status(CommandSourceStack source) {
        if (running == null) {
            source.sendSuccess(() -> Component.translatable("message.jalandao.contest.none", wait / 1200 + 1), false);
        } else {
            Component title = title(running);
            int left = (running.type.ticks - running.elapsed) / 20;
            source.sendSuccess(() -> Component.translatable("message.jalandao.contest.status", title, left), false);
        }
        return 1;
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        var start = Commands.literal("mulai").requires(s -> s.hasPermission(2));
        for (ContestRules.Type type : ContestRules.Type.values()) {
            start.then(Commands.literal(type.id).executes(c -> start(c.getSource().getServer(), type) ? 1 : 0));
        }
        var contest = Commands.literal("kompetisi").executes(c -> status(c.getSource())).then(start)
                .then(Commands.literal("selesai").requires(s -> s.hasPermission(2)).executes(c -> {
                    finish(c.getSource().getServer());
                    return 1;
                }));
        event.getDispatcher().register(Commands.literal("kultivasi").then(contest));
    }
}
