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
      JsonArray var0 = new JsonArray();
      pages.forEach(var0::add);
      return var0.toString();
   }

   public static void open(ServerPlayer var0) {
      CompoundTag var1 = var0.getPersistentData().getCompound("PlayerPersisted");
      var1.putBoolean("jalandaoPanduan", true);
      var0.getPersistentData().put("PlayerPersisted", var1);
      Net.guide(var0, json());
   }

   public static void openFirstTime(ServerPlayer var0) {
      if (!var0.getPersistentData().getCompound("PlayerPersisted").getBoolean("jalandaoPanduan")) {
         open(var0);
      }
   }

   @SubscribeEvent
   public static void reload(AddReloadListenerEvent var0) {
      var0.addListener(
         new SimpleJsonResourceReloadListener(new Gson(), "panduan") {
            protected void apply(Map<ResourceLocation, JsonElement> var1, ResourceManager var2, ProfilerFiller var3) {
               ArrayList var4 = new ArrayList(var1.entrySet());
               var4.sort(
                  Comparator.<Entry>comparingInt(var0 -> Guide.order((JsonElement)var0.getValue()))
                     .thenComparing(var0 -> ((ResourceLocation)var0.getKey()).toString())
               );
               Guide.pages = var4.stream()
                  .filter(var0 -> ((JsonElement)var0.getValue()).isJsonObject())
                  .map(var0 -> ((JsonElement)var0.getValue()).getAsJsonObject())
                  .toList();
            }
         }
      );
   }

   private static int order(JsonElement var0) {
      return var0.isJsonObject() && var0.getAsJsonObject().has("urutan") ? var0.getAsJsonObject().get("urutan").getAsInt() : Integer.MAX_VALUE;
   }

   @SubscribeEvent
   public static void commands(RegisterCommandsEvent var0) {
      var0.getDispatcher().register((LiteralArgumentBuilder)Commands.literal("panduan").executes(var0x -> {
         open(((CommandSourceStack)var0x.getSource()).getPlayerOrException());
         return 1;
      }));
   }
}
