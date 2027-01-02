package com.mrlowpr.jalandao.path;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.guide.Guide;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import com.mrlowpr.jalandao.worldgen.map.MapFeature;
import com.mrlowpr.jalandao.worldgen.map.MapPlan;
import net.minecraft.world.level.levelgen.FlatLevelSource;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Pembuatan karakter: nama, jalan, sekte, dan tempat lahir. Semua diperiksa di server. */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class CharacterCreation {
    public static final int FULL_NAME_MAX = 32;
    public static final int NICKNAME_MAX = 16;
    private static final int PROTECT_TICKS = 6000;

    /** Pemain yang layar pembuatan karakternya sedang terbuka. */
    private static final Map<UUID, Integer> CREATING = new HashMap<>();

    private CharacterCreation() {}

    public static void clear() {
        CREATING.clear();
    }

    public static void onLogin(ServerPlayer player, CultivationData data) {
        // beri tahu nama panggilan semua pemain
        for (ServerPlayer other : player.server.getPlayerList().getPlayers()) {
            String nick = CultivationData.get(other).nickname;
            if (!nick.isEmpty()) Net.nameTo(player, other.getUUID(), nick);
        }
        if (data.created) {
            announceName(player, data);
            Guide.openFirstTime(player);
        } else {
            open(player);
        }
    }

    public static void onLogout(ServerPlayer player) {
        CREATING.remove(player.getUUID());
    }

    public static void open(ServerPlayer player) {
        CultivationData data = CultivationData.get(player);
        if (data.created) {
            Cultivation.say(player, ChatFormatting.GRAY, "message.jalandao.created_already");
            return;
        }
        CREATING.put(player.getUUID(), player.tickCount);
        // pemain lama yang sudah berkultivasi boleh tetap di tempatnya
        Net.openCreation(player, data.realm != Realm.MORTAL || data.progress > 0);
    }

    public static void closed(ServerPlayer player) {
        CREATING.remove(player.getUUID());
    }

    public static boolean isProtected(ServerPlayer player) {
        Integer since = CREATING.get(player.getUUID());
        return since != null && player.tickCount - since < PROTECT_TICKS;
    }

    /** Membuang karakter kontrol dan kode warna, lalu merapikan spasi. */
    public static String clean(String raw, int max) {
        StringBuilder out = new StringBuilder();
        raw.codePoints().filter(c -> c != '§' && !Character.isISOControl(c)
                && Character.getType(c) != Character.FORMAT).forEach(out::appendCodePoint);
        String text = out.toString().trim().replaceAll("\\s+", " ");
        return text.length() > max ? text.substring(0, max).trim() : text;
    }

    public static void create(ServerPlayer player, String fullName, String nickname, String pathId, String sectId,
                              String originId) {
        CultivationData data = CultivationData.get(player);
        if (data.created) return;
        String full = clean(fullName, FULL_NAME_MAX);
        String nick = clean(nickname, NICKNAME_MAX);
        CultivationPath path = CultivationPath.byId(pathId);
        Sect sect = Sect.byId(sectId);
        Origin origin = Origin.byId(originId);
        boolean mayStay = data.realm != Realm.MORTAL || data.progress > 0;
        if (full.isEmpty() || nick.isEmpty() || path == null || sect != Sect.NONE && (sect.path != path || !sect.starter)
                || origin == null && !mayStay) {
            Cultivation.say(player, ChatFormatting.RED, "message.jalandao.create_invalid");
            open(player);
            return;
        }

        data.created = true;
        data.fullName = full;
        data.nickname = nick;
        data.path = path;
        data.origin = origin;
        data.technique = 0;
        SectDuties.join(data, sect, player.level().getGameTime());

        if (origin != null) {
            ServerLevel overworld = player.server.overworld();
            Cultivation.say(player, ChatFormatting.GRAY, "message.jalandao.travelling",
                    Component.translatable(origin.key()));
            SpawnSites.Result site = SpawnSites.create(overworld, origin,
                    player.level() == overworld ? player.blockPosition() : overworld.getSharedSpawnPos());
            BlockPos birth = site.spawn();
            // "home" tetap tanah kelahiran (anugerah Lembah Bambu); pemain muncul di balai kota
            data.home = birth.asLong();
            data.save(player);
            boolean flat = overworld.getChunkSource().getGenerator() instanceof FlatLevelSource;
            BlockPos spawn = flat ? birth : capitalHall(overworld);
            // di balai, hadap utara ke arah tetua
            player.teleportTo(overworld, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, flat ? 0 : 180, 0);
            player.fallDistance = 0;
            player.setRespawnPosition(Level.OVERWORLD, spawn, flat ? 0 : 180, true, false);
            if (!flat) {
                Cultivation.say(player, ChatFormatting.AQUA, "message.jalandao.birthplace",
                        birth.getX(), birth.getY(), birth.getZ());
            }
            if (!site.foundBiome()) Cultivation.say(player, ChatFormatting.YELLOW, "message.jalandao.no_biome");
        }

        give(player, new ItemStack(ModContent.QI_PILL.get(), 3));
        CREATING.remove(player.getUUID());
        Cultivation.commit(player, data);
        announceName(player, data);
        Cultivation.say(player, ChatFormatting.GOLD, "message.jalandao.welcome", full, nick,
                Component.translatable(path.key()), Component.translatable(sect.key()));
        BlockPos hall = null;
        for (SectLayout.Place place : SectLayout.all(player.server.overworld().getSeed())) {
            if (place.name().equals(sect.title)) hall = new BlockPos(place.x(), player.server.overworld().getSeaLevel() + 1, place.z());
        }
        if (hall != null) {
            Cultivation.say(player, ChatFormatting.AQUA, "message.jalandao.sect.hall", hall.getX(), hall.getY(), hall.getZ());
        }
        Guide.openFirstTime(player);
    }

    /** Titik muncul di dalam balai kota ibu kota Kekaisaran Yuan. */
    public static BlockPos capitalHall(ServerLevel overworld) {
        MapPlan.Settlement capital = MapPlan.SETTLEMENTS.get(0);
        int x = capital.x();
        int z = capital.z() - 15;
        // chunk harus jadi dulu supaya balainya sudah berdiri saat pemain tiba
        overworld.getChunk(x >> 4, z >> 4);
        int base = MapFeature.baseY(overworld, overworld.getChunkSource().getGenerator(), capital);
        return new BlockPos(x, base + 1, z);
    }

    private static void announceName(ServerPlayer player, CultivationData data) {
        if (data.nickname.isEmpty()) return;
        player.refreshDisplayName();
        player.refreshTabListName();
        Net.name(player, data.nickname);
    }

    @SubscribeEvent
    public static void displayName(PlayerEvent.NameFormat event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        String nick = CultivationData.get(player).nickname;
        if (!nick.isEmpty()) event.setDisplayname(Component.literal(nick));
    }

    @SubscribeEvent
    public static void tabName(PlayerEvent.TabListNameFormat event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        String nick = CultivationData.get(player).nickname;
        if (!nick.isEmpty()) event.setDisplayName(Component.literal(nick));
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }
}
