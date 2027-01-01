package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.network.Net;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import java.util.Set;

/** Satu-satunya pintu dari kode bersama ke kode client. */
public final class ClientHooks {
    public static CultivationData data = new CultivationData();
    public static final Set<Integer> SWORD_FLYERS = new HashSet<>();

    /** Id entitas pemain yang sedang bersila. */
    public static final Set<Integer> MEDITATORS = new HashSet<>();
    private static boolean cameraSwitched;

    private ClientHooks() {}

    public static void sync(CompoundTag tag) {
        CultivationData fresh = new CultivationData();
        fresh.load(tag);
        data = fresh;
        Net.clientPower = fresh.realm.power(fresh.stage);
    }

    public static void flight(int entityId, boolean flying) {
        if (flying) SWORD_FLYERS.add(entityId);
        else SWORD_FLYERS.remove(entityId);
    }

    public static void meditation(int entityId, boolean meditating) {
        if (meditating) MEDITATORS.add(entityId);
        else MEDITATORS.remove(entityId);

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.getId() != entityId) return;
        // pindah ke kamera depan supaya pose bersila terlihat, lalu kembalikan
        if (meditating && mc.options.getCameraType() == CameraType.FIRST_PERSON) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            cameraSwitched = true;
        } else if (!meditating && cameraSwitched) {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            cameraSwitched = false;
        }
    }

    public static void alchemy(CompoundTag state) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof AlchemyScreen screen) screen.update(state);
        else if (state.getBoolean("open")) mc.setScreen(new AlchemyScreen(state));
    }

    public static void board(CompoundTag state) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof BoardScreen screen) screen.update(state);
        else if (state.getBoolean("open")) mc.setScreen(new BoardScreen(state));
    }

    public static void dialog(Net.DialogPacket packet) {
        Minecraft.getInstance().setScreen(new DialogScreen(packet));
    }

    /** Nama panggilan pemain, dipakai untuk nama di atas kepala. */
    public static final Map<UUID, String> NAMES = new HashMap<>();
    /** Layar pembuatan karakter menunggu sampai layar "memuat dunia" hilang. */
    private static Boolean pendingCreation;
    /** null berarti karakter sudah dibuat atau server belum meminta. */
    public static Boolean mayStay;

    public static void offerCreation(boolean stay) {
        mayStay = stay;
        pendingCreation = stay;
    }

    /** Panduan menunggu sampai tidak ada layar lain yang terbuka. */
    private static String pendingGuide;

    public static void guide(String json) {
        pendingGuide = json;
    }

    public static void duelOffer(Net.DuelOfferPacket packet) {
        Minecraft.getInstance().setScreen(new DuelScreen(packet));
    }

    public static void tickCreation() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.player == null) return;
        if (pendingCreation != null) {
            mc.setScreen(new CreationScreen(pendingCreation));
            pendingCreation = null;
        } else if (pendingGuide != null) {
            mc.setScreen(new GuideScreen(pendingGuide));
            pendingGuide = null;
        }
    }

    public static void name(UUID id, String nickname) {
        NAMES.put(id, nickname);
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var player = level.getPlayerByUUID(id);
        if (player != null) player.refreshDisplayName();
    }

    public static void openPanel() {
        Minecraft mc = Minecraft.getInstance();
        if (!data.created && mayStay != null) mc.setScreen(new CreationScreen(mayStay));
        else mc.setScreen(new CultivationScreen());
    }

    public static void clear() {
        data = new CultivationData();
        NAMES.clear();
        pendingCreation = null;
        pendingGuide = null;
        mayStay = null;
        SWORD_FLYERS.clear();
        MEDITATORS.clear();
        if (cameraSwitched) Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON);
        cameraSwitched = false;
        Net.clientPower = 0;
    }
}
