package com.mrlowpr.jalandao.cultivation;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.boss.BossKind;
import com.mrlowpr.jalandao.boss.BossSummoning;
import com.mrlowpr.jalandao.combat.duel.DuelManager;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.path.CharacterCreation;
import com.mrlowpr.jalandao.path.CultivationPath;
import com.mrlowpr.jalandao.path.Origin;
import com.mrlowpr.jalandao.path.SectDuties;
import com.mrlowpr.jalandao.path.SpawnSites;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.npc.NpcQuests;
import com.mrlowpr.jalandao.registry.ModEntities;
import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class CultivationEvents {
    private CultivationEvents() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CultivationData data = CultivationData.get(player);
        boolean newcomer = data.root.mask() == 0;
        if (newcomer) {
            Cultivation.awaken(player, data);
            player.getInventory().add(new ItemStack(ModContent.DAO_SCROLL.get()));
        }
        Cultivation.resetTransient(player, data);
        Cultivation.applyAttributes(player, data);
        Cultivation.commit(player, data);
        CharacterCreation.onLogin(player, data);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CultivationData data = CultivationData.get(player);
        Cultivation.resetTransient(player, data);
        data.save(player);
        CharacterCreation.onLogout(player);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CultivationData data = CultivationData.get(player);
        Cultivation.applyAttributes(player, data);
        if (!event.isEndConquered()) player.setHealth(player.getMaxHealth());
        Cultivation.commit(player, data);
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CultivationData data = CultivationData.get(player);
        if (data.meditating) Cultivation.stopMeditation(player, data, "message.jalandao.meditate_stop");
        if (data.swordFlight) SwordFlight.stop(player, data);
        Cultivation.commit(player, data);
    }

    @SubscribeEvent
    public static void onTrack(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer watcher) {
            CultivationData data = CultivationData.get(target);
            if (data.swordFlight) Net.flightTo(watcher, target);
            if (data.meditating) Net.meditationTo(watcher, target);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
            Cultivation.tick(player);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CultivationData data = CultivationData.get(player);
            // Jalan Buddha tidak terganggu oleh pukulan ringan
            boolean steady = data.path == CultivationPath.BUDDHIST && event.getAmount() < player.getMaxHealth() * 0.1f;
            if (data.meditating && !steady) {
                Cultivation.stopMeditation(player, data, "message.jalandao.meditate_broken");
                Cultivation.commit(player, data);
            }
        }
    }

    /** Duel NPC tidak sampai membunuh: pemain dinyatakan kalah saat nyawanya menipis. */
    @SubscribeEvent
    public static void onDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(event.getSource().getEntity() instanceof CultivatorEntity npc) || !npc.isDueling(player)) return;
        float floor = player.getMaxHealth() * CultivatorEntity.DUEL_YIELD;
        if (player.getHealth() - event.getAmount() > floor) return;
        event.setAmount(Math.max(0, player.getHealth() - floor));
        npc.endDuel();
        if (!DuelManager.playerYielded(player)) {
            Cultivation.say(player, ChatFormatting.RED, "message.jalandao.duel.lose", npc.getDisplayName());
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim instanceof ServerPlayer player) {
            CultivationData data = CultivationData.get(player);
            if (data.tribulationLeft > 0) Cultivation.say(player, ChatFormatting.DARK_RED, "message.jalandao.tribulation_fail");
            data.progress *= data.tribulationLeft > 0 ? 0.5 : 0.9;
            Cultivation.resetTransient(player, data);
            data.save(player);
            return;
        }
        // membunuh makhluk buas memberi sedikit pencerahan
        if (victim instanceof Enemy && event.getSource().getEntity() instanceof ServerPlayer killer) {
            CultivationData data = CultivationData.get(killer);
            data.addProgress(killProgress(data, Math.min(200, victim.getMaxHealth() * 0.6)));
            NpcQuests.onKill(data);
            com.mrlowpr.jalandao.quest.QuestBoard.onKill(killer);
            SectDuties.onKill(data, killer.level().getGameTime());
            Cultivation.commit(killer, data);
        }
    }

    /** Kultivasi dari membunuh, menurut jalan, tempat lahir, dan ranah. */
    public static double killProgress(CultivationData data, double base) {
        double amount = base * data.root.speed() * data.realm.gain;
        if (data.path != null) amount *= data.path.killGain;
        if (data.origin == Origin.PLAINS) amount *= 1.2;
        return amount;
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim instanceof Enemy) || !(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        // makin kuat monsternya, makin besar peluang inti binatang
        float chance = Math.min(1f, victim.getMaxHealth() / 200f);
        if (CultivationData.get(player).origin == Origin.SWAMP) chance *= 1.5f;
        if (victim.getRandom().nextFloat() < chance) {
            int count = victim.getMaxHealth() >= 150 ? 3 : 1;
            event.getDrops().add(new ItemEntity(victim.level(), victim.getX(), victim.getY(), victim.getZ(),
                    new ItemStack(ModContent.BEAST_CORE.get(), count)));
        }
    }

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        // gerakan lompat pemain dihitung di client, jadi ini berjalan di kedua sisi
        if (!(event.getEntity() instanceof net.minecraft.world.entity.player.Player player)) return;
        double power = player.level().isClientSide
                ? com.mrlowpr.jalandao.network.Net.clientPower
                : CultivationData.get(player).realm.power(CultivationData.get(player).stage);
        if (power > 1 && player.isSprinting()) {
            player.setDeltaMovement(player.getDeltaMovement().add(0, Math.min(0.35, (power - 1) * 0.1), 0));
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CultivationData data = CultivationData.get(player);
            double power = data.realm.power(data.stage);
            event.setDistance((float) Math.max(0, event.getDistance() - power * 4));
        }
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        var realm = Commands.literal("ranah").requires(s -> s.hasPermission(2));
        for (Realm r : Realm.values()) {
            realm.then(Commands.literal(r.id())
                    .executes(c -> setRealm(c.getSource().getPlayerOrException(), r, 0))
                    .then(Commands.argument("lapis", IntegerArgumentType.integer(1, r.stages()))
                            .executes(c -> setRealm(c.getSource().getPlayerOrException(), r, IntegerArgumentType.getInteger(c, "lapis") - 1))));
        }
        var path = Commands.literal("jalan").requires(s -> s.hasPermission(2));
        for (CultivationPath choice : CultivationPath.values()) {
            path.then(Commands.literal(choice.id()).executes(c -> {
                ServerPlayer player = c.getSource().getPlayerOrException();
                CultivationData data = CultivationData.get(player);
                data.path = choice;
                data.technique = 0;
                Cultivation.commit(player, data);
                return 1;
            }));
        }
        // bisa dijalankan dari konsol server: membangun tempat lahir tanpa pemain (untuk pengujian)
        var site = Commands.literal("asal").requires(s -> s.hasPermission(2));
        for (Origin origin : Origin.values()) {
            site.then(Commands.literal(origin.id()).executes(c -> {
                var level = c.getSource().getServer().overworld();
                SpawnSites.Result result = SpawnSites.create(level, origin, level.getSharedSpawnPos());
                c.getSource().sendSuccess(() -> Component.literal(result.report(origin)), false);
                return 1;
            }));
        }
        var boss = Commands.literal("bos").requires(s -> s.hasPermission(2));
        for (BossKind kind : BossKind.values()) {
            boss.then(Commands.literal(kind.id).executes(c -> {
                ServerPlayer player = c.getSource().getPlayerOrException();
                Vec3 look = player.getLookAngle().multiply(1, 0, 1).normalize();
                BlockPos at = BlockPos.containing(player.position().add(look.scale(6)));
                return BossSummoning.summon(player.serverLevel(), at, kind, null, player) ? 1 : 0;
            }));
        }
        var npc = Commands.literal("npc").requires(s -> s.hasPermission(2));
        npc.then(Commands.literal("semua").executes(c -> showAll(c.getSource().getPlayerOrException())));
        for (NpcKind kind : NpcKind.values()) {
            npc.then(Commands.literal(kind.id).executes(c -> {
                ServerPlayer player = c.getSource().getPlayerOrException();
                summonNpc(player, kind, player.position().add(forward(player).scale(3)), false);
                return 1;
            }));
        }
        event.getDispatcher().register(Commands.literal("kultivasi")
                // sekte awal selalu tampil; sisanya setelah didatangi (operator melihat semua)
                .then(Commands.literal("sekte").executes(c -> {
                    var source = c.getSource();
                    var world = source.getServer().overworld();
                    var viewer = source.getPlayer();
                    int shown = 0;
                    for (var sect : com.mrlowpr.jalandao.path.SectLayout.all(world.getSeed())) {
                        boolean starter = java.util.Arrays.stream(com.mrlowpr.jalandao.path.Sect.values())
                                .anyMatch(known -> known.starter && known.title.equals(sect.name()));
                        if (!starter && viewer != null && !source.hasPermission(2)
                                && !com.mrlowpr.jalandao.path.SectBuilder.discovered(world, viewer, sect)) continue;
                        source.sendSuccess(() -> Component.translatable(sect.region().nameKey())
                                .append(": " + sect.name() + "  x=" + sect.x() + " z=" + sect.z()), false);
                        shown++;
                    }
                    return shown;
                }))
                .then(Commands.literal("peta").executes(c -> {
                    var source = c.getSource();
                    var places = com.mrlowpr.jalandao.worldgen.map.MapPlan.SETTLEMENTS;
                    for (var town : places) {
                        if (town.kind() == com.mrlowpr.jalandao.worldgen.map.MapPlan.Kind.VILLAGE) continue;
                        source.sendSuccess(() -> Component.literal(town.title() + "  x=" + town.x() + " z=" + town.z()), false);
                    }
                    return places.size();
                }))
                .then(Commands.literal("info").executes(c -> {
                    ServerPlayer player = c.getSource().getPlayerOrException();
                    CultivationData data = CultivationData.get(player);
                    player.sendSystemMessage(Component.translatable("message.jalandao.info",
                            Cultivation.rootName(data.root), Cultivation.realmName(data.realm, data.stage),
                            (int) data.progress, data.needed(), (int) data.qi, data.maxQi()));
                    player.sendSystemMessage(Component.translatable("message.jalandao.info_marks",
                            data.markCount(), BossKind.values().length));
                    return 1;
                }))
                .then(Commands.literal("isi").requires(s -> s.hasPermission(2)).executes(c -> {
                    ServerPlayer player = c.getSource().getPlayerOrException();
                    CultivationData data = CultivationData.get(player);
                    data.progress = data.needed();
                    data.qi = data.maxQi();
                    Cultivation.commit(player, data);
                    return 1;
                }))
                .then(Commands.literal("akar").requires(s -> s.hasPermission(2)).executes(c -> {
                    ServerPlayer player = c.getSource().getPlayerOrException();
                    CultivationData data = CultivationData.get(player);
                    Cultivation.awaken(player, data);
                    Cultivation.commit(player, data);
                    return 1;
                }))
                .then(Commands.literal("karakter").executes(c -> {
                    CharacterCreation.open(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(path)
                .then(site)
                .then(realm)
                .then(boss)
                .then(npc));
    }

    private static Vec3 forward(ServerPlayer player) {
        return Vec3.directionFromRotation(0, player.getYRot());
    }

    private static void summonNpc(ServerPlayer player, NpcKind kind, Vec3 at, boolean still) {
        CultivatorEntity npc = ModEntities.CULTIVATOR.get().create(player.serverLevel());
        if (npc == null) return;
        float yaw = player.getYRot() + 180;
        npc.moveTo(at.x, at.y, at.z, yaw, 0);
        npc.setYHeadRot(yaw);
        npc.setYBodyRot(yaw);
        npc.setKind(kind);
        npc.setNoAi(still);
        player.serverLevel().addFreshEntity(npc);
    }

    /** Memajang ke-20 NPC dalam dua baris, diam, menghadap pemain. */
    private static int showAll(ServerPlayer player) {
        Vec3 ahead = forward(player);
        Vec3 side = new Vec3(-ahead.z, 0, ahead.x);
        NpcKind[] kinds = NpcKind.values();
        for (int i = 0; i < kinds.length; i++) {
            Vec3 at = player.position().add(ahead.scale(7 + (i / 10) * 3)).add(side.scale((i % 10 - 4.5) * 1.5 + (i / 10) * 0.75));
            summonNpc(player, kinds[i], at, true);
        }
        return kinds.length;
    }

    private static int setRealm(ServerPlayer player, Realm realm, int stage) {
        CultivationData data = CultivationData.get(player);
        data.realm = realm;
        data.stage = stage;
        data.progress = 0;
        data.insight = 0;
        data.tribulationLeft = 0;
        data.qi = data.maxQi();
        Cultivation.applyAttributes(player, data);
        player.setHealth(player.getMaxHealth());
        Cultivation.commit(player, data);
        return 1;
    }
}
