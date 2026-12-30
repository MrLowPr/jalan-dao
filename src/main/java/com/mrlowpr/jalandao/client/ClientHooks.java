package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.network.Net;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;

import java.util.HashSet;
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

    public static void dialog(Net.DialogPacket packet) {
        Minecraft.getInstance().setScreen(new DialogScreen(packet));
    }

    public static void openPanel() {
        Minecraft.getInstance().setScreen(new CultivationScreen());
    }

    public static void clear() {
        data = new CultivationData();
        SWORD_FLYERS.clear();
        MEDITATORS.clear();
        if (cameraSwitched) Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON);
        cameraSwitched = false;
        Net.clientPower = 0;
    }
}
