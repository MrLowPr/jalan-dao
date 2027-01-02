package com.mrlowpr.jalandao.guide;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mrlowpr.jalandao.network.Net;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class Guide {
   private static final String SEEN = "jalandaoPanduan";
   private static volatile List<JsonObject> pages = List.of();

   private Guide() {
   }

   public static int size() {
      return pages.size();
   }

   public static String json() {
      JsonArray array = new JsonArray();
      pages.forEach(array::add);
      return array.toString();
   }

   public static void open(ServerPlayer player) {
      CompoundTag persisted = player.getPersistentData().getCompound("PlayerPersisted");
      persisted.putBoolean("jalandaoPanduan", true);
      player.getPersistentData().put("PlayerPersisted", persisted);
      Net.guide(player, json());
   }

   public static void openFirstTime(ServerPlayer player) {
      if (!player.getPersistentData().getCompound("PlayerPersisted").getBoolean("jalandaoPanduan")) {
         open(player);
      }
   }

   @SubscribeEvent
   public static void reload(AddReloadListenerEvent event) {
      event.addListener(
         new SimpleJsonResourceReloadListener(new Gson(), "panduan") {
            protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
               List<Entry<ResourceLocation, JsonElement>> sorted = new ArrayList<>(files.entrySet());
               sorted.sort(
                  Comparator.<Entry<ResourceLocation, JsonElement>>comparingInt(e -> Guide.order(e.getValue())).thenComparing(e -> e.getKey().toString())
               );
               Guide.pages = sorted.stream().filter(e -> e.getValue().isJsonObject()).map(e -> e.getValue().getAsJsonObject()).toList();
            }
         }
      );
   }

   private static int order(JsonElement page) {
      return page.isJsonObject() && page.getAsJsonObject().has("urutan") ? page.getAsJsonObject().get("urutan").getAsInt() : Integer.MAX_VALUE;
   }

   @SubscribeEvent
   public static void commands(RegisterCommandsEvent event) {
      event.getDispatcher().register((LiteralArgumentBuilder)Commands.literal("panduan").executes(c -> {
         open(((CommandSourceStack)c.getSource()).getPlayerOrException());
         return 1;
      }));
   }
}
