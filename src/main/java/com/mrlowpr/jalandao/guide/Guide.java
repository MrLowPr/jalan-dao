package com.mrlowpr.jalandao.guide;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.network.Net;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Halaman panduan dibaca dari datapack data/&lt;namespace&gt;/panduan/*.json, jadi bisa diganti
 * tanpa membangun ulang mod dan dimuat ulang dengan /reload.
 */
@Mod.EventBusSubscriber(modid = JalanDao.MODID)
public final class Guide {
    private static final String SEEN = "jalandaoPanduan";
    private static volatile List<JsonObject> pages = List.of();

    private Guide() {}

    public static int size() {
        return pages.size();
    }

    public static String json() {
        JsonArray array = new JsonArray();
        pages.forEach(array::add);
        return array.toString();
    }

    public static void open(ServerPlayer player) {
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        persisted.putBoolean(SEEN, true);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        Net.guide(player, json());
    }

    /** Membuka panduan hanya untuk pemain yang belum pernah melihatnya. */
    public static void openFirstTime(ServerPlayer player) {
        if (!player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(SEEN)) open(player);
    }

    @SubscribeEvent
    public static void reload(AddReloadListenerEvent event) {
        event.addListener(new SimpleJsonResourceReloadListener(new Gson(), "panduan") {
            @Override
            protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
                List<Map.Entry<ResourceLocation, JsonElement>> sorted = new ArrayList<>(files.entrySet());
                sorted.sort(Comparator.comparingInt((Map.Entry<ResourceLocation, JsonElement> e) -> order(e.getValue()))
                        .thenComparing(e -> e.getKey().toString()));
                pages = sorted.stream().filter(e -> e.getValue().isJsonObject())
                        .map(e -> e.getValue().getAsJsonObject()).toList();
            }
        });
    }

    private static int order(JsonElement page) {
        return page.isJsonObject() && page.getAsJsonObject().has("urutan")
                ? page.getAsJsonObject().get("urutan").getAsInt() : Integer.MAX_VALUE;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("panduan").executes(c -> {
            open(c.getSource().getPlayerOrException());
            return 1;
        }));
    }
}
