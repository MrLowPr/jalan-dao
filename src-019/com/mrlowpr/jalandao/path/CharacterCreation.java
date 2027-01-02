package com.mrlowpr.jalandao.path;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.guide.Guide;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.registry.ModContent;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent.NameFormat;
import net.minecraftforge.event.entity.player.PlayerEvent.TabListNameFormat;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class CharacterCreation {
   public static final int FULL_NAME_MAX = 32;
   public static final int NICKNAME_MAX = 16;
   private static final int PROTECT_TICKS = 6000;
   private static final Map<UUID, Integer> CREATING = new HashMap<>();

   private CharacterCreation() {
   }

   public static void clear() {
      CREATING.clear();
   }

   public static void onLogin(ServerPlayer var0, CultivationData var1) {
      for (ServerPlayer var3 : var0.server.getPlayerList().getPlayers()) {
         CultivationData var4 = CultivationData.get(var3);
         if (var4.created) {
            Net.nameTo(var0, var3.getUUID(), var4);
         }
      }

      if (var1.created) {
         announceName(var0, var1);
         Guide.openFirstTime(var0);
      } else {
         open(var0);
      }
   }

   public static void onLogout(ServerPlayer var0) {
      CREATING.remove(var0.getUUID());
   }

   public static void open(ServerPlayer var0) {
      CultivationData var1 = CultivationData.get(var0);
      if (var1.created) {
         Cultivation.say(var0, ChatFormatting.GRAY, "message.jalandao.created_already");
      } else {
         CREATING.put(var0.getUUID(), var0.tickCount);
         Net.openCreation(var0, var1.realm != Realm.MORTAL || var1.progress > 0.0);
      }
   }

   public static void closed(ServerPlayer var0) {
      CREATING.remove(var0.getUUID());
   }

   public static boolean isProtected(ServerPlayer var0) {
      Integer var1 = CREATING.get(var0.getUUID());
      return var1 != null && var0.tickCount - var1 < 6000;
   }

   public static String clean(String var0, int var1) {
      StringBuilder var2 = new StringBuilder();
      var0.codePoints().filter(var0x -> var0x != 167 && !Character.isISOControl(var0x) && Character.getType(var0x) != 16).forEach(var2::appendCodePoint);
      String var3 = var2.toString().trim().replaceAll("\\s+", " ");
      return var3.length() > var1 ? var3.substring(0, var1).trim() : var3;
   }

   public static void create(ServerPlayer var0, String var1, String var2, String var3, String var4, String var5) {
      CultivationData var6 = CultivationData.get(var0);
      if (!var6.created) {
         String var7 = clean(var1, 32);
         String var8 = clean(var2, 16);
         CultivationPath var9 = CultivationPath.byId(var3);
         Sect var10 = Sect.byId(var4);
         Origin var11 = Origin.byId(var5);
         boolean var12 = var6.realm != Realm.MORTAL || var6.progress > 0.0;
         if (!var7.isEmpty() && !var8.isEmpty() && var9 != null && (var10 == Sect.NONE || var10.path == var9 && var10.starter) && (var11 != null || var12)) {
            var6.created = true;
            var6.fullName = var7;
            var6.nickname = var8;
            var6.path = var9;
            var6.origin = var11;
            var6.technique = 0;
            SectDuties.join(var6, var10, var0.level().getGameTime());
            if (var11 != null) {
               ServerLevel var13 = var0.server.overworld();
               Cultivation.say(var0, ChatFormatting.GRAY, "message.jalandao.travelling", Component.translatable(var11.key()));
               SpawnSites.Result var14 = SpawnSites.create(var13, var11, var0.level() == var13 ? var0.blockPosition() : var13.getSharedSpawnPos());
               BlockPos var15 = var14.spawn();
               var6.home = var15.asLong();
               var6.save(var0);
               var0.teleportTo(var13, (double)var15.getX() + 0.5, (double)var15.getY(), (double)var15.getZ() + 0.5, 0.0F, 0.0F);
               var0.fallDistance = 0.0F;
               var0.setRespawnPosition(Level.OVERWORLD, var15, 0.0F, true, false);
               if (!var14.foundBiome()) {
                  Cultivation.say(var0, ChatFormatting.YELLOW, "message.jalandao.no_biome");
               }
            }

            give(var0, new ItemStack((ItemLike)ModContent.QI_PILL.get(), 3));
            CREATING.remove(var0.getUUID());
            Cultivation.commit(var0, var6);
            announceName(var0, var6);
            Cultivation.say(
               var0, ChatFormatting.GOLD, "message.jalandao.welcome", var7, var8, Component.translatable(var9.key()), Component.translatable(var10.key())
            );
            BlockPos var16 = null;

            for (SectLayout.Place var18 : SectLayout.all(var0.server.overworld().getSeed())) {
               if (var18.name().equals(var10.title)) {
                  var16 = new BlockPos(var18.x(), var0.server.overworld().getSeaLevel() + 1, var18.z());
               }
            }

            if (var16 != null) {
               Cultivation.say(var0, ChatFormatting.AQUA, "message.jalandao.sect.hall", var16.getX(), var16.getY(), var16.getZ());
            }

            Guide.openFirstTime(var0);
         } else {
            Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.create_invalid");
            open(var0);
         }
      }
   }

   private static void announceName(ServerPlayer var0, CultivationData var1) {
      if (!var1.nickname.isEmpty()) {
         var0.refreshDisplayName();
         var0.refreshTabListName();
         Net.name(var0, var1);
      }
   }

   @SubscribeEvent
   public static void displayName(NameFormat var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         String var3 = CultivationData.get(var1).nickname;
         if (!var3.isEmpty()) {
            var0.setDisplayname(Component.literal(var3));
         }
      }
   }

   @SubscribeEvent
   public static void tabName(TabListNameFormat var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         String var3 = CultivationData.get(var1).nickname;
         if (!var3.isEmpty()) {
            var0.setDisplayName(Component.literal(var3));
         }
      }
   }

   private static void give(ServerPlayer var0, ItemStack var1) {
      if (!var0.getInventory().add(var1)) {
         var0.drop(var1, false);
      }
   }
}
