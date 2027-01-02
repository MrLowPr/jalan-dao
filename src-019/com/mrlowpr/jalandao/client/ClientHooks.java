package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.PlayerProfile;
import com.mrlowpr.jalandao.network.Net;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public final class ClientHooks {
   public static CultivationData data = new CultivationData();
   public static final Set<Integer> SWORD_FLYERS = new HashSet<>();
   public static final Set<Integer> MEDITATORS = new HashSet<>();
   private static boolean cameraSwitched;
   public static final Map<UUID, String> NAMES = new HashMap<>();
   public static final Map<UUID, PlayerProfile> PROFILES = new HashMap<>();
   private static Boolean pendingCreation;
   public static Boolean mayStay;
   private static String pendingGuide;

   private ClientHooks() {
   }

   public static void sync(CompoundTag var0) {
      CultivationData var1 = new CultivationData();
      var1.load(var0);
      data = var1;
      Net.clientPower = var1.realm.power(var1.stage);
   }

   public static void flight(int var0, boolean var1) {
      if (var1) {
         SWORD_FLYERS.add(var0);
      } else {
         SWORD_FLYERS.remove(var0);
      }
   }

   public static void meditation(int var0, boolean var1) {
      if (var1) {
         MEDITATORS.add(var0);
      } else {
         MEDITATORS.remove(var0);
      }

      Minecraft var2 = Minecraft.getInstance();
      if (var2.player != null && var2.player.getId() == var0) {
         if (var1 && var2.options.getCameraType() == CameraType.FIRST_PERSON) {
            var2.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            cameraSwitched = true;
         } else if (!var1 && cameraSwitched) {
            var2.options.setCameraType(CameraType.FIRST_PERSON);
            cameraSwitched = false;
         }
      }
   }

   public static void alchemy(CompoundTag var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.screen instanceof AlchemyScreen var2) {
         var2.update(var0);
      } else if (var0.getBoolean("open")) {
         var1.setScreen(new AlchemyScreen(var0));
      }
   }

   public static void board(CompoundTag var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.screen instanceof BoardScreen var2) {
         var2.update(var0);
      } else if (var0.getBoolean("open")) {
         var1.setScreen(new BoardScreen(var0));
      }
   }

   public static void dialog(Net.DialogPacket var0) {
      Minecraft.getInstance().setScreen(new DialogScreen(var0));
   }

   public static void offerCreation(boolean var0) {
      mayStay = var0;
      pendingCreation = var0;
   }

   public static void guide(String var0) {
      pendingGuide = var0;
   }

   public static void duelOffer(Net.DuelOfferPacket var0) {
      Minecraft.getInstance().setScreen(new DuelScreen(var0));
   }

   public static void tickCreation() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0.screen == null && var0.player != null) {
         if (pendingCreation != null) {
            var0.setScreen(new CreationScreen(pendingCreation));
            pendingCreation = null;
         } else if (pendingGuide != null) {
            var0.setScreen(new GuideScreen(pendingGuide));
            pendingGuide = null;
         }
      }
   }

   public static void name(Net.NamePacket var0) {
      UUID var1 = var0.id();
      if (var0.nickname().isEmpty()) {
         NAMES.remove(var1);
      } else {
         NAMES.put(var1, var0.nickname());
      }

      PROFILES.put(var1, var0.profile());
      ClientLevel var2 = Minecraft.getInstance().level;
      if (var2 != null) {
         Player var3 = var2.getPlayerByUUID(var1);
         if (var3 != null) {
            var3.refreshDisplayName();
         }
      }
   }

   public static void openPanel() {
      Minecraft var0 = Minecraft.getInstance();
      if (!data.created && mayStay != null) {
         var0.setScreen(new CreationScreen(mayStay));
      } else {
         var0.setScreen(new CultivationScreen());
      }
   }

   public static void clear() {
      data = new CultivationData();
      NAMES.clear();
      PROFILES.clear();
      pendingCreation = null;
      pendingGuide = null;
      mayStay = null;
      SWORD_FLYERS.clear();
      MEDITATORS.clear();
      if (cameraSwitched) {
         Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON);
      }

      cameraSwitched = false;
      Net.clientPower = 0.0;
   }
}
